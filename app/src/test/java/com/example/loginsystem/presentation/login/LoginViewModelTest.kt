package com.example.loginsystem.presentation.login

import app.cash.turbine.test
import com.example.loginsystem.core.util.AppError
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.domain.model.AuthSession
import com.example.loginsystem.domain.model.AuthToken
import com.example.loginsystem.domain.model.User
import com.example.loginsystem.domain.usecase.GoogleSignInUseCase
import com.example.loginsystem.domain.usecase.LoginUseCase
import com.example.loginsystem.util.MainDispatcherExtension
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcher = MainDispatcherExtension()

    private val loginUseCase = mockk<LoginUseCase>()
    private val googleSignInUseCase = mockk<GoogleSignInUseCase>()

    private fun viewModel() = LoginViewModel(loginUseCase, googleSignInUseCase)

    private val session = AuthSession(
        user = User("1", "user@example.com", "User"),
        token = AuthToken("access", "refresh"),
    )

    @Test
    fun `invalid inputs surface field errors and do not call the use case`() = runTest {
        val vm = viewModel()
        vm.onEmailChange("bad")
        vm.onPasswordChange("short")

        vm.onSubmit()

        val state = vm.uiState.value
        assertNotNull(state.emailError)
        assertNotNull(state.passwordError)
        assertTrue(state.status is LoginStatus.Idle)
    }

    @Test
    fun `successful login emits NavigateHome`() = runTest {
        coEvery { loginUseCase(any(), any(), any()) } returns DataResult.Success(session)
        val vm = viewModel()
        vm.onEmailChange("user@example.com")
        vm.onPasswordChange("password1")

        vm.events.test {
            vm.onSubmit()
            mainDispatcher.dispatcher.scheduler.advanceUntilIdle()
            assertEquals(LoginEvent.NavigateHome, awaitItem())
        }
    }

    @Test
    fun `failed login sets Error status`() = runTest {
        coEvery { loginUseCase(any(), any(), any()) } returns
            DataResult.Error(AppError.Http(401, "Invalid credentials"))
        val vm = viewModel()
        vm.onEmailChange("user@example.com")
        vm.onPasswordChange("password1")

        vm.onSubmit()
        mainDispatcher.dispatcher.scheduler.advanceUntilIdle()

        assertTrue(vm.uiState.value.status is LoginStatus.Error)
        assertNotNull(vm.uiState.value.errorMessage)
    }

    @Test
    fun `editing a field clears its error`() = runTest {
        val vm = viewModel()
        vm.onSubmit() // both empty -> errors
        assertNotNull(vm.uiState.value.emailError)

        vm.onEmailChange("user@example.com")
        assertNull(vm.uiState.value.emailError)
    }
}

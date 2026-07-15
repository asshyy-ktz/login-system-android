package com.example.loginsystem.domain.usecase

import com.example.loginsystem.core.util.AppError
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.domain.model.AuthSession
import com.example.loginsystem.domain.model.AuthToken
import com.example.loginsystem.domain.model.User
import com.example.loginsystem.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RegisterUseCaseTest {

    private val repository = mockk<AuthRepository>(relaxed = true)
    private val useCase = RegisterUseCase(repository)

    private val session = AuthSession(
        user = User("1", "user@example.com", "User"),
        token = AuthToken("access", "refresh"),
    )

    @Test
    fun `returns validation error and skips repository when passwords mismatch`() = runTest {
        val result = useCase("User", "user@example.com", "password1", "password2")

        assertInstanceOf(DataResult.Error::class.java, result)
        assertTrue((result as DataResult.Error).error is AppError.Validation)
        coVerify(exactly = 0) { repository.register(any(), any(), any()) }
    }

    @Test
    fun `delegates to repository when the form is valid`() = runTest {
        coEvery { repository.register(any(), any(), any()) } returns DataResult.Success(session)

        val result = useCase("User", "user@example.com", "password1", "password1")

        assertInstanceOf(DataResult.Success::class.java, result)
        coVerify(exactly = 1) { repository.register("User", "user@example.com", "password1") }
    }

    @Test
    fun `rejects blank name`() = runTest {
        val result = useCase("  ", "user@example.com", "password1", "password1")
        assertInstanceOf(DataResult.Error::class.java, result)
    }
}

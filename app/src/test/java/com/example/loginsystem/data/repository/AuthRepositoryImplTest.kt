package com.example.loginsystem.data.repository

import com.example.loginsystem.core.util.AppError
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.data.local.TokenDataStore
import com.example.loginsystem.data.local.UserPreferences
import com.example.loginsystem.data.remote.AuthRemoteDataSource
import com.example.loginsystem.data.remote.dto.AuthResponse
import com.example.loginsystem.data.remote.dto.RefreshResponse
import com.example.loginsystem.data.remote.dto.UserDto
import com.example.loginsystem.domain.model.AuthToken
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepositoryImplTest {

    private val remote = mockk<AuthRemoteDataSource>()
    private val tokenStore = mockk<TokenDataStore>(relaxed = true)
    private val userPrefs = mockk<UserPreferences>(relaxed = true)

    private fun repository() = AuthRepositoryImpl(
        remote = remote,
        tokenStore = tokenStore,
        userPrefs = userPrefs,
        dispatcher = Dispatchers.Unconfined,
    )

    private val authResponse = AuthResponse(
        accessToken = "access",
        refreshToken = "refresh",
        user = UserDto("1", "user@example.com", "User"),
    )

    @Test
    fun `successful login stores tokens and caches user`() = runTest {
        coEvery { remote.login(any(), any()) } returns DataResult.Success(authResponse)
        val tokenSlot = slot<AuthToken>()

        val result = repository().login("user@example.com", "password1", rememberMe = true)

        assertInstanceOf(DataResult.Success::class.java, result)
        coVerify { tokenStore.saveTokens(capture(tokenSlot)) }
        assertEquals("access", tokenSlot.captured.accessToken)
        coVerify { userPrefs.cacheUser(match { it.email == "user@example.com" }) }
        coVerify { userPrefs.setRememberMe(true) }
    }

    @Test
    fun `login error does not persist tokens`() = runTest {
        coEvery { remote.login(any(), any()) } returns DataResult.Error(AppError.Network)

        val result = repository().login("user@example.com", "password1", rememberMe = false)

        assertInstanceOf(DataResult.Error::class.java, result)
        coVerify(exactly = 0) { tokenStore.saveTokens(any()) }
    }

    @Test
    fun `refresh with no stored token returns Unauthorized`() = runTest {
        coEvery { tokenStore.getRefreshToken() } returns null

        val result = repository().refreshSession()

        assertInstanceOf(DataResult.Error::class.java, result)
        assertEquals(AppError.Unauthorized, (result as DataResult.Error).error)
    }

    @Test
    fun `refresh success saves new tokens and caches user`() = runTest {
        coEvery { tokenStore.getRefreshToken() } returns "old-refresh"
        coEvery { remote.refresh("old-refresh") } returns DataResult.Success(
            RefreshResponse("new-access", "new-refresh", UserDto("1", "user@example.com", "User")),
        )

        val result = repository().refreshSession()

        assertInstanceOf(DataResult.Success::class.java, result)
        coVerify { tokenStore.saveTokens(match { it.accessToken == "new-access" }) }
        coVerify { userPrefs.cacheUser(any()) }
    }

    @Test
    fun `logout clears token store and session`() = runTest {
        repository().logout()

        coVerify { tokenStore.clear() }
        coVerify { userPrefs.clearSession() }
    }
}

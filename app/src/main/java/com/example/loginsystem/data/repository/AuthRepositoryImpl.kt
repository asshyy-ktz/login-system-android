package com.example.loginsystem.data.repository

import com.example.loginsystem.core.di.IoDispatcher
import com.example.loginsystem.core.util.AppError
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.core.util.map
import com.example.loginsystem.data.local.TokenDataStore
import com.example.loginsystem.data.local.UserPreferences
import com.example.loginsystem.data.remote.AuthRemoteDataSource
import com.example.loginsystem.domain.model.AuthSession
import com.example.loginsystem.domain.model.AuthToken
import com.example.loginsystem.domain.model.User
import com.example.loginsystem.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val remote: AuthRemoteDataSource,
    private val tokenStore: TokenDataStore,
    private val userPrefs: UserPreferences,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : AuthRepository {

    override val currentUser: Flow<User?> = userPrefs.cachedUser

    override suspend fun hasValidSession(): Boolean = withContext(dispatcher) {
        tokenStore.getRefreshToken() != null
    }

    override suspend fun login(
        email: String,
        password: String,
        rememberMe: Boolean,
    ): DataResult<AuthSession> = withContext(dispatcher) {
        remote.login(email, password)
            .map { it.toDomain() }
            .persistOnSuccess(rememberMe)
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
    ): DataResult<AuthSession> = withContext(dispatcher) {
        remote.register(name, email, password)
            .map { it.toDomain() }
            .persistOnSuccess(rememberMe = true)
    }

    override suspend fun loginWithGoogle(idToken: String): DataResult<AuthSession> =
        withContext(dispatcher) {
            remote.googleOAuth(idToken)
                .map { it.toDomain() }
                .persistOnSuccess(rememberMe = true)
        }

    override suspend fun refreshSession(): DataResult<AuthSession> = withContext(dispatcher) {
        val refreshToken = tokenStore.getRefreshToken()
            ?: return@withContext DataResult.Error(AppError.Unauthorized)

        when (val result = remote.refresh(refreshToken)) {
            is DataResult.Error -> {
                if (result.error is AppError.Unauthorized) {
                    logout()
                }
                result
            }
            is DataResult.Success -> {
                val dto = result.data
                val token = AuthToken(dto.accessToken, dto.refreshToken)
                tokenStore.saveTokens(token)

                // The refresh endpoint may omit the user; fall back to /users/me, then cache.
                val user = dto.user?.toDomain()
                    ?: when (val meResult = remote.me()) {
                        is DataResult.Success -> meResult.data.toDomain()
                        is DataResult.Error -> null
                    }
                    ?: userPrefs.cachedUserSnapshot()

                if (user == null) {
                    DataResult.Error(AppError.Unknown("Could not resolve user after refresh"))
                } else {
                    userPrefs.cacheUser(user)
                    DataResult.Success(AuthSession(user, token))
                }
            }
        }
    }

    override suspend fun forgotPassword(email: String): DataResult<Unit> =
        withContext(dispatcher) { remote.forgotPassword(email) }

    override suspend fun resetPassword(token: String, newPassword: String): DataResult<Unit> =
        withContext(dispatcher) { remote.resetPassword(token, newPassword) }

    override suspend fun updateProfile(name: String, avatarBytes: ByteArray?): DataResult<User> =
        withContext(dispatcher) {
            if (avatarBytes != null) {
                when (val avatarResult = remote.uploadAvatar(avatarBytes)) {
                    is DataResult.Error -> return@withContext avatarResult
                    is DataResult.Success -> Unit
                }
            }
            remote.updateProfile(name)
                .map { it.toDomain() }
                .also { result ->
                    if (result is DataResult.Success) userPrefs.cacheUser(result.data)
                }
        }

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
    ): DataResult<Unit> = withContext(dispatcher) {
        remote.changePassword(currentPassword, newPassword)
    }

    override suspend fun deleteAccount(): DataResult<Unit> = withContext(dispatcher) {
        when (val result = remote.deleteAccount()) {
            is DataResult.Success -> {
                logout()
                result
            }
            is DataResult.Error -> result
        }
    }

    override suspend fun logout() = withContext(dispatcher) {
        tokenStore.clear()
        userPrefs.clearSession()
    }

    private suspend fun DataResult<AuthSession>.persistOnSuccess(
        rememberMe: Boolean,
    ): DataResult<AuthSession> {
        if (this is DataResult.Success) {
            tokenStore.saveTokens(data.token)
            userPrefs.cacheUser(data.user)
            userPrefs.setRememberMe(rememberMe)
        }
        return this
    }
}

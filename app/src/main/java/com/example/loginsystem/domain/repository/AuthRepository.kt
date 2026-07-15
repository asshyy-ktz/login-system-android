package com.example.loginsystem.domain.repository

import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.domain.model.AuthSession
import com.example.loginsystem.domain.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for authentication. The data layer implements this;
 * use cases depend only on this interface.
 */
interface AuthRepository {

    /** Emits the current user, or null when signed out. Backed by local storage. */
    val currentUser: Flow<User?>

    /** True while a (non-expired) refresh token is present on device. */
    suspend fun hasValidSession(): Boolean

    suspend fun login(email: String, password: String, rememberMe: Boolean): DataResult<AuthSession>

    suspend fun register(name: String, email: String, password: String): DataResult<AuthSession>

    suspend fun loginWithGoogle(idToken: String): DataResult<AuthSession>

    /** Silent re-authentication using the stored refresh token. */
    suspend fun refreshSession(): DataResult<AuthSession>

    suspend fun forgotPassword(email: String): DataResult<Unit>

    suspend fun resetPassword(token: String, newPassword: String): DataResult<Unit>

    suspend fun updateProfile(name: String, avatarBytes: ByteArray?): DataResult<User>

    suspend fun changePassword(currentPassword: String, newPassword: String): DataResult<Unit>

    suspend fun deleteAccount(): DataResult<Unit>

    suspend fun logout()
}

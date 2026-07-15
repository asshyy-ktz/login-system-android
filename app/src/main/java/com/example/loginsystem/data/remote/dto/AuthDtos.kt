package com.example.loginsystem.data.remote.dto

import com.example.loginsystem.domain.model.AuthSession
import com.example.loginsystem.domain.model.AuthToken
import com.example.loginsystem.domain.model.User
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
)

@Serializable
data class GoogleOAuthRequest(
    @SerialName("id_token") val idToken: String,
)

@Serializable
data class RefreshRequest(
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable
data class ForgotPasswordRequest(
    val email: String,
)

@Serializable
data class ResetPasswordRequest(
    val token: String,
    @SerialName("new_password") val newPassword: String,
)

@Serializable
data class ChangePasswordRequest(
    @SerialName("current_password") val currentPassword: String,
    @SerialName("new_password") val newPassword: String,
)

@Serializable
data class UpdateProfileRequest(
    val name: String,
)

@Serializable
data class UserDto(
    val id: String,
    val email: String,
    val name: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
) {
    fun toDomain(): User = User(id = id, email = email, name = name, avatarUrl = avatarUrl)
}

@Serializable
data class AuthResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    val user: UserDto,
) {
    fun toDomain(): AuthSession = AuthSession(
        user = user.toDomain(),
        token = AuthToken(accessToken = accessToken, refreshToken = refreshToken),
    )
}

/** Response of the standalone /auth/refresh endpoint (no user payload guaranteed). */
@Serializable
data class RefreshResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    val user: UserDto? = null,
)

@Serializable
data class MessageResponse(
    val message: String? = null,
)

@Serializable
data class ErrorResponse(
    val message: String? = null,
    val error: String? = null,
)

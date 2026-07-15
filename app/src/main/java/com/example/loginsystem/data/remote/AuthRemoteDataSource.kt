package com.example.loginsystem.data.remote

import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.data.remote.dto.AuthResponse
import com.example.loginsystem.data.remote.dto.ChangePasswordRequest
import com.example.loginsystem.data.remote.dto.ForgotPasswordRequest
import com.example.loginsystem.data.remote.dto.GoogleOAuthRequest
import com.example.loginsystem.data.remote.dto.LoginRequest
import com.example.loginsystem.data.remote.dto.RefreshRequest
import com.example.loginsystem.data.remote.dto.RefreshResponse
import com.example.loginsystem.data.remote.dto.RegisterRequest
import com.example.loginsystem.data.remote.dto.ResetPasswordRequest
import com.example.loginsystem.data.remote.dto.UpdateProfileRequest
import com.example.loginsystem.data.remote.dto.UserDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

/** Thin wrapper over [AuthApi] that returns [DataResult] instead of raw responses. */
@Singleton
class AuthRemoteDataSource @Inject constructor(
    private val api: AuthApi,
) {
    suspend fun login(email: String, password: String): DataResult<AuthResponse> =
        safeApiCall { api.login(LoginRequest(email, password)) }

    suspend fun register(name: String, email: String, password: String): DataResult<AuthResponse> =
        safeApiCall { api.register(RegisterRequest(name, email, password)) }

    suspend fun googleOAuth(idToken: String): DataResult<AuthResponse> =
        safeApiCall { api.googleOAuth(GoogleOAuthRequest(idToken)) }

    suspend fun refresh(refreshToken: String): DataResult<RefreshResponse> =
        safeApiCall { api.refresh(RefreshRequest(refreshToken)) }

    suspend fun forgotPassword(email: String): DataResult<Unit> =
        safeApiCallUnit { api.forgotPassword(ForgotPasswordRequest(email)) }

    suspend fun resetPassword(token: String, newPassword: String): DataResult<Unit> =
        safeApiCallUnit { api.resetPassword(ResetPasswordRequest(token, newPassword)) }

    suspend fun changePassword(current: String, newPassword: String): DataResult<Unit> =
        safeApiCallUnit { api.changePassword(ChangePasswordRequest(current, newPassword)) }

    suspend fun me(): DataResult<UserDto> = safeApiCall { api.me() }

    suspend fun updateProfile(name: String): DataResult<UserDto> =
        safeApiCall { api.updateProfile(UpdateProfileRequest(name)) }

    suspend fun uploadAvatar(bytes: ByteArray): DataResult<UserDto> {
        val part = MultipartBody.Part.createFormData(
            name = "avatar",
            filename = "avatar.jpg",
            body = bytes.toRequestBody("image/jpeg".toMediaType()),
        )
        return safeApiCall { api.uploadAvatar(part) }
    }

    suspend fun deleteAccount(): DataResult<Unit> =
        safeApiCallUnit { api.deleteAccount() }
}

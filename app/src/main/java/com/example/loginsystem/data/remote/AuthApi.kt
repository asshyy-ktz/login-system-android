package com.example.loginsystem.data.remote

import com.example.loginsystem.data.remote.dto.AuthResponse
import com.example.loginsystem.data.remote.dto.ChangePasswordRequest
import com.example.loginsystem.data.remote.dto.ForgotPasswordRequest
import com.example.loginsystem.data.remote.dto.GoogleOAuthRequest
import com.example.loginsystem.data.remote.dto.LoginRequest
import com.example.loginsystem.data.remote.dto.MessageResponse
import com.example.loginsystem.data.remote.dto.RefreshRequest
import com.example.loginsystem.data.remote.dto.RefreshResponse
import com.example.loginsystem.data.remote.dto.RegisterRequest
import com.example.loginsystem.data.remote.dto.ResetPasswordRequest
import com.example.loginsystem.data.remote.dto.UpdateProfileRequest
import com.example.loginsystem.data.remote.dto.UserDto
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part

/** Retrofit definition of the authentication backend. */
interface AuthApi {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>

    @POST("auth/oauth/google")
    suspend fun googleOAuth(@Body body: GoogleOAuthRequest): Response<AuthResponse>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): Response<RefreshResponse>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): Response<MessageResponse>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordRequest): Response<MessageResponse>

    @POST("auth/change-password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): Response<MessageResponse>

    @GET("users/me")
    suspend fun me(): Response<UserDto>

    @PATCH("users/me")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): Response<UserDto>

    @Multipart
    @POST("users/me/avatar")
    suspend fun uploadAvatar(@Part avatar: MultipartBody.Part): Response<UserDto>

    @DELETE("users/me")
    suspend fun deleteAccount(): Response<MessageResponse>
}

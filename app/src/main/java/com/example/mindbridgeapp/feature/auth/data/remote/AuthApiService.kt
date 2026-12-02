package com.example.mindbridgeapp.feature.auth.data.remote

import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequestDto(
    val fullName: String,
    val email: String,
    val password: String
)

@Serializable
data class ResetPasswordRequestDto(
    val email: String
)

@Serializable
data class AuthUserDto(
    val id: String,
    val fullName: String,
    val email: String,
    val createdAt: String? = null
)

@Serializable
data class AuthResponseDto(
    val token: String,
    val user: AuthUserDto
)

@Serializable
data class ResetPasswordResponseDto(
    val message: String,
    val success: Boolean = true
)

@Serializable
data class TokenRefreshRequest(
    val refreshToken: String? = null
)

@Serializable
data class TokenRefreshResponse(
    val token: String,
    val user: AuthUserDto? = null
)

interface AuthApiService {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<AuthResponseDto>

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<AuthResponseDto>

    @POST("api/v1/auth/reset-password")
    suspend fun requestPasswordReset(@Body request: ResetPasswordRequestDto): Response<ResetPasswordResponseDto>

    @POST("api/v1/auth/refresh")
    suspend fun refresh(): Response<TokenRefreshResponse>
}

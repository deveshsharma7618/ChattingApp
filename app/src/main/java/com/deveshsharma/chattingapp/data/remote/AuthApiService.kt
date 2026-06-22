package com.deveshsharma.chattingapp.data.remote

import com.deveshsharma.chattingapp.domain.model.User
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun signup(@Body request: SignupRequest): AuthResponse

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body request: OtpRequest): LoginResponse

    @GET("auth/session")
    suspend fun validateSession(): SessionResponse
}

data class SessionResponse(
    val success: Boolean,
    val status: String, // "verified" or others
    val data: User? = null
)

data class LoginRequest(val email: String, val password: String)
data class SignupRequest(val username: String, val email: String, val password: String)
data class OtpRequest(val otp: String)

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val data: User? = null,
    val token: String? = null
)

data class LoginResponse(
    val success : Boolean,
    val message : String,
    val data : User,
    val token: String? = null
)


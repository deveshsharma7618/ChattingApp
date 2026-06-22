package com.deveshsharma.chattingapp.domain.repository

import com.deveshsharma.chattingapp.data.remote.LoginResponse
import com.deveshsharma.chattingapp.domain.model.User
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<LoginResponse>
    suspend fun signup(username: String, email: String, password: String): Result<Boolean>
    suspend fun verifyOtp(email: String, otp: String): Result<User>
    suspend fun validateSession(): Result<Boolean>
    suspend fun logout()
    val currentUser: StateFlow<User?>
}
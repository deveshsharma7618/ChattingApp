package com.deveshsharma.chattingapp.data.repository

import android.content.SharedPreferences
import android.util.Log
import com.deveshsharma.chattingapp.data.remote.AuthApiService
import com.deveshsharma.chattingapp.data.remote.LoginRequest
import com.deveshsharma.chattingapp.data.remote.LoginResponse
import com.deveshsharma.chattingapp.data.remote.OtpRequest
import com.deveshsharma.chattingapp.data.remote.SignupRequest
import com.deveshsharma.chattingapp.domain.model.User
import com.deveshsharma.chattingapp.domain.repository.AuthRepository
import com.google.gson.Gson
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApiService,
    private val sharedPreferences: SharedPreferences,
    private val gson: Gson
) : AuthRepository {

    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        // Load user from shared prefs if exists
        val userJson = sharedPreferences.getString("current_user", null)
        Log.i("INFO", userJson.toString())
        if (userJson != null) {
            try {
                _currentUser.value = gson.fromJson(userJson, User::class.java)
                Log.i("INFO", _currentUser.value.toString())
            } catch (e: Exception) {
                Log.e("AuthRepo", "Error parsing saved user", e)
            }
        }
    }

    override suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.success) {
                saveUserData(response.data, response.token)
                Result.success(response)
            } else {
                Result.failure(Exception("Login failed"))
            }
        } catch (e: Exception) {
            Log.e("error", e.toString())
            Result.failure(e)
        }
    }

    override suspend fun signup(username: String, email: String, password: String): Result<Boolean> {
        return try {
            val response = api.signup(SignupRequest(username, email, password))
            if(response.success){
                saveUserData(response.data, response.token)
                Result.success(true)

            }else{
                Result.failure(Exception("Signup failed"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyOtp(email: String, otp: String): Result<User> {
        return try {
            val response = api.verifyOtp(OtpRequest(otp))
            val user = response.data
            saveUserData(user, response.token)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun saveUserData(user: User?, token: String?) {
        _currentUser.value = user
        sharedPreferences.edit {
            if (user != null) {
                putString("current_user", gson.toJson(user))
            }
            if (token != null) {
                putString("auth_token", token)
            }
        }
    }

    override suspend fun validateSession(): Result<Boolean> {
        return try {
            val response = api.validateSession()
            Log.i("INFO", response.toString())
            if (response.success && response.status == "verified") {
                saveUserData(response.data, null)
                Result.success(true)
            } else {
                logout()
                Result.success(false)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        _currentUser.value = null
        sharedPreferences.edit {
            remove("auth_token")
            remove("current_user")
        }
    }
}

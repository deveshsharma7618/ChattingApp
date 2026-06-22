package com.deveshsharma.chattingapp.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deveshsharma.chattingapp.domain.model.User
import com.deveshsharma.chattingapp.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUser: StateFlow<User?> = repository.currentUser

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = repository.login(email, password)
            if (result.isSuccess) {
                _uiState.value = AuthUiState.Authenticated
            } else {
                _uiState.value = AuthUiState.Error(result.exceptionOrNull()?.message ?: "Login failed")
            }
        }
    }

    fun signup(username: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = repository.signup(username, email, password)
            if (result.isSuccess) {
                _uiState.value = AuthUiState.OtpSent(email)
            } else {
                _uiState.value = AuthUiState.Error(result.exceptionOrNull()?.message ?: "Signup failed")
            }
        }
    }

    fun verifyOtp(email: String, otp: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = repository.verifyOtp(email, otp)
            if (result.isSuccess) {
                _uiState.value = AuthUiState.Authenticated
            } else {
                _uiState.value = AuthUiState.Error(result.exceptionOrNull()?.message ?: "Verification failed")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = AuthUiState.Idle
        }
    }
}

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    object Authenticated : AuthUiState()
    data class OtpSent(val email: String) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}
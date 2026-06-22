package com.deveshsharma.chattingapp.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deveshsharma.chattingapp.domain.model.User
import com.deveshsharma.chattingapp.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    val currentUser: StateFlow<User?> = repository.currentUser

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }
}

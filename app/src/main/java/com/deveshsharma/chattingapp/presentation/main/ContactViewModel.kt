package com.deveshsharma.chattingapp.presentation.main

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deveshsharma.chattingapp.data.remote.SocketManager
import com.deveshsharma.chattingapp.domain.model.Contact
import com.deveshsharma.chattingapp.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val repository: ChatRepository,
    private val socketManager: SocketManager,
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts: StateFlow<List<Contact>> = _contacts.asStateFlow()

    init {
        connectSocket()
        loadContacts()
        observeUserStatus()
    }

    private fun connectSocket() {
        val token = sharedPreferences.getString("auth_token", null)
        socketManager.connect(token)
    }

    fun loadContacts() {
        viewModelScope.launch {
            val result = repository.getContacts()
            if (result.isSuccess) {
                _contacts.value = result.getOrDefault(emptyList())
            }
        }
    }

    private fun observeUserStatus() {
        viewModelScope.launch {
            repository.observeUserStatus().collect { (email, status) ->
                _contacts.value = _contacts.value.map {
                    if (it.email == email) it.copy(status = status) else it
                }
            }
        }
    }
}

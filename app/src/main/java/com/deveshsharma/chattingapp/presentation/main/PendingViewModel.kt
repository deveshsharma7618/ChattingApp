package com.deveshsharma.chattingapp.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deveshsharma.chattingapp.domain.model.Contact
import com.deveshsharma.chattingapp.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PendingViewModel @Inject constructor(
    private val repository: ChatRepository
) : ViewModel() {

    private val _pendingRequests = MutableStateFlow<List<Contact>>(emptyList())
    val pendingRequests: StateFlow<List<Contact>> = _pendingRequests.asStateFlow()

    init {
        loadPendingRequests()
    }

    fun loadPendingRequests() {
        viewModelScope.launch {
            val result = repository.getPendingRequests()
            if (result.isSuccess) {
                _pendingRequests.value = result.getOrDefault(emptyList())
            }
        }
    }

    fun acceptRequest(email: String) {
        viewModelScope.launch {
            val result = repository.acceptRequest(email)
            if (result.isSuccess) {
                loadPendingRequests()
            }
        }
    }

    fun rejectRequest(email: String) {
        viewModelScope.launch {
            val result = repository.rejectRequest(email)
            if (result.isSuccess) {
                loadPendingRequests()
            }
        }
    }
}

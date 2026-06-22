package com.deveshsharma.chattingapp.presentation.chat

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deveshsharma.chattingapp.domain.model.ChatMessage
import com.deveshsharma.chattingapp.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ChatRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    init {
        observeIncomingMessages()
    }

    fun loadMessages(otherContactEmail: String) {
        viewModelScope.launch {
            repository.getMessages(otherContactEmail).collectLatest {
                _messages.value = it
            }
        }
    }

    private fun observeIncomingMessages() {
        viewModelScope.launch {
            repository.observeMessages().collect { newMessage ->
                _messages.value = _messages.value + newMessage
            }
        }
    }

    fun sendMessage(otherContactEmail: String, message: String) {
        viewModelScope.launch {
            Log.i("Message", message + otherContactEmail)
            repository.sendMessage(otherContactEmail, message)
        }
    }
}

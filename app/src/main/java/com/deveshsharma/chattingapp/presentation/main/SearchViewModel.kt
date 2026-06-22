package com.deveshsharma.chattingapp.presentation.main

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deveshsharma.chattingapp.data.remote.SearchContactResult
import com.deveshsharma.chattingapp.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: ChatRepository
) : ViewModel() {

    private val _searchResult = MutableStateFlow<SearchContactResult?>(null)
    val searchResult: StateFlow<SearchContactResult?> = _searchResult.asStateFlow()

    fun searchContacts(query: String) {
        if (query.isBlank()) {
            _searchResult.value = null
            return
        }
        viewModelScope.launch {
            val result = repository.searchContacts(query)
            if (result.isSuccess) {
                _searchResult.value = result.getOrNull()
            }
        }
    }

    fun sendContactRequest(email: String) {
        viewModelScope.launch {
            val result = repository.sendContactRequest(email)
            Log.i("Search", result.toString())
            if (result.isSuccess) {
                // Refresh search result to update UI state
                _searchResult.value?.let {
                    if (it.user.email == email) {
                        _searchResult.value = it.copy(relationship = "sent")
                    }
                }
            }
        }
    }

    fun acceptRequest(email: String) {
        viewModelScope.launch {
            val result = repository.acceptRequest(email)
            if (result.isSuccess) {
                _searchResult.value?.let {
                    if (it.user.email == email) {
                        _searchResult.value = it.copy(relationship = "accepted")
                    }
                }
            }
        }
    }

    fun rejectRequest(email: String) {
        viewModelScope.launch {
            val result = repository.rejectRequest(email)
            if (result.isSuccess) {
                _searchResult.value?.let {
                    if (it.user.email == email) {
                        _searchResult.value = it.copy(relationship = "none")
                    }
                }
            }
        }
    }
}

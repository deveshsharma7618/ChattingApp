package com.deveshsharma.chattingapp.domain.repository

import com.deveshsharma.chattingapp.data.remote.SearchContactResult
import com.deveshsharma.chattingapp.domain.model.ChatMessage
import com.deveshsharma.chattingapp.domain.model.Contact
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun getContacts(): Result<List<Contact>>
    suspend fun searchContacts(query: String): Result<SearchContactResult?>
    suspend fun getPendingRequests(): Result<List<Contact>>
    suspend fun acceptRequest(email: String): Result<Boolean>
    suspend fun rejectRequest(email: String): Result<Boolean>
    suspend fun sendContactRequest(email: String): Result<Boolean>
    fun getMessages(otherContactEmail: String): Flow<List<ChatMessage>>
    suspend fun sendMessage(otherContactEmail: String, message: String): Result<Boolean>
    fun observeMessages(): Flow<ChatMessage>
    fun observeUserStatus(): Flow<Pair<String, String>>
}

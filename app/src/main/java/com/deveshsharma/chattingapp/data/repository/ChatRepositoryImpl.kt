package com.deveshsharma.chattingapp.data.repository

import android.util.Log
import com.deveshsharma.chattingapp.data.remote.*
import com.deveshsharma.chattingapp.domain.model.ChatMessage
import com.deveshsharma.chattingapp.domain.model.Contact
import com.deveshsharma.chattingapp.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val api: ChatApiService,
    private val socketManager: SocketManager
) : ChatRepository {

    override suspend fun getContacts(): Result<List<Contact>> {
        return try {
            Result.success(api.getContacts())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchContacts(query: String): Result<SearchContactResult?> {
        return try {
            Result.success(api.searchContacts(SearchContactRequest(query)))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPendingRequests(): Result<List<Contact>> {
        return try {
            Result.success(api.getPendingRequests())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun acceptRequest(email: String): Result<Boolean> {
        return try {
            api.acceptRequest(RequestAction(email))
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun rejectRequest(email: String): Result<Boolean> {
        return try {
            api.rejectRequest(RequestAction(email))
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendContactRequest(email: String): Result<Boolean> {
        return try {
            api.sendContactRequest(RequestAction(email))
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getMessages(otherContactEmail: String): Flow<List<ChatMessage>> = flow {
            try {
                val response = api.getMessages(otherContactEmail)
                Log.i("GetMessage", response.toString())
                emit(response)
            } catch (e: Exception) {
                Log.e("ChatRepository", "Error fetching messages", e)
                emit(emptyList())
            }
    }

    override suspend fun sendMessage(otherContactEmail: String, message: String): Result<Boolean> {
        return try {
            socketManager.sendMessage(otherContactEmail, message)
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeMessages(): Flow<ChatMessage> {
        return socketManager.onNewMessage()
    }

    override fun observeUserStatus(): Flow<Pair<String, String>> {
        return socketManager.onUserStatusChanged()
    }
}

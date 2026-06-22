package com.deveshsharma.chattingapp.data.remote

import com.deveshsharma.chattingapp.domain.model.ChatMessage
import com.deveshsharma.chattingapp.domain.model.Contact
import com.deveshsharma.chattingapp.domain.model.User
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ChatApiService {
    @GET("contacts/get-contacts")
    suspend fun getContacts(): List<Contact>

    @POST("contacts/search-contact")
    suspend fun searchContacts(@Body request : SearchContactRequest): SearchContactResult?

    @GET("contacts/pending-requests")
    suspend fun getPendingRequests(): List<Contact>

    @POST("contacts/accept-request")
    suspend fun acceptRequest(@Body request: RequestAction): Map<String, String>

    @POST("contacts/reject-request")
    suspend fun rejectRequest(@Body request: RequestAction): Map<String, String>

    @POST("contacts/send-request")
    suspend fun sendContactRequest(@Body request: RequestAction): Map<String, String>

    @GET("messages/history")
    suspend fun getMessages(@Query("email") otherContactEmail: String): List<ChatMessage>
}

data class SearchContactRequest(
    val searchContact: String
)

data class SearchContactResult(
    val user: User,
    val relationship: String,
    val contactId: String? = null
)

data class RequestAction(val email: String)

package com.deveshsharma.chattingapp.domain.model

data class ChatMessage(
    val _id: String,
    val senderEmail: String,
    val receiverEmail: String,
    val content: String,
    val createdAt: String,
    val updatedAt: String
)
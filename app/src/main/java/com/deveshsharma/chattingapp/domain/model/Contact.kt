package com.deveshsharma.chattingapp.domain.model

data class Contact(
    val _id: String,
    val username: String,
    val email: String,
    val profileImage: String? = null,
    val status : String = "offline"
)
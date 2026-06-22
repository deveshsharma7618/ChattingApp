package com.deveshsharma.chattingapp.domain.model

data class User(
    val id: String,
    val username: String,
    val email: String,
    val profileImage: String? = null
)
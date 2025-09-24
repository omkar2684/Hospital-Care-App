package com.example.welcomeapp

data class Message(
    val senderId: String = "",
    val receiverId: String = "",
    val message: String? = null,
    val imageUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

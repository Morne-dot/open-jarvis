package com.openjarvis.app.data

data class ChatMessage(
    val id: Long,
    val text: String,
    val fromUser: Boolean,
)

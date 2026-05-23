package com.example.lawguard.data.api.tencent

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatRequest(
    val appId: String,
    val secret: String,
    val userId: String,
    val sessionId: String = "",
    val query: String,
    val stream: Boolean = false
)

@Serializable
data class ChatResponse(
    val code: Int,
    val msg: String,
    val data: ChatData?
)

@Serializable
data class ChatData(
    val answer: String = "",
    @SerialName("session_id")
    val sessionId: String = "",
    val sources: List<Source> = emptyList()
)

@Serializable
data class Source(
    val title: String = "",
    val url: String = "",
    val content: String = ""
)

@Serializable
data class ConversationMessage(
    val role: String, // "user" or "assistant"
    val content: String
)

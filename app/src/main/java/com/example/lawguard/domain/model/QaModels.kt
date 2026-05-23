package com.example.lawguard.domain.model

data class QaMessage(
    val role: QaRole,
    val content: String,
    val sources: List<LawSource> = emptyList()
)

enum class QaRole { USER, ASSISTANT }

data class LawSource(
    val title: String,
    val url: String,
    val content: String
)

data class QaSession(
    val sessionId: String,
    val messages: List<QaMessage> = emptyList()
)

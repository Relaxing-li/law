package com.example.lawguard.domain.repository

import com.example.lawguard.domain.model.QaMessage
import com.example.lawguard.domain.model.QaSession

interface TencentRepository {

    suspend fun sendMessage(
        query: String,
        sessionId: String? = null,
        userId: String = "default_user"
    ): Result<Pair<QaMessage, QaSession>>
}

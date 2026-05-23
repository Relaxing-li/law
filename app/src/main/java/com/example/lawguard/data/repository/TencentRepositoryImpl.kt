package com.example.lawguard.data.repository

import com.example.lawguard.ApiConfig
import com.example.lawguard.data.api.tencent.ChatRequest
import com.example.lawguard.data.api.tencent.ChatResponse
import com.example.lawguard.data.api.tencent.TencentApi
import com.example.lawguard.domain.model.LawSource
import com.example.lawguard.domain.model.QaMessage
import com.example.lawguard.domain.model.QaRole
import com.example.lawguard.domain.model.QaSession
import com.example.lawguard.domain.repository.TencentRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TencentRepositoryImpl @Inject constructor(
    private val tencentApi: TencentApi
) : TencentRepository {

    override suspend fun sendMessage(
        query: String,
        sessionId: String?,
        userId: String
    ): Result<Pair<QaMessage, QaSession>> {
        return try {
            val currentSessionId = sessionId ?: UUID.randomUUID().toString()

            val response = tencentApi.chat(
                ChatRequest(
                    appId = ApiConfig.DELI_APP_ID,
                    secret = ApiConfig.DELI_SECRET,
                    userId = userId,
                    sessionId = currentSessionId,
                    query = query
                )
            )

            if (response.code == 0 && response.data != null) {
                val data = response.data
                val sources = data.sources.map {
                    LawSource(title = it.title, url = it.url, content = it.content)
                }
                val assistantMessage = QaMessage(
                    role = QaRole.ASSISTANT,
                    content = data.answer.ifEmpty { "抱歉，暂时无法回答这个问题。" },
                    sources = sources
                )
                val session = QaSession(
                    sessionId = data.sessionId.ifEmpty { currentSessionId },
                    messages = emptyList()
                )
                Result.success(assistantMessage to session)
            } else {
                Result.failure(Exception("API错误: ${response.msg}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络异常: ${e.message}"))
        }
    }
}
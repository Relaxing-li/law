package com.example.lawguard.data.repository

import android.util.Log
import com.example.lawguard.ApiConfig
import com.example.lawguard.data.api.ApiClient
import com.example.lawguard.data.api.hunyuan.HunyuanApi
import com.example.lawguard.data.api.hunyuan.HunyuanChatRequest
import com.example.lawguard.data.api.hunyuan.HunyuanContentItem
import com.example.lawguard.data.api.hunyuan.HunyuanMessage
import com.example.lawguard.domain.repository.LegalQaRepository
import kotlinx.serialization.encodeToString
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LegalQaRepositoryImpl @Inject constructor(
    private val hunyuanApi: HunyuanApi
) : LegalQaRepository {

    companion object {
        private const val SYSTEM_PROMPT = """你是一名专业的法律顾问，专注于为大学生提供法律咨询服务，覆盖租房纠纷、兼职维权、实习权益等场景。

回答要求：
1. 先给出明确结论，再详细分析原因
2. 引用相关法律法规的具体条款
3. 结合相关案例说明实际裁判要点
4. 语言简洁易懂，避免过度专业化
5. 涉及重大权益时建议咨询专业律师"""
    }

    override suspend fun sendMessage(
        query: String,
        historyMessages: List<HunyuanMessage>
    ): Result<Pair<String, HunyuanMessage>> {
        return try {
            // 构建消息列表
            val messages = buildMessages(query, historyMessages)

            // 打印请求日志
            val request = HunyuanChatRequest(
                assistantId = ApiConfig.HUNYUAN_APP_ID,
                userId = "10001",
                chatType = ApiConfig.HUNYUAN_CHAT_TYPE,
                version = ApiConfig.HUNYUAN_VERSION.takeIf { it.isNotBlank() },
                stream = false,
                messages = messages
            )
            val requestJson = ApiClient.json.encodeToString(HunyuanChatRequest.serializer(), request)
            Log.d("LegalQaRequest", "Request JSON: $requestJson")

            // 调用元器 API
            val response = hunyuanApi.chat(
                authorization = "Bearer ${ApiConfig.HUNYUAN_APP_KEY}",
                request = request
            )

            // 解析响应
            val answer = response.choices?.firstOrNull()?.message?.content
                ?: "抱歉，暂时无法回答这个问题。"

            val assistantMessage = HunyuanMessage(
                role = "assistant",
                content = listOf(HunyuanContentItem(text = answer))
            )

            Result.success(answer to assistantMessage)
        } catch (e: Exception) {
            val errorMsg = when (e) {
                is HttpException -> {
                    val code = e.code()
                    val body = e.response()?.errorBody()?.string()
                    "HTTP $code, body: $body"
                }
                else -> e.message ?: "Unknown error"
            }
            Result.failure(Exception("法律问答服务异常: $errorMsg"))
        }
    }

    /**
     * 构建消息列表
     */
    private fun buildMessages(
        query: String,
        historyMessages: List<HunyuanMessage>
    ): List<HunyuanMessage> {
        val messages = mutableListOf<HunyuanMessage>()

        // 首次对话：添加系统提示作为首条 user 消息
        if (historyMessages.isEmpty()) {
            messages.add(
                HunyuanMessage(
                    role = "user",
                    content = listOf(HunyuanContentItem(text = "$SYSTEM_PROMPT\n\n用户问题：$query"))
                )
            )
        } else {
            // 添加历史消息（保留最近10条）
            historyMessages.takeLast(10).forEach { msg ->
                messages.add(msg)
            }
            // 添加当前用户问题
            messages.add(
                HunyuanMessage(
                    role = "user",
                    content = listOf(HunyuanContentItem(text = query))
                )
            )
        }

        return messages
    }
}

package com.example.lawguard.data.api.hunyuan

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

/**
 * 腾讯混元(元器)智能体 API 请求模型
 *
 * API文档: https://open.hunyuan.tencent.com/openapi/v1/agent/chat/completions
 */
@Serializable
data class HunyuanChatRequest(
    @SerialName("assistant_id")
    val assistantId: String,

    @SerialName("user_id")
    val userId: String,

    @SerialName("chat_type")
    val chatType: String = "published",

    @SerialName("version")
    val version: String? = null,

    @SerialName("stream")
    val stream: Boolean = false,

    @SerialName("messages")
    val messages: List<HunyuanMessage>,

    @SerialName("custom_variables")
    val customVariables: Map<String, String>? = null
)

@Serializable
data class HunyuanMessage(
    @SerialName("role")
    val role: String,  // "user" or "assistant"

    @SerialName("content")
    val content: List<HunyuanContentItem>
)

/**
 * 消息内容项
 */
@Serializable
data class HunyuanContentItem(
    @SerialName("type")
    val type: String = "text",

    @SerialName("text")
    val text: String
)

@Serializable
data class HunyuanImageUrl(
    @SerialName("type")
    val type: String = "image",

    @SerialName("url")
    val url: String
)

/**
 * 腾讯混元(元器)智能体 API 响应模型
 */
@Serializable
data class HunyuanChatResponse(
    @SerialName("id")
    val id: String? = null,

    @SerialName("created")
    val created: String? = null,

    @SerialName("choices")
    val choices: List<HunyuanChoice>? = null,

    @SerialName("assistant_id")
    val assistantId: String? = null,

    @SerialName("usage")
    val usage: HunyuanUsage? = null
)

@Serializable
data class HunyuanChoice(
    @SerialName("index")
    val index: Int = 0,

    @SerialName("finish_reason")
    val finishReason: String? = null,

    @SerialName("message")
    val message: HunyuanResponseMessage? = null,

    @SerialName("delta")
    val delta: HunyuanDelta? = null,

    @SerialName("moderation_level")
    val moderationLevel: String? = null
)

@Serializable
data class HunyuanResponseMessage(
    @SerialName("role")
    val role: String? = null,

    @SerialName("content")
    val content: String? = null,

    @SerialName("steps")
    val steps: List<HunyuanStep>? = null
)

@Serializable
data class HunyuanDelta(
    @SerialName("index")
    val index: Int? = null,

    @SerialName("role")
    val role: String? = null,

    @SerialName("content")
    val content: String? = null,

    @SerialName("tool_call_id")
    val toolCallId: String? = null,

    @SerialName("tool_calls")
    val toolCalls: List<HunyuanToolCall>? = null,

    @SerialName("time_cost")
    val timeCost: Double? = null
)

@Serializable
data class HunyuanStep(
    @SerialName("role")
    val role: String? = null,

    @SerialName("content")
    val content: String? = null,

    @SerialName("tool_call_id")
    val toolCallId: String? = null,

    @SerialName("tool_calls")
    val toolCalls: List<HunyuanToolCall>? = null,

    @SerialName("usage")
    val usage: HunyuanUsage? = null,

    @SerialName("time_cost")
    val timeCost: Double? = null
)

@Serializable
data class HunyuanToolCall(
    @SerialName("id")
    val id: String? = null,

    @SerialName("type")
    val type: String? = null,

    @SerialName("function")
    val function: HunyuanFunction? = null
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class HunyuanFunction(
    @SerialName("name")
    val name: String? = null,

    @SerialName("description")
    @JsonNames("desc")
    val description: String? = null,

    @SerialName("type")
    val type: String? = null,

    @SerialName("arguments")
    val arguments: String? = null
)

@Serializable
data class HunyuanUsage(
    @SerialName("prompt_tokens")
    val promptTokens: Int = 0,

    @SerialName("completion_tokens")
    val completionTokens: Int = 0,

    @SerialName("total_tokens")
    val totalTokens: Int = 0
)

/**
 * SSE 流式解析 wrapper
 */
@Serializable
data class HunyuanStreamChunk(
    @SerialName("id")
    val id: String? = null,

    @SerialName("created")
    val created: String? = null,

    @SerialName("choices")
    val choices: List<HunyuanChoice>? = null,

    @SerialName("assistant_id")
    val assistantId: String? = null,

    @SerialName("usage")
    val usage: HunyuanUsage? = null
)

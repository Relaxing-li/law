package com.example.lawguard.data.api.hunyuan

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Streaming

/**
 * 腾讯元器智能体 API 接口
 *
 * API文档: https://yuanqi.tencent.com/openapi/v1/agent/chat/completions
 *
 * 认证方式: Bearer Token (appkey)
 */
interface HunyuanApi {

    /**
     * 智能体会话接口（非流式）
     */
    @POST("agent/chat/completions")
    suspend fun chat(
        @Header("Authorization") authorization: String,
        @Body request: HunyuanChatRequest
    ): HunyuanChatResponse

    /**
     * 智能体会话接口（流式）
     * stream=true 时返回 SSE 格式，需手动解析 data: 前缀的 JSON lines
     */
    @Streaming
    @POST("agent/chat/completions")
    suspend fun chatStream(
        @Header("Authorization") authorization: String,
        @Body request: HunyuanChatRequest
    ): Response<ResponseBody>
}

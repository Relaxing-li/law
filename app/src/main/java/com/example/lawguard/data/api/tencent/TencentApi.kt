package com.example.lawguard.data.api.tencent

import retrofit2.http.Body
import retrofit2.http.POST

interface TencentApi {

    @POST("chat")
    suspend fun chat(@Body request: ChatRequest): ChatResponse
}

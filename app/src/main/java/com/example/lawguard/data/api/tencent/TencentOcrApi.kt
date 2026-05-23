package com.example.lawguard.data.api.tencent

import retrofit2.http.Body
import retrofit2.http.HeaderMap
import retrofit2.http.POST

/**
 * 腾讯云 OCR API 接口
 * 通用印刷体识别: https://cloud.tencent.com/document/product/866/33526
 */
interface TencentOcrApi {

    /**
     * 通用印刷体识别 (GeneralBasicOCR)
     * 端点: /
     */
    @POST("/")
    suspend fun recognizeGeneralText(
        @HeaderMap headers: Map<String, String>,
        @Body request: OcrRequest
    ): OcrApiResponse
}

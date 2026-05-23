package com.example.lawguard.data.repository

import android.util.Log
import com.example.lawguard.ApiConfig
import com.example.lawguard.data.api.tencent.OcrRequest
import com.example.lawguard.data.api.tencent.TencentAuth
import com.example.lawguard.data.api.tencent.TencentOcrApi
import com.example.lawguard.domain.repository.OcrRepository
import com.example.lawguard.domain.repository.OcrResult
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OcrRepositoryImpl @Inject constructor(
    private val tencentOcrApi: TencentOcrApi
) : OcrRepository {

    companion object {
        private const val TAG = "TencentOCR"
        private const val OCR_HOST = "ocr.tencentcloudapi.com"
        private const val OCR_ACTION = "GeneralBasicOCR"
        private const val OCR_VERSION = "2018-11-19"

        private val json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            isLenient = true
        }
    }

    override suspend fun recognizeText(imageBase64: String): Result<OcrResult> {
        return try {
            if (!ApiConfig.isTencentOcrConfigured()) {
                return Result.failure(Exception("腾讯云 OCR 未配置，请检查 TENCENT_APP_ID/SECRET_ID/SECRET_KEY"))
            }

            val cleanBase64 = imageBase64
                .removePrefix("data:image/jpeg;base64,")
                .removePrefix("data:image/png;base64,")
                .removePrefix("data:image/webp;base64,")

            if (cleanBase64.isBlank()) {
                return Result.failure(Exception("图片数据为空"))
            }

            Log.d(TAG, "Image base64 length: ${cleanBase64.length}")

            val secretId = ApiConfig.TENCENT_SECRET_ID
            val secretKey = ApiConfig.TENCENT_SECRET_KEY

            val timestamp = System.currentTimeMillis() / 1000

            val request = OcrRequest(
                imageBase64 = cleanBase64,
                languageType = "auto",
                isPdf = false,
                pdfPageNumber = 1,
                isWords = false
            )

            val payload = json.encodeToString(OcrRequest.serializer(), request)
            Log.d(TAG, "OCR payload size: ${payload.length} chars")

            val authorization = TencentAuth.sign(
                secretId = secretId,
                secretKey = secretKey,
                host = OCR_HOST,
                action = OCR_ACTION,
                version = OCR_VERSION,
                payload = payload,
                timestamp = timestamp
            )

            val headers = mapOf(
                "Authorization" to authorization,
                "Host" to OCR_HOST,
                "X-TC-Timestamp" to timestamp.toString(),
                "X-TC-Version" to OCR_VERSION,
                "X-TC-Action" to OCR_ACTION,
                "X-TC-Region" to "",
                "Content-Type" to "application/json"
            )

            val response = tencentOcrApi.recognizeGeneralText(headers, request)

            Log.d(TAG, "OCR raw response: $response")

            // 诊断：如果 Response 为 null，说明返回格式不符合预期
            if (response.Response == null) {
                Log.e(TAG, "Response wrapper is null - API returned unexpected format")
                return Result.failure(Exception("OCR API 返回格式异常，请检查日志"))
            }

            val textDetections = response.Response.textDetections

            if (textDetections.isEmpty()) {
                Log.w(TAG, "TextDetections empty, angle=${response.Response.angle}, lang=${response.Response.language}")
                return Result.failure(Exception("未检测到文本内容，请确保：1)图片清晰 2)包含文字 3)文字方向正确"))
            }

            val fullText = textDetections
                .sortedBy { detection ->
                    detection.polygon.firstOrNull()?.y ?: 0
                }
                .joinToString("\n") { it.detectedText }

            Log.d(TAG, "Recognized ${textDetections.size} lines, first 100 chars: ${fullText.take(100)}")

            val avgConfidence = textDetections
                .map { it.confidence }
                .average()
                .toFloat() / 100f

            Result.success(OcrResult(text = fullText, confidence = avgConfidence))
        } catch (e: Exception) {
            Log.e(TAG, "OCR exception", e)
            Result.failure(e)
        }
    }
}

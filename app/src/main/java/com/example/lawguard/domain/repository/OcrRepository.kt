package com.example.lawguard.domain.repository

/**
 * OCR 识别结果
 */
data class OcrResult(
    val text: String,
    val confidence: Float
)

/**
 * OCR 识别仓库接口
 */
interface OcrRepository {

    /**
     * 从图片识别文字
     * @param imageBase64 图片的 Base64 编码（不含前缀）
     * @return 识别结果
     */
    suspend fun recognizeText(imageBase64: String): Result<OcrResult>
}

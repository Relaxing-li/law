package com.example.lawguard.data.api.tencent

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 腾讯云 OCR 请求模型 - 通用印刷体识别
 * https://cloud.tencent.com/document/product/866/33526
 *
 * 保留 GeneralBasicOCR 的请求体格式，与文档一致
 */
@Serializable
data class OcrRequest(
    @SerialName("ImageBase64")
    val imageBase64: String,

    @SerialName("LanguageType")
    val languageType: String = "zh",

    @SerialName("IsPdf")
    val isPdf: Boolean = false,

    @SerialName("PdfPageNumber")
    val pdfPageNumber: Int = 1,

    @SerialName("IsWords")
    val isWords: Boolean = false
)

/**
 * 腾讯云 OCR API 响应外层包装 (与文档一致)
 */
@Serializable
data class OcrApiResponse(
    val Response: OcrResponseBody? = null
)

/**
 * 腾讯云 OCR 响应体
 */
@Serializable
data class OcrResponseBody(
    @SerialName("Angle")
    val angle: Float? = null,

    @SerialName("Language")
    val language: String? = null,

    @SerialName("PdfPageSize")
    val pdfPageSize: Int = 0,

    @SerialName("RequestId")
    val requestId: String? = null,

    @SerialName("TextDetections")
    val textDetections: List<TextDetection> = emptyList()
)

/**
 * 检测到的文本行
 */
@Serializable
data class TextDetection(
    @SerialName("Confidence")
    val confidence: Int = 0,

    @SerialName("DetectedText")
    val detectedText: String = "",

    @SerialName("Polygon")
    val polygon: List<PolygonPoint> = emptyList(),

    @SerialName("ItemPolygon")
    val itemPolygon: ItemPolygon? = null,

    @SerialName("AdvancedInfo")
    val advancedInfo: String? = null,

    @SerialName("WordCoordPoint")
    val wordCoordPoint: List<CoordPoint> = emptyList(),

    @SerialName("Words")
    val words: List<WordInfo> = emptyList()
)

@Serializable
data class PolygonPoint(
    @SerialName("X")
    val x: Int = 0,

    @SerialName("Y")
    val y: Int = 0
)

@Serializable
data class ItemPolygon(
    @SerialName("Height")
    val height: Int = 0,

    @SerialName("Width")
    val width: Int = 0,

    @SerialName("X")
    val x: Int = 0,

    @SerialName("Y")
    val y: Int = 0
)

@Serializable
data class CoordPoint(
    @SerialName("X")
    val x: Int = 0,

    @SerialName("Y")
    val y: Int = 0
)

@Serializable
data class WordInfo(
    @SerialName("Confidence")
    val confidence: Int = 0,

    @SerialName("Character")
    val character: String = ""
)

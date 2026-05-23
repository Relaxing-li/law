package com.example.lawguard.data.api.tencent

import android.util.Base64
import java.nio.charset.StandardCharsets
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.math.min

/**
 * 腾讯云 API v3 签名认证工具
 * 参考: https://cloud.tencent.com/document/api/866/33526
 * https://cloud.tencent.com/document/product/866/33719
 */
object TencentAuth {

    private const val ALGORITHM = "HmacSHA256"
    private const val SIGNATURE_METHOD = "TC3-HMAC-SHA256"
    private const val DEFAULT_HOST = "ocr.tencentcloudapi.com"
    private const val DEFAULT_REGION = ""

    /**
     * 计算腾讯云 API v3 签名
     *
     * @param secretId  SecretId (对应 BuildConfig.TENCENT_OCR_SECRET_ID)
     * @param secretKey SecretKey (对应 BuildConfig.TENCENT_OCR_SECRET_KEY)
     * @param host API 主机名
     * @param region API 区域 (本 API 通常为空)
     * @param action API 动作名 (如 "GeneralPrintOCR")
     * @param version API 版本 (如 "2018-11-19")
     * @param payload 请求体 JSON 字符串
     * @param timestamp 请求时间戳 (秒)
     * @return 签名结果
     */
    fun sign(
        secretId: String,
        secretKey: String,
        host: String = DEFAULT_HOST,
        region: String = DEFAULT_REGION,
        action: String,
        version: String,
        payload: String,
        timestamp: Long = System.currentTimeMillis() / 1000
    ): String {
        // 1. Build canonical request
        val httpRequestMethod = "POST"
        val canonicalUri = "/"
        val canonicalQueryString = ""
        val timestampStr = timestamp.toString()

        // 日期: YYYY-MM-DD
        val date = java.time.Instant.ofEpochSecond(timestamp)
            .atZone(java.time.ZoneId.of("UTC"))
            .toLocalDate()
            .toString()

        // Build canonical headers: host\ncontent-type\n
        val canonicalHeaders = buildCanonicalHeaders(host)

        // Signed headers
        val signedHeaders = "content-type;host"

        // Hashed request payload
        val hashedRequestPayload = sha256Hex(payload)

        // Canonical request
        val canonicalRequest = listOf(
            httpRequestMethod,
            canonicalUri,
            canonicalQueryString,
            canonicalHeaders,
            signedHeaders,
            hashedRequestPayload
        ).joinToString("\n")

        // 2. Build string to sign
        val credentialScope = "$date/tc3_request"
        val hashedCanonicalRequest = sha256Hex(canonicalRequest)
        val stringToSign = listOf(
            SIGNATURE_METHOD,
            timestampStr,
            credentialScope,
            hashedCanonicalRequest
        ).joinToString("\n")

        // 3. Calculate signature
        val secretDate = hmacSha256("TC3$secretKey".toByteArray(StandardCharsets.UTF_8), date)
        val secretSigning = hmacSha256(secretDate, "tc3_request")
        val signatureBytes = hmacSha256(secretSigning, stringToSign)
        val signature = bytesToHex(signatureBytes)

        // 4. Build authorization header
        return buildAuthorizationHeader(
            secretId = secretId,
            credentialScope = credentialScope,
            signedHeaders = signedHeaders,
            signature = signature
        )
    }

    /**
     * 构建认证头
     */
    private fun buildAuthorizationHeader(
        secretId: String,
        credentialScope: String,
        signedHeaders: String,
        signature: String
    ): String {
        return buildString {
            append(SIGNATURE_METHOD).append(" ")
            append("Credential=").append(secretId).append("/").append(credentialScope).append(", ")
            append("SignedHeaders=").append(signedHeaders).append(", ")
            append("Signature=").append(signature)
        }
    }

    /**
     * 构建规范的 HTTP 头
     */
    private fun buildCanonicalHeaders(host: String): String {
        return buildString {
            append("content-type:application/json")
            append("\n")
            append("host:").append(host)
            append("\n")
        }
    }

    /**
     * 计算 SHA256 哈希 (hex encoded)
     */
    private fun sha256Hex(data: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(data.toByteArray(StandardCharsets.UTF_8))
        return bytesToHex(hash)
    }

    /**
     * HMAC-SHA256
     */
    private fun hmacSha256(key: ByteArray, data: String): ByteArray {
        val mac = Mac.getInstance(ALGORITHM)
        val keySpec = SecretKeySpec(key, ALGORITHM)
        mac.init(keySpec)
        return mac.doFinal(data.toByteArray(StandardCharsets.UTF_8))
    }

    /**
     * 将字节数组转换为十六进制字符串
     */
    private fun bytesToHex(bytes: ByteArray): String {
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * 将图片字节数组转换为 Base64 字符串 (不含前缀)
     */
    fun imageToBase64(imageBytes: ByteArray): String {
        return Base64.encodeToString(imageBytes, Base64.NO_WRAP)
    }
}

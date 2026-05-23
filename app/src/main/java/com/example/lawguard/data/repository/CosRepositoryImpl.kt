package com.example.lawguard.data.repository

import com.example.lawguard.ApiConfig
import com.example.lawguard.domain.repository.CosRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 腾讯云 COS 仓库实现
 * 公有读写 bucket，直接上传无需签名
 */
@Singleton
class CosRepositoryImpl @Inject constructor() : CosRepository {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    override suspend fun uploadFile(
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String
    ): Result<String> {
        return uploadFileGetSignedUrl(fileBytes, fileName, mimeType, 0)
    }

    override suspend fun uploadFileGetSignedUrl(
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        @Suppress("UNUSED_PARAMETER") expireSeconds: Long
    ): Result<String> {
        val bucket = ApiConfig.TENCENT_COS_BUCKET_NAME
        val region = ApiConfig.TENCENT_COS_REGION

        if (bucket.isBlank() || region.isBlank()) {
            return Result.failure(Exception("COS 未配置，请检查 TENCENT_COS_BUCKET_NAME 和 TENCENT_COS_REGION"))
        }

        // 生成唯一对象键
        val timestamp = System.currentTimeMillis() / 1000
        val uuid = UUID.randomUUID().toString().take(8)
        val extension = fileName.substringAfterLast(".", "")
        val objectKey = "contracts/${timestamp}_${uuid}.${extension}"

        val contentType = mimeType.ifBlank { "application/octet-stream" }

        // 公有读写 bucket，直接 PUT 到 COS URL
        val uploadUrl = "https://${bucket}.cos.${region}.myqcloud.com/${objectKey}"

        return withContext(Dispatchers.IO) {
            try {
                val requestBody = fileBytes.toRequestBody(contentType.toMediaType())
                val request = Request.Builder()
                    .url(uploadUrl)
                    .put(requestBody)
                    .addHeader("Content-Type", contentType)
                    .build()

                val response = httpClient.newCall(request).execute()

                if (response.isSuccessful) {
                    // 返回公网可访问的 URL
                    Result.success(uploadUrl)
                } else {
                    val errorBody = response.body?.string() ?: ""
                    Result.failure(Exception("COS 上传失败: ${response.code} ${response.message}${" - $errorBody".takeIf { errorBody.isNotBlank() } ?: ""}"))
                }
            } catch (e: Exception) {
                val causeMessage = e.cause?.message ?: e::class.simpleName
                Result.failure(Exception("COS 上传异常: $causeMessage - ${e.message ?: "unknown"}"))
            }
        }
    }
}

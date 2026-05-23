package com.example.lawguard.data.api.cos

import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/**
 * 腾讯云 COS (Object Storage) API 接口
 * 使用 TC3-HMAC-SHA256 签名认证
 */
interface CosApi {

    /**
     * 简单上传文件到 COS
     * @param bucket COS 存储桶名称
     * @param region COS 区域
     * @param objectKey 对象键 (文件路径)
     * @param authorization TC3 签名认证头
     * @param contentType 内容类型
     * @param body 文件内容
     */
    @PUT("/{bucket}/{objectKey}")
    suspend fun putObject(
        @Path("bucket") bucket: String,
        @Path("objectKey", encoded = true) objectKey: String,
        @Header("Authorization") authorization: String,
        @Header("Content-Type") contentType: String,
        @Body body: RequestBody
    ): Response<Unit>
}

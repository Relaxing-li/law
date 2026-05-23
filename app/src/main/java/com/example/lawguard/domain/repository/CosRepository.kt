package com.example.lawguard.domain.repository

/**
 * COS (Cloud Object Storage) 仓库接口
 */
interface CosRepository {

    /**
     * 上传文件到腾讯云 COS
     * @param fileBytes 文件字节数组
     * @param fileName 文件名
     * @param mimeType MIME 类型
     * @return 上传成功返回 COS 对象 URL，失败返回错误
     */
    suspend fun uploadFile(
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String
    ): Result<String>

    /**
     * 上传文件到腾讯云 COS 并返回带签名的临时访问 URL
     * @param fileBytes 文件字节数组
     * @param fileName 文件名
     * @param mimeType MIME 类型
     * @param expireSeconds 签名有效期（默认3600秒）
     * @return 上传成功返回带签名的临时 URL，失败返回错误
     */
    suspend fun uploadFileGetSignedUrl(
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        expireSeconds: Long = 3600
    ): Result<String>
}

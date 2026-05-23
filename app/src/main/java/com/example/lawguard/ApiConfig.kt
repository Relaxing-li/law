package com.example.lawguard

object ApiConfig {
    // 注意: BuildConfig 字段在编译时注入，若 local.properties 未配置会导致空字符串
    // 运行时可通过检查 isBlank() 来判断是否配置正确
    val DELI_APP_ID: String get() = BuildConfig.DELI_APP_ID
    val DELI_SECRET: String get() = BuildConfig.DELI_SECRET

    val TENCENT_APP_ID: String get() = BuildConfig.TENCENT_APP_ID
    val TENCENT_SECRET_ID: String get() = BuildConfig.TENCENT_SECRET_ID
    val TENCENT_SECRET_KEY: String get() = BuildConfig.TENCENT_SECRET_KEY

    // 腾讯混元(元器)智能体 API 配置 - 法律问答
    val HUNYUAN_APP_ID: String get() = BuildConfig.HUNYUAN_APP_ID
    val HUNYUAN_APP_KEY: String get() = BuildConfig.HUNYUAN_APP_KEY
    val HUNYUAN_CHAT_TYPE: String get() = normalizeChatType(BuildConfig.HUNYUAN_CHAT_TYPE)
    val HUNYUAN_VERSION: String get() = BuildConfig.HUNYUAN_VERSION

    // 腾讯混元(元器)智能体 API 配置 - 合同审查
    val HUNYUAN_CONTRACT_APP_ID: String get() = BuildConfig.HUNYUAN_CONTRACT_APP_ID
    val HUNYUAN_CONTRACT_APP_KEY: String get() = BuildConfig.HUNYUAN_CONTRACT_APP_KEY
    val HUNYUAN_CONTRACT_CHAT_TYPE: String get() = normalizeChatType(BuildConfig.HUNYUAN_CONTRACT_CHAT_TYPE)
    val HUNYUAN_CONTRACT_VERSION: String get() = BuildConfig.HUNYUAN_CONTRACT_VERSION

    // 腾讯云 COS 配置
    val TENCENT_COS_BUCKET_NAME: String get() = BuildConfig.TENCENT_COS_BUCKET_NAME
    val TENCENT_COS_REGION: String get() = BuildConfig.TENCENT_COS_REGION

    /**
     * 验证 COS 配置是否完整
     */
    fun isCosConfigured(): Boolean {
        return TENCENT_SECRET_ID.isNotBlank() && TENCENT_SECRET_KEY.isNotBlank()
            && TENCENT_COS_BUCKET_NAME.isNotBlank() && TENCENT_COS_REGION.isNotBlank()
    }

    /**
     * 验证 Deli Legal API 配置是否完整
     */
    fun isDeliConfigured(): Boolean {
        return DELI_APP_ID.isNotBlank() && DELI_SECRET.isNotBlank()
    }

    /**
     * 验证腾讯云 OCR 配置是否完整
     */
    fun isTencentOcrConfigured(): Boolean {
        return TENCENT_APP_ID.isNotBlank() && TENCENT_SECRET_ID.isNotBlank() && TENCENT_SECRET_KEY.isNotBlank()
    }

    /**
     * 验证混元AI配置是否完整
     */
    fun isHunyuanConfigured(): Boolean {
        return HUNYUAN_APP_ID.isNotBlank() && HUNYUAN_APP_KEY.isNotBlank()
    }

    /**
     * 验证合同审查混元AI配置是否完整
     */
    fun isHunyuanContractConfigured(): Boolean {
        return HUNYUAN_CONTRACT_APP_ID.isNotBlank() && HUNYUAN_CONTRACT_APP_KEY.isNotBlank()
    }

    /**
     * 验证 API 配置是否完整
     */
    fun isConfigured(): Boolean {
        return isDeliConfigured() && isTencentOcrConfigured() && isHunyuanConfigured() && isHunyuanContractConfigured()
    }

    /**
     * 验证元器(法律问答)配置是否完整
     */
    fun isLegalQaConfigured(): Boolean {
        return isDeliConfigured() && isHunyuanConfigured()
    }

    /**
     * 验证合同审查配置是否完整
     */
    fun isContractReviewConfigured(): Boolean {
        return isHunyuanContractConfigured()
    }

    private fun normalizeChatType(raw: String): String {
        return when (raw.trim().lowercase()) {
            "preview" -> "preview"
            else -> "published"
        }
    }
}

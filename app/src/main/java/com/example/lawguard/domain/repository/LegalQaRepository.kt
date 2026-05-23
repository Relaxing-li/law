package com.example.lawguard.domain.repository

import com.example.lawguard.data.api.hunyuan.HunyuanMessage

/**
 * 法律问答仓库接口
 *
 * 直接调用腾讯元器智能体：
 * 1. 用户问题 → 元器 API
 * 2. 返回智能体回答
 */
interface LegalQaRepository {

    /**
     * 发送消息并获取回答
     *
     * @param query 用户问题
     * @param historyMessages 对话历史（用于多轮对话）
     * @return 回答内容 + 更新后的 assistant 消息
     */
    suspend fun sendMessage(
        query: String,
        historyMessages: List<HunyuanMessage> = emptyList()
    ): Result<Pair<String, HunyuanMessage>>
}

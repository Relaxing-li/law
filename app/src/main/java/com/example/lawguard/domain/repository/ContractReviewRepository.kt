package com.example.lawguard.domain.repository

import com.example.lawguard.domain.model.ContractAnalysisResult
import com.example.lawguard.domain.model.ContractScenario
import kotlinx.coroutines.flow.Flow

interface ContractReviewRepository {

    /**
     * 通过 COS 文件路径分析合同
     * 智能体通过 cos_object_key 从腾讯云 COS 获取文件，完成 OCR 识别后进行风险分析
     * @param cosPath COS 对象键（如 contracts/123_abc.jpg）
     * @param scenario 合同场景
     * @return 流式分析结果
     */
    fun analyzeWithCosPath(
        cosPath: String,
        scenario: ContractScenario
    ): Flow<Result<ContractAnalysisResult>>
}

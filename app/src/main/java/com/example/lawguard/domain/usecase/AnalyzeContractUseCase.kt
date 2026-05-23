package com.example.lawguard.domain.usecase

import com.example.lawguard.domain.model.ContractAnalysisResult
import com.example.lawguard.domain.model.ContractScenario
import com.example.lawguard.domain.repository.ContractReviewRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AnalyzeContractUseCase @Inject constructor(
    private val repository: ContractReviewRepository
) {
    operator fun invoke(
        cosPath: String,
        scenario: ContractScenario
    ): Flow<Result<ContractAnalysisResult>> = repository.analyzeWithCosPath(cosPath, scenario)
}

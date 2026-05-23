package com.example.lawguard.domain.usecase

import com.example.lawguard.domain.model.LawInfo
import com.example.lawguard.domain.repository.DeliLegalRepository
import javax.inject.Inject

class GetLawDetailUseCase @Inject constructor(
    private val repository: DeliLegalRepository
) {
    suspend operator fun invoke(lawId: String): Result<LawInfo> {
        return repository.getLawDetail(lawId)
    }
}

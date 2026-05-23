package com.example.lawguard.domain.usecase

import com.example.lawguard.domain.model.LawInfo
import com.example.lawguard.domain.repository.DeliLegalRepository
import javax.inject.Inject

class SearchLawsUseCase @Inject constructor(
    private val repository: DeliLegalRepository
) {
    suspend operator fun invoke(keyword: String, page: Int = 1, pageSize: Int = 10): Result<Pair<List<LawInfo>, Int>> {
        return repository.searchLaws(keyword, page, pageSize)
    }
}

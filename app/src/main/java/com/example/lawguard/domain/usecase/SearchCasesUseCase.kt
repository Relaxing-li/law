package com.example.lawguard.domain.usecase

import com.example.lawguard.domain.model.CaseInfo
import com.example.lawguard.domain.repository.DeliLegalRepository
import javax.inject.Inject

class SearchCasesUseCase @Inject constructor(
    private val repository: DeliLegalRepository
) {
    suspend operator fun invoke(keyword: String, page: Int = 1, pageSize: Int = 10): Result<Pair<List<CaseInfo>, Int>> {
        return repository.searchCases(keyword, page, pageSize)
    }
}

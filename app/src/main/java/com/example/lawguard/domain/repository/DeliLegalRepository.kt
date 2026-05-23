package com.example.lawguard.domain.repository

import com.example.lawguard.domain.model.CaseInfo
import com.example.lawguard.domain.model.LawInfo

interface DeliLegalRepository {

    suspend fun searchCases(keyword: String, page: Int = 1, pageSize: Int = 10): Result<Pair<List<CaseInfo>, Int>>

    suspend fun searchLaws(keyword: String, page: Int = 1, pageSize: Int = 10): Result<Pair<List<LawInfo>, Int>>

    suspend fun getLawDetail(lawId: String): Result<LawInfo>

    suspend fun getCaseDetail(caseId: String): Result<CaseInfo>

    // 高级案例检索 - 支持更多筛选条件
    suspend fun searchCasesAdvanced(
        keywords: List<String> = emptyList(),
        longText: String? = null,
        caseYearStart: Int? = null,
        caseYearEnd: Int? = null,
        courtLevelArr: List<Int> = emptyList(),
        judgementTypeArr: List<Int> = emptyList(),
        sortField: String = "correlation",
        sortOrder: String = "desc",
        page: Int = 1,
        pageSize: Int = 10
    ): Result<Pair<List<CaseInfo>, Int>>

    // 语义检索法规
    suspend fun searchLawsSemantic(
        keywords: List<String> = emptyList(),
        sortField: String = "correlation",
        sortOrder: String = "desc",
        page: Int = 1,
        pageSize: Int = 10
    ): Result<Pair<List<LawInfo>, Int>>
}

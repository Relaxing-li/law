package com.example.lawguard.data.repository

import com.example.lawguard.ApiConfig
import com.example.lawguard.data.api.DeliLegalApi
import com.example.lawguard.domain.model.CaseSearchRequest
import com.example.lawguard.domain.model.CaseSearchCondition
import com.example.lawguard.domain.model.CaseInfo
import com.example.lawguard.domain.model.LawSearchRequest
import com.example.lawguard.domain.model.LawSearchCondition
import com.example.lawguard.domain.model.LawInfo
import com.example.lawguard.domain.repository.DeliLegalRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeliLegalRepositoryImpl @Inject constructor(
    private val api: DeliLegalApi
) : DeliLegalRepository {

    override suspend fun searchCases(
        keyword: String,
        page: Int,
        pageSize: Int
    ): Result<Pair<List<CaseInfo>, Int>> {
        return searchCasesAdvanced(
            keywords = listOf(keyword),
            page = page,
            pageSize = pageSize
        )
    }

    override suspend fun searchLaws(
        keyword: String,
        page: Int,
        pageSize: Int
    ): Result<Pair<List<LawInfo>, Int>> {
        return searchLawsSemantic(
            keywords = listOf(keyword),
            page = page,
            pageSize = pageSize
        )
    }

    override suspend fun getLawDetail(lawId: String): Result<LawInfo> {
        return try {
            val response = api.getLawDetail(
                lawId = lawId,
                merge = true,
                appId = ApiConfig.DELI_APP_ID,
                secret = ApiConfig.DELI_SECRET
            )

            if (response.success && response.body != null) {
                val body = response.body
                val lawInfo = LawInfo(
                    lawId = body.lawsId,
                    title = body.title,
                    content = body.lawDetailContent,
                    effectiveDate = body.activeDate,
                    levelName = body.levelName,
                    publisherName = body.publisherName,
                    publishDate = body.publishDate,
                    timelinessName = body.timelinessName,
                    lawNo = body.issuedNo
                )
                Result.success(lawInfo)
            } else {
                Result.failure(Exception("获取法规详情失败(code=${response.code}, msg=${response.msg})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCaseDetail(caseId: String): Result<CaseInfo> {
        return try {
            val response = api.getCaseDetail(
                caseId = caseId,
                appId = ApiConfig.DELI_APP_ID,
                secret = ApiConfig.DELI_SECRET
            )

            if (response.success && response.body != null) {
                val body = response.body
                val caseInfo = CaseInfo(
                    caseId = body.caseId,
                    title = body.title,
                    caseNo = body.caseNo,
                    content = body.content,
                    riskLevel = body.riskLevel,
                    caseYear = body.caseYear,
                    courtName = body.courtName,
                    courtLevel = body.courtLevel,
                    judgementType = body.judgementType,
                    similarity = body.similarity
                )
                Result.success(caseInfo)
            } else {
                Result.failure(Exception("获取案例详情失败(code=${response.code}, msg=${response.msg})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchCasesAdvanced(
        keywords: List<String>,
        longText: String?,
        caseYearStart: Int?,
        caseYearEnd: Int?,
        courtLevelArr: List<Int>,
        judgementTypeArr: List<Int>,
        sortField: String,
        sortOrder: String,
        page: Int,
        pageSize: Int
    ): Result<Pair<List<CaseInfo>, Int>> {
        return try {
            val request = CaseSearchRequest(
                pageNo = page,
                pageSize = pageSize,
                sortField = sortField,
                sortOrder = sortOrder,
                condition = CaseSearchCondition(
                    keywordArr = keywords,
                    longText = longText,
                    caseYearStart = caseYearStart,
                    caseYearEnd = caseYearEnd,
                    courtLevelArr = courtLevelArr,
                    judgementTypeArr = judgementTypeArr
                )
            )
            val response = api.searchCases(request)

            if (response.success && response.body != null) {
                Result.success(response.body.list to response.body.totalCount)
            } else {
                Result.failure(Exception("搜索失败(code=${response.code}, msg=${response.msg})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchLawsSemantic(
        keywords: List<String>,
        sortField: String,
        sortOrder: String,
        page: Int,
        pageSize: Int
    ): Result<Pair<List<LawInfo>, Int>> {
        return try {
            val request = LawSearchRequest(
                pageNo = page,
                pageSize = pageSize,
                sortField = sortField,
                sortOrder = sortOrder,
                condition = LawSearchCondition(
                    keywords = keywords,
                    fieldName = "semantic"  // 语义检索
                )
            )
            val response = api.searchLaws(request)

            if (response.success && response.body != null) {
                Result.success(response.body.list to response.body.totalCount)
            } else {
                Result.failure(Exception("搜索失败(code=${response.code}, msg=${response.msg})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

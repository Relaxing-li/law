package com.example.lawguard.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ==================== 案例检索 ====================

@Serializable
data class CaseSearchRequest(
    @SerialName("pageNo") val pageNo: Int = 1,
    @SerialName("pageSize") val pageSize: Int = 10,
    @SerialName("sortField") val sortField: String = "correlation",  // correlation | time
    @SerialName("sortOrder") val sortOrder: String = "desc",         // asc | desc
    @SerialName("condition") val condition: CaseSearchCondition = CaseSearchCondition()
)

@Serializable
data class CaseSearchCondition(
    @SerialName("keywordArr") val keywordArr: List<String> = emptyList(),
    @SerialName("caseYearStart") val caseYearStart: Int? = null,
    @SerialName("caseYearEnd") val caseYearEnd: Int? = null,
    @SerialName("courtLevelArr") val courtLevelArr: List<Int> = emptyList(),  // 0=最高院,1=高级,2=中级,3=基层
    @SerialName("judgementTypeArr") val judgementTypeArr: List<Int> = emptyList(),  // 30=判决书,31=裁决书,32=调解书,33=决定书,34=通知书,99=其他
    @SerialName("longText") val longText: String? = null
)

@Serializable
data class CaseSearchResponse(
    @SerialName("success") val success: Boolean = false,
    @SerialName("code") val code: Int = -1,
    @SerialName("msg") val msg: String = "",
    @SerialName("body") val body: CaseSearchBody? = null
)

@Serializable
data class CaseSearchBody(
    @SerialName("queryId") val queryId: String? = null,
    @SerialName("totalCount") val totalCount: Int = 0,
    @SerialName("totalPage") val totalPage: Int = 0,
    @SerialName("data") val list: List<CaseInfo> = emptyList()
)

@Serializable
data class CaseInfo(
    @SerialName("id") val caseId: String = "",
    @SerialName("title") val title: String = "",
    @SerialName("caseNumber") val caseNo: String = "",
    @SerialName("content") val content: String = "",
    @SerialName("riskLevel") val riskLevel: String = "",
    @SerialName("judgementDate") val caseYear: String = "",      // 裁判日期
    @SerialName("court") val courtName: String = "",             // 法院名称
    @SerialName("levelOfTrial") val courtLevel: String = "",     // 法院层级
    @SerialName("judgementType") val judgementType: String = "", // 文书类型
    @SerialName("similarity") val similarity: Double? = null    // 相似度
)

// ==================== 法规检索 ====================

@Serializable
data class LawSearchRequest(
    @SerialName("pageNo") val pageNo: Int = 1,
    @SerialName("pageSize") val pageSize: Int = 10,
    @SerialName("sortField") val sortField: String = "correlation",  // correlation | time
    @SerialName("sortOrder") val sortOrder: String = "desc",         // asc | desc
    @SerialName("condition") val condition: LawSearchCondition = LawSearchCondition()
)

@Serializable
data class LawSearchCondition(
    @SerialName("keywords") val keywords: List<String> = emptyList(),
    @SerialName("fieldName") val fieldName: String = "title"  // title=关键词检索, semantic=语义检索
)

@Serializable
data class LawSearchResponse(
    @SerialName("success") val success: Boolean = false,
    @SerialName("code") val code: Int = -1,
    @SerialName("msg") val msg: String = "",
    @SerialName("body") val body: LawSearchBody? = null
)

@Serializable
data class LawSearchBody(
    @SerialName("queryId") val queryId: String? = null,
    @SerialName("totalCount") val totalCount: Int = 0,
    @SerialName("totalPage") val totalPage: Int = 0,
    @SerialName("data") val list: List<LawInfo> = emptyList()
)

@Serializable
data class LawInfo(
    @SerialName("id") val lawId: String = "",
    @SerialName("title") val title: String = "",
    @SerialName("issuedNo") val lawNo: String = "",
    @SerialName("content") val content: String = "",
    @SerialName("activeDate") val effectiveDate: String = "",
    @SerialName("levelName") val levelName: String = "",         // 法规层级名称
    @SerialName("publisherName") val publisherName: String = "", // 发布机关
    @SerialName("publishDate") val publishDate: String = "",      // 发布日期
    @SerialName("timelinessName") val timelinessName: String = ""  // 时效状态
)

// ==================== 案例详情 ====================

@Serializable
data class CaseDetailResponse(
    @SerialName("success") val success: Boolean = false,
    @SerialName("code") val code: Int = -1,
    @SerialName("msg") val msg: String = "",
    @SerialName("body") val body: CaseDetailBody? = null
)

@Serializable
data class CaseDetailBody(
    @SerialName("id") val caseId: String = "",
    @SerialName("title") val title: String = "",
    @SerialName("caseNumber") val caseNo: String = "",
    @SerialName("content") val content: String = "",
    @SerialName("riskLevel") val riskLevel: String = "",
    @SerialName("judgementDate") val caseYear: String = "",
    @SerialName("court") val courtName: String = "",
    @SerialName("levelOfTrial") val courtLevel: String = "",
    @SerialName("judgementType") val judgementType: String = "",
    @SerialName("similarity") val similarity: Double? = null
)

// ==================== 法规详情 ====================

@Serializable
data class LawDetailResponse(
    @SerialName("success") val success: Boolean = false,
    @SerialName("code") val code: Int = -1,
    @SerialName("msg") val msg: String = "",
    @SerialName("body") val body: LawDetailBody? = null
)

@Serializable
data class LawDetailBody(
    @SerialName("activeDate") val activeDate: String = "",       // 施行日期
    @SerialName("issuedNo") val issuedNo: String = "",           // 发文字号
    @SerialName("lawsId") val lawsId: String = "",              // 法规ID
    @SerialName("levelName") val levelName: String = "",        // 层级名称
    @SerialName("publishDate") val publishDate: String = "",    // 发布日期
    @SerialName("publisherName") val publisherName: String = "", // 发布机关
    @SerialName("title") val title: String = "",                // 标题
    @SerialName("timelinessName") val timelinessName: String = "", // 时效状态
    @SerialName("items") val items: String? = null,
    @SerialName("lawDetailContent") val lawDetailContent: String = ""  // 法规正文内容
)

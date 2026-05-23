package com.example.lawguard.data.repository

import android.util.Log
import com.example.lawguard.ApiConfig
import com.example.lawguard.data.api.hunyuan.HunyuanApi
import com.example.lawguard.data.api.hunyuan.HunyuanChatRequest
import com.example.lawguard.data.api.hunyuan.HunyuanContentItem
import com.example.lawguard.data.api.hunyuan.HunyuanMessage
import com.example.lawguard.data.api.hunyuan.HunyuanStreamChunk
import com.example.lawguard.domain.model.ContractAnalysisResult
import com.example.lawguard.domain.model.ContractScenario
import com.example.lawguard.domain.model.RiskClause
import com.example.lawguard.domain.model.RiskLevel
import com.example.lawguard.domain.repository.ContractReviewRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContractReviewRepositoryImpl @Inject constructor(
    private val hunyuanApi: HunyuanApi
) : ContractReviewRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    override fun analyzeWithCosPath(
        cosPath: String,
        scenario: ContractScenario
    ): Flow<Result<ContractAnalysisResult>> {
        if (!ApiConfig.isHunyuanContractConfigured()) {
            return flow { emit(Result.failure(Exception("合同审查智能体未配置，请检查HUNYUAN_CONTRACT_APP_ID和HUNYUAN_CONTRACT_APP_KEY"))) }
        }

        val normalizedCosPath = normalizeCosPath(cosPath)
        if (normalizedCosPath.isBlank()) {
            return flow { emit(Result.failure(Exception("合同图片路径无效，请重新上传后重试"))) }
        }

        val userOpenId = DEFAULT_USER_OPEN_ID
        val userQuery = buildUserQuery(scenario)

        val requests = listOf(
            // 新版：开始节点读 cos_object_key；同时兼容 API.* 透传
            buildHunyuanRequest(
                prompt = userQuery,
                userId = userOpenId,
                customVars = mapOf(
                    CUSTOM_VAR_COS_OBJECT_KEY to normalizedCosPath,
                    CUSTOM_VAR_API_COS_OBJECT_KEY to normalizedCosPath,
                    CUSTOM_VAR_API_COS_OBJECT_KEY_CAMEL to normalizedCosPath,
                    CUSTOM_VAR_API_USER_OPEN_ID to userOpenId
                )
            ),
            // 兼容旧版：仅 API.*
            buildHunyuanRequest(
                prompt = userQuery,
                userId = userOpenId,
                customVars = mapOf(
                    CUSTOM_VAR_API_COS_OBJECT_KEY to normalizedCosPath,
                    CUSTOM_VAR_API_COS_OBJECT_KEY_CAMEL to normalizedCosPath,
                    CUSTOM_VAR_API_USER_OPEN_ID to userOpenId
                )
            ),
            // 兼容另一类映射：无 API 前缀
            buildHunyuanRequest(
                prompt = userQuery,
                userId = userOpenId,
                customVars = mapOf(
                    CUSTOM_VAR_COS_OBJECT_KEY to normalizedCosPath,
                    CUSTOM_VAR_USER_OPEN_ID to userOpenId
                )
            )
        )

        return parseSseStream(requests) { fullContent, analysisSteps ->
            parseAiResponse(fullContent, normalizedCosPath, scenario, analysisSteps)
        }
    }

    /**
     * 构建用户查询
     * 智能体内置了审查流程（getObject → OCR → 知识检索 → 大模型分析），
     * 用户只需描述需求，无需给出分析指令。
     */
    private fun buildUserQuery(scenario: ContractScenario): String {
        val typeDesc = when (scenario) {
            ContractScenario.RENT -> "租房合同"
            ContractScenario.PART_TIME -> "兼职合同"
            ContractScenario.INTERNSHIP -> "实习协议"
        }
        return "帮我审查一份$typeDesc，找出其中的风险点并给出修改建议。"
    }

    /**
     * 构建 Hunyuan 请求体
     */
    private fun buildHunyuanRequest(
        prompt: String,
        userId: String,
        customVars: Map<String, String>? = null
    ): HunyuanChatRequest {
        return HunyuanChatRequest(
            assistantId = ApiConfig.HUNYUAN_CONTRACT_APP_ID,
            userId = userId,
            chatType = ApiConfig.HUNYUAN_CONTRACT_CHAT_TYPE,
            version = ApiConfig.HUNYUAN_CONTRACT_VERSION.takeIf { it.isNotBlank() },
            stream = true,
            messages = listOf(
                HunyuanMessage(
                    role = "user",
                    content = listOf(HunyuanContentItem(text = prompt))
                )
            ),
            customVariables = customVars ?: emptyMap()
        )
    }

    /**
     * 解析 SSE 流式响应
     */
    private fun <T> parseSseStream(
        requests: List<HunyuanChatRequest>,
        onComplete: (content: String, analysisSteps: List<String>) -> T
    ): Flow<Result<T>> = flow {
        var lastError: Exception? = null

        for ((index, request) in requests.withIndex()) {
            try {
                // 打印实际发送的 JSON
                val actualJson = com.example.lawguard.data.api.ApiClient.hunyuanJson
                    .encodeToString(HunyuanChatRequest.serializer(), request)
                android.util.Log.d("Hunyuan", ">>> 请求体(${index + 1}/${requests.size}): $actualJson")

                val response = hunyuanApi.chatStream(
                    authorization = "Bearer ${ApiConfig.HUNYUAN_CONTRACT_APP_KEY}",
                    request = request
                )

                if (!response.isSuccessful) {
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.d("Hunyuan", "响应错误: ${response.code()}｜$errorBody")

                    val canFallback = index < requests.lastIndex
                    if (canFallback && isInvalidParamError(response.code(), errorBody)) {
                        lastError = Exception("请求参数不匹配，已自动切换备用参数重试")
                        android.util.Log.w("Hunyuan", "检测到参数错误，尝试备用请求参数")
                        continue
                    }

                    val message = if (response.code() == 400) {
                        "请求参数有误，请检查智能体变量名是否为 cos_object_key / API.userOpenid，当前路径: ${request.customVariables?.values?.firstOrNull().orEmpty()}"
                    } else {
                        "请求失败: ${response.code()} ${response.message()}"
                    }
                    emit(Result.failure(Exception("$message｜$errorBody")))
                    return@flow
                }

                val body = response.body()
                if (body == null) {
                    emit(Result.failure(Exception("响应体为空")))
                    return@flow
                }

                val (fullContent, analysisSteps) = parseStreamBody(body)
                emit(Result.success(onComplete(fullContent, analysisSteps)))
                return@flow

            } catch (e: Exception) {
                lastError = e
                if (index == requests.lastIndex) {
                    emit(Result.failure(e))
                    return@flow
                }
            }
        }

        emit(Result.failure(lastError ?: Exception("分析失败：请求未成功执行")))
    }

    /**
     * 解析 SSE 流式响应体
     * @return Pair(完整内容, 工具调用列表)
     */
    private fun parseStreamBody(body: ResponseBody): Pair<String, List<String>> {
        val stringBuilder = StringBuilder()
        val analysisSteps = mutableListOf<String>()
        var totalDataLines = 0
        var parsedChunks = 0
        var parseErrorCount = 0

        body.source().use { source ->
            while (true) {
                val line = source.readUtf8Line() ?: break
                if (!line.startsWith("data:")) continue

                val jsonStr = line.removePrefix("data:").trim()
                if (jsonStr.isBlank() || jsonStr == "[DONE]") continue
                totalDataLines++

                try {
                    val chunk = json.decodeFromString<HunyuanStreamChunk>(jsonStr)
                    val delta = chunk.choices?.firstOrNull()?.delta
                    parsedChunks++

                    delta?.content?.takeIf { it.isNotBlank() }?.let { stringBuilder.append(it) }

                    delta?.toolCalls?.forEach { toolCall ->
                        val name = toolCall.function?.name ?: "未知工具"
                        val desc = toolCall.function?.description ?: ""
                        if (desc.isNotBlank()) analysisSteps.add("[$name] $desc")
                    }
                } catch (e: Exception) {
                    parseErrorCount++
                    Log.w(TAG, "SSE chunk 解析失败（已忽略），片段预览=${preview(jsonStr)}")
                }
            }
        }

        val fullContent = stringBuilder.toString()
        Log.d(
            TAG,
            "SSE流统计：data行=$totalDataLines，成功chunk=$parsedChunks，失败chunk=$parseErrorCount，content长度=${fullContent.length}"
        )
        Log.d(TAG, "智能体原始content预览=${preview(fullContent, 400)}")

        return fullContent to analysisSteps.toList()
    }

    /**
     * 解析智能体返回的分析结果
     * 智能体返回格式：包含 overallRisk、riskClauses、suggestions 的 JSON
     */
    private fun parseAiResponse(
        content: String,
        cosPath: String,
        scenario: ContractScenario,
        analysisSteps: List<String>
    ): ContractAnalysisResult {
        return try {
            val jsonContent = extractJson(content)
            val parsed = json.decodeFromString<AiAnalysisResponse>(jsonContent)

            ContractAnalysisResult(
                rawText = cosPath,
                scenario = scenario,
                riskClauses = parsed.riskClauses.mapIndexed { index, clause ->
                    RiskClause(
                        clauseText = clause.clauseText,
                        riskLevel = parseRiskLevel(clause.riskLevel),
                        category = clause.category,
                        suggestion = clause.suggestion,
                        originalIndex = index
                    )
                },
                overallRisk = parseRiskLevel(parsed.overallRisk),
                suggestions = parsed.suggestions
            )
        } catch (e: Exception) {
            // JSON 解析失败时返回原文内容
            ContractAnalysisResult(
                rawText = cosPath,
                scenario = scenario,
                riskClauses = emptyList(),
                overallRisk = RiskLevel.LOW,
                suggestions = listOfNotNull(
                    content.takeIf { it.isNotBlank() }?.let { "分析结果：$it" },
                    "如有疑问请咨询专业律师"
                )
            )
        }
    }

    private fun extractJson(content: String): String {
        val startIndex = content.indexOf('{')
        val endIndex = content.lastIndexOf('}')
        return if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
            content.substring(startIndex, endIndex + 1)
        } else {
            """{"overallRisk":"LOW","riskClauses":[],"suggestions":[]}"""
        }
    }

    private fun preview(text: String, limit: Int = 240): String {
        if (text.isBlank()) return "<empty>"
        return text
            .replace("\n", "\\n")
            .replace("\r", "")
            .take(limit)
    }

    private fun parseRiskLevel(level: String): RiskLevel {
        return when (level.uppercase()) {
            "HIGH" -> RiskLevel.HIGH
            "MEDIUM" -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }
    }

    private fun normalizeCosPath(path: String): String {
        return path.trim().substringBefore('?').trimStart('/')
    }

    private fun isInvalidParamError(code: Int, errorBody: String?): Boolean {
        if (code != 400) return false
        val body = errorBody.orEmpty()
        return body.contains("请求参数有误") || body.contains("invalid", ignoreCase = true)
    }

    companion object {
        private const val TAG = "ContractReviewRepo"
        private const val DEFAULT_USER_OPEN_ID = "10001"
        private const val CUSTOM_VAR_COS_OBJECT_KEY = "cos_object_key"
        private const val CUSTOM_VAR_API_COS_OBJECT_KEY = "API.cos_object_key"
        private const val CUSTOM_VAR_API_COS_OBJECT_KEY_CAMEL = "API.cosObjectKey"
        private const val CUSTOM_VAR_API_USER_OPEN_ID = "API.userOpenid"
        private const val CUSTOM_VAR_USER_OPEN_ID = "userOpenid"
    }
}

@kotlinx.serialization.Serializable
private data class AiAnalysisResponse(
    @kotlinx.serialization.SerialName("overallRisk")
    val overallRisk: String = "LOW",

    @kotlinx.serialization.SerialName("riskClauses")
    val riskClauses: List<AiRiskClause> = emptyList(),

    @kotlinx.serialization.SerialName("suggestions")
    val suggestions: List<String> = emptyList()
)

@kotlinx.serialization.Serializable
private data class AiRiskClause(
    @kotlinx.serialization.SerialName("clauseText")
    val clauseText: String = "",

    @kotlinx.serialization.SerialName("riskLevel")
    val riskLevel: String = "LOW",

    @kotlinx.serialization.SerialName("category")
    val category: String = "",

    @kotlinx.serialization.SerialName("suggestion")
    val suggestion: String = ""
)

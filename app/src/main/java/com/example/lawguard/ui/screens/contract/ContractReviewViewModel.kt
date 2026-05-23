package com.example.lawguard.ui.screens.contract

import android.net.Uri
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lawguard.domain.model.ContractAnalysisResult
import com.example.lawguard.domain.model.ContractScenario
import com.example.lawguard.domain.repository.CosRepository
import com.example.lawguard.domain.repository.ContractReviewRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContractReviewViewModel @Inject constructor(
    private val cosRepository: CosRepository,
    private val contractReviewRepository: ContractReviewRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContractReviewUiState())
    val uiState: StateFlow<ContractReviewUiState> = _uiState.asStateFlow()

    /**
     * 选择/设置合同类型
     */
    fun setSelectedType(type: ContractScenario) {
        _uiState.update { it.copy(selectedType = type) }
    }

    /**
     * 处理拍摄到的图片：上传 COS → 提取路径 → 发送给合同审查智能体
     */
    fun processImage(base64Image: String, contractType: ContractScenario? = null) {
        val scenario = contractType ?: _uiState.value.selectedType
        if (scenario == null) {
            _uiState.update { it.copy(error = "请先选择合同类型") }
            return
        }
        if (contractType != null) {
            _uiState.update { it.copy(selectedType = contractType) }
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessing = true,
                    isStreaming = true,
                    streamingContent = "",
                    analysisSteps = emptyList(),
                    processingStep = "正在上传合同图片...",
                    error = null,
                    analysisResult = null
                )
            }

            // 1. 解码 base64 为字节数组
            val imageBytes = try {
                Base64.decode(base64Image, Base64.NO_WRAP)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        isStreaming = false,
                        error = "图片解码失败: ${e.message}"
                    )
                }
                return@launch
            }

            // 2. 上传到 COS 获取公网可访问的 URL
            val fileName = "contract_${System.currentTimeMillis()}.jpg"
            val uploadResult = cosRepository.uploadFile(
                fileBytes = imageBytes,
                fileName = fileName,
                mimeType = "image/jpeg"
            )

            val cosUrl = uploadResult.getOrElse { error ->
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        isStreaming = false,
                        error = "图片上传失败: ${error.message}"
                    )
                }
                return@launch
            }

            // 提取 COS 路径（去掉域名部分）
            val cosPath = extractCosPath(cosUrl)

            _uiState.update { it.copy(processingStep = "正在分析合同...") }

            // 3. 传递 COS 路径给合同审查智能体
            contractReviewRepository.analyzeWithCosPath(cosPath, scenario).collect { result ->
                result.onSuccess { analysisResult ->
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            isStreaming = false,
                            analysisResult = analysisResult,
                            rawOcrText = cosPath,
                            error = null
                        )
                    }
                }.onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            isStreaming = false,
                            error = "分析失败: ${error.message}"
                        )
                    }
                }
            }
        }
    }

    /**
     * 清除错误状态
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    /**
     * 设置错误状态（用于页面级前置校验）
     */
    fun setError(message: String) {
        _uiState.update {
            it.copy(
                isProcessing = false,
                isStreaming = false,
                error = message
            )
        }
    }

    /**
     * 重置状态
     */
    fun reset() {
        _uiState.value = ContractReviewUiState()
    }

    /**
     * 从完整 COS URL 中提取对象路径
     * 输入: https://bucket.cos.region.myqcloud.com/contracts/123_abc.jpg
     * 输出: contracts/123_abc.jpg
     */
    private fun extractCosPath(cosUrl: String): String {
        return runCatching {
            Uri.parse(cosUrl).path.orEmpty().trimStart('/').substringBefore('?')
        }.getOrElse {
            cosUrl.substringAfter(".myqcloud.com/").substringBefore('?').trimStart('/')
        }.trim()
    }
}

/**
 * 合同审查 UI 状态
 */
data class ContractReviewUiState(
    val selectedType: ContractScenario? = null,
    val isProcessing: Boolean = false,
    val isStreaming: Boolean = false,
    val processingStep: String? = null,
    val rawOcrText: String? = null,
    val analysisResult: ContractAnalysisResult? = null,
    val error: String? = null,
    val streamingContent: String = "",
    val analysisSteps: List<String> = emptyList()
) {
    val canStartReview: Boolean
        get() = selectedType != null && !isProcessing

    val hasResult: Boolean
        get() = analysisResult != null
}

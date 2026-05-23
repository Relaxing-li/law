package com.example.lawguard.ui.screens.research

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lawguard.domain.model.CaseInfo
import com.example.lawguard.domain.repository.DeliLegalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CaseDetailUiState(
    val caseInfo: CaseInfo? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isFavorite: Boolean = false,
    val favoriteMessage: String? = null
)

@HiltViewModel
class CaseDetailViewModel @Inject constructor(
    private val deliLegalRepository: DeliLegalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CaseDetailUiState())
    val uiState: StateFlow<CaseDetailUiState> = _uiState.asStateFlow()

    fun setCaseInfo(caseInfo: CaseInfo) {
        _uiState.update { it.copy(caseInfo = caseInfo) }

        // 如果内容为空，加载完整数据
        if (caseInfo.content.isBlank()) {
            loadCaseDetail(caseInfo.caseId)
        }
    }

    fun toggleFavorite() {
        _uiState.update { state ->
            val newFavorite = !state.isFavorite
            state.copy(
                isFavorite = newFavorite,
                favoriteMessage = if (newFavorite) "已添加到收藏" else "已取消收藏"
            )
        }
    }

    fun clearFavoriteMessage() {
        _uiState.update { it.copy(favoriteMessage = null) }
    }

    private fun loadCaseDetail(caseId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            deliLegalRepository.getCaseDetail(caseId)
                .onSuccess { fullCaseInfo ->
                    _uiState.update {
                        it.copy(caseInfo = fullCaseInfo, isLoading = false)
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "加载详情失败: ${e.message}"
                        )
                    }
                }
        }
    }
}

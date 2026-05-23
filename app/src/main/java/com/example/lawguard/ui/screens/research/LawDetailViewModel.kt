package com.example.lawguard.ui.screens.research

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lawguard.domain.model.LawInfo
import com.example.lawguard.domain.repository.DeliLegalRepository
import com.example.lawguard.domain.repository.Favorite
import com.example.lawguard.domain.repository.FavoriteType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LawDetailUiState(
    val isLoading: Boolean = true,
    val lawInfo: LawInfo? = null,
    val error: String? = null,
    val keyword: String = "",
    val isFavorite: Boolean = false,
    val favoriteMessage: String? = null
)

@HiltViewModel
class LawDetailViewModel @Inject constructor(
    private val repository: DeliLegalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LawDetailUiState())
    val uiState: StateFlow<LawDetailUiState> = _uiState.asStateFlow()

    fun loadLawDetail(lawId: String, keyword: String = "") {
        viewModelScope.launch {
            _uiState.value = LawDetailUiState(isLoading = true, keyword = keyword)
            repository.getLawDetail(lawId)
                .onSuccess { lawInfo ->
                    val favorited = FavoriteStore.favorites.value.any { it.id == lawInfo.lawId }
                    _uiState.value = LawDetailUiState(
                        isLoading = false,
                        lawInfo = lawInfo,
                        keyword = keyword,
                        isFavorite = favorited
                    )
                }
                .onFailure { e ->
                    _uiState.value = LawDetailUiState(
                        isLoading = false,
                        error = e.message ?: "获取法规详情失败",
                        keyword = keyword
                    )
                }
        }
    }

    fun toggleFavorite() {
        val currentLaw = _uiState.value.lawInfo ?: return
        val added = FavoriteStore.toggle(
            Favorite(
                id = currentLaw.lawId,
                type = FavoriteType.LAW,
                title = currentLaw.title,
                subtitle = currentLaw.lawNo.ifBlank { currentLaw.levelName }
            )
        )
        _uiState.update {
            it.copy(
                isFavorite = added,
                favoriteMessage = if (added) "已添加到收藏" else "已取消收藏"
            )
        }
    }

    fun clearFavoriteMessage() {
        _uiState.update { it.copy(favoriteMessage = null) }
    }
}

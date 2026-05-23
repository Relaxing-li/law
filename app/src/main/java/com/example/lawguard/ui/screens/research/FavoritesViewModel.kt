package com.example.lawguard.ui.screens.research

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lawguard.domain.repository.Favorite
import com.example.lawguard.domain.repository.FavoriteType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val selectedTab: Int = 0, // 0=全部, 1=案例, 2=法规
    val allFavorites: List<Favorite> = emptyList(),
    val caseFavorites: List<Favorite> = emptyList(),
    val lawFavorites: List<Favorite> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val deleteMessage: String? = null
)

class FavoritesViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        observeFavorites()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            FavoriteStore.favorites.collect { favorites ->
                _uiState.update {
                    it.copy(
                        allFavorites = favorites,
                        caseFavorites = favorites.filter { item -> item.type == FavoriteType.CASE },
                        lawFavorites = favorites.filter { item -> item.type == FavoriteType.LAW }
                    )
                }
            }
        }
    }

    fun updateSelectedTab(tab: Int) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun removeFavorite(favorite: Favorite) {
        FavoriteStore.remove(favorite)
        _uiState.update { it.copy(deleteMessage = "已取消收藏") }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearDeleteMessage() {
        _uiState.update { it.copy(deleteMessage = null) }
    }
}

package com.example.lawguard.ui.screens.research

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lawguard.domain.model.CaseInfo
import com.example.lawguard.domain.model.LawInfo
import com.example.lawguard.domain.repository.SearchHistory
import com.example.lawguard.domain.repository.SearchHistoryRepository
import com.example.lawguard.domain.repository.SearchType
import com.example.lawguard.domain.usecase.SearchCasesUseCase
import com.example.lawguard.domain.usecase.SearchLawsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LegalResearchUiState(
    val searchQuery: String = "",
    val selectedTab: Int = 0, // 0=案例, 1=法规
    val caseResults: List<CaseInfo> = emptyList(),
    val lawResults: List<LawInfo> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val totalCases: Int = 0,
    val totalLaws: Int = 0,
    val hasMoreCases: Boolean = false,
    val hasMoreLaws: Boolean = false,
    val searchHistory: List<SearchHistory> = emptyList()
)

@HiltViewModel
class LegalResearchViewModel @Inject constructor(
    private val searchCasesUseCase: SearchCasesUseCase,
    private val searchLawsUseCase: SearchLawsUseCase,
    private val searchHistoryRepository: SearchHistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LegalResearchUiState())
    val uiState: StateFlow<LegalResearchUiState> = _uiState.asStateFlow()

    private var casePage = 1
    private var lawPage = 1
    private val pageSize = 10

    init {
        loadSearchHistory()
    }

    private fun loadSearchHistory() {
        viewModelScope.launch {
            val type = if (_uiState.value.selectedTab == 0) SearchType.CASE else SearchType.LAW
            searchHistoryRepository.getHistoryByType(type).collect { history ->
                _uiState.update { it.copy(searchHistory = history) }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateSelectedTab(tab: Int) {
        val previousTab = _uiState.value.selectedTab
        _uiState.update { it.copy(selectedTab = tab) }

        if (previousTab != tab) {
            loadSearchHistoryForTab(tab)
        }
    }

    private fun loadSearchHistoryForTab(tab: Int) {
        viewModelScope.launch {
            val type = if (tab == 0) SearchType.CASE else SearchType.LAW
            searchHistoryRepository.getHistoryByType(type).collect { history ->
                _uiState.update { it.copy(searchHistory = history) }
            }
        }
    }

    fun search() {
        val query = _uiState.value.searchQuery
        if (query.isBlank()) return

        viewModelScope.launch {
            val type = if (_uiState.value.selectedTab == 0) SearchType.CASE else SearchType.LAW
            searchHistoryRepository.saveSearch(query, type)
        }

        when (_uiState.value.selectedTab) {
            0 -> searchCases(query, refresh = true)
            1 -> searchLaws(query, refresh = true)
        }
    }

    private fun searchCases(query: String, refresh: Boolean = false) {
        val currentPage = if (refresh) 1 else casePage

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            searchCasesUseCase(query, currentPage, pageSize)
                .onSuccess { (cases, total) ->
                    val newCases = if (refresh) cases else _uiState.value.caseResults + cases
                    _uiState.update {
                        it.copy(
                            caseResults = newCases,
                            isLoading = false,
                            totalCases = total,
                            hasMoreCases = newCases.size < total
                        )
                    }
                    if (refresh) casePage = 2 else casePage++
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "搜索失败"
                        )
                    }
                }
        }
    }

    private fun searchLaws(query: String, refresh: Boolean = false) {
        val currentPage = if (refresh) 1 else lawPage

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            searchLawsUseCase(query, currentPage, pageSize)
                .onSuccess { (laws, total) ->
                    val newLaws = if (refresh) laws else _uiState.value.lawResults + laws
                    _uiState.update {
                        it.copy(
                            lawResults = newLaws,
                            isLoading = false,
                            totalLaws = total,
                            hasMoreLaws = newLaws.size < total
                        )
                    }
                    if (refresh) lawPage = 2 else lawPage++
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "搜索失败"
                        )
                    }
                }
        }
    }

    fun loadMore() {
        val query = _uiState.value.searchQuery
        if (query.isBlank()) return

        when (_uiState.value.selectedTab) {
            0 -> if (_uiState.value.hasMoreCases) searchCases(query, refresh = false)
            1 -> if (_uiState.value.hasMoreLaws) searchLaws(query, refresh = false)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun deleteHistory(history: SearchHistory) {
        viewModelScope.launch {
            try {
                searchHistoryRepository.deleteById(history.id)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "删除失败: ${e.message}")
                }
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            try {
                searchHistoryRepository.clearAll()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "清空失败: ${e.message}")
                }
            }
        }
    }
}

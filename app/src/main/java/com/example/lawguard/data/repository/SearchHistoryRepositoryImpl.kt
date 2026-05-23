package com.example.lawguard.data.repository

import com.example.lawguard.data.local.db.dao.SearchHistoryDao
import com.example.lawguard.data.local.db.entity.SearchHistoryEntity
import com.example.lawguard.domain.repository.SearchHistory
import com.example.lawguard.domain.repository.SearchHistoryRepository
import com.example.lawguard.domain.repository.SearchType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchHistoryRepositoryImpl @Inject constructor(
    private val searchHistoryDao: SearchHistoryDao
) : SearchHistoryRepository {

    override fun getAllHistory(): Flow<List<SearchHistory>> {
        return searchHistoryDao.getAllHistory().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getHistoryByType(type: SearchType): Flow<List<SearchHistory>> {
        return searchHistoryDao.getHistoryByType(type.name.lowercase()).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveSearch(keyword: String, type: SearchType) {
        val entity = SearchHistoryEntity(
            keyword = keyword.trim(),
            searchType = type.name.lowercase()
        )
        searchHistoryDao.insert(entity)
    }

    override suspend fun deleteById(id: Long) {
        searchHistoryDao.deleteById(id)
    }

    override suspend fun clearAll() {
        searchHistoryDao.clearAll()
    }

    private fun SearchHistoryEntity.toDomain(): SearchHistory {
        return SearchHistory(
            id = id,
            keyword = keyword,
            searchType = SearchType.valueOf(searchType.uppercase()),
            timestamp = timestamp
        )
    }
}

package com.example.lawguard.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * 搜索历史记录
 */
data class SearchHistory(
    val id: Long,
    val keyword: String,
    val searchType: SearchType,
    val timestamp: Long
)

enum class SearchType {
    CASE,
    LAW
}

/**
 * 搜索历史仓库接口
 */
interface SearchHistoryRepository {

    /**
     * 获取所有搜索历史
     */
    fun getAllHistory(): Flow<List<SearchHistory>>

    /**
     * 按类型获取搜索历史
     */
    fun getHistoryByType(type: SearchType): Flow<List<SearchHistory>>

    /**
     * 保存搜索记录
     */
    suspend fun saveSearch(keyword: String, type: SearchType)

    /**
     * 删除单条记录
     */
    suspend fun deleteById(id: Long)

    /**
     * 清空所有历史
     */
    suspend fun clearAll()
}

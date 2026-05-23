package com.example.lawguard.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * 收藏类型
 */
enum class FavoriteType {
    CASE,
    LAW
}

/**
 * 收藏项
 */
data class Favorite(
    val id: String,
    val type: FavoriteType,
    val title: String,
    val subtitle: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * 收藏仓库抽象（当前由内存实现承载）
 */
interface FavoriteRepository {
    val favorites: Flow<List<Favorite>>

    suspend fun toggleFavorite(favorite: Favorite): Boolean

    suspend fun removeFavorite(favorite: Favorite)

    suspend fun isFavorite(id: String): Boolean
}

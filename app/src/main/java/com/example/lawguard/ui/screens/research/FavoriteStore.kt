package com.example.lawguard.ui.screens.research

import com.example.lawguard.domain.repository.Favorite
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 临时内存收藏存储，供检索页与收藏页共享。
 */
object FavoriteStore {
    private val _favorites = MutableStateFlow<List<Favorite>>(emptyList())
    val favorites: StateFlow<List<Favorite>> = _favorites.asStateFlow()

    fun toggle(favorite: Favorite): Boolean {
        var added = false
        _favorites.update { current ->
            val exists = current.any { it.id == favorite.id }
            if (exists) {
                added = false
                current.filterNot { it.id == favorite.id }
            } else {
                added = true
                listOf(favorite) + current
            }
        }
        return added
    }

    fun remove(favorite: Favorite) {
        _favorites.update { current ->
            current.filterNot { it.id == favorite.id }
        }
    }
}

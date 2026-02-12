package com.example.lovewall.domain.repo

import com.example.lovewall.domain.model.Favorite
import kotlinx.coroutines.flow.Flow

interface FavoriteRepo {
    fun observeFavorites(): Flow<List<Favorite>>
    suspend fun toggleFavorite(messageId: String)
    fun startFavoritesSync()
}
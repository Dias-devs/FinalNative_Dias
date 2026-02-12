package com.example.lovewall.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lovewall.domain.model.LoveMessage
import com.example.lovewall.domain.repo.FavoriteRepo
import com.example.lovewall.domain.repo.MessageRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class FavoritesUiState(
    val favorites: List<LoveMessage> = emptyList()
)

@HiltViewModel
class FavoritesView @Inject constructor(
    messageRepo: MessageRepo,
    favoriteRepo: FavoriteRepo
) : ViewModel() {

    val state: StateFlow<FavoritesUiState> =
        combine(messageRepo.observeWallCached(), favoriteRepo.observeFavorites()) { msgs, favs ->
            val ids = favs.map { it.messageId }.toSet()
            FavoritesUiState(favorites = msgs.filter { ids.contains(it.id) })
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FavoritesUiState())
}
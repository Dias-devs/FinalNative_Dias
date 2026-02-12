package com.example.lovewall.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lovewall.domain.model.LoveMessage
import com.example.lovewall.domain.repo.FavoriteRepo
import com.example.lovewall.domain.repo.MessageRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FeedUiState(
    val messages: List<LoveMessage> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val error: String? = null
)

@HiltViewModel
class FeedView @Inject constructor(
    private val messageRepo: MessageRepo,
    private val favoriteRepo: FavoriteRepo
) : ViewModel() {

    private val _state = MutableStateFlow(FeedUiState())
    val state: StateFlow<FeedUiState> = _state

    init {
        messageRepo.startRealtimeSync()
        favoriteRepo.startFavoritesSync()

        viewModelScope.launch {
            combine(
                messageRepo.observeWallCached(),
                favoriteRepo.observeFavorites()
            ) { messages, favs ->
                FeedUiState(
                    messages = messages,
                    favorites = favs.map { it.messageId }.toSet(),
                    error = null
                )
            }.collect { _state.value = it }
        }
    }

    fun toggleLike(id: String) = viewModelScope.launch { messageRepo.toggleLike(id) }
    fun toggleFavorite(id: String) = viewModelScope.launch { favoriteRepo.toggleFavorite(id) }
}
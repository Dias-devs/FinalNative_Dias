package com.example.lovewall.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lovewall.domain.model.LoveMessage
import com.example.lovewall.domain.repo.FavoriteRepo
import com.example.lovewall.domain.repo.MessageRepo
import com.example.lovewall.domain.usecase.ExtractKeywords
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailsUiState(
    val message: LoveMessage? = null,
    val favorites: Set<String> = emptySet(),
    val error: String? = null
)

@HiltViewModel
class DetailsView @Inject constructor(
    private val messageRepo: MessageRepo,
    private val favoriteRepo: FavoriteRepo,
    private val extractKeywords: ExtractKeywords
) : ViewModel() {

    private val _state = MutableStateFlow(DetailsUiState())
    val state: StateFlow<DetailsUiState> = _state

    fun load(messageId: String) {
        messageRepo.startRealtimeSync()
        favoriteRepo.startFavoritesSync()

        viewModelScope.launch {
            combine(messageRepo.observeWallCached(), favoriteRepo.observeFavorites()) { list, favs ->
                val ids = favs.map { it.messageId }.toSet()
                DetailsUiState(
                    message = list.firstOrNull { it.id == messageId },
                    favorites = ids
                )
            }.collect { _state.value = it }
        }
    }

    fun toggleLike(id: String) = viewModelScope.launch { messageRepo.toggleLike(id) }
    fun toggleFavorite(id: String) = viewModelScope.launch { favoriteRepo.toggleFavorite(id) }

    fun suggestedQuery(text: String): String? = extractKeywords.extract(text)

    fun delete(id: String, onDone: () -> Unit) {
        viewModelScope.launch {
            messageRepo.delete(id)
            onDone()
        }
    }
}
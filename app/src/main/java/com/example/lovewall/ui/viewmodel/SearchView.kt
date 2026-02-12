package com.example.lovewall.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lovewall.domain.model.Book
import com.example.lovewall.domain.repo.BookRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

sealed class SearchUiState {
    data object EmptyQuery : SearchUiState()
    data class Loading(val query: String, val page: Int) : SearchUiState()
    data class Success(val query: String, val page: Int, val items: List<Book>, val canLoadMore: Boolean) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}

@HiltViewModel
class SearchView @Inject constructor(
    private val repo: BookRepo
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val page = MutableStateFlow(1)

    val uiState: StateFlow<SearchUiState> =
        combine(query.debounce(400).distinctUntilChanged(), page) { q, p -> q.trim() to p }
            .flatMapLatest { (q, p) ->
                if (q.isBlank()) flowOf(SearchUiState.EmptyQuery)
                else flow {
                    emit(SearchUiState.Loading(q, p))
                    val result = repo.search(q, p)
                    emit(SearchUiState.Success(q, p, result.items, result.canLoadMore))
                }.catch { e -> emit(SearchUiState.Error(e.message ?: "Search failed")) }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchUiState.EmptyQuery)

    fun onQueryChange(v: String) {
        query.value = v
        page.value = 1
    }

    fun loadMore() {
        page.value += 1
    }

    fun setInitialQueryIfEmpty(v: String) {
        if (query.value.isBlank() && v.isNotBlank()) {
            query.value = v
            page.value = 1
        }
    }
}
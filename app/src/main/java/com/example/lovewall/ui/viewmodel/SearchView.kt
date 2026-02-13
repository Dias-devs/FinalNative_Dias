package com.example.lovewall.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lovewall.domain.model.Book
import com.example.lovewall.domain.repo.BookRepo
import com.example.lovewall.util.userMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import javax.inject.Inject

sealed class SearchUiState {
    data object EmptyQuery : SearchUiState()
    data class Loading(val query: String, val page: Int, val itemsSoFar: List<Book>) : SearchUiState()
    data class Success(val query: String, val page: Int, val items: List<Book>, val canLoadMore: Boolean) : SearchUiState()
    data class Error(val message: String, val query: String, val page: Int, val itemsSoFar: List<Book>) : SearchUiState()
}

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchView @Inject constructor(
    private val repo: BookRepo
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val page = MutableStateFlow(1)
    private val retryTick = MutableStateFlow(0)

    private val _ui = MutableStateFlow<SearchUiState>(SearchUiState.EmptyQuery)
    val uiState: StateFlow<SearchUiState> = _ui

    private var lastCanLoadMore = true
    private var isLoadingMore = false
    private var currentQuery = ""
    private var items = emptyList<Book>()

    init {
        combine(
            query.debounce(400).distinctUntilChanged(),
            page,
            retryTick
        ) { q, p, _ -> q.trim() to p }
            .onEach { (q, p) ->
                if (q.isBlank()) {
                    currentQuery = ""
                    items = emptyList()
                    lastCanLoadMore = true
                    _ui.value = SearchUiState.EmptyQuery
                    return@onEach
                }

                if (q != currentQuery) {
                    currentQuery = q
                    items = emptyList()
                    lastCanLoadMore = true
                }

                if (isLoadingMore) return@onEach
                if (!lastCanLoadMore && p > 1) return@onEach
                isLoadingMore = true

                _ui.value = SearchUiState.Loading(q, p, items)

                try {
                    val result = repo.search(q, p)
                    // append + de-duplicate by id
                    items = (items + result.items)
                        .distinctBy { it.id }

                    lastCanLoadMore = result.canLoadMore

                    _ui.value = SearchUiState.Success(
                        query = q,
                        page = p,
                        items = items,
                        canLoadMore = lastCanLoadMore
                    )
                } catch (e: Exception) {
                    _ui.value = SearchUiState.Error(
                        message = e.userMessage(),
                        query = q,
                        page = p,
                        itemsSoFar = items
                    )
                } finally {
                    isLoadingMore = false
                }
            }
            .launchIn(viewModelScope)
    }

    fun onQueryChange(v: String) {
        query.value = v
        page.value = 1
    }

    fun loadMore(currentState: SearchUiState) {
        val s = currentState as? SearchUiState.Success ?: return
        if (!s.canLoadMore) return
        if (isLoadingMore) return
        page.value += 1
    }

    fun retry() { retryTick.value += 1 }

    fun setInitialQueryIfEmpty(v: String) {
        if (query.value.isBlank() && v.isNotBlank()) {
            query.value = v
            page.value = 1
        }
    }
}
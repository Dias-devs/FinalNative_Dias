package com.example.lovewall.domain.repo

import com.example.lovewall.domain.model.Book

data class BookPageResult(
    val items: List<Book>,
    val canLoadMore: Boolean
)

interface BookRepo {
    suspend fun search(query: String, page: Int): BookPageResult
}
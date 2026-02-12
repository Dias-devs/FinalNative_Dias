package com.example.lovewall.data.repo

import com.example.lovewall.data.local.dao.BookDao
import com.example.lovewall.data.local.entity.BookEntity
import com.example.lovewall.data.remote.openlibrary.OpenLibraryApi
import com.example.lovewall.domain.model.Book
import com.example.lovewall.domain.repo.BookPageResult
import com.example.lovewall.domain.repo.BookRepo
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepoImpl @Inject constructor(
    private val api: OpenLibraryApi,
    private val dao: BookDao
) : BookRepo {

    override suspend fun search(query: String, page: Int): BookPageResult {
        // use cached page if exists
        val cached = dao.getPage(query, page)
        if (cached.isNotEmpty()) {
            return BookPageResult(
                items = cached.map { Book(it.id, it.title, it.author, it.coverUrl) },
                canLoadMore = true
            )
        }

        val res = api.searchBooks(query = query, page = page, limit = 20)
        val now = System.currentTimeMillis()

        val mapped = res.docs.mapNotNull { d ->
            val key = d.key ?: return@mapNotNull null
            val title = d.title ?: "Untitled"
            val author = d.authors?.firstOrNull() ?: "Unknown"
            val coverUrl = d.coverId?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }
            BookEntity(
                id = key,
                query = query,
                title = title,
                author = author,
                coverUrl = coverUrl,
                page = page,
                savedAt = now
            )
        }

        dao.upsertAll(mapped)

        val canLoadMore = (page * 20) < res.numFound
        return BookPageResult(
            items = mapped.map { Book(it.id, it.title, it.author, it.coverUrl) },
            canLoadMore = canLoadMore
        )
    }
}
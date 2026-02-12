package com.example.lovewall.data.local.dao

import androidx.room.*
import com.example.lovewall.data.local.entity.BookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    @Query("SELECT * FROM books WHERE `query` = :query ORDER BY page ASC")
    fun observeBooks(query: String): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE `query` = :query AND page = :page")
    suspend fun getPage(query: String, page: Int): List<BookEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<BookEntity>)

    @Query("DELETE FROM books WHERE `query` = :query")
    suspend fun deleteQuery(query: String)
}
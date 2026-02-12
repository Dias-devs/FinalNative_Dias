package com.example.lovewall.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val query: String,
    val title: String,
    val author: String,
    val coverUrl: String?,
    val page: Int,
    val savedAt: Long
)
package com.example.lovewall.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class LoveMessageEntity(
    @PrimaryKey val id: String,
    val text: String,
    val authorUid: String,
    val authorName: String,
    val createdAt: Long,
    val likeCount: Int,
    val tagsCsv: String
)
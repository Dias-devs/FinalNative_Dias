package com.example.lovewall.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "favorites",
    primaryKeys = ["userUid", "messageId"]
)
data class FavoriteEntity(
    val userUid: String,
    val messageId: String,
    val createdAt: Long
)
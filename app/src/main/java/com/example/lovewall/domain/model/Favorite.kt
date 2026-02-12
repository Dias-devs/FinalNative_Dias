package com.example.lovewall.domain.model

data class Favorite(
    val userUid: String,
    val messageId: String,
    val createdAt: Long
)
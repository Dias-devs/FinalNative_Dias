package com.example.lovewall.domain.model

data class LoveMessage(
    val id: String,
    val text: String,
    val authorUid: String,
    val authorName: String,
    val createdAt: Long,
    val likeCount: Int,
    val tags: List<String>
)
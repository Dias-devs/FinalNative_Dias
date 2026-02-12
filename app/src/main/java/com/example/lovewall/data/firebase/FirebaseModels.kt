package com.example.lovewall.data.firebase

data class FirebaseLoveMessage(
    val id: String = "",
    val text: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val createdAt: Long = 0L,
    val likeCount: Int = 0,
    val tags: List<String> = emptyList()
)
package com.example.lovewall.data


import com.example.lovewall.data.local.entity.LoveMessageEntity
import com.example.lovewall.domain.model.LoveMessage

fun LoveMessage.toEntity(): LoveMessageEntity =
    LoveMessageEntity(
        id = id,
        text = text,
        authorUid = authorUid,
        authorName = authorName,
        createdAt = createdAt,
        likeCount = likeCount,
        tagsCsv = tags.joinToString(",")
    )

fun LoveMessageEntity.toDomain(): LoveMessage =
    LoveMessage(
        id = id,
        text = text,
        authorUid = authorUid,
        authorName = authorName,
        createdAt = createdAt,
        likeCount = likeCount,
        tags = tagsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
    )
package com.example.lovewall.domain.repo

import com.example.lovewall.domain.model.LoveMessage
import kotlinx.coroutines.flow.Flow

interface MessageRepo {
    fun observeWallCached(): Flow<List<LoveMessage>>
    fun startRealtimeSync()
    suspend fun create(text: String, tags: List<String>)
    suspend fun delete(messageId: String)
    suspend fun toggleLike(messageId: String)
}
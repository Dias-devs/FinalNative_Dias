package com.example.lovewall.data.repo

import com.example.lovewall.data.firebase.FirebaseMessageDataSource
import com.example.lovewall.data.local.dao.MessageDao
import com.example.lovewall.data.toDomain
import com.example.lovewall.data.toEntity
import com.example.lovewall.domain.model.LoveMessage
import com.example.lovewall.domain.repo.MessageRepo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageRepoImpl @Inject constructor(
    private val dao: MessageDao,
    private val firebase: FirebaseMessageDataSource
) : MessageRepo {

    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var syncStarted = false

    override fun observeWallCached(): Flow<List<LoveMessage>> =
        dao.observeMessages().map { list -> list.map { it.toDomain() } }

    override fun startRealtimeSync() {
        if (syncStarted) return
        syncStarted = true

        // wall realtime -> cache
        syncScope.launch {
            firebase.observeWallMessages()
                .catch { /* keep cache */ }
                .collect { list ->
                    dao.upsertAll(list.map { it.toEntity() })
                }
        }
    }

    override suspend fun create(text: String, tags: List<String>) {
        firebase.createMessage(text, tags)
    }

    override suspend fun delete(messageId: String) {
        firebase.deleteMessage(messageId)
        dao.deleteById(messageId)
    }

    override suspend fun toggleLike(messageId: String) {
        firebase.toggleLike(messageId)
    }
}
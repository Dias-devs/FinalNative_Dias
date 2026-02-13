package com.example.lovewall.data.repo

import com.example.lovewall.data.firebase.FirebaseMessageDataSource
import com.example.lovewall.data.firebase.authStateFlow
import com.example.lovewall.data.local.dao.MessageDao
import com.example.lovewall.data.toDomain
import com.example.lovewall.data.toEntity
import com.example.lovewall.domain.model.LoveMessage
import com.example.lovewall.domain.repo.MessageRepo
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageRepoImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val dao: MessageDao,
    private val firebase: FirebaseMessageDataSource
) : MessageRepo {

    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var wallJob: Job? = null
    private var authJob: Job? = null
    private var currentUid: String? = null

    override fun observeWallCached(): Flow<List<LoveMessage>> =
        dao.observeMessages().map { list -> list.map { it.toDomain() } }

    override fun startRealtimeSync() {
        if (authJob != null) return

        authJob = auth.authStateFlow()
            .onEach { uid ->
                if (uid == currentUid) return@onEach

                wallJob?.cancel()
                currentUid = uid

                if (uid == null) return@onEach

                wallJob = syncScope.launch {
                    firebase.observeWallMessages()
                        .catch { /* keep cached data */ }
                        .collect { remote ->
                            dao.clearAll()
                            dao.upsertAll(remote.map { it.toEntity() })
                        }
                }
            }
            .launchIn(syncScope)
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
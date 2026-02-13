package com.example.lovewall.data.repo

import com.example.lovewall.data.firebase.FirebaseMessageDataSource
import com.example.lovewall.data.firebase.authStateFlow
import com.example.lovewall.data.local.entity.FavoriteEntity
import com.example.lovewall.domain.model.Favorite
import com.example.lovewall.domain.repo.FavoriteRepo
import com.google.firebase.auth.FirebaseAuth
import com.lovewall.app.data.local.dao.FavoriteDao
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoriteRepoImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firebase: FirebaseMessageDataSource,
    private val favoriteDao: FavoriteDao
) : FavoriteRepo {

    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var started = false
    private var syncJob: Job? = null
    private var uidJob: Job? = null
    private var currentUid: String? = null

    override fun observeFavorites(): Flow<List<Favorite>> {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Please sign in again.")
        return favoriteDao.observeFavorites(uid).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun toggleFavorite(messageId: String) {
        firebase.toggleFavorite(messageId)
    }

    override fun startFavoritesSync() {
        if (uidJob != null) return

        uidJob = auth.authStateFlow()
            .onEach { uid ->
                if (uid == currentUid) return@onEach

                syncJob?.cancel()
                currentUid = uid

                if (uid == null) return@onEach

                syncJob = syncScope.launch {
                    firebase.observeFavorites(uid)
                        .catch {  }
                        .collect { ids ->
                            favoriteDao.clear(uid)
                            val now = System.currentTimeMillis()
                            ids.forEach { mid ->
                                favoriteDao.upsert(
                                    FavoriteEntity(uid, mid, now)
                                )
                            }
                        }
                }
            }
            .launchIn(syncScope)
    }
}

private fun FavoriteEntity.toDomain(): Favorite =
    Favorite(
        userUid = userUid,
        messageId = messageId,
        createdAt = createdAt
    )
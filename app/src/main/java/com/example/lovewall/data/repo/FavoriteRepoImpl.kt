package com.example.lovewall.data.repo

import com.example.lovewall.data.firebase.FirebaseMessageDataSource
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

    override fun observeFavorites(): Flow<List<Favorite>> {
        val uid = auth.currentUser?.uid ?: return flowOf(emptyList())
        return favoriteDao.observeFavorites(uid).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun toggleFavorite(messageId: String) {
        firebase.toggleFavorite(messageId)
        // Firebase listener will refresh Room (startFavoritesSync)
    }

    override fun startFavoritesSync() {
        if (started) return
        started = true

        val uid = auth.currentUser?.uid ?: return

        syncScope.launch {
            firebase.observeFavorites(uid)
                .catch { /* keep local cache */ }
                .collect { ids ->
                    favoriteDao.clear(uid)
                    val now = System.currentTimeMillis()
                    ids.forEach { mid ->
                        favoriteDao.upsert(FavoriteEntity(uid, mid, now))
                    }
                }
        }
    }
}

private fun FavoriteEntity.toDomain(): Favorite =
    Favorite(
        userUid = userUid,
        messageId = messageId,
        createdAt = createdAt
    )
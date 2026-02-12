package com.lovewall.app.data.local.dao

import androidx.room.*
import com.example.lovewall.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites WHERE userUid = :uid")
    fun observeFavorites(uid: String): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(fav: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userUid = :uid")
    suspend fun clear(uid: String)
}
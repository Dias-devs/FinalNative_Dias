package com.example.lovewall.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.lovewall.data.local.dao.BookDao
import com.example.lovewall.data.local.dao.MessageDao
import com.example.lovewall.data.local.entity.BookEntity
import com.example.lovewall.data.local.entity.FavoriteEntity
import com.example.lovewall.data.local.entity.LoveMessageEntity
import com.lovewall.app.data.local.dao.FavoriteDao

@Database(
    entities = [LoveMessageEntity::class, BookEntity::class, FavoriteEntity::class],
    version = 2,
    exportSchema = false
)
abstract class LoveWallDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
    abstract fun bookDao(): BookDao
    abstract fun favoriteDao(): FavoriteDao
}
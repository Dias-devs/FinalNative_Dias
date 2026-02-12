package com.example.lovewall.di

import android.content.Context
import androidx.room.Room
import com.example.lovewall.data.local.LoveWallDatabase
import com.example.lovewall.data.local.dao.BookDao
import com.example.lovewall.data.local.dao.MessageDao
import com.lovewall.app.data.local.dao.FavoriteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideDb(@ApplicationContext context: Context): LoveWallDatabase =
        Room.databaseBuilder(context, LoveWallDatabase::class.java, "lovewall.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideMessageDao(db: LoveWallDatabase): MessageDao = db.messageDao()
    @Provides fun provideBookDao(db: LoveWallDatabase): BookDao = db.bookDao()
    @Provides fun provideFavoriteDao(db: LoveWallDatabase): FavoriteDao = db.favoriteDao()
}
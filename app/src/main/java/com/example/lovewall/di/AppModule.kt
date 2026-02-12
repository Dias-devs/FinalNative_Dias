package com.example.lovewall.di

import com.example.lovewall.data.repo.BookRepoImpl
import com.example.lovewall.data.repo.FavoriteRepoImpl
import com.example.lovewall.data.repo.MessageRepoImpl
import com.example.lovewall.data.repo.UserRepoImpl
import com.example.lovewall.domain.repo.BookRepo
import com.example.lovewall.domain.repo.FavoriteRepo
import com.example.lovewall.domain.repo.MessageRepo
import com.example.lovewall.domain.repo.UserRepo
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds @Singleton abstract fun bindMessageRepo(impl: MessageRepoImpl): MessageRepo
    @Binds @Singleton abstract fun bindBookRepo(impl: BookRepoImpl): BookRepo
    @Binds @Singleton abstract fun bindUserRepo(impl: UserRepoImpl): UserRepo
    @Binds @Singleton abstract fun bindFavoriteRepo(impl: FavoriteRepoImpl): FavoriteRepo
}
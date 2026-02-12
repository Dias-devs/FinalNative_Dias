package com.example.lovewall.di

import com.example.lovewall.domain.usecase.ComputePositivity
import com.example.lovewall.domain.usecase.ExtractKeywords
import com.example.lovewall.domain.usecase.ValidateMessage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Provides @Singleton fun provideValidate() = ValidateMessage()
    @Provides @Singleton fun provideExtract() = ExtractKeywords()
    @Provides @Singleton fun provideScore() = ComputePositivity()
}
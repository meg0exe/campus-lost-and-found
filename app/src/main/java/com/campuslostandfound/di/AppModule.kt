package com.campuslostandfound.di

import com.campuslostandfound.data.repository.AuthRepository
import com.campuslostandfound.data.repository.ItemRepository
import com.campuslostandfound.data.repository.MessageRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideAuthRepository(): AuthRepository = AuthRepository()

    @Provides @Singleton
    fun provideItemRepository(): ItemRepository = ItemRepository()

    @Provides @Singleton
    fun provideMessageRepository(): MessageRepository = MessageRepository()
}

package com.example.bookreadingapp.di

import com.example.bookreadingapp.data.repository.ISearchRepository
import com.example.bookreadingapp.data.repository.SearchRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SearchRepositoryModule {

    @Provides
    @Singleton
    fun provideSearchRepository(): ISearchRepository {
        return SearchRepository()
    }
}
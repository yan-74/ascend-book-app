package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.repository.ISearchRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object FakeSearchModule {
    @Provides
    fun provideFakeSearchRepository(): ISearchRepository {
        return FakeSearchRepository()
    }
}
package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.repository.ITTSRepository
import com.example.bookreadingapp.di.RepositoryModule

import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [RepositoryModule::class]
)

object FakeRepositoryModule {
    @Provides
    @Singleton
    fun bindFakeTTSRepository() : ITTSRepository = FakeTTSRepository()
}
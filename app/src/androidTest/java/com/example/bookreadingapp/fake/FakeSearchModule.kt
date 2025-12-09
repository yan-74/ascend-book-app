package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.repository.ISearchRepository
import com.example.bookreadingapp.di.DatabaseModule
import com.example.bookreadingapp.di.SearchRepositoryModule
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [SearchRepositoryModule::class] // replace the real database module
)
object FakeSearchModule {
    @Provides
    fun provideFakeSearchRepository(): ISearchRepository {
        return FakeSearchRepository()
    }
}
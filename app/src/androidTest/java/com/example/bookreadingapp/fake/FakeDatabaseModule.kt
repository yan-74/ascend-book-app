package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.repository.IBookDbRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import com.example.bookreadingapp.di.DatabaseModule
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [DatabaseModule::class] // replace the real database module
)
object FakeDatabaseModule {
    @Provides
    @Singleton
    fun provideFakeBookDbRepository(): IBookDbRepository = FakeBookDbRepository()
}
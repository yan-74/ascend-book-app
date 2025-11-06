package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.repository.IBookDbRepository
import com.example.bookreadingapp.di.DatabaseModule
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [DatabaseModule::class]
)
object FakeBookDbModule {
    @Provides
    fun bindFakeBookDbRepository() : IBookDbRepository = FakeBookDbRepository()
}
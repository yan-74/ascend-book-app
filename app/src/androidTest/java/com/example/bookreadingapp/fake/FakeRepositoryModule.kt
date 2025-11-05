package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.repository.BookDbRepository
import com.example.bookreadingapp.data.repository.IBookDbRepository
import com.example.bookreadingapp.di.RepositoryModule
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

//code taken from: https://developer.android.com/training/dependency-injection/hilt-testing

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [RepositoryModule::class]
)
abstract class FakeRepositoryModule {
    @Binds
    abstract fun bindFakeRepository(
        fakeRepo: FakeBookDbRepository
    ) : IBookDbRepository
}
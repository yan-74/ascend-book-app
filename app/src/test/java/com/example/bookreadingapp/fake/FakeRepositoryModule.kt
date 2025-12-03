package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.repository.IFileRepository
import com.example.bookreadingapp.data.repository.ITTSRepository
import com.example.bookreadingapp.di.RepositoryModule
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn

//code taken from: https://developer.android.com/training/dependency-injection/hilt-testing

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    //replaces = [DatabaseModule::class, BookRepositoryModule::class]
    replaces = [RepositoryModule::class]

)
object FakeRepositoryModule {
    @Provides
    fun bindFakeFileRepository() : IFileRepository = FakeFileRepository()

    @Provides
    fun bindFakeTTSRepository() : ITTSRepository = FakeTTSRepository()
}
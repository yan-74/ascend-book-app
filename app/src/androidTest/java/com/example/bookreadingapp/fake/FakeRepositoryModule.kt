package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.repository.BookDbRepository
import com.example.bookreadingapp.data.repository.IBookDbRepository
import com.example.bookreadingapp.data.repository.IBookRepository
import com.example.bookreadingapp.di.DatabaseModule
import com.example.bookreadingapp.di.BookRepositoryModule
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
    //replaces = [DatabaseModule::class, BookRepositoryModule::class]
    replaces = [BookRepositoryModule::class]

)
object FakeRepositoryModule {
    //@Provides
    //fun bindFakeBookDbRepository() : IBookDbRepository = FakeBookDbRepository()

    @Provides
    fun bindFakeBookRepository(db: IBookDbRepository) : IBookRepository = FakeBookRepository(db)
}
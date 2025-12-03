package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.repository.FileRepository
import com.example.bookreadingapp.data.repository.IBookDbRepository
import com.example.bookreadingapp.data.repository.IBookRepository
import com.example.bookreadingapp.data.repository.IFileRepository
import com.example.bookreadingapp.data.repository.ITTSRepository
import com.example.bookreadingapp.di.BookRepositoryModule
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn

//code taken from: https://developer.android.com/training/dependency-injection/hilt-testing

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [BookRepositoryModule::class]

)
object FakeBookRepositoryModule {
    @Provides
    fun bindFakeBookRepository(db: IBookDbRepository) : IBookRepository = FakeBookRepository(db)
}
package com.example.bookreadingapp.di

import com.example.bookreadingapp.data.repository.BookRepository
import com.example.bookreadingapp.data.repository.IBookRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BookRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindBookRepository(
        repo: BookRepository
    ): IBookRepository
}
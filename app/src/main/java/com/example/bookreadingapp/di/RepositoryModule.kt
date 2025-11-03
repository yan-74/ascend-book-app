package com.example.bookreadingapp.di

import android.content.Context
import com.example.bookreadingapp.data.BookDao
import com.example.bookreadingapp.data.BookRoomDatabase
import com.example.bookreadingapp.data.ChapterDao
import com.example.bookreadingapp.data.repository.BookRepository
import com.example.bookreadingapp.data.repository.FileRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    //Provides the File Repository using context
    @Provides
    @Singleton
    fun provideFileRepository(
        @ApplicationContext context: Context
    ): FileRepository {
        return FileRepository(context)
    }
}
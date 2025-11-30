package com.example.bookreadingapp.di

import android.content.Context
import com.example.bookreadingapp.data.BookDao
import com.example.bookreadingapp.data.repository.BookDbRepository
import com.example.bookreadingapp.data.BookRoomDatabase
import com.example.bookreadingapp.data.ChapterDao
import com.example.bookreadingapp.data.repository.IBookDbRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    // Provide the Room database
    @Provides
    @Singleton
    fun provideBookRoomDatabase(
        @ApplicationContext context: Context
    ): BookRoomDatabase {
        return BookRoomDatabase.getInstance(context)
    }

    // Provide DAO (retrieved from database)
    @Provides
    fun provideBookDao(database: BookRoomDatabase): BookDao {
        return database.bookDao()
    }

    // Provide DAO (retrieved from database)
    @Provides
    fun provideChapterDao(database: BookRoomDatabase): ChapterDao {
        return database.chapterDao()
    }

    //Provides the Repository (depends on both DAOs)
    @Provides
    @Singleton
    fun provideBookRepository(
        bookDao: BookDao,
        chapterDao: ChapterDao
    ): IBookDbRepository {
        return BookDbRepository(bookDao, chapterDao)
    }
}
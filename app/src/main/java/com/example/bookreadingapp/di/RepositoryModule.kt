package com.example.bookreadingapp.di

import android.content.Context
import com.example.bookreadingapp.data.repository.BookDbRepository
import com.example.bookreadingapp.data.repository.BookRepository
import com.example.bookreadingapp.data.repository.FileRepository
import com.example.bookreadingapp.data.repository.ITTSRepository
import com.example.bookreadingapp.data.repository.TTSRepository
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

    //Provides the TTS Repository
    @Provides
    @Singleton
    fun provideTTSRepository(
        bookDbRepository: BookDbRepository,
        @ApplicationContext context: Context
    ): ITTSRepository {
        return TTSRepository(bookDbRepository, context)
    }
}
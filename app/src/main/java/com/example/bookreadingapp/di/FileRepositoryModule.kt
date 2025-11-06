package com.example.bookreadingapp.di

import android.content.Context
import com.example.bookreadingapp.data.repository.FileRepository
import com.example.bookreadingapp.data.repository.IFileRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FileRepositoryModule {

    @Provides
    @Singleton
    fun provideFileRepository(
        @ApplicationContext context: Context
    ): IFileRepository {
        return FileRepository(context)
    }
}
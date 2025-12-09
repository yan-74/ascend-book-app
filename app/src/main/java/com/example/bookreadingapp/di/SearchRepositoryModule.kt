package com.example.bookreadingapp.di

import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.repository.ISearchRepository
import com.example.bookreadingapp.data.repository.SearchRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FakeSearchRepositoryModule {

    @Provides
    @Singleton
    fun provideFakeSearchRepository(): ISearchRepository {
        return object : ISearchRepository {
            override fun updateChapters(newChapters: List<Chapter>) {
                // not needed for tests
            }

            override fun getSearchMatches(
                word: String,
                chapterIndexes: MutableList<Int>,
                charIndexes: MutableList<Int>,
                snippets: MutableList<String>
            ) {
                chapterIndexes.add(0)
                charIndexes.add(0)
                snippets.add("testing snippet")
            }
        }
    }
}
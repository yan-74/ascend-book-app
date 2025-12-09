//package com.example.bookreadingapp
//
//import com.example.bookreadingapp.data.Chapter
//import com.example.bookreadingapp.data.repository.ISearchRepository
//import dagger.Module
//import dagger.Provides
//import dagger.hilt.InstallIn
//import dagger.hilt.components.SingletonComponent
//import dagger.hilt.testing.TestInstallIn
//import javax.inject.Singleton
//
//@Module
//@TestInstallIn(
//    components = [SingletonComponent::class],
//    replaces = [com.example.bookreadingapp.di.SearchRepositoryModule::class]
//)
//object FakeSearchRepositoryModule {
//
//    @Provides
//    @Singleton
//    fun provideFakeSearchRepository(): ISearchRepository {
//        return object : ISearchRepository {
//            override fun updateChapters(newChapters: List<Chapter>) {
//                // not needed for tests
//            }
//
//            override fun getSearchMatches(
//                word: String,
//                chapterIndexes: MutableList<Int>,
//                charIndexes: MutableList<Int>,
//                snippets: MutableList<String>
//            ) {
//                chapterIndexes.add(0)
//                charIndexes.add(0)
//                snippets.add("testing snippet with $word")
//            }
//        }
//    }
//}
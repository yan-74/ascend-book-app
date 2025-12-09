//package com.example.bookreadingapp
//
//import com.example.bookreadingapp.data.Chapter
//import com.example.bookreadingapp.data.repository.ISearchRepository
//
//class FakeSearchRepository : ISearchRepository {
//    override fun updateChapters(newChapters: List<Chapter>) {
//        // no need for testing
//    }
//
//    override fun getSearchMatches(word: String, chapterIndexes: MutableList<Int>, charIndexes: MutableList<Int>, snippets: MutableList<String>) {
//        chapterIndexes.add(0)
//        charIndexes.add(0)
//        snippets.add("testing snippet")
//    }
//}
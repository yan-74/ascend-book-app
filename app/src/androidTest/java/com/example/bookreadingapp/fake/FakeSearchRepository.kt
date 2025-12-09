package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.repository.ISearchRepository
import com.example.bookreadingapp.ui.SearchViewModel

class FakeSearchRepository : ISearchRepository {
    override fun updateChapters(newChapters: List<Chapter>) {
        // no need for testing
    }

    override fun getSearchMatches(word: String, chapterIndexes: MutableList<Int>, charIndexes: MutableList<Int>, snippets: MutableList<String>) {
        chapterIndexes.add(0)
        charIndexes.add(0)
        snippets.add("testing snippet")
    }
}

/*class FakeSearchViewModel : SearchViewModel(FakeSearchRepository()) {
    override fun setChapters(chapters: List<Chapter>) {
        // Do nothing or just store locally
    }
}*/

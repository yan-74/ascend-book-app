package com.example.bookreadingapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.repository.ISearchRepository
import com.example.bookreadingapp.data.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
open class SearchViewModel @Inject constructor(private val repository: ISearchRepository) : ViewModel() {
    var chapterIndexes by mutableStateOf(listOf<Int>())
        internal set
    var charIndexes by mutableStateOf(listOf<Int>())
        internal set
    var snippets by mutableStateOf(listOf<String>())
        internal set
    var word by mutableStateOf("")


    fun setChapters(chapters: List<Chapter>) {
        repository.updateChapters(chapters)
    }

    fun searchForWord(searchedWord: String) {
        word = searchedWord
        val newChapterIndexes = mutableListOf<Int>()
        val newCharIndexes = mutableListOf<Int>()
        val newSnippets = mutableListOf<String>()

        repository.getSearchMatches(word, newChapterIndexes, newCharIndexes, newSnippets)

        chapterIndexes = newChapterIndexes
        charIndexes = newCharIndexes
        snippets = newSnippets
    }

    fun onSnippetClick(index: Int, bookViewModel: BookViewModel) {
        val chapterIndex = chapterIndexes[index]
        val scrollY = charIndexes[index]

        bookViewModel.currentChapterIndex = chapterIndex
        bookViewModel.searchScrollY = scrollY
        bookViewModel.searchedWord = word
    }
}
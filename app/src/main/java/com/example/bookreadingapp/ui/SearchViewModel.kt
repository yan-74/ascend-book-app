package com.example.bookreadingapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.bookreadingapp.data.repository.SearchRepository

class SearchViewModel (private val repository: SearchRepository) : ViewModel() {
    var chapterIndexes by mutableStateOf(listOf<Int>())
        private set
    var charIndexes by mutableStateOf(listOf<Int>())
        private set
    var snippets by mutableStateOf(listOf<String>())
        private set
    var word by mutableStateOf("")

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
}
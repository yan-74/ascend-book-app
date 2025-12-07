package com.example.bookreadingapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class SearchViewModel (private val chapters: List<String>) : ViewModel() {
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

        chapters.forEachIndexed { index, text ->
            searchChapter(index, text, word, newChapterIndexes, newCharIndexes, newSnippets)
        }
        chapterIndexes = newChapterIndexes
        charIndexes = newCharIndexes
        snippets = newSnippets
    }

    fun searchChapter(index: Int, text: String, word: String, chapters: MutableList<Int>, chars: MutableList<Int>, snippets: MutableList<String>) {
        var startIndex = 0
        while (true) {
            // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.text/index-of.html
            val wordPosition = text.indexOf(word, startIndex, ignoreCase = true)
            if (wordPosition == -1) {
                break // to avoid crash since indexOf returns -1 if nothing found
            }

            // gets 60 chars before and 140 chars after the searched word without going out of bounds
            var snippetStart = wordPosition - 60
            if (snippetStart < 0) {
                snippetStart = 0  // in case the match is near the start
            }
            var snippetEnd = wordPosition + word.length + 140
            if (snippetEnd > text.length) {
                snippetEnd = text.length // in case the match is near the end
            }

            // gets the snippet with the right amount of chars
            val snippet = text.substring(snippetStart, snippetEnd)

            chapters.add(index)
            chars.add(wordPosition)
            snippets.add(snippet)

            startIndex = wordPosition + word.length // to move past an already found match !
        }
    }
}
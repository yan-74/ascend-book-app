package com.example.bookreadingapp.data.repository

import javax.inject.Inject
import com.example.bookreadingapp.data.Chapter
import java.io.File

interface ISearchRepository {
    fun updateChapters(newChapters: List<Chapter>)
    fun getSearchMatches(word: String, chapterIndexes: MutableList<Int>, charIndexes: MutableList<Int>, snippets: MutableList<String>)
}

class SearchRepository @Inject constructor() : ISearchRepository {

    private var chapters: List<Chapter> = emptyList()

    override fun updateChapters(newChapters: List<Chapter>) {
        chapters = newChapters
    }

    override fun getSearchMatches(word: String, chapterIndexes: MutableList<Int>, charIndexes: MutableList<Int>, snippets: MutableList<String>) {
        chapters.forEachIndexed { index, chapter ->
            val text = try {
                File(chapter.chapterTextPath).readText(Charsets.UTF_8)
            } catch (e: Exception) {
                ""  // in case theres nothing
            }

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

                chapterIndexes.add(index)
                charIndexes.add(wordPosition)
                snippets.add(snippet)

                startIndex = wordPosition + word.length // to move past an already found match !
            }
        }
    }
}
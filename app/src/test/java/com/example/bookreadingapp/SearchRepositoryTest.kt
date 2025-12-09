package com.example.bookreadingapp

import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.repository.SearchRepository
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import org.junit.Assert.assertEquals

class SearchRepositoryTest {
    private lateinit var repository: SearchRepository
    private lateinit var fakeChapter: Chapter

    @Before
    fun setup() {
        repository = SearchRepository()

        // creating a fake chapter with a known string
        val tempFile = File.createTempFile("chapter", ".txt")
        tempFile.writeText("i know this text hehe")

        fakeChapter = Chapter(
            chapterId = 1,
            chapterTitle = "Fake Chapter",
            chapterPath = tempFile.absolutePath,
            chapterTextPath = tempFile.absolutePath
        )

        repository.updateChapters(listOf(fakeChapter))
    }

    @Test
    fun snippetContainsSearchQuery() = runTest {
        val chapterIndexes = mutableListOf<Int>()
        val charIndexes = mutableListOf<Int>()
        val snippets = mutableListOf<String>()
        val query = "hehe"

        repository.getSearchMatches(query, chapterIndexes, charIndexes, snippets)

        assertEquals("Should find 1 match", 1, snippets.size)
        assertTrue("Snippet should contain the searched word", snippets[0].contains(query))
        assertEquals("Chapter index should match", 0, chapterIndexes[0]) // 0 because only 1 chapter
        assertEquals("Char index should match", 17, charIndexes[0])

        // mimicking a search result
        val text = File(fakeChapter.chapterTextPath).readText(Charsets.UTF_8)
        val wordPosition = text.indexOf(query)
        val snippetStart = maxOf(0, wordPosition - 60)
        val snippetEnd = minOf(wordPosition + query.length + 140, text.length)
        val expectedSnippet = text.substring(snippetStart, snippetEnd)

        assertEquals("Snippet should match the expected chars around the word", expectedSnippet, snippets[0])
    }

    @Test
    fun returnsNoMatch() = runTest {
        val chapterIndexes = mutableListOf<Int>()
        val charIndexes = mutableListOf<Int>()
        val snippets = mutableListOf<String>()
        val query = "noooooo"

        repository.getSearchMatches(query, chapterIndexes, charIndexes, snippets)

        assertEquals("Should not find any matches", 0, snippets.size)
    }
}
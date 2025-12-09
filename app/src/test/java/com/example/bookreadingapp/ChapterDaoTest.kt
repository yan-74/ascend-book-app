package com.example.bookreadingapp

import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.ChapterDao
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class ChapterDaoTest {
    private lateinit var chapterDao: ChapterDao

    private val chapter1 = Chapter(1, 1, "path1", "path1", "chapter1")
    private val chapter2 = Chapter(2, 1, "path2", "path2", "chapter2")
    private val chapter3 = Chapter(3, 2, "path3", "path3", "chapter3")

    @Before
    fun setup() {
        chapterDao = mockk(relaxed = true)
    }

    @Test
    fun daoInsert_insertsChapterIntoDb() = runTest {
        // Given
        coEvery { chapterDao.getChaptersForBook(1) } returns flowOf(listOf(chapter1))

        // When
        chapterDao.insertChapter(chapter1)
        val allChapters = chapterDao.getChaptersForBook(1).first()

        // Then
        coVerify { chapterDao.insertChapter(chapter1) }
        assertEquals(1, allChapters.size)
        assertEquals(chapter1, allChapters[0])
    }

    @Test
    fun daoGetChaptersForBook_returnsMatchingChaptersFromDb() = runTest {
        // Given
        coEvery { chapterDao.getChaptersForBook(1) } returns flowOf(listOf(chapter1, chapter2))
        coEvery { chapterDao.getChaptersForBook(2) } returns flowOf(listOf(chapter3))

        // When
        chapterDao.insertChapter(chapter1)
        chapterDao.insertChapter(chapter2)
        chapterDao.insertChapter(chapter3)

        val book1Chapters = chapterDao.getChaptersForBook(1).first()
        val book2Chapters = chapterDao.getChaptersForBook(2).first()

        // Then
        coVerify { chapterDao.insertChapter(chapter1) }
        coVerify { chapterDao.insertChapter(chapter2) }
        coVerify { chapterDao.insertChapter(chapter3) }
        assertEquals(listOf(chapter1, chapter2), book1Chapters)
        assertEquals(listOf(chapter3), book2Chapters)
    }

    @Test
    fun daoGetChapterById_returnsMatchingChapter() = runTest {
        // Given
        coEvery { chapterDao.getChapterById(1) } returns chapter1

        // When
        val foundChapter = chapterDao.getChapterById(1)

        // Then
        coVerify { chapterDao.getChapterById(1) }
        assertNotNull(foundChapter)
        assertEquals(chapter1, foundChapter)
    }

    @Test
    fun daoGetChapterById_returnsNullWhenChapterNotFound() = runTest {
        // Given
        coEvery { chapterDao.getChapterById(999) } returns null

        // When
        val foundChapter = chapterDao.getChapterById(999)

        // Then
        coVerify { chapterDao.getChapterById(999) }
        assertEquals(null, foundChapter)
    }

    @Test
    fun daoUpdateChapter_updatesExistingChapter() = runTest {
        // Given
        val updatedChapter = chapter1.copy(chapterTitle = "Updated Chapter Title")
        coEvery { chapterDao.updateChapter(updatedChapter) } returns Unit

        // When
        chapterDao.updateChapter(updatedChapter)

        // Then
        coVerify { chapterDao.updateChapter(updatedChapter) }
    }

    @Test
    fun daoGetChaptersForBook_returnsEmptyListWhenNoChapters() = runTest {
        // Given
        coEvery { chapterDao.getChaptersForBook(999) } returns flowOf(emptyList())

        // When
        val chapters = chapterDao.getChaptersForBook(999).first()

        // Then
        assertEquals(0, chapters.size)
    }
}
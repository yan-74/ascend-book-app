package com.example.bookreadingapp

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.BookRoomDatabase
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.ChapterDao
import io.mockk.mockk
import io.mockk.every
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.IOException
import java.util.Date

//code taken from: https://developer.android.com/codelabs/basic-android-kotlin-compose-update-data-room#4

//@RunWith(AndroidJUnit4::class)
class ChapterDaoTest {
    private lateinit var chapterDao: ChapterDao
    private lateinit var bookRoomDatabase: BookRoomDatabase

    private val book1 = Book(1, "title1", "author1", "url1", null, Date(), "path1")
    private val book2 = Book(2, "title2", "author2", "url2", null, Date(), "path2")

    private val chapter1 = Chapter(1, 1, "path1", "path1", "chapter1")
    private val chapter2 = Chapter(2, 1, "path2", "path2", "chapter2")
    private val chapter3 = Chapter(3, 2, "path3", "path3", "chapter3")

    @Before
    fun createDb(){
        val context = mockk<Context>(relaxed = true)

        // Ensure Room gets a real file path instead of null
        every { context.getDatabasePath(any()) } returns File("test-db")
        //in-memory database deletes information stored in it after the process is killed, not persisted on disk
        bookRoomDatabase = Room.inMemoryDatabaseBuilder(context, BookRoomDatabase::class.java)
            //running Dao queries in main thread for testing
            .allowMainThreadQueries()
            .build()
        chapterDao = bookRoomDatabase.chapterDao()

        //insert books into db first with runBlocking
        runBlocking {
            bookRoomDatabase.bookDao().insertBook(book1)
            bookRoomDatabase.bookDao().insertBook(book2)
        }
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        bookRoomDatabase.close()
    }

    @Test
    @Throws(Exception::class)
    fun daoInsert_insertsChapterIntoDb() = runBlocking {
        chapterDao.insertChapter(chapter1)
        val allChapters = chapterDao.getChaptersForBook(book1.id).first()
        //check one chapter in db
        assertEquals(allChapters.size, 1)
        //check chapters of book1
        assertEquals(allChapters[0], chapter1)
    }

    @Test
    @Throws(Exception::class)
    fun daoGetChaptersForBook_returnsMatchingChaptersFromDb() = runBlocking {
        chapterDao.insertChapter(chapter1)
        chapterDao.insertChapter(chapter2)
        chapterDao.insertChapter(chapter3)

        val book1Chapters = chapterDao.getChaptersForBook(book1.id).first()
        val book2Chapters = chapterDao.getChaptersForBook(book2.id).first()

        //check lists are equal to chapters for each book
        assertEquals(listOf(chapter1, chapter2), book1Chapters)
        assertEquals(listOf(chapter3), book2Chapters)
    }
}
package com.example.bookreadingapp

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.BookDao
import com.example.bookreadingapp.data.BookRoomDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.util.Date

//code taken from: https://developer.android.com/codelabs/basic-android-kotlin-compose-update-data-room#4

@RunWith(AndroidJUnit4::class)
class BookDaoTest {
    private lateinit var bookDao: BookDao
    private lateinit var bookRoomDatabase: BookRoomDatabase
    private val book1 = Book(1, "title1", "author1", "url1", null, Date(), "path1")
    private val book2 = Book(2, "title2", "author2", "url2", null, Date(), "path2")

    @Before
    fun createDb(){
        val context: Context = ApplicationProvider.getApplicationContext()
        //in-memory database deletes information stored in it after the process is killed, not persisted on disk
        bookRoomDatabase = Room.inMemoryDatabaseBuilder(context, BookRoomDatabase::class.java)
            //running Dao queries in main thread for testing
            .allowMainThreadQueries()
            .build()
        bookDao = bookRoomDatabase.bookDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        bookRoomDatabase.close()
    }

    @Test
    @Throws(Exception::class)
    fun daoInsert_insertsBookIntoDb() = runBlocking {
        addOneBookToDb()
        val allBooks = bookDao.getAllBooks().first()
        assertEquals(allBooks[0], book1)
    }

    @Test
    @Throws(Exception::class)
    fun daoGetAllBooks_returnsAllBooksFromDb() = runBlocking {
        addTwoBooksToDb()
        val allBooks = bookDao.getAllBooks().first()
        assertEquals(allBooks[0], book1)
        assertEquals(allBooks[1], book2)
    }

    @Test
    @Throws(Exception::class)
    fun daoFindBook_findsBookWhereBookNameFromDb() = runBlocking {
        addTwoBooksToDb()
        val foundBook = bookDao.findBook("title2")
        assertEquals(foundBook, book2)
    }

    private suspend fun addOneBookToDb(){
        bookDao.insertBook(book1)
    }

    private suspend fun addTwoBooksToDb(){
        bookDao.insertBook(book1)
        bookDao.insertBook(book2)
    }
}
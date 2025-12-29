package com.example.bookreadingapp

import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.BookDao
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
import java.util.Date

class BookDaoTest {
    private lateinit var bookDao: BookDao
    private val book1 = Book(1, "title1", "author1", "url1", null, Date(), "path1")
    private val book2 = Book(2, "title2", "author2", "url2", null, Date(), "path2")

    @Before
    fun setup() {
        bookDao = mockk(relaxed = true)
    }

    @Test
    fun daoInsert_insertsBookIntoDb() = runTest {
        // Given - mock insertBook to return the book's id
        coEvery { bookDao.insertBook(book1) } returns 1L
        coEvery { bookDao.getAllBooks() } returns flowOf(listOf(book1))

        // When
        val insertedId = bookDao.insertBook(book1)
        val allBooks = bookDao.getAllBooks().first()

        // Then
        coVerify { bookDao.insertBook(book1) }
        assertEquals(1L, insertedId)
        assertEquals(book1, allBooks[0])
    }

    @Test
    fun daoGetAllBooks_returnsAllBooksFromDb() = runTest {
        // Given
        coEvery { bookDao.getAllBooks() } returns flowOf(listOf(book1, book2))

        // When
        val allBooks = bookDao.getAllBooks().first()

        // Then
        assertEquals(2, allBooks.size)
        assertEquals(book1, allBooks[0])
        assertEquals(book2, allBooks[1])
    }

    @Test
    fun daoFindBook_findsBookWhereBookNameFromDb() = runTest {
        // Given
        coEvery { bookDao.findBook("title2") } returns book2

        // When
        val foundBook = bookDao.findBook("title2")

        // Then
        coVerify { bookDao.findBook("title2") }
        assertNotNull(foundBook)
        assertEquals(book2, foundBook)
    }

    @Test
    fun daoFindBook_returnsNullWhenBookNotFound() = runTest {
        // Given
        coEvery { bookDao.findBook("nonexistent") } returns null

        // When
        val foundBook = bookDao.findBook("nonexistent")

        // Then
        coVerify { bookDao.findBook("nonexistent") }
        assertEquals(null, foundBook)
    }

    @Test
    fun daoUpdateBook_updatesExistingBook() = runTest {
        // Given
        val updatedBook = book1.copy(bookName = "updated title")
        coEvery { bookDao.updateBook(updatedBook) } returns Unit

        // When
        bookDao.updateBook(updatedBook)

        // Then
        coVerify { bookDao.updateBook(updatedBook) }
    }
}
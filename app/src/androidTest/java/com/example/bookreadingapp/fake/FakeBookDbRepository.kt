package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.repository.IBookDbRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

class FakeBookDbRepository : IBookDbRepository {
    // this updates now! it was always an old list before.
    private val books = mutableListOf(
        Book(id = 1, bookName = "test1", authorName = "Author1", url = "", lastAccessed = null, bookCoverPath = ""),
        Book(id = 2, bookName = "test2", authorName = "Author2", url = "", lastAccessed = null, bookCoverPath = "")
    )
    // IDEM
    private val chapters = mutableListOf(
        Chapter(chapterId = 1, bookId = 1, chapterPath = "", chapterTitle = "title1"),
        Chapter(chapterId = 2, bookId = 1, chapterPath = "", chapterTitle = "title2")
    )

    var shouldReturnDuplicateBook = false
    var insertedBooks = mutableListOf<Book>()
    var insertedChapters = mutableListOf<Chapter>()
    private var nextBookId = 3L

    private val _booksFlow = MutableStateFlow(books)
    override val allBooks: StateFlow<List<Book>> = _booksFlow

    override suspend fun getChapter(chapterId: Int): Chapter? {
        return chapters.find { it.chapterId == chapterId }
    }

    override fun getAllChapters(bookId: Int): Flow<List<Chapter>> {
        return flowOf(chapters.filter { it.bookId == bookId })
    }

    override suspend fun insertBook(newBook: Book): Long {
        return if (shouldReturnDuplicateBook) {
            -1L // Simulate duplicate book
        } else {
            insertedBooks.add(newBook)
            nextBookId++
        }
    }

    override suspend fun insertChapter(newChapter: Chapter) {
        insertedChapters.add(newChapter)
        chapters.add(newChapter)
    }

    override suspend fun findBook(bookName: String): Book? {
        return books.firstOrNull { it.bookName == bookName }
    }

    override suspend fun updateBook(book: Book) {
        val index = books.indexOfFirst { it.id == book.id }
        if (index != -1) {
            books[index] = book
        }
    }

    override suspend fun updateChapter(chapter: Chapter) {
        val index = chapters.indexOfFirst { it.chapterId == chapter.chapterId }
        if (index != -1) {
            chapters[index] = chapter
        }
    }
}
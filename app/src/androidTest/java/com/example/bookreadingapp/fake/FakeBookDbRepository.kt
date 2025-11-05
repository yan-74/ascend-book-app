package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.repository.IBookDbRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class FakeBookDbRepository @Inject constructor() : IBookDbRepository {
    private val fakeBooks = listOf(
        Book(id = 1, bookName = "test1", authorName = "Author1", url = "", lastAccessed = null, bookCoverPath = ""),
        Book(id = 2, bookName = "test2", authorName = "Author2", url = "", lastAccessed = null, bookCoverPath = "")
    )

    private val fakeChapters = listOf(
        Chapter(chapterId = 1, bookId = 1, chapterPath = "", chapterTitle = "title1"),
        Chapter(chapterId = 2, bookId = 1, chapterPath = "", chapterTitle = "title2")
    )

    override val allBooks: Flow<List<Book>> = flowOf(fakeBooks)
    override fun getAllChapters(bookId: Int): Flow<List<Chapter>> {
        return flowOf(fakeChapters.filter { it.bookId == bookId })
    }

    override suspend fun insertBook(newBook: Book): Long = 0L
    override suspend fun insertChapter(newChapter: Chapter) {}
    override suspend fun findBook(bookName: String): Book? = fakeBooks.firstOrNull()
}
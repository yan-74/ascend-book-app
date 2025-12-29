package com.example.bookreadingapp.data.repository
import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.BookDao
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.ChapterDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface IBookDbRepository{
    val allBooks: Flow<List<Book>>
    fun getAllChapters(bookId: Int): Flow<List<Chapter>>
    suspend fun getChapter(chapterId: Int): Chapter?
    suspend fun insertBook(newBook: Book): Long
    suspend fun insertChapter(newChapter: Chapter)
    suspend fun findBook(bookName: String): Book?
    suspend fun updateBook(book: Book)
    suspend fun updateChapter(chapter: Chapter)
}

class BookDbRepository @Inject constructor(
    private val bookDao: BookDao,
    private val chapterDao: ChapterDao
) : IBookDbRepository {
    override val allBooks: Flow<List<Book>> = bookDao.getAllBooks()

    override fun getAllChapters(bookId: Int): Flow<List<Chapter>>{
        return chapterDao.getChaptersForBook(bookId)
    }

    override suspend fun getChapter(chapterId: Int): Chapter?{
        return chapterDao.getChapterById(chapterId)
    }

    override suspend fun insertBook(newBook: Book): Long{
        return bookDao.insertBook(newBook)
    }

    override suspend fun insertChapter(newChapter: Chapter) {
        return chapterDao.insertChapter(newChapter)
    }

    override suspend fun findBook(bookName: String): Book? {
        return bookDao.findBook(bookName)
    }

    override suspend fun updateBook(book: Book) {
        return bookDao.updateBook(book)
    }

    override suspend fun updateChapter(chapter: Chapter) {
        return chapterDao.updateChapter(chapter)
    }
}
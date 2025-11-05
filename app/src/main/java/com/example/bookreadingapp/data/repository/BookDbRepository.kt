package com.example.bookreadingapp.data.repository
import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.BookDao
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.ChapterDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BookDbRepository @Inject constructor(
    private val bookDao: BookDao,
    private val chapterDao: ChapterDao
){
    val allBooks: Flow<List<Book>> = bookDao.getAllBooks()

    fun getAllChapters(bookId: Int): Flow<List<Chapter>>{
        return chapterDao.getChaptersForBook(bookId)
    }

    suspend fun insertBook(newBook: Book): Long{
        return bookDao.insertBook(newBook)
    }

    suspend fun insertChapter(newChapter: Chapter) {
        chapterDao.insertChapter(newChapter)
    }

    suspend fun findBook(bookName: String): Book? {
        return bookDao.findBook(bookName)
    }
}
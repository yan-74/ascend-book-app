package com.example.bookreadingapp.data
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BookRepository @Inject constructor(
    private val bookDao: BookDao,
    private val chapterDao: ChapterDao
){
    val allBooks: Flow<List<Book>> = bookDao.getAllBooks()

    fun getAllChapters(bookId: Int): Flow<List<Chapter>>{
        return chapterDao.getChaptersForBook(bookId)
    }

    suspend fun insertBook(newBook: Book){
        bookDao.insertBook(newBook)
    }

    suspend fun insertChapter(newChapter: Chapter){
        chapterDao.insertChapter(newChapter)
    }
}
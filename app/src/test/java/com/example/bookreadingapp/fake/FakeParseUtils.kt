package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.ParsedBook
import com.example.bookreadingapp.data.repository.IFileRepository
import com.example.bookreadingapp.data.utils.IParseUtils
import java.io.File

class FakeParseUtils : IParseUtils {
    // Returns hard coded mock book
    override fun parseFile(repo: IFileRepository, filePath: File, url: String): ParsedBook {
        val bookName = url.substringAfterLast("/").substringBefore("-h.zip")

        val book = Book(
            bookName = bookName,
            authorName = "Test Author",
            url = url,
            lastAccessed = null,
            bookCoverPath = "/fake/path/cover.jpg"
        )

        val chapters = listOf(
            Chapter(
                bookId = 0,
                chapterPath = "/fake/path/chapter1.html",
                chapterTitle = "Chapter 1"
            ),
            Chapter(
                bookId = 0,
                chapterPath = "/fake/path/chapter2.html",
                chapterTitle = "Chapter 2"
            )
        )

        return ParsedBook(book, chapters)
    }
}
package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.repository.IBookDbRepository
import com.example.bookreadingapp.data.repository.IBookRepository
import javax.inject.Inject

class FakeBookRepository @Inject constructor(
    private val dbRepo: IBookDbRepository
) : IBookRepository{
    override suspend fun downloadAndSaveBook(url: String, showProgress: (String) -> Unit) {
        //insert fake book so viewmodel doesnt complain
        dbRepo.insertBook(Book(id = 2, bookName = "downloaded_book", authorName = "author", lastAccessed = null, bookCoverPath = ""))
    }
}
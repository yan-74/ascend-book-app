package com.example.bookreadingapp.ui


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.bookreadingapp.R

data class BookItem(
    val title: String,
    val bookCover: String,
    val chapters: List<String>
)

class BookViewModel : ViewModel() {
    var currentBook by mutableStateOf<BookItem?>(null)
    var currentChapterIndex by mutableIntStateOf(0)

    fun changeCurrentBook(book: BookItem, startChapter: Int = 0) {
        currentBook = book
        currentChapterIndex = startChapter
    }

    var itemName by  mutableStateOf("")
    val onItemNameChange = { text: String -> itemName = text }
}
package com.example.bookreadingapp.ui


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.bookreadingapp.R

data class BookItem(
    val title: String,
    val imageResourceId: Int,
    val chapters: List<String>
)

class BookViewModel : ViewModel() {
    val chapterText = listOf("Lorem ipsum dolor sit amet,", "consectetur adipiscing elit,", "sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.")

    val book1 = BookItem("Book1", R.drawable.title, chapterText)
    val book2 = BookItem("Book2", R.drawable.title, chapterText)
    val book3 = BookItem("Book3", R.drawable.title, chapterText)

    val bookList = listOf(book1, book2, book3)
    var currentBook by mutableStateOf(BookItem("Book0", R.drawable.title, chapterText))

    fun changeCurrentBook(book: BookItem){
        currentBook = book
    }

    var itemName by  mutableStateOf("")
    val onItemNameChange = { text: String -> itemName = text }
}
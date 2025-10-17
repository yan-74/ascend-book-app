package com.example.bookreadingapp.ui


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.bookreadingapp.R
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.logging.Logger
import javax.inject.Inject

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
    var currentChapterIndex by mutableIntStateOf(0)

    fun changeCurrentBook(book: BookItem, startChapter: Int = 0) {
        currentBook = book
        currentChapterIndex = startChapter
    }

    var itemName by  mutableStateOf("")
    val onItemNameChange = { text: String -> itemName = text }
}
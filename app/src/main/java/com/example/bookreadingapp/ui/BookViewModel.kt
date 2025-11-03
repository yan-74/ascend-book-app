package com.example.bookreadingapp.ui


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookreadingapp.R
import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/*data class BookItem(
    val title: String,
    val bookCover: String,
    val chapters: List<String>
)*/

@HiltViewModel
class BookViewModel @Inject constructor(
    private val repository: BookRepository
): ViewModel() {
    //expose latest list of all books
    private val _allBooks = MutableStateFlow<List<Book>>(emptyList())
    val allBooks: StateFlow<List<Book>> = _allBooks.asStateFlow()

    //expose search results for list of chapters
    private val _searchChapters = MutableStateFlow<List<Chapter>>(emptyList())
    val searchChapters: StateFlow<List<Chapter>> = _searchChapters

    var currentBook by mutableStateOf<Book?>(null)
        private set

    init{
        // Collect all products continuously so UI always updates
        viewModelScope.launch {
            repository.allBooks.collect { books ->
                _allBooks.value = books
            }
        }
    }

    fun getChaptersForBook(bookId: Int) = viewModelScope.launch {
        repository.getAllChapters(bookId).collect { chapters ->
            _searchChapters.value = chapters
        }
    }

    fun selectBook(book: Book) {
        currentBook = book
    }

    fun insertBook(book: Book) = viewModelScope.launch {
        repository.insertBook(book)
    }
}
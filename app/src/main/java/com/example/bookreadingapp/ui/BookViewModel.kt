package com.example.bookreadingapp.ui


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.bookreadingapp.R
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.logging.Logger
import javax.inject.Inject
import androidx.lifecycle.viewModelScope
import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.repository.BookDbRepository
import com.example.bookreadingapp.data.repository.IBookDbRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/*data class BookItem(
    val title: String,
    val author: String,
    val url: String,
    var LastAccessed: Date,
    val bookCover: String,
    val chapterTitles: List<String>,
    val chapters: List<String>
)*/

@HiltViewModel
class BookViewModel @Inject constructor(
    private val repository: IBookDbRepository
): ViewModel() {
    //expose latest list of all books
    private val _allBooks = MutableStateFlow<List<Book>>(emptyList())
    val allBooks: StateFlow<List<Book>> = _allBooks.asStateFlow()

    //expose search results for list of chapters
    private val _searchChapters = MutableStateFlow<List<Chapter>>(emptyList())
    val searchChapters: StateFlow<List<Chapter>> = _searchChapters

    var currentBook by mutableStateOf<Book?>(null)
        private set

    var input by mutableStateOf("")
        private set

    var currentChapterIndex by mutableIntStateOf(0)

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

    fun onInputChange(newValue: String) {
        input = newValue
    }
}
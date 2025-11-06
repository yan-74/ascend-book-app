package com.example.bookreadingapp.ui


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.repository.BookDbRepository
import com.example.bookreadingapp.data.repository.BookRepository
import com.example.bookreadingapp.data.repository.IBookDbRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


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

    private var lastScrolledChapterIndex = 0
    private val _chapterScrollPositions = mutableMapOf<String, Int>()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init{
        // Collect all products continuously so UI always updates
        viewModelScope.launch {
            repository.allBooks.collect { books ->
                _allBooks.value = books
                if (books.size > 3) {
                    _isLoading.value = false
                }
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
        currentChapterIndex = 0
        _searchChapters.value = emptyList()
        viewModelScope.launch {
            repository.getAllChapters(book.id).collect { chapters ->
                _searchChapters.value = chapters
            }
            // changes lastAccessed to current date when a book is selected
            val updatedBook = book.copy(lastAccessed = java.util.Date())
            repository.updateBook(updatedBook) // update in db to reflect the change !
        }
    }

    fun insertBook(book: Book) = viewModelScope.launch {
        repository.insertBook(book)
    }

    fun onInputChange(newValue: String) {
        input = newValue
    }

    fun getChapterScroll(chapterPath: String): Int {
        return _chapterScrollPositions[chapterPath] ?: 0
    }

    fun saveChapterScroll(chapterPath: String, scroll: Int) {
        _chapterScrollPositions[chapterPath] = scroll
    }

    fun selectChapter(index: Int) {
        currentChapterIndex = index
    }

    fun saveScrolledChapter(index: Int) {
        lastScrolledChapterIndex = index
    }

    fun getLastScrolledChapter(): Int {
        return lastScrolledChapterIndex
    }
}
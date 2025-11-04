package com.example.bookreadingapp.ui

import android.util.Log
import androidx.compose.ui.util.unpackInt1
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookreadingapp.data.repository.FileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.File
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val repository: FileRepository
) : ViewModel() {

    // Using StateFlow instead of LiveData
    private val _directoryContents = MutableStateFlow<List<String>>(emptyList())
    val directoryContents: StateFlow<List<String>> = _directoryContents

    //this books list is temporary, should be saved in db
    private val _books = MutableStateFlow<List<BookItem>>(emptyList())
    val books: StateFlow<List<BookItem>> = _books

    // Function to set up file download
    fun setupDownload(url: String) {
        viewModelScope.launch(Dispatchers.IO) {
            //change download state to loading
            val book = repository.downloadAndSaveBook(url);
            _books.value = _books.value + book!!

            //change download state to success or error
        }
    }
}

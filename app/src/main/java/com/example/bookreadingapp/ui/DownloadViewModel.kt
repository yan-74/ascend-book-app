package com.example.bookreadingapp.ui

import android.util.Log
import androidx.compose.ui.util.unpackInt1
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookreadingapp.data.repository.BookRepository
import com.example.bookreadingapp.data.utils.ParseUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.File

class DownloadViewModel(private val repository: BookRepository) : ViewModel() {
    //add enum like things that track download state. ie:
    //private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    //val downloadState = _downloadState.asStateFlow()

    // Function to set up file download
    fun setupDownload(url: String) {
        viewModelScope.launch(Dispatchers.IO) {
            //change download state to loading
            val book = repository.downloadAndSaveBook(url);
            //change download state to success or error
        }
    }
}

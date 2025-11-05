package com.example.bookreadingapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookreadingapp.data.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val repository: BookRepository
) : ViewModel() {

    //add enum like things that track download state. ie:
    //private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    //val downloadState = _downloadState.asStateFlow()

    private val _progressMessage = MutableStateFlow("")
    var progressMessage: StateFlow<String> = _progressMessage.asStateFlow()

    var isDownloading = mutableStateOf(false)
        private set

    // Function to set up file download
    fun setupDownload(url: String) {
        viewModelScope.launch(Dispatchers.IO) {
            //change download state to loading
            isDownloading.value = true
            repository.downloadAndSaveBook(url) { message ->
                _progressMessage.value = message // update state with progress
            }
            //change download state to success or error
            isDownloading.value = false
        }
    }
}

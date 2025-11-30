package com.example.bookreadingapp.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookreadingapp.data.repository.IBookRepository
import com.example.bookreadingapp.di.IoDispatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val repository: IBookRepository,
    // so you can inject a dispatcher during tests
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    var progressMessage = mutableStateOf("")
        private set

    var isDownloading = mutableStateOf(false)
        private set

    fun setupDownload(url: String) {
        viewModelScope.launch(ioDispatcher) {
            isDownloading.value = true
            repository.downloadAndSaveBook(url) { message ->
                progressMessage.value = message
            }
            isDownloading.value = false
        }
    }
}
package com.example.bookreadingapp.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookreadingapp.data.repository.FileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DownloadViewModel(private val repository: FileRepository) : ViewModel() {


    // Using StateFlow instead of LiveData
    private val _directoryContents = MutableStateFlow<List<String>>(emptyList())
    val directoryContents: StateFlow<List<String>> = _directoryContents

    // Function to set up file download
    fun setupDownload(url: String) {
        viewModelScope.launch(Dispatchers.IO) {
            //get clean book name
            val bookName = url.substringAfterLast("/").substringBefore("-h.zip")
            val directoryName = "DownloadedFiles/$bookName"
            val fileName = "$bookName.zip"

            val file = repository.createFile(directoryName, fileName)

            if (repository.downloadFile(url, file)) {
                //ADD UNZIP FILE CODE HERE
                updateDirectoryContents(directoryName)
                Log.d("DownloadViewModel", "Downloaded $bookName")
            } else {
                Log.e("DownloadViewModel", "Failed to download file")
            }
        }
    }

    private fun updateDirectoryContents(directoryName: String) {
        val contents = repository.listDirectoryContents(directoryName)
        _directoryContents.value = contents
    }

    fun confirmDeletion(directoryName: String) {
        repository.deleteDirectoryContents(directoryName)
        updateDirectoryContents(directoryName)
    }
}

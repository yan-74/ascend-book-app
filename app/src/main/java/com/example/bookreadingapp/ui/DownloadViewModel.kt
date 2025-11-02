package com.example.bookreadingapp.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookreadingapp.data.repository.FileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.File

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

            //create file for that book
            val file = repository.createFile(directoryName, fileName)

            //download book into that file
            if (repository.downloadFile(url, file)) {
                Log.d("DownloadViewModel", "Downloaded $bookName to ${file.absolutePath}")

                //unzip into same folder with zip file
                val unzipFolder = file.parentFile
                if(repository.unzipFile(file, unzipFolder)){
                    Log.d("DownloadViewModel", "Unzipped ${file.name} to ${unzipFolder.absolutePath}")
                    updateDirectoryContents(directoryName)

                    val coverImage = getBookCover(unzipFolder)
                } else {
                    Log.e("DownloadViewModel", "Failed to unzip ${file.name}")
                }
            } else {
                Log.e("DownloadViewModel", "Failed to download ${file.name}")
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


    // to find book cover
    private fun getBookCover(directory: File): File? {
        val bookCover = repository.findBookCover(directory)
        if (bookCover != null) {
            Log.d("DownloadViewModel", "Found book cover: ${bookCover.absolutePath}")
        } else {
            Log.d("DownloadViewModel", "No book cover found in ${directory.absolutePath}")
        }
        return bookCover
    }
}

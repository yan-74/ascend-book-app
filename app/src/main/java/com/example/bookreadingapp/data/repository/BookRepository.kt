package com.example.bookreadingapp.data.repository

import android.util.Log
import com.example.bookreadingapp.data.utils.ParseUtils
import com.example.bookreadingapp.ui.BookItem

class BookRepository(
    private val fileRepo: FileRepository,
    private val parser: ParseUtils,
    //take in database
) {

    fun downloadAndSaveBook(url: String): BookItem? {
        val bookName = url.substringAfterLast("/").substringBefore("-h.zip")
        val directoryName = "DownloadedFiles/$bookName"
        val fileName = "$bookName.zip"

        val file = fileRepo.createFile(directoryName, fileName)
        if (!fileRepo.downloadFile(url, file)) {
            Log.e("BookRepository", "Failed to download ${file.name}")
            return null;
        }
        Log.d("BookRepository", "Downloaded $bookName to ${file.absolutePath}");

        val unzipFolder = file.parentFile
        if (!fileRepo.unzipFile(file, unzipFolder)){
            Log.e("BookRepository", "Failed to unzip ${file.name}");
            return null;
        }
        Log.d("BookRepository", "Unzipped ${file.name} to ${unzipFolder!!.absolutePath}")

        val mainHtml = unzipFolder.listFiles()
            ?.firstOrNull { it.name.endsWith(".html") } ?: return null
        val book = parser.parseFile(fileRepo, mainHtml, url)
        Log.d("BookRepository", "Finished Parsing ${book.title}: ${book.chapterTitles}")

        //insert book in db

        return book
    }
}

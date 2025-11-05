package com.example.bookreadingapp.data.repository

import android.util.Log
import com.example.bookreadingapp.data.utils.ParseUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

interface IBookRepository{
    suspend fun downloadAndSaveBook(url: String, showProgress: (String) -> Unit = {})
}

class BookRepository @Inject constructor(
    private val fileRepo: FileRepository,
//    private val parser: ParseUtils,
    private val dbRepo: IBookDbRepository
    //take in database
) : IBookRepository {
    override suspend fun downloadAndSaveBook(url: String, showProgress: (String) -> Unit) {
        val bookName = url.substringAfterLast("/").substringBefore("-h.zip")
        showProgress("Downloading $bookName..!")

        val directoryName = "DownloadedFiles/$bookName"
        val fileName = "$bookName.zip"
        val file = fileRepo.createFile(directoryName, fileName)
        if (!fileRepo.downloadFile(url, file)) {
            Log.e("BookRepository", "Failed to download ${file.name}")
            return
        }
        Log.d("BookRepository", "Downloaded $bookName to ${file.absolutePath}");

        showProgress("Unzipping $bookName..")
        val unzipFolder = file.parentFile
        if (!fileRepo.unzipFile(file, unzipFolder)) {
            Log.e("BookRepository", "Failed to unzip ${file.name}");
            return
        }
        Log.d("BookRepository", "Unzipped ${file.name} to ${unzipFolder!!.absolutePath}")
        showProgress("Unzipped ${file.name} to ${unzipFolder.absolutePath}")

        val mainHtml = unzipFolder.listFiles()
            ?.firstOrNull { it.name.endsWith(".html") } ?: return

        showProgress("Parsing $bookName..")
        val parsed = ParseUtils.parseFile(fileRepo, mainHtml, url)
        Log.d("BookRepository", "Finished Parsing ${parsed.book.bookName}")

        val bookId = dbRepo.insertBook(parsed.book)
        // https://developer.android.com/reference/androidx/room/OnConflictStrategy#IGNORE()
        if (bookId.toInt() == -1) { // makes sure only one copy of a book can exist
            Log.d("BookRepository", "Book already exists in the db!!")
            return
        }
        Log.d("BookRepository", "Inserted Book with id: $bookId")
        showProgress("Inserted Book with id: $bookId")

        showProgress("Populating database for $bookName...")
        parsed.chapters.forEach { chapter ->
            dbRepo.insertChapter(chapter.copy(bookId = bookId.toInt()))
        }
        Log.d("BookRepository", "Inserted ${parsed.chapters.size} chapters for $bookName")

        showProgress("Downloading $bookName is complete!! :)")
    }
}

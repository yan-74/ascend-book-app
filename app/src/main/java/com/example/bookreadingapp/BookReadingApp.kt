package com.example.bookreadingapp

import android.app.Application
import com.example.bookreadingapp.data.repository.BookRepository
import com.example.bookreadingapp.data.repository.FileRepository
import com.example.bookreadingapp.data.utils.ParseUtils

class AppContainer(app: Application){
    val fileRepository = FileRepository(app.applicationContext)
    val bookRepository = BookRepository(fileRepository, ParseUtils)
}

class BookReadingApp : Application(){
    // Application container
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
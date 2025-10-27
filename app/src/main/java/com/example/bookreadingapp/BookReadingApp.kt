package com.example.bookreadingapp

import android.app.Application
import com.example.bookreadingapp.data.repository.FileRepository

class AppContainer(app: Application){
    val fileRepository = FileRepository(app.applicationContext)
}

class BookReadingApp : Application(){
    // Application container
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
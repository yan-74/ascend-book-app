package com.example.bookreadingapp.data.repository

import java.io.File
class TTSRepository(
    private val dbRepo: BookDbRepository,
){
    suspend fun loadChapterText(chapterId: Int) : String{
        val chapter = dbRepo.getChapter(chapterId) ?: return ""
        val file = File(chapter.chapterTextPath)

        if (file.exists()){
            return file.readText(Charsets.UTF_8)
        }
        else{
            return "No chapter text file found"
        }
    }
}
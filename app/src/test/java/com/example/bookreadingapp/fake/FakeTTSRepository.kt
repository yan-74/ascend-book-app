package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.repository.ITTSRepository

class FakeTTSRepository : ITTSRepository {
    private val chapterTexts = mutableMapOf<Int, String>()

    //random fake chapters idk
    init {
        chapterTexts[1] = "This is chapter 1 text."
        chapterTexts[2] = "This is chapter 2 text."
        chapterTexts[3] = "This is chapter 3 text."
    }

    override suspend fun loadChapterText(chapterId: Int): String {
        return chapterTexts[chapterId] ?: "No chapter text found"
    }
}
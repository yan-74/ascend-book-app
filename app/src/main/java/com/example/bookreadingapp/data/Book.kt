package com.example.bookreadingapp.data

import java.util.Date

data class  Book(
    val title: String,
    val author: String,
    val url: String,
    var LastAccessed: Date,
    // chapterpaths: List<String>,
    val chapterTitles: List<String>
)

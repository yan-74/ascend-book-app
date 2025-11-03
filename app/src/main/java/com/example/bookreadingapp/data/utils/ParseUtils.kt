package com.example.bookreadingapp.data.utils

import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.repository.FileRepository
import org.jsoup.Jsoup
import java.io.File

object ParseUtils {
    fun parseFile(filePath: File, repo: FileRepository): Book{
        val document = Jsoup.parse(filePath, "UTF-8");
        val title = document.selectFirst("title")!!.text()
        val chapters = document.select("div[class=\"chapter\"]");
        val chapterTitles = document.select("div h2").map { it.text()};
        //unfinished
        return Book(title, chapterTitles);
    }
}
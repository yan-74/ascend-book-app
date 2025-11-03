package com.example.bookreadingapp.data.utils

import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.repository.FileRepository
import org.jsoup.Jsoup
import java.io.File
import java.util.Date

object ParseUtils {
    fun parseFile(repo: FileRepository, filePath: File, url: String): Book{
        val document = Jsoup.parse(filePath, "UTF-8");
        val title = document.selectFirst("meta[name=\"dc.title\"]")!!.attr("content")
        val author = document.selectFirst("meta[name=\"dc.creator\"]")!!.attr("content")
        val chapterTitles = document.select("div h2").map { it.text()};
        return Book(title, author, url, Date(), chapterTitles);
    }
}
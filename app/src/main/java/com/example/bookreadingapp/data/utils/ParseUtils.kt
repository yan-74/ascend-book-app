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
        var chapterTitles = document.select("div h2").map { it.text()};
        if (chapterTitles.count() == 0){
            chapterTitles = document.select("h2 a").filter { it.attr("id").count() > 0 }.map {it.parent()!!.text()}
        }
        return Book(title, author, url, Date(), chapterTitles);
    }
}
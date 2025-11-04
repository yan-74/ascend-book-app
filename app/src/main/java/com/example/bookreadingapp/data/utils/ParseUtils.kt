package com.example.bookreadingapp.data.utils

import com.example.bookreadingapp.data.repository.FileRepository
import com.example.bookreadingapp.ui.BookItem
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.io.File
import java.util.Date

//in the end it won't depend on the bookitem but the database insert method
object ParseUtils {
    fun parseFile(repo: FileRepository, filePath: File, url: String): BookItem{
        val document = Jsoup.parse(filePath, "UTF-8");
        val title = document.selectFirst("meta[name=\"dc.title\"]")!!.attr("content")
        val author = document.selectFirst("meta[name=\"dc.creator\"]")!!.attr("content")

        var chapterHeaders = document.select("div h2").toList();
        if (chapterHeaders.count() == 0){
            chapterHeaders = document.select("h2 a[id]").map {it.parent()!!}
        }
        val chapters = mutableListOf<String>();

        if (chapterHeaders.isNotEmpty()) {
            for (header in chapterHeaders) {
                val chapterStart = header.parent() ?: continue

                // Select everything between this header and the next one
                val contentElements = mutableListOf<Element>()
                var current: Element? = chapterStart

                while (current != null) {
                    // Stop when we hit the next header (but not the first one)
                    if (current != chapterStart && current.selectFirst("div h2") != null) break
                    contentElements.add(current)
                    current = current.nextElementSibling()
                }

                // Build chapter HTML
                val chapterHtml = buildString {
                    for (el in contentElements) append(el.outerHtml()).append("\n")
                }

                chapters.add(chapterHtml);
            }
        } else {
            // fallback: maybe no headers found
            val bodyContent = document.body().html()
            chapters.add(bodyContent)
        }

        val chapterTitles = chapterHeaders.map { it.text() }

        val coverImage = repo.findBookCover(filePath.parentFile)

        return BookItem(title, author, url, Date(), coverImage?.absolutePath.toString(), chapterTitles, chapters);
    }
}
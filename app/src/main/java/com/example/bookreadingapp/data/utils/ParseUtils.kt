package com.example.bookreadingapp.data.utils

import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.ParsedBook
import android.util.Log
import com.example.bookreadingapp.data.repository.FileRepository
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.io.File
import java.io.IOException
import java.util.Date

// in the end it won't depend on the bookitem but the database insert method
object ParseUtils {
    fun parseFile(repo: FileRepository, filePath: File, url: String): ParsedBook{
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

                val contentElements = mutableListOf<Element>()
                var current: Element? = chapterStart

                while (current != null) {
                    // stop when we hit the next header
                    // not the first one since that's the one we're parsing
                    // this is because for some books
                    if (current != chapterStart && current.selectFirst("div h2") != null) break
                    contentElements.add(current)
                    current = current.nextElementSibling()
                }

                // build chapter's HTML
                val chapterHtml = buildString {
                    for (el in contentElements) {
                        // this is to remove the chapter title from its content, which is inside an h2
                        if (el.selectFirst("h2") != null) {
                            val copy = el.clone()
                            copy.select("h2").remove()
                            if (copy.text().isNotBlank() || copy.children().isNotEmpty()) {
                                // append without the h2 if it still has something
                                append(copy.outerHtml()).append("\n")
                            }
                        } else {
                            // no header so it's safe to append directly
                            append(el.outerHtml()).append("\n")
                        }
                    }
                }

                chapters.add(chapterHtml);
            }
        } else {
            // fallback: maybe no headers found
            val bodyContent = document.body().html()
            chapters.add(bodyContent)
        }

        val chapterTitles = chapterHeaders.map { it.text() }
        val chapterPaths = mutableListOf<String>()

        if (chapterTitles.size != chapters.size) {
            Log.d("ParseUtils", "Chapter titles and chapter contents size mismatch!")
            // can't return because its returning a bookitem but it should stop here.
        }

        for (i in chapters.indices) {
            val chapterTitle = chapterTitles[i]
            val content = chapters[i]
            val safeFileName = chapterTitle + ".html"

            // create file in the specified directory
            val file = repo.createFile(filePath.parentFile.absolutePath, safeFileName, true)
            chapterPaths.add(file.absolutePath)

            // write HTML content to the file
            try {
                file.outputStream().use { output ->
                    output.write(content.toByteArray(Charsets.UTF_8))
                }
                Log.d("ParseUtils", "Saved chapter '${chapterTitle}' to ${file.absolutePath}")
            } catch (e: IOException) {
                Log.d("ParseUtils", "Error writing chapter '${chapterTitle}'", e)
            }
        }
        Log.d("ParseUtils", "${filePath.parentFile.listFiles().map { it.absolutePath }}")

        val coverImage = repo.findBookCover(filePath.parentFile)

        val book = Book(
            bookName = title,
            authorName = author,
            url = url,
            lastAccessed = Date(),
            bookCoverPath = coverImage?.absolutePath.toString()
        )

        val bookChapters = chapterTitles.mapIndexed{ index, chapterTitle ->
            Chapter(
                //placeholder
                bookId = 0,
                chapterPath = chapterPaths.getOrNull(index).orEmpty(),
                chapterTitle = chapterTitle
            )
        }
        return ParsedBook(book, bookChapters)
    }
}
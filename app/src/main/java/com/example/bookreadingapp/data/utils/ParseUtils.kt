package com.example.bookreadingapp.data.utils

import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.data.ParsedBook
import android.util.Log
import com.example.bookreadingapp.data.repository.FileRepository
import com.example.bookreadingapp.data.repository.IFileRepository
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.io.File
import java.io.IOException
import java.util.Date
import javax.inject.Inject

// interface to mock it during tests
interface IParseUtils {
    fun parseFile(repo: IFileRepository, filePath: File, url: String): ParsedBook
}

class ParseUtils @Inject constructor() : IParseUtils {
    override fun parseFile(repo: IFileRepository, filePath: File, url: String): ParsedBook {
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
                    if (current != chapterStart && current.selectFirst("div h2") != null) break
                    contentElements.add(current)
                    current = current.nextElementSibling()
                }

                val chapterHtml = buildString {
                    for (el in contentElements) {
                        if (el.selectFirst("h2") != null) {
                            val copy = el.clone()
                            copy.select("h2").remove()
                            if (copy.text().isNotBlank() || copy.children().isNotEmpty()) {
                                append(copy.outerHtml()).append("\n")
                            }
                        } else {
                            append(el.outerHtml()).append("\n")
                        }
                    }
                }

                chapters.add(chapterHtml);
            }
        } else {
            val bodyContent = document.body().html()
            chapters.add(bodyContent)
        }

        val chapterTitles = chapterHeaders.map { it.text() }
        val chapterPaths = mutableListOf<String>()
        val chapterTextPaths = mutableListOf<String>()

        if (chapterTitles.size != chapters.size) {
            Log.d("ParseUtils", "Chapter titles and chapter contents size mismatch!")
        }

        for (i in chapters.indices) {
            val chapterTitle = chapterTitles[i]
            val content = chapters[i]
            val safeFileName = chapterTitle + ".html"

            val file = repo.createFile(filePath.parentFile.absolutePath, safeFileName, true)
            chapterPaths.add(file.absolutePath)

            try {
                file.outputStream().use { output ->
                    output.write(content.toByteArray(Charsets.UTF_8))
                }
                Log.d("ParseUtils", "Saved chapter '${chapterTitle}' to ${file.absolutePath}")
            } catch (e: IOException) {
                Log.d("ParseUtils", "Error writing chapter '${chapterTitle}'", e)
            }

            try {
                val textOnly = Jsoup.parse(content).text()

                val textFileName = chapterTitle + ".txt"
                val textFile = repo.createFile(filePath.parentFile.absolutePath, textFileName, true)
                chapterTextPaths.add(textFile.absolutePath)

                textFile.outputStream().use { output ->
                    output.write(textOnly.toByteArray(Charsets.UTF_8))
                }

                Log.d("ParseUtils", "Saved text-only chapter '${chapterTitle}' to ${textFile.absolutePath}")

            } catch (e: IOException) {
                Log.d("ParseUtils", "Error writing text-only chapter '${chapterTitle}'", e)
            }
        }
        Log.d("ParseUtils", "${filePath.parentFile.listFiles().map { it.absolutePath }}")

        val coverImage = repo.findBookCover(filePath.parentFile)

        val book = Book(
            bookName = title,
            authorName = author,
            url = url,
            lastAccessed = null,
            bookCoverPath = coverImage?.absolutePath.toString()
        )

        val bookChapters = chapterTitles.mapIndexed{ index, chapterTitle ->
            Chapter(
                bookId = 0,
                chapterPath = chapterPaths.getOrNull(index).orEmpty(),
                chapterTextPath = chapterTextPaths.getOrNull(index).orEmpty(),
                chapterTitle = chapterTitle
            )
        }
        return ParsedBook(book, bookChapters)
    }
}
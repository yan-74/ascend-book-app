package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.repository.IFileRepository
import java.io.File
import java.io.OutputStream

class FakeFileRepository : IFileRepository {
    var shouldDownloadSucceed = true
    var shouldUnzipSucceed = true

    val downloadedUrls = mutableListOf<String>()
    val unzippedFiles = mutableListOf<File>()
    val createdFiles = mutableMapOf<String, File>()

    private val directoryContents = mutableMapOf<String, MutableList<MockFile>>()

    // Immitates create file up to the relationship of the files
    override fun createFile(directoryName: String, fileName: String, absolute: Boolean): File {
        val parentDir = MockFile(directoryName, isDirectory = true)
        val mockFile = MockFile("$directoryName/$fileName", parent = parentDir)

        createdFiles[mockFile.absolutePath] = mockFile
        directoryContents.getOrPut(directoryName) { mutableListOf() }.add(mockFile)

        // Update parent's children
        parentDir.children.add(mockFile)

        return mockFile
    }

    override fun listDirectoryContents(directoryName: String): List<String> {
        return directoryContents[directoryName]?.map { it.name } ?: emptyList()
    }

    override fun downloadFile(url: String, file: File): Boolean {
        downloadedUrls.add(url)
        return shouldDownloadSucceed
    }

    override fun unzipFile(zipFile: File, outputDir: File): Boolean {
        if (shouldUnzipSucceed) {
            unzippedFiles.add(zipFile)

            // Create a mock HTML file
            val htmlFile = MockFile("${outputDir.absolutePath}/index.html", parent = outputDir)

            directoryContents.getOrPut(outputDir.absolutePath) { mutableListOf() }.add(htmlFile)

            // Add to parent's children so listFiles() works
            if (outputDir is MockFile) {
                outputDir.children.add(htmlFile)
            }
        }
        return shouldUnzipSucceed
    }

    override fun deleteDirectoryContents(directoryName: String) {
        directoryContents[directoryName]?.clear()
    }

    override fun findBookCover(directory: File): File? {
        return MockFile("${directory.absolutePath}/cover.jpg", parent = directory)
    }

    // Main reason we use a mock, so we don't work with real files and mess with storage.
    class MockFile(
        path: String,
        private val parent: File? = null,
        private val isDirectory: Boolean = false
    ) : File(path) {
        val children = mutableListOf<File>()

        override fun getParentFile(): File? = parent

        override fun listFiles(): Array<File>? {
            return if (children.isNotEmpty()) {
                children.toTypedArray()
            } else null
        }

        override fun isDirectory(): Boolean = isDirectory || children.isNotEmpty()

        fun outputStream(): OutputStream {
            // Return a fake output stream that does nothing
            return object : OutputStream() {
                override fun write(b: Int) {}
                override fun write(b: ByteArray) {}
                override fun write(b: ByteArray, off: Int, len: Int) {}
            }
        }
    }
}
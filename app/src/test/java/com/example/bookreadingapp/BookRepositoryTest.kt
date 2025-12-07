package com.example.bookreadingapp

import com.example.bookreadingapp.data.repository.BookRepository
import com.example.bookreadingapp.fake.FakeBookDbRepository
import com.example.bookreadingapp.fake.FakeFileRepository
import com.example.bookreadingapp.fake.FakeParseUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class BookRepositoryTest {

    private lateinit var fileRepo: com.example.bookreadingapp.fake.FakeFileRepository
    private lateinit var dbRepo: com.example.bookreadingapp.fake.FakeBookDbRepository
    private lateinit var parseUtils: com.example.bookreadingapp.fake.FakeParseUtils
    private lateinit var bookRepo: BookRepository

    @Before
    fun setup() {
        fileRepo = com.example.bookreadingapp.fake.FakeFileRepository()
        dbRepo = com.example.bookreadingapp.fake.FakeBookDbRepository()
        parseUtils = com.example.bookreadingapp.fake.FakeParseUtils()
        bookRepo = BookRepository(fileRepo, dbRepo, parseUtils)
    }

    @Test
    fun insertsBookAndChapters() = runTest {
        // Arrange
        val url = "https://example.com/test-book-h.zip"
        val progressMessages = mutableListOf<String>()

        // Act
        bookRepo.downloadAndSaveBook(url) { message ->
            progressMessages.add(message)
        }

        // Assert
        assertEquals("Should download from correct URL", 1, fileRepo.downloadedUrls.size)
        assertTrue("Should have downloaded file", fileRepo.downloadedUrls.contains(url))
        assertEquals("Should unzip one file", 1, fileRepo.unzippedFiles.size)
        assertEquals("Should insert one book", 1, dbRepo.insertedBooks.size)
        assertEquals("Should insert 2 chapters", 2, dbRepo.insertedChapters.size)

        // Verify progress messages
        assertTrue("Should show downloading progress",
            progressMessages.any { it.contains("Downloading") && it.contains("test-book") })
        assertTrue("Should show unzipping progress",
            progressMessages.any { it.contains("Unzipping") })
        assertTrue("Should show parsing progress",
            progressMessages.any { it.contains("Parsing") })
        assertTrue("Should show database population progress",
            progressMessages.any { it.contains("Populating database") })
        assertTrue("Should show completion message",
            progressMessages.any { it.contains("complete") })
    }

    @Test
    fun downloadFailsStopsEarly() = runTest {
        // Arrange
        fileRepo.shouldDownloadSucceed = false
        val url = "https://example.com/test-book-h.zip"
        val progressMessages = mutableListOf<String>()

        // Act
        bookRepo.downloadAndSaveBook(url) { message ->
            progressMessages.add(message)
        }

        // Assert
        assertEquals("Should attempt download once", 1, fileRepo.downloadedUrls.size)
        assertEquals("Should not unzip", 0, fileRepo.unzippedFiles.size)
        assertEquals("Should not insert book", 0, dbRepo.insertedBooks.size)
        assertEquals("Should not insert chapters", 0, dbRepo.insertedChapters.size)

        assertTrue("Should show downloading message",
            progressMessages.any { it.contains("Downloading") })
        assertFalse("Should not show unzipping message",
            progressMessages.any { it.contains("Unzipping") })
    }

    @Test
    fun unzipFailsStopsBeforeParsing() = runTest {
        // Arrange
        fileRepo.shouldUnzipSucceed = false
        val url = "https://example.com/test-book-h.zip"
        val progressMessages = mutableListOf<String>()

        // Act
        bookRepo.downloadAndSaveBook(url) { message ->
            progressMessages.add(message)
        }

        // Assert
        assertEquals("Should download file", 1, fileRepo.downloadedUrls.size)
        assertEquals("Should not unzip successfully", 0, fileRepo.unzippedFiles.size)
        assertEquals("Should not insert book", 0, dbRepo.insertedBooks.size)
        assertEquals("Should not insert chapters", 0, dbRepo.insertedChapters.size)

        assertTrue("Should show downloading message",
            progressMessages.any { it.contains("Downloading") })
        assertTrue("Should show unzipping message",
            progressMessages.any { it.contains("Unzipping") })
        assertFalse("Should not show parsing message",
            progressMessages.any { it.contains("Parsing") })
    }

    @Test
    fun duplicateBookStopsAfterInsertion() = runTest {
        // Arrange
        dbRepo.shouldReturnDuplicateBook = true
        val url = "https://example.com/test-book-h.zip"
        val progressMessages = mutableListOf<String>()

        // Act
        bookRepo.downloadAndSaveBook(url) { message ->
            progressMessages.add(message)
        }

        // Assert
        assertEquals("Should download file", 1, fileRepo.downloadedUrls.size)
        assertEquals("Should unzip file", 1, fileRepo.unzippedFiles.size)
        assertEquals("Should not insert chapters for duplicate book",
            0, dbRepo.insertedChapters.size)

        assertTrue("Should show messages up to parsing",
            progressMessages.any { it.contains("Parsing") })
        assertFalse("Should not show database population message",
            progressMessages.any { it.contains("Populating database") })
        assertFalse("Should not show completion message",
            progressMessages.any { it.contains("complete") })
    }

    @Test
    fun extractsBookName() = runTest {
        // Arrange
        val url = "https://example.com/my-awesome-book-h.zip"
        val progressMessages = mutableListOf<String>()

        // Act
        bookRepo.downloadAndSaveBook(url) { message ->
            progressMessages.add(message)
        }

        // Assert
        assertTrue("Should extract book name correctly",
            progressMessages.any { it.contains("my-awesome-book") })

        val insertedBook = dbRepo.insertedBooks.firstOrNull()
        assertNotNull("Should insert a book", insertedBook)
        assertEquals("Book name should match", "my-awesome-book", insertedBook?.bookName)
    }

    @Test
    fun reportsAllStages() = runTest {
        // Arrange
        val url = "https://example.com/comprehensive-test-h.zip"
        val progressMessages = mutableListOf<String>()

        // Act
        bookRepo.downloadAndSaveBook(url) { message ->
            progressMessages.add(message)
        }

        // Assert - verify all stages are reported in order
        val expectedStages = listOf(
            "Downloading",
            "Unzipping",
            "Parsing",
            "Inserted Book with id:",
            "Populating database",
            "complete"
        )

        var lastIndex = -1
        expectedStages.forEach { stage ->
            val index = progressMessages.indexOfFirst { it.contains(stage) }
            assertTrue("Should report stage: $stage", index != -1)
            assertTrue("Stages should be in order: $stage (found at $index, last was $lastIndex)",
                index > lastIndex)
            lastIndex = index
        }
    }

    @Test
    fun createsCorrectFileStructure() = runTest {
        // Arrange
        val url = "https://example.com/structured-book-h.zip"

        // Act
        bookRepo.downloadAndSaveBook(url)

        // Assert
        val zipFile = fileRepo.createdFiles.values.firstOrNull { it.name.endsWith(".zip") }
        assertNotNull("Should create zip file", zipFile)

        val parentDir = zipFile?.parentFile
        assertNotNull("Zip file should have parent directory", parentDir)
        assertTrue("Parent directory path should contain book name",
            parentDir?.absolutePath?.contains("structured-book") == true)
    }
}
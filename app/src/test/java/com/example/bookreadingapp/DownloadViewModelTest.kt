package com.example.bookreadingapp

import com.example.bookreadingapp.data.repository.IBookRepository
import com.example.bookreadingapp.ui.DownloadViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DownloadViewModelTest {

    private lateinit var repository: IBookRepository
    private lateinit var viewModel: DownloadViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        repository = object : IBookRepository {
            override suspend fun downloadAndSaveBook(url: String, showProgress: (String) -> Unit) {
                delay(1000L)
                showProgress("Fake progress from $url")
            }
        }

        // Pass testDispatcher to viewModel
        viewModel = DownloadViewModel(repository, testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun toggleWorks() = runTest(testDispatcher) {
        // Act
        viewModel.setupDownload("https://example.com/test.zip")

        // Advance past the launch but before delay completes
        testScheduler.advanceTimeBy(100L)
        assertTrue(viewModel.isDownloading.value)

        // Advance until everything completes
        advanceUntilIdle()

        // Assert
        assertFalse(viewModel.isDownloading.value)
        assertEquals("Fake progress from https://example.com/test.zip", viewModel.progressMessage.value)
    }
}
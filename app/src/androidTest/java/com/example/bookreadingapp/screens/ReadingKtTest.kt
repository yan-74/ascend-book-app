package com.example.bookreadingapp.screens

import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.DownloadViewModel
import com.example.bookreadingapp.ui.TTSViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class ReadingKtTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createComposeRule()

    //private lateinit var bookViewModel: BookViewModel
    //private lateinit var chapters: State<List<Chapter>>

    private lateinit var bookViewModel: BookViewModel
    private lateinit var ttsViewModel: TTSViewModel

    @Before
    fun setup() {
        //initialize Hilt dependencies
        hiltRule.inject()

        composeTestRule.setContent {
            bookViewModel = hiltViewModel()
            //chapters = bookViewModel.searchChapters.collectAsState(emptyList())
            //bookViewModel.getChaptersForBook(bookViewModel.currentBook.id)
            ttsViewModel = hiltViewModel()
            ReadingScreen (viewModel = bookViewModel, toggleSystemBars = {})
        }
    }

    @Test
    fun readingScreenChapterTitleTest() {
        bookViewModel.selectBook(bookViewModel.allBooks.value.first())
        bookViewModel.currentChapterIndex = 0

        // https://developer.android.com/develop/ui/compose/accessibility/semantics
        composeTestRule.onNodeWithTag("chapterTitle", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .assertTextEquals(bookViewModel.currentBook.title)
    }

    @Test
    fun readingScreenChapterNumberTest() {
        val viewModel = BookViewModel()
        viewModel.currentBook = viewModel.bookList.first()
        viewModel.currentChapterIndex = 0

        composeTestRule.setContent {
            ReadingScreen(viewModel = viewModel, toggleSystemBars = {})
        }
        composeTestRule.onNodeWithTag("chapterNumber", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .assertTextEquals("Chapter 1")
    }

    @Test
    fun readingScreenChapterContentTest() {
        val viewModel = BookViewModel()
        viewModel.currentBook = viewModel.bookList.first()
        viewModel.currentChapterIndex = 0

        composeTestRule.setContent {
            ReadingScreen(viewModel = viewModel, toggleSystemBars = {})
        }
        composeTestRule.onNodeWithTag("chapterContent", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .assertTextEquals(viewModel.currentBook.chapters.first())
    }
}



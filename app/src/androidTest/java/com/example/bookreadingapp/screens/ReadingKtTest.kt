package com.example.bookreadingapp.screens

import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bookreadingapp.R
import com.example.bookreadingapp.ui.BookItem
import com.example.bookreadingapp.ui.BookViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
class ReadingKtTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun readingScreenChapterTitleTest() {
        val viewModel = BookViewModel()
        viewModel.currentBook = viewModel.bookList.first()
        viewModel.currentChapterIndex = 0

        composeTestRule.setContent {
            ReadingScreen(
                viewModel = viewModel,
                onToggleImmersive = {}
            )
        }
        // https://developer.android.com/develop/ui/compose/accessibility/semantics
        composeTestRule.onNodeWithTag("chapterTitle", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .assertTextEquals(viewModel.currentBook.title)
    }


    @Test
    fun readingScreenChapterContentTest() {
        val viewModel = BookViewModel()
        viewModel.currentBook = viewModel.bookList.first()
        viewModel.currentChapterIndex = 0

        composeTestRule.setContent {
            ReadingScreen(
                viewModel = viewModel,
                onToggleImmersive = {}
            )
        }
        composeTestRule.onNodeWithTag("chapterContent", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .assertTextEquals(viewModel.currentBook.chapters.first())
    }
}



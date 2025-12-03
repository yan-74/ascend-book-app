package com.example.bookreadingapp.screens


import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.bookreadingapp.HiltComponentActivity
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.DownloadViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class DownloadScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<HiltComponentActivity>()

    private lateinit var bookViewModel: BookViewModel
    private lateinit var downloadViewModel: DownloadViewModel

    @Before
    fun setup() {
        //initialize Hilt dependencies
        hiltRule.inject()

        composeTestRule.setContent {
            bookViewModel = hiltViewModel()
            downloadViewModel = hiltViewModel()

            Download(
                viewModel = bookViewModel,
                downloadViewModel = downloadViewModel
            )
        }
    }

    @Test
    fun elementsAreDisplayed() {
        composeTestRule.onNodeWithTag("DownloadScreen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("UrlTextField").assertIsDisplayed()
        composeTestRule.onNodeWithTag("AddBookButton").assertIsDisplayed()
    }

    @Test
    fun textFieldAcceptsInput() {
        val inputText = "https://example.com/book.pdf"
        composeTestRule.onNodeWithTag("UrlTextField").performTextInput(inputText)
        composeTestRule.onNodeWithTag("UrlTextField").assertTextContains(inputText)
    }

    @Test
    fun addBookButtonClickable() {
        composeTestRule.onNodeWithTag("AddBookButton").performClick()
        // You can verify side effects later, e.g., navigation or ViewModel change
    }
}

package com.example.bookreadingapp.screens

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bookreadingapp.ui.BookViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DownloadScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var viewModel: BookViewModel

    @Before
    fun setup() {
        viewModel = BookViewModel() // assuming default constructor works
        composeTestRule.setContent {
            Download(navController = androidx.navigation.compose.rememberNavController(), viewModel = viewModel)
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

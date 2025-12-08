package com.example.bookreadingapp.screens

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bookreadingapp.ui.screens.SearchScreen
import org.junit.runner.RunWith
import org.junit.Rule
import org.junit.Test

@RunWith(AndroidJUnit4::class)
class SearchKtTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun searchScreenTextBoxTest() {
        val text = "testing!"
        composeTestRule.setContent {
            SearchScreen()
        }
        composeTestRule.onNodeWithText("Search for content")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("searchTextField")
            // https://developer.android.com/reference/kotlin/androidx/compose/ui/test/SemanticsNodeInteraction
            .performTextInput(text)
        composeTestRule.onNodeWithTag("searchTextField")
            .assert(hasText(text))
    }
}
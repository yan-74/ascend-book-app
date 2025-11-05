package com.example.bookreadingapp

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class   MainActivityTest {
    // Hilt rule for dependency injection
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    // Compose rule for UI testing
    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        // Inject Hilt dependencies
        hiltRule.inject()
    }

    @Test
    fun testNavigation_HomeToDownload() {
        // Home screen should appear automatically
        composeTestRule.onNodeWithText("Home").assertIsDisplayed()

        // Tap on "Add New Book"
        composeTestRule.onNodeWithTag("button_tag", useUnmergedTree = true)
            .performScrollTo()
            .performClick()

        // Wait for Compose to finish recomposing
        composeTestRule.waitForIdle()

        // Verify Download screen
        composeTestRule.onNodeWithTag("AddBookButton", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
    }
}
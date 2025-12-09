/*package com.example.bookreadingapp.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bookreadingapp.HiltComponentActivity
import com.example.bookreadingapp.ui.BookViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class TableOfContentsKtTest{
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<HiltComponentActivity>()

    private lateinit var viewModel: BookViewModel

    //setup the viewModel, currentBook, and the screen content beforehand
    @Before
    fun setup(){
        viewModel.currentBook = viewModel.allBooks.first()

        composeTestRule.setContent {
            TableOfContents(
                viewModel = viewModel,
                navController = rememberNavController(),
                toggleSystemBars = {}
            )
        }
    }

    //check if title exists and displays correct text
    @Test
    fun tableOfContentsTitleTest() {
        // https://developer.android.com/develop/ui/compose/accessibility/semantics
        composeTestRule.onNodeWithTag("tableTitle", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .assertTextEquals("Table of Contents")
    }

    //check if list of chapters exists and if chapter name displays correct text
    @Test
    fun tableOfContentsChaptersTest() {
        composeTestRule.onNodeWithTag("chaptersList", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

        composeTestRule.onNodeWithTag("chapterItem_1", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .assertTextEquals("Chapter 1")
    }

}*/
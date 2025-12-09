package com.example.bookreadingapp.screens

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bookreadingapp.HiltComponentActivity
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.SearchViewModel
import com.example.bookreadingapp.ui.screens.SearchScreen
import org.junit.runner.RunWith
import org.junit.Rule
import org.junit.Test
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SearchKtTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<HiltComponentActivity>()

    private lateinit var viewModel: BookViewModel
    private lateinit var searchViewModel: SearchViewModel

    @Before
    fun setup(){
        //initialize Hilt dependencies
        hiltRule.inject()

        composeTestRule.setContent {
            viewModel = hiltViewModel()
            searchViewModel = hiltViewModel()
            SearchScreen(
                bookViewModel = viewModel,
                navController = rememberNavController(),
                searchViewModel = searchViewModel
            )
        }
    }

    @Test
    fun searchScreenTextBoxTest() {
        composeTestRule.onNodeWithTag("search_tag", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .assertTextEquals("Search for content")

    }

    @Test
    fun searchBoxRetrievesTextTest(){
        composeTestRule.onNodeWithTag("searchTextField")
            // https://developer.android.com/reference/kotlin/androidx/compose/ui/test/SemanticsNodeInteraction
            .assertExists().assertIsDisplayed()
            .performTextInput("Test")

        composeTestRule.onNodeWithTag("searchTextField")
            .assert(hasText("Test"))
    }
}
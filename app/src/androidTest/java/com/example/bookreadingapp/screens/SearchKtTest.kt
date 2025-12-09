package com.example.bookreadingapp.screens


import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bookreadingapp.HiltComponentActivity
import com.example.bookreadingapp.NavRoutes
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.SearchViewModel
import com.example.bookreadingapp.ui.screens.SearchScreen
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.runner.RunWith
import org.junit.Rule
import org.junit.Test


@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SearchKtTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<HiltComponentActivity>()

    private lateinit var searchViewModel: SearchViewModel
    private lateinit var bookViewModel: BookViewModel
    private lateinit var navController: NavHostController

    @Before
    fun setup() {
        hiltRule.inject()

        composeTestRule.setContent {
            navController = rememberNavController()
            bookViewModel = hiltViewModel()
            searchViewModel = hiltViewModel()

            NavHost(
                navController = navController,
                startDestination = NavRoutes.Search.route
            ) {
                composable(NavRoutes.Search.route) {
                    SearchScreen(
                        searchViewModel = searchViewModel,
                        bookViewModel = bookViewModel,
                        navController = navController
                    )
                }
                composable(NavRoutes.Reading.route) {}
            }
        }
    }

    @Test
    fun searchScreenTextBoxTest() {
        val text = "testing!"
        composeTestRule.onNodeWithText("Search for content")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("search_input")
            // https://developer.android.com/reference/kotlin/androidx/compose/ui/test/SemanticsNodeInteraction
            .performTextInput(text)
        composeTestRule.onNodeWithTag("search_input")
            .assert(hasText(text))
    }

    @Test
    fun searchDisplaysSnippetsTest() {
        composeTestRule.onNodeWithTag("search_input")
            .performTextInput("test")

        composeTestRule.onNodeWithTag("search_results")
            .assertExists()
    }

    @Test
    fun clickingSearchResultOpensReading() {
        // executes and blocks until complete!
        // https://developer.android.com/reference/kotlin/androidx/compose/ui/test/junit4/ComposeTestRule#runOnIdle(kotlin.Function0)
        composeTestRule.runOnIdle {
            searchViewModel.snippets = listOf("testing snippet")
            searchViewModel.word = "Test"
            searchViewModel.chapterIndexes = listOf(0)
            searchViewModel.charIndexes = listOf(0)
        }
        composeTestRule.onAllNodesWithTag("search_item")[0]
            .performClick()

        // wait until for the navigation after clicking
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            navController.currentBackStackEntry?.destination?.route == NavRoutes.Reading.route
        }

        // checks that the navController is now in the reading
        assert(navController.currentBackStackEntry?.destination?.route == NavRoutes.Reading.route)
    }
}


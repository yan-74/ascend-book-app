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
import com.example.bookreadingapp.fake.FakeBookDbRepository
import com.example.bookreadingapp.fake.FakeSearchRepository
import com.example.bookreadingapp.fake.FakeSearchViewModel
import com.example.bookreadingapp.fake.FakeTTSViewModel
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.DownloadViewModel
import com.example.bookreadingapp.ui.SearchViewModel
import com.example.bookreadingapp.ui.TTSViewModel
import com.example.bookreadingapp.ui.screens.ReadingScreen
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
    private lateinit var searchViewModel: FakeSearchViewModel

    @Before
    fun setup() {
        //initialize Hilt dependencies
        hiltRule.inject()

        val fakeRepository = FakeBookDbRepository()
        bookViewModel = BookViewModel(fakeRepository)
        ttsViewModel = FakeTTSViewModel()
        searchViewModel = FakeSearchViewModel()

        val firstBook = bookViewModel.allBooks.value.first()

        bookViewModel.selectBook(firstBook, searchViewModel = searchViewModel)

        composeTestRule.setContent {
            ReadingScreen (viewModel = bookViewModel, ttsViewModel = ttsViewModel, toggleSystemBars = {})
        }
    }

    @Test
    fun readingScreenChapterTitleTest() {
        // https://developer.android.com/develop/ui/compose/accessibility/semantics
        composeTestRule.onNodeWithTag("chapterTitle", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .assertTextEquals("title1")
    }

    @Test
    fun readingScreenChapterNumberTest() {
        composeTestRule.onNodeWithTag("chapterNumber", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .assertTextEquals("Page 1")
    }

    @Test
    fun readingScreenChapterContentTest() {
        composeTestRule.onNodeWithTag("chapterContent", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
    }

    @Test
    fun ttsControlsDisplayedTest() {
        composeTestRule.onNodeWithTag("playButton")
            .assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("stopButton")
            .assertExists().assertIsDisplayed()
    }
}



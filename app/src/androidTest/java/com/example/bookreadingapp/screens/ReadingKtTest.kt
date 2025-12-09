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
//import com.example.bookreadingapp.fake.FakeSearchViewModel
import com.example.bookreadingapp.fake.FakeTTSRepository
//import com.example.bookreadingapp.fake.FakeTTSViewModel
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.DownloadViewModel
import com.example.bookreadingapp.ui.SearchViewModel
import com.example.bookreadingapp.ui.TTSViewModel
import com.example.bookreadingapp.ui.screens.ReadingScreen
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.file.Path
import kotlin.io.path.createTempDirectory

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class ReadingKtTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createComposeRule()

    //private lateinit var bookViewModel: BookViewModel
    //private lateinit var chapters: State<List<Chapter>>

    private lateinit var tempDir: Path

    private lateinit var bookViewModel: BookViewModel
    private lateinit var ttsViewModel: TTSViewModel
    private lateinit var searchViewModel: SearchViewModel
    private lateinit var ttsRepository: FakeTTSRepository
    private lateinit var searchRepository: FakeSearchRepository

    @Before
    fun setup() = runTest {
        hiltRule.inject()

        val fakeRepository = FakeBookDbRepository()
        val tempFile = File.createTempFile("chapter_test", ".html")
        tempFile.writeText("<h1>Hello Test</h1><p>This is fake content.</p>")

        val newChapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterPath = tempFile.absolutePath,
            chapterTitle = "title1"
        )

        fakeRepository.updateChapter(newChapter)

        bookViewModel = BookViewModel(fakeRepository)
        ttsViewModel = TTSViewModel(FakeTTSRepository())
        searchViewModel = SearchViewModel(FakeSearchRepository())

        // wait for books
        val firstBook = bookViewModel.allBooks.first { it.isNotEmpty() }.first()
        bookViewModel.selectBook(firstBook, searchViewModel)

        // wait for chapters
        bookViewModel.searchChapters.first { it.isNotEmpty() }

        composeTestRule.setContent {
            ReadingScreen(
                viewModel = bookViewModel,
                ttsViewModel = ttsViewModel,
                toggleSystemBars = {}
            )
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
        composeTestRule.onNodeWithTag("playButton", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("stopButton", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
    }
}



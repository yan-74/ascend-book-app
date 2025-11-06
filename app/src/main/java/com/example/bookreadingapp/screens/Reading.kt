package com.example.bookreadingapp.screens

import android.util.Log
import androidx.compose.foundation.ScrollState
import android.view.MotionEvent
import com.example.bookreadingapp.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.ui.BookViewModel
import java.io.File
import java.io.IOException
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView


@Composable
// https://developer.android.com/develop/ui/views/layout/immersive#kotlin
fun ReadingScreen(viewModel: BookViewModel, toggleSystemBars: () -> Unit) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp // width for each chapter column/page !
    val chapters by viewModel.searchChapters.collectAsState(emptyList())
    if (chapters.isEmpty()) return

    // https://developer.android.com/reference/kotlin/androidx/compose/foundation/lazy/package-summary#LazyRow(androidx.compose.ui.Modifier,androidx.compose.foundation.lazy.LazyListState,androidx.compose.foundation.layout.PaddingValues,kotlin.Boolean,androidx.compose.foundation.layout.Arrangement.Horizontal,androidx.compose.ui.Alignment.Vertical,androidx.compose.foundation.gestures.FlingBehavior,kotlin.Boolean,kotlin.Function1)
    val lazyListState = rememberLazyListState()
    LaunchedEffect(chapters, viewModel.currentChapterIndex) {
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.ranges/coerce-in.html
        val index = viewModel.currentChapterIndex.coerceIn(chapters.indices) // safe guard for index range!
        lazyListState.scrollToItem(index)
    }

    LazyRow(state = lazyListState,
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.secondary)) {

        // https://developer.android.com/develop/ui/compose/lists
        // displays each chapter in a horizontally scrollable list
        itemsIndexed(chapters) { index, chapter ->
            ChapterColumn(
                chapter = chapter,
                chapterNum = index + 1,
                chapterPath = chapter.chapterPath,
                onClick = toggleSystemBars,
                modifier = Modifier.fillParentMaxHeight().width(screenWidth),
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun ChapterColumn(chapter: Chapter, chapterNum: Int, chapterPath: String, onClick: () -> Unit, modifier: Modifier = Modifier, viewModel: BookViewModel) {
    Column( // displays a single chapter page/column
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
        modifier = modifier.padding(horizontal = dimensionResource(R.dimen.padding_small))
            .background(color = MaterialTheme.colorScheme.background)
            // https://developer.android.com/develop/ui/compose/touch-input/pointer-input/tap-and-press
            .clickable(onClick = onClick)
    ) {
        Text(
            text = chapter.chapterTitle,
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(
                top = dimensionResource(R.dimen.screen_top),
                bottom = dimensionResource(R.dimen.padding_medium)
            )
                .testTag("chapterTitle")
        )
        Text(
            text = stringResource(R.string.page_number, chapterNum),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_large))
                .testTag("chapterNumber")
        )
        LocalHtmlWebView(chapterPath, onClick, viewModel)
    }
 }

@Composable
fun LocalHtmlWebView(chapterPath: String, onClick: () -> Unit, viewModel: BookViewModel) {
    val context = LocalContext.current
    val html = remember(chapterPath) {
        File(chapterPath).readText(Charsets.UTF_8)
    }

    AndroidView(
        factory = { _ ->
            WebView(context).apply {
                settings.allowFileAccess = true
                settings.allowContentAccess = true
                settings.allowFileAccessFromFileURLs = true
                settings.allowUniversalAccessFromFileURLs = true
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                val baseUrl = "file://${File(chapterPath).parent}/"
                Log.d("WebViewBaseURL", baseUrl)

                // saves scroll position when user scrolls
                setOnScrollChangeListener { _, _, scrollY, _, _ ->
                    viewModel.saveChapterScroll(chapterPath, scrollY)
                }

                onClick?.let { click ->
                    setOnTouchListener { v, event -> // toggles the system bars
                        if (event.action == MotionEvent.ACTION_UP) {
                            v.performClick()
                            click()
                        }
                        false // allow normal WebView behavior too
                    }
                }
                // https://developer.android.com/reference/android/webkit/WebViewClient
                webViewClient = object : WebViewClient() {
                    override fun onPageCommitVisible(view: WebView?, url: String?) {
                        super.onPageCommitVisible(view, url)
                        view?.post {
                            val savedScroll = viewModel.getChapterScroll(chapterPath)
                            if (savedScroll > 0 && view.scrollY != savedScroll) {
                                view.scrollTo(0, savedScroll)
                            }
                        }
                    }
                }
                loadDataWithBaseURL(baseUrl, html, "text/html", "utf-8", null)
            }
        }, update = { webView ->
            webView.post {
                val savedScroll = viewModel.getChapterScroll(chapterPath)
                if (savedScroll > 0 && webView.scrollY != savedScroll) {
                    webView.scrollTo(0, savedScroll)
                }
            }
        }
    )
}
package com.example.bookreadingapp.screens

import android.content.Context
import android.util.Log
import android.view.MotionEvent
import com.example.bookreadingapp.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.ui.BookViewModel
import java.io.File
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.material3.Button
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.bookreadingapp.ui.TTSViewModel

@Composable
fun ReadingScreen(viewModel: BookViewModel, ttsViewModel: TTSViewModel, toggleSystemBars: () -> Unit) {
    val chapters by viewModel.searchChapters.collectAsState(emptyList())
    if (chapters.isEmpty()) return

    val chapterText by ttsViewModel.chapterText.collectAsState()

    // Create pager state with initial page set to current chapter
    // https://developer.android.com/develop/ui/compose/layouts/pager
    val pagerState = rememberPagerState(
        initialPage = viewModel.currentChapterIndex.coerceIn(chapters.indices), // safe guard for index range!
        pageCount = { chapters.size }
    )

    // Update current chapter index when page changes
    LaunchedEffect(pagerState.currentPage) {
        viewModel.currentChapterIndex = pagerState.currentPage
        // Stop current TTS playback before loading new chapter
        ttsViewModel.stop()
        // Load the chapter for TTS when the visible page changes
        val currentChapter = chapters[pagerState.currentPage]
        ttsViewModel.loadChapter(currentChapter.chapterId)
    }

    // Scroll to current chapter if it changes externally
    LaunchedEffect(viewModel.currentChapterIndex) {
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.ranges/coerce-in.html
        val index = viewModel.currentChapterIndex.coerceIn(chapters.indices)
        if (pagerState.currentPage != index) {
            pagerState.scrollToPage(index)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Button(onClick = { ttsViewModel.speak() }) {
            Text("Speak")
        }
        // https://developer.android.com/develop/ui/compose/layouts/pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.secondary)
        ) { page ->
            val chapter = chapters[page]
            ChapterColumn(
                chapter = chapter,
                chapterNum = page + 1,
                chapterPath = chapter.chapterPath,
                onClick = toggleSystemBars,
                modifier = Modifier.fillMaxSize(),
                viewModel = viewModel,
                ttsViewModel = ttsViewModel
            )
        }
    }
}

@Composable
fun ChapterColumn(
    chapter: Chapter,
    chapterNum: Int,
    chapterPath: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BookViewModel,
    ttsViewModel: TTSViewModel
) {
    Column( // displays a single chapter page/column
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
        modifier = modifier.padding(horizontal = dimensionResource(R.dimen.padding_small))
            .background(color = MaterialTheme.colorScheme.background)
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
    val html = remember(chapterPath) { File(chapterPath).readText(Charsets.UTF_8) }

    AndroidView( // https://developer.android.com/develop/ui/compose/migrate/interoperability-apis/views-in-compose
        // creates the WebView once
        factory = { createConfiguredWebView(context, chapterPath, html, onClick, viewModel) },
        update = { updateWebViewScroll(it, chapterPath, viewModel) }
    )
}

fun createConfiguredWebView(
    context: Context,
    chapterPath: String,
    html: String,
    onClick: () -> Unit,
    viewModel: BookViewModel
): WebView {
    val webView = WebView(context).apply {
        settings.apply {
            allowFileAccess = true
            allowContentAccess = true
            allowFileAccessFromFileURLs = true
            allowUniversalAccessFromFileURLs = true
            javaScriptEnabled = true
        }
        val baseUrl = "file://${File(chapterPath).parent}/"
        Log.d("WebViewBaseURL", baseUrl)
        loadDataWithBaseURL(baseUrl, html, "text/html", "utf-8", null)
    }
    configureWebViewBehavior(webView, chapterPath, onClick, viewModel)
    return webView
}
// sets the scroll saving, click handling + WebViewClient behaviours
fun configureWebViewBehavior(
    webView: WebView,
    chapterPath: String,
    onClick: () -> Unit,
    viewModel: BookViewModel
) {
    // saves the scroll position whenever the user scrolls
    webView.setOnScrollChangeListener { _, _, scrollY, _, _ ->
        viewModel.saveChapterScroll(chapterPath, scrollY)
    }
    // toggles the system bars (onClick!)
    webView.setOnTouchListener { v, event ->
        if (event.action == MotionEvent.ACTION_UP) {
            v.performClick()
            onClick()
        }
        false // allow normal WebView behavior
    }

    webView.webViewClient = object : WebViewClient() {
        override fun onPageCommitVisible(view: WebView?, url: String?) {
            super.onPageCommitVisible(view, url) // https://developer.android.com/reference/android/webkit/WebViewClient#onPageCommitVisible(android.webkit.WebView,%20java.lang.String)
            view?.post { // https://developer.android.com/reference/android/widget/ScrollView
                val savedScroll = viewModel.getChapterScroll(chapterPath)
                if (savedScroll > 0 && view.scrollY != savedScroll) {
                    view.scrollTo(0, savedScroll)
                }
            }
        }
    }
}

fun updateWebViewScroll(webView: WebView, chapterPath: String, viewModel: BookViewModel) {
    webView.post {
        val savedScroll = viewModel.getChapterScroll(chapterPath)
        if (savedScroll > 0 && webView.scrollY != savedScroll) {
            webView.scrollTo(0, savedScroll)
        }
    }
}
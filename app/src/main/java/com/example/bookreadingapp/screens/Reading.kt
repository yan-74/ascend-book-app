package com.example.bookreadingapp.screens


import android.content.Context
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import com.example.bookreadingapp.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.ui.BookViewModel
import java.io.File
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView


@Composable
// https://developer.android.com/develop/ui/views/layout/immersive#kotlin
fun ReadingScreen(viewModel: BookViewModel, toggleSystemBars: () -> Unit) {
    // https://developer.android.com/training/wearables/compose/screen-size?version=3
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp // width for each chapter column/page !
    val chapters by viewModel.searchChapters.collectAsState(emptyList())
    if (chapters.isEmpty()) return

    // https://developer.android.com/reference/kotlin/androidx/compose/foundation/lazy/package-summary#LazyRow(androidx.compose.ui.Modifier,androidx.compose.foundation.lazy.LazyListState,androidx.compose.foundation.layout.PaddingValues,kotlin.Boolean,androidx.compose.foundation.layout.Arrangement.Horizontal,androidx.compose.ui.Alignment.Vertical,androidx.compose.foundation.gestures.FlingBehavior,kotlin.Boolean,kotlin.Function1)
    val lazyListState = rememberLazyListState()
    // goes to the currently selected chapter when the screen first loads
    //  or when the chapter list or currentChapterIndex changes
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
    // reads the chapter html content
    val html = remember(chapterPath) { File(chapterPath).readText(Charsets.UTF_8) }

    AndroidView( // https://developer.android.com/develop/ui/compose/migrate/interoperability-apis/views-in-compose
        // creates the WebView once
        factory = { createConfiguredWebView(context, chapterPath, html, onClick, viewModel) },
        // updates the scroll position
        update = { updateWebViewScroll(it, chapterPath, viewModel) }
    )
}

// creates a WebView with basic configuration and loads chapter content
fun createConfiguredWebView(context: Context, chapterPath: String, html: String, onClick: () -> Unit, viewModel: BookViewModel): WebView {
    val webView = WebView(context).apply {
        settings.apply {
            allowFileAccess = true
            allowContentAccess = true
            allowFileAccessFromFileURLs = true
            allowUniversalAccessFromFileURLs = true
            javaScriptEnabled = true
        }
        // loads the chapter html
        val baseUrl = "file://${File(chapterPath).parent}/"
        Log.d("WebViewBaseURL", baseUrl)
        loadDataWithBaseURL(baseUrl, html, "text/html", "utf-8", null)
    }
    // see function below!
    configureWebViewBehavior(webView, chapterPath, onClick, viewModel)
    return webView
}

// sets the scroll saving, click handling + WebViewClient behaviours
fun configureWebViewBehavior(webView: WebView, chapterPath: String, onClick: () -> Unit, viewModel: BookViewModel) {
    // saves the scroll position whenever the user scrolls
    webView.setOnScrollChangeListener { _, _, scrollY, _, _ ->
        viewModel.saveChapterScroll(chapterPath, scrollY)
    }
    // toggles the system bars (onClick only!)
    // https://developer.android.com/develop/ui/views/touch-and-input/gestures/scroll
    // to detect click: https://developer.android.com/reference/android/view/GestureDetector.OnGestureListener
    // used to only listen to some gestures: https://developer.android.com/reference/android/view/GestureDetector.SimpleOnGestureListener
    val gestureDetector = GestureDetector(webView.context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onSingleTapUp(e: MotionEvent): Boolean {
            onClick() // toggle fullscreen
            return true
        }
        override fun onDown(e: MotionEvent): Boolean {
            return true
        }
    })

    webView.setOnTouchListener { v, event ->
        gestureDetector.onTouchEvent(event)
        false // allow WebView to scroll normally
    }

    // ensures that the saved scroll is restored
    // https://developer.android.com/reference/android/webkit/WebViewClient
    webView.webViewClient = object : WebViewClient() {
        override fun onPageCommitVisible(view: WebView?, url: String?) {
            super.onPageCommitVisible(view, url) // https://developer.android.com/reference/android/webkit/WebViewClient#onPageCommitVisible(android.webkit.WebView,%20java.lang.String)
            view?.post { // https://developer.android.com/reference/android/widget/ScrollView
                val target = viewModel.searchScrollY
                if (target != null) {
                    view.scrollTo(0, target) // scrolls to the snippet !
                    viewModel.searchScrollY = null
                } else {
                    val saved = viewModel.getChapterScroll(chapterPath)
                    if (saved > 0) {
                        view.scrollTo(0, saved)
                    }
                }
            }
        }
    }
}

// restores the scroll position when recompose
fun updateWebViewScroll(webView: WebView, chapterPath: String, viewModel: BookViewModel) {
    webView.post {
        // https://developer.android.com/reference/android/widget/ScrollView
        val savedScroll = viewModel.getChapterScroll(chapterPath)
        if (savedScroll > 0 && webView.scrollY != savedScroll) {
            webView.scrollTo(0, savedScroll)
        }
    }
}

package com.example.bookreadingapp.screens

import android.util.Log
import android.view.MotionEvent
import com.example.bookreadingapp.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.bookreadingapp.ui.BookViewModel
import java.io.File
import java.io.IOException
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


@Composable
// https://developer.android.com/develop/ui/views/layout/immersive#kotlin
fun ReadingScreen(viewModel: BookViewModel, toggleSystemBars: () -> Unit ) {
    val chapters = viewModel.searchChapters.collectAsState(emptyList())
    // https://developer.android.com/reference/kotlin/androidx/compose/foundation/lazy/package-summary#LazyRow(androidx.compose.ui.Modifier,androidx.compose.foundation.lazy.LazyListState,androidx.compose.foundation.layout.PaddingValues,kotlin.Boolean,androidx.compose.foundation.layout.Arrangement.Horizontal,androidx.compose.ui.Alignment.Vertical,androidx.compose.foundation.gestures.FlingBehavior,kotlin.Boolean,kotlin.Function1)
    val lazyListState = rememberLazyListState(
        // makes it so that users start reading from the chapter chosen in the table of contents
        initialFirstVisibleItemIndex = viewModel.currentChapterIndex
    )
    LazyRow(state = lazyListState,
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.secondary)) {

        // https://developer.android.com/develop/ui/compose/lists
        // displays each chapter in a horizontally scrollable list
        itemsIndexed(chapters.value) { index, chapter ->
            ChapterColumn(
                title = chapter.chapterTitle,
                chapterNum = index + 1,
                chapterPath = chapter.chapterPath,
                onClick = toggleSystemBars,
                modifier = Modifier.fillParentMaxSize()
            )
        }
    }
}

@Composable
fun ChapterColumn(title: String, chapterNum: Int, chapterPath: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
//    var chapterContent by remember { mutableStateOf("") }
//    LaunchedEffect(chapterPath) { // week 10 slides
//        try { // reads the chapter content
//            // https://www.baeldung.com/kotlin/read-file
//            chapterContent = File(chapterPath).readText(Charsets.UTF_8)
//        } catch (e: IOException) {
//            Log.e("ReadingScreen", "Failed to read content from $chapterPath", e)
//            chapterContent = "Error loading content :("
//        }
//    }
    // displays a single chapter page/column
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
        modifier = modifier
            .padding(horizontal = dimensionResource(R.dimen.padding_small))
            .verticalScroll(rememberScrollState())
            .background(color = MaterialTheme.colorScheme.background)
            // https://developer.android.com/develop/ui/compose/touch-input/pointer-input/tap-and-press
            .clickable(onClick = onClick)
    ) {
        Text(
            text = title,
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
        LocalHtmlWebView(chapterPath, onClick)

    }

}

@Composable
fun LocalHtmlWebView(chapterPath: String, onClick: () -> Unit) {
    val context = LocalContext.current
    val html by produceState(initialValue = "") {
        value = withContext(Dispatchers.IO) {
            File(chapterPath).readText(Charsets.UTF_8)
        }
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
                loadDataWithBaseURL(
                    baseUrl, // base URL for relative links
                    html,
                    "text/html",
                    "utf-8",
                    null
                )
                onClick?.let { click ->
                    setOnTouchListener { v, event ->
                        if (event.action == MotionEvent.ACTION_UP) {
                            v.performClick()
                            click()
                        }
                        false // allow normal WebView behavior too
                    }
                }
            }
        }
    )
}
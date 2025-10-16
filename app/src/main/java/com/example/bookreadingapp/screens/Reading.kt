package com.example.bookreadingapp.screens

import com.example.bookreadingapp.R
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.bookreadingapp.ui.BookItem
import com.example.bookreadingapp.ui.BookViewModel
import androidx.compose.foundation.lazy.rememberLazyListState



@Composable
// https://developer.android.com/develop/ui/views/layout/immersive#kotlin
fun ReadingScreen(book: BookItem, initialChapter: Int, onToggleImmersive: () -> Unit ) {
    // https://developer.android.com/reference/kotlin/androidx/compose/foundation/lazy/package-summary#LazyRow(androidx.compose.ui.Modifier,androidx.compose.foundation.lazy.LazyListState,androidx.compose.foundation.layout.PaddingValues,kotlin.Boolean,androidx.compose.foundation.layout.Arrangement.Horizontal,androidx.compose.ui.Alignment.Vertical,androidx.compose.foundation.gestures.FlingBehavior,kotlin.Boolean,kotlin.Function1)
    val lazyListState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialChapter
    )
    LazyRow(state = lazyListState,
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.secondary)) {
        // https://developer.android.com/develop/ui/compose/lists
        itemsIndexed(book.chapters) { index, chapter ->
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillParentMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = dimensionResource(R.dimen.padding_small))
                    .verticalScroll(rememberScrollState())
                    // https://developer.android.com/develop/ui/compose/touch-input/pointer-input/tap-and-press
                    .clickable { onToggleImmersive() }
                    .background(color = MaterialTheme.colorScheme.background)
            ) {
                Text(text = book.title, // to change when actual parsing is done!
                    color = MaterialTheme.colorScheme.scrim,
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.padding(
                        top = dimensionResource(R.dimen.screen_top),
                        bottom = dimensionResource(R.dimen.padding_medium)
                    )
                )
                Text(text = chapter, // also to be changed
                    style = MaterialTheme.typography.bodyLarge,
                    // https://developer.android.com/reference/kotlin/androidx/compose/ui/text/style/TextAlign
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.padding_medium))
                )
            }
        }
    }
}


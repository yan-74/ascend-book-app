package com.example.bookreadingapp.ui.screens

import com.example.bookreadingapp.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.bookreadingapp.NavRoutes
import com.example.bookreadingapp.ui.BookViewModel
import androidx.compose.runtime.getValue


@Composable
fun TableOfContents(navController: NavController, viewModel: BookViewModel, toggleSystemBars: () -> Unit) {
    val chapters by viewModel.searchChapters.collectAsState(emptyList())

    Column(modifier = Modifier.fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_medium))
            .verticalScroll(rememberScrollState())
            //when screen is tapped/clicked, call toggleBars callback which hides bars
            .clickable(onClick = toggleSystemBars)
            .background(color = MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(id = R.string.table_title),
            modifier = Modifier
                .padding(bottom = dimensionResource(R.dimen.padding_large),
                    top = dimensionResource(R.dimen.padding_large)
                )
                .testTag("tableTitle"),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold
            )
        )
        //callback function that navigates to reading screen on chapter click
        ChapterList(chapterTitles = chapters.map { it.chapterTitle }) { chapterIndex ->
            viewModel.selectChapter(chapterIndex)
            navController.navigate(NavRoutes.Reading.route)
        }
    }
}

//list of all chapters in the book
@Composable
fun ChapterList(chapterTitles: List<String>, onChapterClick: (Int) -> Unit){
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = dimensionResource(R.dimen.padding_small))
            .testTag("chaptersList")
    ) {
        //loops through all chapters in a book and displays them
        chapterTitles.forEachIndexed { i, title ->
            Text(text=title,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clickable { onChapterClick(i) }
                    .testTag("chapterItem_${i + 1}")
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium)))
        }
    }
}
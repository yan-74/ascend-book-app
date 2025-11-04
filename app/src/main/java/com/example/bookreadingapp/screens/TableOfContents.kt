package com.example.bookreadingapp.screens

import com.example.bookreadingapp.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.lifecycle.ViewModel
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
//import com.example.bookreadingapp.MainScreen
import com.example.bookreadingapp.NavRoutes
import com.example.bookreadingapp.ui.BookItem
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.theme.BookReadingAppTheme

@Composable
fun TableOfContents(navController: NavController, viewModel: BookViewModel, toggleSystemBars: () -> Unit) {
    //get current book from viewmodel to display chapters from
    val book = viewModel.currentBook
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_medium))
            .verticalScroll(rememberScrollState())
            //when screen is tapped/clicked, call toggleBars callback which hides bars
            .clickable(onClick = toggleSystemBars)
            .background(color = MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(id = R.string.table_title),
            modifier = Modifier
                .padding(bottom = dimensionResource(R.dimen.padding_large), top = dimensionResource(R.dimen.padding_large))
                .testTag("tableTitle"),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold
            )
        )
        //callback function that navigates to reading screen on chapter click
        if (book != null) {
            ChapterList(book = book, onChapterClick = { chapterIndex ->
                viewModel.currentChapterIndex = chapterIndex
                navController.navigate(NavRoutes.Reading.route)
            })
        }
    }
}

//list of all chapters in the book
@Composable
fun ChapterList(book: BookItem, onChapterClick: (Int) -> Unit){
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chaptersList")
    ) {
        //loops through all chapters in a book and displays them
        for((i, title) in book.chapterTitles.withIndex()){
            Text(
                text=title,
                modifier = Modifier.clickable { onChapterClick(i) }
                    .testTag("chapterItem_${i+1}")
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium)))
        }
    }
}
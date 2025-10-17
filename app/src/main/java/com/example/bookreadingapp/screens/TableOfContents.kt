package com.example.bookreadingapp.screens

import com.example.bookreadingapp.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
//import com.example.bookreadingapp.MainScreen
import com.example.bookreadingapp.NavRoutes
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.theme.BookReadingAppTheme

@Composable
fun TableOfContents(
    navController: NavController,
    viewModel: BookViewModel,
    toggleSystemBars: () -> Unit
) {
    val book = viewModel.currentBook

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .clickable(onClick = toggleSystemBars)
            .background(color = MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = stringResource(R.string.app_logo),
            modifier = Modifier
                .size(100.dp)
                .padding(bottom = 16.dp)
        )

        Text(
            text = stringResource(id = R.string.table_title),
            modifier = Modifier
                .padding(bottom = 24.dp)
                .testTag("tableTitle"),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold
            )
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chaptersList")
        ) {
            for(i in book.chapters.indices){
                Text(
                    text="Chapter ${i+1}",
                    modifier = Modifier.clickable {
                        viewModel.currentChapterIndex = i
                        navController.navigate(NavRoutes.Reading.route)
                    }
                        .testTag("chapterItem_${i+1}")
                )
                Spacer(modifier = Modifier.width(16.dp))
            }
        }
    }
}

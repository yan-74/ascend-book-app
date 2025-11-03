package com.example.bookreadingapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.bookreadingapp.R
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.DownloadViewModel
import androidx.compose.runtime.getValue
import com.example.bookreadingapp.NavRoutes

@Composable
fun Download(navController: NavController, viewModel: BookViewModel, downloadViewModel: DownloadViewModel) {
    val books by downloadViewModel.books.collectAsState()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("DownloadScreen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.testTag("DownloadColumn")
        ) {
            CustomTextField(
                title = stringResource(R.string.set_url),
                textState = viewModel.itemName,
                onTextChange = viewModel.onItemNameChange,
                modifier = Modifier.testTag("UrlTextField")
            )
            Button(
                onClick = {
                    val input = viewModel.itemName.trim() // to remove trailing spaces
                    downloadViewModel.setupDownload(input)
                    viewModel.onItemNameChange("") // clears text field after adding
                    navController.navigate(NavRoutes.Home.route)
                },
                modifier = Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
                    .testTag("AddBookButton")
            ) {
                Text(text = stringResource(R.string.add_book))
            }
        }
    }
}

@Composable
fun CustomTextField(
    title: String,
    textState: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = textState,
        onValueChange = { onTextChange(it) },
        singleLine = true,
        label = { Text(title) },
        modifier = modifier.padding(10.dp),
        textStyle = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp
        )
    )
}

package com.example.bookreadingapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookreadingapp.R
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.DownloadViewModel


@Composable
fun Download(viewModel: BookViewModel, downloadViewModel: DownloadViewModel) {
    val snackbarHostState = remember { SnackbarHostState() }
    // https://developer.android.com/develop/ui/compose/side-effects
    LaunchedEffect(Unit) { // resets UI state when screen first launches
        downloadViewModel.progressMessage.value = ""
        downloadViewModel.isDownloading.value = false
    }
    // https://developer.android.com/develop/ui/compose/components/snackbar
    Scaffold(snackbarHost = { SnackbarHost(hostState = snackbarHostState) }) { padding ->
        Box(
            modifier = Modifier.fillMaxSize()
                .padding(padding)
                .testTag("DownloadScreen"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.testTag("DownloadColumn")
            ) {
                // shows download progress (spinner + message)
                DownloadProgress(downloadViewModel, snackbarHostState)
                // input text field + button for adding a new book url
                DownloadInput(viewModel, downloadViewModel)
            }
        }
    }
}

@Composable
fun DownloadProgress(downloadViewModel: DownloadViewModel, snackbarHostState: SnackbarHostState) {
    val message = downloadViewModel.progressMessage.value
    val isDownloading = downloadViewModel.isDownloading.value

    if (isDownloading) {
        // https://developer.android.com/reference/com/google/android/material/progressindicator/CircularProgressIndicator
        CircularProgressIndicator(modifier = Modifier.size(70.dp))
        // shows snackbar if a progress message is available
        LaunchedEffect(message) {
            if (message.isNotBlank()) {
                snackbarHostState.showSnackbar(message)
            }
        }
        // displays the message under the spinner
        if (message.isNotBlank()) {
            Text(text = message,
                modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
fun DownloadInput(viewModel: BookViewModel, downloadViewModel: DownloadViewModel) {
    val input = viewModel.input
    // for entering the new book url
    CustomTextField(title = stringResource(R.string.set_url),
        textState = input,
        onTextChange = { newText -> viewModel.onInputChange(newText) },
        modifier = Modifier.testTag("UrlTextField")
    )
    Button( // to start downloading
        onClick = {
            val trimmedInput = input.trim()
            if (trimmedInput.isNotEmpty()) {
                downloadViewModel.setupDownload(trimmedInput)
                viewModel.onInputChange("") // clear text field
            }
        },
        modifier = Modifier.fillMaxWidth()
            .padding(top = 16.dp)
            .testTag("AddBookButton")
    ) {
        Text(text = stringResource(R.string.add_book))
    }
}


@Composable
fun CustomTextField(title: String, textState: String, onTextChange: (String) -> Unit, modifier: Modifier = Modifier) {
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

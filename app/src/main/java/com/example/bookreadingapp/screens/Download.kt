package com.example.bookreadingapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.runtime.getValue

@Composable
fun Download(viewModel: BookViewModel, downloadViewModel: DownloadViewModel) {
    val snackbarHostState = remember { SnackbarHostState() }
    val message = downloadViewModel.progressMessage.value
    val isDownloading = downloadViewModel.isDownloading.value

    // https://developer.android.com/develop/ui/compose/side-effects
    LaunchedEffect(Unit) { // resets ui state
        downloadViewModel.progressMessage.value = ""
        downloadViewModel.isDownloading.value = false
    }
    Scaffold( // https://developer.android.com/develop/ui/compose/components/snackbar
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()
                .testTag("DownloadScreen"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.testTag("DownloadColumn")
            ) {
                if (isDownloading) {
                    // https://developer.android.com/reference/com/google/android/material/progressindicator/CircularProgressIndicator
                    CircularProgressIndicator(modifier = Modifier.size(70.dp))
                    LaunchedEffect(message) {
                        if (message.isNotBlank()) {
                            snackbarHostState.showSnackbar(message)
                        }
                    }
                    if (message.isNotBlank()) {
                        Text(text = message)
                    }
                }
                CustomTextField(
                    title = stringResource(R.string.set_url),
                    textState = viewModel.input,
                    onTextChange = { newText -> viewModel.onInputChange(newText) },
                    modifier = Modifier.testTag("UrlTextField")
                )
                Button(
                    onClick = {
                        val input = viewModel.input.trim() // to remove trailing spaces
                        if (input.isNotEmpty()) {
                            downloadViewModel.setupDownload(input)
                            viewModel.onInputChange("") // clears text field after adding
                        }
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

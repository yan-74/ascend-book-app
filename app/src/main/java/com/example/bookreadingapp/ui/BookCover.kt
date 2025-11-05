package com.example.bookreadingapp.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.bookreadingapp.R

@Composable
// https://developer.android.com/codelabs/basic-android-kotlin-compose-load-images#2
fun BookCover(coverPath: String?, modifier: Modifier = Modifier) {
    AsyncImage(
        model = ImageRequest.Builder(context = LocalContext.current)
            .data(coverPath)
            .crossfade(true)
            .build(),
        error = painterResource(R.drawable.ic_broken_image),
        placeholder = painterResource(R.drawable.loading_img),
        contentDescription = "Book cover image",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(width = 200.dp, height = 250.dp)
    )
}
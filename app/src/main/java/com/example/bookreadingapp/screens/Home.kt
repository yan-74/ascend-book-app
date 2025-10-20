package com.example.bookreadingapp.screens

import com.example.bookreadingapp.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookreadingapp.NavRoutes
import com.example.bookreadingapp.ui.BookItem
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.theme.shapes

@Composable
fun Home(navController: NavController, viewModel: BookViewModel) {
    val bookList = viewModel.bookList
    Column(modifier = Modifier.fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_medium))
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painter = painterResource(id = R.drawable.logo),
            contentDescription = stringResource(R.string.app_logo),
            modifier = Modifier.size(dimensionResource(R.dimen.logo_size))
                .padding(bottom = dimensionResource(R.dimen.padding_medium))
        )
        Text(text = stringResource(id = R.string.intro),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_large))
                .testTag("intro_tag")
        )
        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                modifier = Modifier.fillMaxSize()
                    .padding(top = dimensionResource(R.dimen.padding_medium))
        ) { for (book in bookList) {
                BookRow(book = book, navController = navController, viewModel = viewModel)
            }
            Button(onClick = { navController.navigate(NavRoutes.Download.route) },
                modifier = Modifier.fillMaxWidth()
                    .padding(top = dimensionResource(R.dimen.padding_medium))
                    .testTag("button_tag")
            ) {
                Text(text = stringResource(R.string.go_download))
            }
        }
    }
}

@Composable
fun BookRow(book: BookItem, navController: NavController, viewModel: BookViewModel) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.padding_small))
            .background(MaterialTheme.colorScheme.surfaceBright, shape = shapes.medium)
            .border(width = dimensionResource(R.dimen.outline),
                color = MaterialTheme.colorScheme.outline,
                shape = shapes.medium)
    ) {
        Image(painter = painterResource(id = book.imageResourceId),
            contentDescription = stringResource(R.string.book_cover),
            modifier = Modifier.height(dimensionResource(R.dimen.book_height))
                .width(dimensionResource(R.dimen.book_width))
                .clickable {
                    navController.navigate(NavRoutes.Table.route)
                    viewModel.changeCurrentBook(book)
                }
        )
        Text(text = "${stringResource(R.string.last_accessed)} ${10 / 14 / 2025}",
            modifier = Modifier.padding(start = dimensionResource(R.dimen.none), top = dimensionResource(R.dimen.none),
                                        end = dimensionResource(R.dimen.padding_small), bottom = dimensionResource(R.dimen.none)))
    }
}
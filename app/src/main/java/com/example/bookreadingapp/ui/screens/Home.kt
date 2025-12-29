package com.example.bookreadingapp.ui.screens

import com.example.bookreadingapp.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import com.example.bookreadingapp.NavRoutes
import com.example.bookreadingapp.data.Book
import com.example.bookreadingapp.ui.BookCover
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.theme.shapes
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.getValue
import com.example.bookreadingapp.ui.SearchViewModel

@Composable
fun HomeHeader() {
    // our apps logo
    Image(painter = painterResource(id = R.drawable.logo),
        contentDescription = stringResource(R.string.app_logo),
        modifier = Modifier
            .size(120.dp)
            .padding(bottom = 16.dp)
    )
    Text(text = stringResource(id = R.string.intro),
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .padding(bottom = 24.dp)
            .testTag("intro_tag")
    )
}

@Composable
fun Home(navController: NavController, viewModel: BookViewModel, searchViewModel: SearchViewModel) {
    // observes the list of downloaded books and loading state
    val downloadedBooks by viewModel.allBooks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val locale = Locale.getDefault()

    Column(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()), // scrollable !
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HomeHeader() // logo + intro
        if (isLoading) {
            // https://developer.android.com/reference/com/google/android/material/progressindicator/CircularProgressIndicator
            CircularProgressIndicator(modifier = Modifier.size(70.dp)) // shows loading spinner
        }
        BookList(downloadedBooks, locale, navController, viewModel, searchViewModel) // displays our list of books
        AddBookButton(navController) // to add a new book
    }
}

@Composable
fun BookList(books: List<Book>, locale: Locale, navController: NavController, viewModel: BookViewModel, searchViewModel: SearchViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), // spacing between books
        modifier = Modifier.fillMaxWidth())
    {
        books.forEach { book ->
            BookRow(locale = locale, book = book, navController = navController, viewModel = viewModel, searchViewModel = searchViewModel)
        }
    }
}

@Composable
fun BookRow(locale: Locale, book: Book, navController: NavController, viewModel: BookViewModel, searchViewModel: SearchViewModel) {
    Row(verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.padding_small))
            .background(MaterialTheme.colorScheme.surfaceBright, shape = shapes.medium)
            .border(width = dimensionResource(R.dimen.outline),
                color = MaterialTheme.colorScheme.outline,
                shape = shapes.medium)
            .testTag("book_tag")
    ) {
        // book cover with navigation when clicked!
        BookCover(coverPath = book.bookCoverPath,
            modifier = Modifier.clickable {
                viewModel.selectBook(book, searchViewModel)
                navController.navigate(NavRoutes.Table.route)
            }
        )
        // date info (last accessed or date added)
        BookDateInfo(book = book, locale = locale)
    }
}

@Composable
fun BookDateInfo(book: Book, locale: Locale) {
    // decides which date to show
    val dateToShow: Date
    val labelText: String
    if (book.lastAccessed == null) {
        dateToShow = book.dateAdded
        labelText = "Date Added:"
    } else {
        dateToShow = book.lastAccessed!! // https://kotlinlang.org/docs/keyword-reference.html#operators-and-special-symbols
        labelText = "Last Accessed:"
    }
    // https://gitlab.com/crdavis/numberdatecurrencyinternationalization/-/blob/master/app/src/main/java/com/example/numberdatecurrencyinternationalization/MainActivity.kt?ref_type=heads
    // formats the date display and localizes
    val dateFormatter = DateFormat.getDateInstance(DateFormat.MEDIUM, locale)
    val formattedDate = dateFormatter.format(dateToShow)

    Column {
        Text(text = labelText, style = MaterialTheme.typography.labelLarge)
        Text(text = formattedDate,
            modifier = Modifier.padding(start = dimensionResource(R.dimen.none), top = dimensionResource(R.dimen.none),
                end = dimensionResource(R.dimen.padding_small), bottom = dimensionResource(R.dimen.none)
            )
        )
    }
}

@Composable
fun AddBookButton(navController: NavController) {
    // navigates to the Download screen
    Button(onClick = { navController.navigate(NavRoutes.Download.route) },
        modifier = Modifier.fillMaxWidth()
            .padding(top = 16.dp)
            .testTag("button_tag")
    ) {
        Text(text = stringResource(R.string.add_book))
    }
}
package com.example.bookreadingapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.bookreadingapp.R
import com.example.bookreadingapp.ui.SearchViewModel
import com.example.bookreadingapp.ui.theme.shapes
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.navigation.NavHostController
import com.example.bookreadingapp.NavRoutes
import com.example.bookreadingapp.ui.BookViewModel


@Composable
fun SearchScreen(searchViewModel: SearchViewModel, bookViewModel: BookViewModel,  navController: NavHostController) {
    var searchedContent by rememberSaveable { mutableStateOf("") } // current input value
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        OutlinedTextField( // so users can input what content they want to search for
            value = searchedContent,
            onValueChange = { searchedContent = it },
            label = {
                Text(text = stringResource(R.string.search_for_content),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .testTag("search_tag")
                )
            },
            colors = TextFieldDefaults.colors(
                //https://developer.android.com/reference/kotlin/androidx/compose/material3/TextFieldColors
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceBright,
                focusedIndicatorColor = MaterialTheme.colorScheme.tertiary,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.tertiary,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedLabelColor = MaterialTheme.colorScheme.tertiary
            ),
            shape = shapes.medium,
            modifier = Modifier
                .testTag("search_input")
                .padding(top = dimensionResource(R.dimen.padding_verylarge))
        )
        SearchButton(searchedContent, searchViewModel)
        SnippetList(searchViewModel,
            onSnippetClicked = { snippetIndex ->
                searchViewModel.onSnippetClick(snippetIndex, bookViewModel)
                navController.navigate(NavRoutes.Reading.route)
            }
        )
    }
}

@Composable
fun SearchButton(input: String, searchViewModel: SearchViewModel) {
    Button(modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_medium)),
        onClick = {
            if (input.isNotBlank()) {
                searchViewModel.searchForWord(input)
            }
        }
    ) {
        Text(stringResource(R.string.search))
    }
}

@Composable
fun SnippetList(searchViewModel: SearchViewModel, onSnippetClicked: (Int) -> Unit) {
    val snippets = searchViewModel.snippets
    val word = searchViewModel.word
    LazyColumn(modifier = Modifier.fillMaxWidth()
        .testTag("search_results"),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        itemsIndexed(snippets) { index, snippet ->
            Box(modifier = Modifier.fillMaxWidth()
                .clickable {
                    onSnippetClicked(index)
                }
                .padding(dimensionResource(R.dimen.padding_small))
                .background(color = MaterialTheme.colorScheme.surfaceBright,
                    shape = shapes.medium)
                .padding(dimensionResource(R.dimen.padding_small))
                .testTag("search_item")
            ) {
                // https://developer.android.com/develop/ui/compose/text/style-text#multiple-styles
                // https://developer.android.com/reference/kotlin/androidx/compose/ui/text/SpanStyle
                Text(text = buildAnnotatedString { // buildAnnotatedString + SpanStyle to highlight the word!
                    var startIndex = 0
                    while (true) {
                        val wordPosition = snippet.indexOf(word, startIndex, ignoreCase = true)
                        if (wordPosition == -1) {
                            append(snippet.substring(startIndex))
                            break
                        }
                        append(snippet.substring(startIndex, wordPosition))
                        withStyle(style = SpanStyle(background = MaterialTheme.colorScheme.tertiaryContainer)) {
                            append(snippet.substring(wordPosition, wordPosition + word.length))
                        }
                        startIndex = wordPosition + word.length
                    }
                }, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
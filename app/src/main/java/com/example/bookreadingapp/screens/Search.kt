package com.example.bookreadingapp.screens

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


@Composable
fun SearchScreen(searchViewModel: SearchViewModel) {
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
                    style = MaterialTheme.typography.labelLarge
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
            modifier = Modifier.testTag("searchTextField")
                .padding(top = dimensionResource(R.dimen.padding_verylarge))
        )
        SearchButton(searchedContent, searchViewModel)
        SnippetList(searchViewModel)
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
        Text("Search")
    }
}

@Composable
fun SnippetList(searchViewModel: SearchViewModel) {
    val snippets = searchViewModel.snippets
    val word = searchViewModel.word
    LazyColumn(modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        itemsIndexed(snippets) { index, snippet ->
            Box(modifier = Modifier.fillMaxWidth()
                .clickable {
                    // tbd making it go to the right position
                }
                .padding(dimensionResource(R.dimen.padding_small))
                .background(color = MaterialTheme.colorScheme.surfaceBright,
                            shape = shapes.medium)
                .padding(dimensionResource(R.dimen.padding_small))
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
package com.example.bookreadingapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class BookViewModel : ViewModel() {
    var itemName by  mutableStateOf("")
    val onItemNameChange = { text: String -> itemName = text }
}
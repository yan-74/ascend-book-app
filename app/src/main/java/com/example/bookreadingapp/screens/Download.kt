package com.example.bookreadingapp.screens

import com.example.bookreadingapp.R
import androidx.compose.foundation.Image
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
//import com.example.bookreadingapp.MainScreen
import com.example.bookreadingapp.NavRoutes
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.ui.theme.BookReadingAppTheme

@Composable
fun Download(
    navController: NavController,
    viewModel: BookViewModel
){
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CustomTextField(
                title = stringResource(R.string.set_url), textState = viewModel.itemName,
                onTextChange = viewModel.onItemNameChange
            )
            Button(
                onClick = {},
                modifier = Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.add_book))
            }
        }
    }
}

@Composable
fun CustomTextField (title: String, textState: String, onTextChange: (String) -> Unit)
{
    OutlinedTextField (value = textState, onValueChange = { onTextChange(it) },
        singleLine = true,
        label = { Text(title) },
        modifier = Modifier.padding(10.dp),
        textStyle = TextStyle (fontWeight = FontWeight.Bold, fontSize = 30.sp)
    )
}
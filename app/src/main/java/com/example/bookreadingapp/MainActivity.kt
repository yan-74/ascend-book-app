package com.example.bookreadingapp

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookreadingapp.screens.ReadingScreen
import com.example.bookreadingapp.ui.theme.BookReadingAppTheme
import androidx.navigation.compose.NavHost
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.bookreadingapp.screens.Download
import com.example.bookreadingapp.screens.Home
import com.example.bookreadingapp.screens.SearchScreen
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.screens.TableOfContents
import com.example.bookreadingapp.ui.BookItem


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BookReadingAppTheme {
                // https://developer.android.com/codelabs/jetpack-compose-theming#3
                Surface(modifier = Modifier, tonalElevation = 5.dp) {
                    MainScreen()
            }
        }
    }
}


@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val factory = viewModelFactory { initializer { BookViewModel() } }
    val viewModel: BookViewModel = viewModel(factory = factory)
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Home.route,
        modifier = modifier
    )
    {
        composable(NavRoutes.Home.route) {
            Home(navController = navController)
        }
        composable(NavRoutes.Download.route) {
            Download(navController = navController, viewModel = viewModel)
        }
        composable(NavRoutes.Table.route) {
            TableOfContents(navController = navController)
        }
        composable(NavRoutes.Search.route) {
//            ChangeList(navController = navController, viewModel = viewModel)
        }

        composable(NavRoutes.Reading.route) {
//            ChangeList(navController = navController, viewModel = viewModel)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BookReadingAppTheme {
        MainScreen(modifier = Modifier)
    }
}}


@Preview(showBackground = true)
@Composable
fun ReadingPreview() {
    val viewModel = remember { BookViewModel() }
    val sampleBook = viewModel.bookList.first()

    BookReadingAppTheme {
        ReadingScreen(
            book = sampleBook,
            onToggleImmersive = {}
        )
    }
}




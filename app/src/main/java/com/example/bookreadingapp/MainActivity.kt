package com.example.bookreadingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bookreadingapp.screens.ReadingScreen
import com.example.bookreadingapp.ui.theme.BookReadingAppTheme
import androidx.navigation.compose.NavHost
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bookreadingapp.screens.Download
import com.example.bookreadingapp.screens.Home
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.screens.TableOfContents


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
            Home(navController = navController, viewModel = viewModel)
        }
        composable(NavRoutes.Download.route) {
            Download(navController = navController, viewModel = viewModel)
        }
        composable(NavRoutes.Table.route) {
            TableOfContents(navController = navController, viewModel = viewModel)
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
            initialChapter = 1,
            onToggleImmersive = {}
        )
    }
}




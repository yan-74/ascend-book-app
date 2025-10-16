package com.example.bookreadingapp

import androidx.compose.runtime.getValue
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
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
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.bookreadingapp.screens.Download
import com.example.bookreadingapp.screens.Home
import com.example.bookreadingapp.screens.SearchScreen
import com.example.bookreadingapp.ui.BookViewModel
import com.example.bookreadingapp.screens.TableOfContents
import com.example.bookreadingapp.ui.NavBarItems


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
        Scaffold(
            bottomBar = { BottomNavigationBar(navController) }
        ){ innerPadding ->
            Row(modifier = Modifier.padding(innerPadding)) {
                NavigationRailComponent(navController = navController)
                NavigationHost(
                    viewModel = viewModel,
                    navController = navController
                )
            }
        }

    }

    @Composable
    fun NavigationRailComponent(navController: NavController) {
        NavigationRail {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoutes = backStackEntry?.destination?.route
            NavBarItems.BarItems.forEach { navItem ->
                NavigationRailItem(
                    selected = currentRoutes == navItem.route,
                    onClick = { navController.navigate(navItem.route) },
                    icon = {
                        Icon(navItem.image, contentDescription = navItem.title)
                    },
                    label = {
                        Text(text = navItem.title)
                    }
                )
            }
        }
    }

    @Composable
    fun BottomNavigationBar(navController: NavHostController) {
        NavigationBar {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoutes = backStackEntry?.destination?.route
            NavBarItems.BarItems.forEach { navItem ->
                NavigationBarItem(
                    selected = currentRoutes == navItem.route,
                    onClick = {
                        navController.navigate(navItem.route)
                    },
                    icon = {
                        Icon(
                            imageVector = navItem.image,
                            contentDescription = navItem.title
                        )
                    },
                    label = {
                        Text(text = navItem.title)
                    },
                )
            }
        }
    }

    @Composable
    fun NavigationHost(
        navController: NavHostController,
        viewModel: BookViewModel,
        modifier: Modifier = Modifier
    ) {
        NavHost(
            navController = navController,
            startDestination = NavRoutes.Home.route,
            modifier = modifier
        ) {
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
                 SearchScreen(navController = navController)
            }

            composable(NavRoutes.Reading.route) {
//                 ReadingScreen(navController = navController, viewModel = viewModel)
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




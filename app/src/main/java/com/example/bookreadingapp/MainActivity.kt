package com.example.bookreadingapp

import androidx.compose.runtime.getValue
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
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
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Companion.Compact
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Companion.Expanded
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Companion.Medium
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.bookreadingapp.data.repository.FileRepository
import com.example.bookreadingapp.ui.DownloadViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint
import android.content.Context
import android.util.Log
import com.example.bookreadingapp.data.repository.SearchRepository
import com.example.bookreadingapp.ui.SearchViewModel
import com.example.bookreadingapp.ui.TTSViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    //boolean variable that determines if bars should show or disappear
    var barsVisible = mutableStateOf(true)

    lateinit var toggleSystemBars: () -> Unit

    //https://developer.android.com/develop/ui/views/layout/immersive
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //create insets controller
        val windowInsetsController =
            WindowCompat.getInsetsController(window, window.decorView)
        //set behavior to show bars on swipe
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        //callback function that hide/shows based on barsVisible
        toggleSystemBars = {
            if(barsVisible.value){
                windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
            }else{
                windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
            }
            barsVisible.value = !barsVisible.value
        }

        enableEdgeToEdge()
        setContent {
            BookReadingAppTheme {
                // https://developer.android.com/codelabs/jetpack-compose-theming#3
                Surface(modifier = Modifier, tonalElevation = 5.dp) {
                    val windowSize = calculateWindowSizeClass(this)
                    //pass callback and bool to main screen
                    MainScreen(windowSizeClass = windowSize.widthSizeClass, toggleSystemBars=toggleSystemBars, barsVisible = barsVisible.value)
            }
        }
    }
}



@Composable
fun MainScreen(modifier: Modifier = Modifier, windowSizeClass: WindowWidthSizeClass, toggleSystemBars: () -> Unit, barsVisible: Boolean) {
    val navController = rememberNavController()
    val bookViewModel: BookViewModel = hiltViewModel()
    val downloadViewModel: DownloadViewModel = hiltViewModel()
    val searchViewModel: SearchViewModel = hiltViewModel()
    val ttsViewModel: TTSViewModel = hiltViewModel()

    //val directoryContents by downloadViewModel.directoryContents.collectAsState()

    //https://developer.android.com/reference/android/content/SharedPreferences
    val sharedPrefs = LocalContext.current.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val isFirstLaunch = remember {
        sharedPrefs.getBoolean("is_first_launch", true)
    }

    if (isFirstLaunch) {
        //put strings in variables since can't use stringResource inside LaunchedEffect
        val citiesUrl = stringResource(R.string.cities)
        val jekyllUrl = stringResource(R.string.jekyll)
        val frankyUrl = stringResource(R.string.franky)
        Log.d("MainScreen", "Firstlaunch Triggered")
        //download three initial books to display
        LaunchedEffect(Unit) {
            downloadViewModel.setupDownload(citiesUrl)
            downloadViewModel.setupDownload(jekyllUrl)
            downloadViewModel.setupDownload(frankyUrl)
            // Mark first launch as done
            sharedPrefs.edit().putBoolean("is_first_launch", false).apply()
        }
    }

    Scaffold(
        //only show bottom bar if bool == true
        bottomBar = { if (windowSizeClass == Compact && barsVisible) {
            BottomNavigationBar(navController)
        }}
    ){ innerPadding ->
        Row(modifier = Modifier.padding(innerPadding)) {
            //only show nav elements if bool == true
            if (windowSizeClass == Medium && barsVisible){
                NavigationRailComponent(navController = navController)
            }
            if (windowSizeClass == Expanded && barsVisible){
                PermanentNavigationDrawerComponent(viewModel = bookViewModel, downloadViewModel = downloadViewModel, searchViewModel = searchViewModel, ttsViewModel = ttsViewModel, navController = navController, toggleSystemBars = toggleSystemBars)
            }
            NavigationHost(
                viewModel = bookViewModel,
                downloadViewModel = downloadViewModel,
                searchViewModel = searchViewModel,
                ttsViewModel = ttsViewModel,
                navController = navController,
                toggleSystemBars = toggleSystemBars
            )
        }
    }
}

@Composable
fun PermanentNavigationDrawerComponent(viewModel: BookViewModel, ttsViewModel : TTSViewModel,toggleSystemBars: () -> Unit, downloadViewModel: DownloadViewModel, searchViewModel: SearchViewModel, navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoutes = backStackEntry?.destination?.route
    PermanentNavigationDrawer(
        drawerContent = {
            PermanentDrawerSheet {
                Column {
                    Spacer(Modifier.height(12.dp))
                    NavBarItems.BarItems.forEach { navItem ->
                        NavigationDrawerItem(
                            selected = currentRoutes == navItem.route,
                            onClick = {
                                navController.navigate(navItem.route)
                            },
                            icon = {
                                Icon(navItem.image, contentDescription = navItem.title)
                            },
                            label = { Text(text = navItem.title) }
                        )
                    }
                    if (currentRoutes == NavRoutes.Reading.route) {
                        NavigationDrawerItem(
                            selected = currentRoutes == NavRoutes.Search.route,
                            onClick = {
                                navController.navigate(NavRoutes.Search.route)
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search"
                                )
                            },
                            label = {
                                Text(text = "Search")
                            }
                        )
                    }
                }
            } },
        content = {
            Box(modifier = Modifier.fillMaxSize()) {
                //The call to NavigationHost is necessary to display the screen based on the route
                NavigationHost(navController = navController, viewModel = viewModel, downloadViewModel = downloadViewModel, searchViewModel = searchViewModel, ttsViewModel = ttsViewModel, toggleSystemBars = toggleSystemBars)
            }
        }
    )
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
        if (currentRoutes == NavRoutes.Reading.route) {
            NavigationRailItem(
                selected = currentRoutes == NavRoutes.Search.route,
                onClick = {
                    navController.navigate(NavRoutes.Search.route)
                },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search"
                    )
                },
                label = {
                    Text(text = "Search")
                }
            )
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer) {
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
                }
            )
        }
        if (currentRoutes == NavRoutes.Reading.route) {
            NavigationBarItem(
                selected = currentRoutes == NavRoutes.Search.route,
                onClick = {
                    navController.navigate(NavRoutes.Search.route)
                },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search"
                    )
                },
                label = {
                    Text(text = "Search")
                }
            )
        }
    }
}

@Composable
fun NavigationHost(
    navController: NavHostController,
    viewModel: BookViewModel,
    downloadViewModel: DownloadViewModel,
    searchViewModel: SearchViewModel,
    ttsViewModel: TTSViewModel,
    toggleSystemBars: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Home.route,
        modifier = modifier
    ) {
        composable(NavRoutes.Home.route) {
            Home(navController = navController, viewModel = viewModel, searchViewModel = searchViewModel)
        }
        composable(NavRoutes.Download.route) {
            Download(viewModel = viewModel, downloadViewModel = downloadViewModel)
        }
        //pass toggleBar callback function into Table and Reading screens
        composable(NavRoutes.Table.route) {
            TableOfContents(navController = navController, viewModel = viewModel, toggleSystemBars = toggleSystemBars)
        }
        composable(NavRoutes.Reading.route) {
            ReadingScreen(viewModel = viewModel, ttsViewModel = ttsViewModel, toggleSystemBars = toggleSystemBars)
        }
        composable(NavRoutes.Search.route) {
            SearchScreen(searchViewModel = searchViewModel, bookViewModel = viewModel, navController = navController)
        }
    }
}
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BookReadingAppTheme {
        val windowSize = calculateWindowSizeClass(this)
        MainScreen(modifier = Modifier, windowSizeClass = windowSize.widthSizeClass, toggleSystemBars = toggleSystemBars, barsVisible = barsVisible.value)
    }
}}

/*
@Preview(showBackground = true)
@Composable
fun ReadingPreview() {
    val viewModel = remember { BookViewModel() }
    BookReadingAppTheme {
        ReadingScreen(
            viewModel = viewModel,
            toggleSystemBars = toggleSystemBars
        )
    }
}
*/



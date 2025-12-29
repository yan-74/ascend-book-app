package com.example.bookreadingapp

    sealed class NavRoutes (val route: String) {
        object Home : NavRoutes("Home Screen")
        object Download : NavRoutes("Download Book Screen")
        object Table : NavRoutes("Table of Contents Screen")
        object Search : NavRoutes("Search Screen")
        object Reading : NavRoutes("Reading Screen")
}
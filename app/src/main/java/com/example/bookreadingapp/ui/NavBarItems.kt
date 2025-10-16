package com.example.bookreadingapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import com.example.bookreadingapp.NavRoutes

object NavBarItems {
    val BarItems = listOf(
        BarItem(
            title = "Home",
            image = Icons.Filled.Home,
            route = NavRoutes.Home.route
        ),
        BarItem(
            title = "Downloads",
            image = Icons.Filled.Download,
            route = NavRoutes.Download.route
        ),
        BarItem(
            title = "Contents",
            image = Icons.AutoMirrored.Filled.MenuBook,
            route = NavRoutes.Table.route
        ),
        BarItem(
            title = "Search",
            image = Icons.Filled.Search,
            route = NavRoutes.Search.route
        ),
        BarItem(
            title = "Reading",
            image = Icons.Filled.Book,
            route = NavRoutes.Reading.route
        )
    )
}
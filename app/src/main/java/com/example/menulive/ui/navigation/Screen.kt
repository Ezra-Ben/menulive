package com.example.menulive.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Search : Screen("search", "Search", Icons.Default.Search)
    object Orders : Screen("orders", "Orders", Icons.Default.ShoppingBag)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
}

val navItems = listOf(
    Screen.Home,
    Screen.Search,
    Screen.Orders,
    Screen.Profile
)

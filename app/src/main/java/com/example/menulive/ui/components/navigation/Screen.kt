package com.example.menulive.ui.components.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val label: String,
    val icon: ImageVector
) {

    object Home : Screen(
        route = "home",
        label = "Home",
        icon = Icons.Default.Home
    )

    object Search : Screen(
        route = "search",
        label = "Search",
        icon = Icons.Default.Search
    )

    object Orders : Screen(
        route = "orders",
        label = "Orders",
        icon = Icons.Default.ShoppingBag
    )
    object OrderDetails:Screen(
        route="OrderDetails",
        label="OrderDetails",
        icon=Icons.Default.ShoppingBag
    )

    object Profile : Screen(
        route = "profile",
        label = "Profile",
        icon = Icons.Default.Person
    )

}

val navItems = listOf(
    Screen.Home,
    Screen.Search,
    Screen.Orders,
    Screen.Profile
)
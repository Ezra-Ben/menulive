package com.example.menulive.ui.components.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.menulive.ui.components.navigation.util.NavDestination

sealed class Customer(
    override val route: String,
    override val label: String? = null,
    override val icon: ImageVector? = null
) : NavDestination {
    object Home : Customer(
        route = "home",
        label = "Home",
        icon = Icons.Default.Home
    )

    object Search : Customer(
        route = "search",
        label = "Search",
        icon = Icons.Default.Search
    )

    object Orders : Customer(
        route = "orders",
        label = "Orders",
        icon = Icons.Default.ShoppingBag
    )

    object Profile : Customer(
        route = "profile",
        label = "Profile",
        icon = Icons.Default.Person
    )

    object Restaurant : Customer(route = "restaurant/{restaurantId}")
    object MenuItem : Customer(route = "menu_item/{itemId}")
    object EditProfile: Customer(route = "edit_profile/{customerId}")
}

val customerNavItems = listOf(
    Customer.Home,
    Customer.Search,
    Customer.Orders,
    Customer.Profile
)

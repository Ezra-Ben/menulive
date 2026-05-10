package com.example.menulive.ui.components.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.menulive.ui.components.navigation.util.NavDestination

sealed class Vendor(
    override val route: String,
    override val label: String? = null,
    override val icon: ImageVector? = null
) : NavDestination {
    object Dashboard : Vendor(
        route = "vendor_dashboard",
        label = "Dashboard",
        icon = Icons.Default.Home
    )

    object Menu : Vendor(
        route = "vendor_menu",
        label = "Menu",
        icon = Icons.AutoMirrored.Filled.List
    )

    object Orders : Vendor(
        route = "vendor_orders",
        label = "Orders",
        icon = Icons.Default.ShoppingCart
    )

    object Profile : Vendor(
        route = "vendor_profile",
        label = "Profile",
        icon = Icons.Default.Person
    )

    object EditProfile : Vendor(route = "vendor_edit_profile/{vendorId}")
}

val vendorNavItems = listOf(
    Vendor.Dashboard,
    Vendor.Menu,
    Vendor.Orders,
    Vendor.Profile
)

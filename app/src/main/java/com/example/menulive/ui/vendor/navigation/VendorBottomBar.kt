package com.example.menulive.ui.vendor.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.List

@Composable
fun VendorBottomBar(navController: NavController) {

    NavigationBar {

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate(VendorScreen.DASHBOARD) },
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Dashboard") }
        )

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate(VendorScreen.MENU) },
            icon = { Icon(Icons.AutoMirrored.Filled.List, null) },
            label = { Text("Menu") }
        )

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate(VendorScreen.ORDERS) },
            icon = { Icon(Icons.Default.ShoppingCart, null) },
            label = { Text("Orders") }
        )

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate(VendorScreen.PROFILE) },
            icon = { Icon(Icons.Default.Person, null) },
            label = { Text("Profile") }
        )
    }
}
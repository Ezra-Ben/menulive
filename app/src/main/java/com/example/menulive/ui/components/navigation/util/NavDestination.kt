package com.example.menulive.ui.components.navigation.util

import androidx.compose.ui.graphics.vector.ImageVector

interface NavDestination {
    val route: String
    val label: String?
    val icon: ImageVector?
}
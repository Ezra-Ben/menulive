package com.example.menulive.data.repository.local

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

data class UserProfile(
    val name: String,
    val email: String,
    val initials: String
)

data class ProfileMenuItemData(
    val label: String,
    val icon: ImageVector
)

class ProfileDataSource {
    fun getUserProfile(): UserProfile {
        return UserProfile(
            name = "John Doe",
            email = "john.doe@example.com",
            initials = "JD"
        )
    }

    fun getMenuItems(): List<ProfileMenuItemData> {
        return listOf(
            ProfileMenuItemData("Edit Profile", Icons.Default.Person),
            ProfileMenuItemData("Saved Addresses", Icons.Default.LocationOn),
            ProfileMenuItemData("Notifications", Icons.Default.Notifications),
            ProfileMenuItemData("Payment Methods", Icons.Default.CreditCard),
            ProfileMenuItemData("Help & Support", Icons.AutoMirrored.Filled.Help)
        )
    }
}

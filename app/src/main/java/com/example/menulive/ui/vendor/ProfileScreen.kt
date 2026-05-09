package com.example.menulive.ui.vendor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.data.model.User
import com.example.menulive.ui.vendor.components.profile.ProfileMenuItemData
import com.example.menulive.viewmodel.rememberAppViewModelFactory
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.viewmodel.profile.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    vendorId: String,
    onEditProfile: () -> Unit = {},
    onSavedAddressesClick: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: ProfileViewModel = run {
        val appFactory = rememberAppViewModelFactory(userId = vendorId)
        viewModel(factory = appFactory)
    }
) {
    val uiState by viewModel.uiState.collectAsState()
    val menuItems = remember {
        listOf(
            ProfileMenuItemData("Edit Profile", Icons.Default.Person),
            ProfileMenuItemData("Saved Addresses", Icons.Default.LocationOn),
            ProfileMenuItemData("Notifications", Icons.Default.Notifications),
            ProfileMenuItemData("Payment Methods", Icons.Default.CreditCard),
            ProfileMenuItemData("Help & Support", Icons.AutoMirrored.Filled.Help)
        )
    }

    // Using Box to layer the TopAppBar over the scrolling content
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            // contentPadding ensures the first item starts below the TopAppBar
            contentPadding = PaddingValues(top = 64.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // User Info Card
            uiState.user?.let { user ->
                item {
                    UserInfoCard(user)
                }
            }

            // Menu List
            itemsIndexed(menuItems) { _, menuItem ->
                ProfileMenuItem(
                    item = menuItem,
                    trailingContent = if (menuItem.label == "Notifications") {
                        {
                            Switch(
                                checked = uiState.isNotificationsEnabled,
                                onCheckedChange = { viewModel.toggleNotifications() }
                            )
                        }
                    } else null,
                    onClick = {
                        when (menuItem.label) {
                            "Edit Profile" -> onEditProfile()
                            "Saved Addresses" -> onSavedAddressesClick() // Linked
                        }
                    }
                )
            }

            // Logout Button
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Logout", fontWeight = FontWeight.Bold)
                }
            }

            // Footer
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "MenuLive v1.0.0",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }

        // Fixed Header at the top
        CenterAlignedTopAppBar(
            title = { Text("Profile", fontWeight = FontWeight.Bold) },
            // MainActivity's Scaffold already handles status bar padding
            windowInsets = WindowInsets(0)
        )
    }
}

@Composable
fun UserInfoCard(user: User) {
    val initials = user.fullName
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "U" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column {
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (user.email.isNotBlank()) user.email else user.phoneNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileMenuItem(
    item: ProfileMenuItemData,
    trailingContent: @Composable (() -> Unit)? = null,
    onClick: () -> Unit = {}
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = item.label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )

            if (trailingContent != null) {
                trailingContent()
            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.Gray
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    MenuLiveTheme {
        ProfileScreen(vendorId = "user_1")
    }
}

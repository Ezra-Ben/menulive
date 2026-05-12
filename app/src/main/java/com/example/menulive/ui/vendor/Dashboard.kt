package com.example.menulive.ui.vendor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.menulive.ui.vendor.components.dashboard.DashboardCard
import com.example.menulive.viewmodel.rememberAppViewModelFactory
import com.example.menulive.viewmodel.vendor.dashboard.VendorDashboardViewModel

@Composable
fun VendorDashboardScreen(
    vendorUserId: String,
    onCreateRestaurantClick: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToMenu: () -> Unit,
    onEditRestaurantClick: (String) -> Unit
) {
    // Reusing the shared AppViewModelFactory via the shared provider
    val appFactory = rememberAppViewModelFactory(userId = vendorUserId)
    val viewModel: VendorDashboardViewModel = viewModel(factory = appFactory)

    val state by viewModel.uiState.collectAsState()

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Dashboard",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Manage your restaurant",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            state.restaurant?.let { restaurant ->
                TextButton(onClick = { onEditRestaurantClick(restaurant.restaurantId) }) {
                    Text("Edit Info")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (state.restaurant == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "No restaurant found yet", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Create your restaurant to start managing your menu and orders.")
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onCreateRestaurantClick) {
                        Text("Create Restaurant")
                    }
                }
            }
        } else {
            // Metrics Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    DashboardCard(
                        title = "Today's Revenue",
                        value = "${"%,d".format(state.todayRevenue)} UGX",
                        subtitle = "Total earnings"
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    DashboardCard(
                        title = "Orders Today",
                        value = state.todayOrdersCount.toString(),
                        subtitle = "Tap to view",
                        onClick = onNavigateToOrders
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            DashboardCard(
                title = "Stock Alerts",
                value = "${state.lowStockItems.size} items",
                subtitle = "Items running low or out of stock",
                onClick = onNavigateToMenu
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Popular Items
            Text(text = "Popular Items", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            if (state.popularItems.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    state.popularItems.forEach { item ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AsyncImage(
                                model = item.imageUrl,
                                contentDescription = item.name,
                                modifier = Modifier
                                    .size(120.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onNavigateToMenu() },
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = item.name, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else {
                Text("No data yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Quick Actions
            Text(text = "Quick Actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedButton(
                onClick = onNavigateToMenu,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Manage Full Menu")
            }
        }
    }
}

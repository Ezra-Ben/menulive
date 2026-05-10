package com.example.menulive.ui.vendor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.menulive.R
import com.example.menulive.data.AppContainer
import com.example.menulive.data.model.MenuItem
import com.example.menulive.ui.vendor.components.dashboard.DashboardCard
import com.example.menulive.viewmodel.vendor.VendorDashboardViewModel
import com.example.menulive.viewmodel.vendor.VendorDashboardViewModelFactory

@Composable
fun VendorDashboardScreen(
    vendorUserId: String,
    onCreateRestaurantClick: () -> Unit
) {
    val context = LocalContext.current

    val viewModel: VendorDashboardViewModel = viewModel(
        factory = VendorDashboardViewModelFactory(
            vendorUserId = vendorUserId,
            orderRepository = AppContainer.getOrderRepository(context),
            menuRepository = AppContainer.getMenuRepository(context),
            restaurantRepository = AppContainer.getRestaurantRepository(context)
        )
    )

    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Dashboard",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (state.restaurant == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "No restaurant found yet",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Create your restaurant first so the dashboard can load menu and orders.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(onClick = onCreateRestaurantClick) {
                        Text("Create Restaurant")
                    }
                }
            }
            return
        }

        DashboardCard(
            title = "Today's Orders",
            value = state.todayOrdersCount.toString(),
            subtitle = "Orders received today"
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (state.lowStockItems.isNotEmpty()) {
            Text(
                text = "Low Stock Alerts",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            state.lowStockItems.forEach { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = getDrawable(item.imageUrl),
                            contentDescription = item.name,
                            modifier = Modifier
                                .size(70.dp)
                                .clip(MaterialTheme.shapes.medium),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Remaining Quantity: ${item.quantityRemaining}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        } else {
            Text(
                text = "No low stock items yet",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (state.popularItems.isNotEmpty()) {
            Text(
                text = "Popular Items",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.popularItems) { item ->
                    PopularItemCard(item)
                }
            }
        } else {
            Text(
                text = "No popular items yet",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PopularItemCard(item: MenuItem) {
    Card(
        modifier = Modifier.width(150.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            AsyncImage(
                model = getDrawable(item.imageUrl),
                contentDescription = item.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "UGX ${item.price}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

fun getDrawable(imageName: String): Int {
    return when (imageName) {
        "chicken" -> R.drawable.chicken
        "rice" -> R.drawable.rice
        "rolex" -> R.drawable.rolex
        else -> R.drawable.chicken
    }
}
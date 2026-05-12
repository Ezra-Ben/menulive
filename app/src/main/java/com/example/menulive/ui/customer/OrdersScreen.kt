package com.example.menulive.ui.customer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.menulive.data.model.Order
import com.example.menulive.data.model.OrderItem
import com.example.menulive.ui.components.orders.SharedOrderCard
import com.example.menulive.viewmodel.customer.orders.OrderViewModel


@Composable
fun OrderHistoryScreen(
    viewModel: OrderViewModel,
    onOrderClick: (String) -> Unit
) {
    val uiState by viewModel.historyUiState.collectAsState()

    OrderHistoryContent(
        orders = uiState.orders,
        getRestaurantName = { restaurantId ->
            uiState.restaurantsById[restaurantId]?.name ?: "Unknown Restaurant"
        },
        getItems = { orderId ->
            uiState.itemsByOrderId[orderId] ?: emptyList()
        },
        getTotal = { orderId ->
            uiState.totalByOrderId[orderId] ?: 0
        },
        onOrderClick = { orderId ->
            viewModel.selectOrder(orderId)
            onOrderClick(orderId)
        }
    )
}

@Composable
fun OrderHistoryContent(
    orders: List<Order>,
    getRestaurantName: (String) -> String,
    getItems: (String) -> List<OrderItem>,
    getTotal: (String) -> Int,
    onOrderClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "My Orders",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (orders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Text(
                    text = "No orders yet",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
            return
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(orders) { order ->
                SharedOrderCard(
                    order = order,
                    items = getItems(order.orderId),
                    total = getTotal(order.orderId),
                    title = getRestaurantName(order.restaurantId),
                    onClick = { onOrderClick(order.orderId) }
                )
            }
        }
    }
}

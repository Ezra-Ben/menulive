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
import androidx.compose.ui.tooling.preview.Preview
import com.example.menulive.data.model.OrderStatus
import com.example.menulive.data.model.OrderType
import com.example.menulive.ui.theme.MenuLiveTheme
import java.util.Date

@Composable
fun OrderHistoryScreen(
    customerId: String
    viewModel: OrderViewModel,
    onOrderClick: (String) -> Unit
) {
    val appFactory = rememberAppViewModelFactory(userId = customerId)
    val viewModel: OrderHistoryViewModel = viewModel(factory = appFactory)
    val uiState by viewModel.uiState.collectAsState()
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
            uiState.totalByOrderId[orderId] ?: 0.0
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
    getTotal: (String) -> Double,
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

@Preview(showBackground = true)
@Composable
fun OrderHistoryEmptyPreview() {
    MenuLiveTheme {
        OrderHistoryScreen(customerId = "user_1")
        OrderHistoryContent(
            orders = emptyList(),
            getRestaurantName = { "Unknown Restaurant" },
            getItems = { emptyList() },
            getTotal = { 0.0 },
            onOrderClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OrderHistoryPreview() {
    val sampleOrders = listOf(
        Order(
            orderId = "ord_1",
            restaurantId = "rest_1",
            customerId = "user_1",
            orderStatus = OrderStatus.PREPARING,
            orderType = OrderType.DELIVERY,
            placedAt = Date()
        ),
        Order(
            orderId = "ord_2",
            restaurantId = "rest_2",
            customerId = "user_1",
            orderStatus = OrderStatus.COMPLETED,
            orderType = OrderType.PICKUP,
            placedAt = Date()
        )
    )

    val sampleItems = listOf(
        OrderItem(
            orderItemId = "item_1",
            orderId = "ord_1",
            menuItemId = "menu_1",
            name = "Rolex",
            unitPrice = 5000.0,
            quantity = 2
        ),
        OrderItem(
            orderItemId = "item_2",
            orderId = "ord_1",
            menuItemId = "menu_2",
            name = "Chips",
            unitPrice = 8000.0,
            quantity = 1
        ),OrderItem(
            orderItemId = "item_3",
            orderId = "ord_1",
            menuItemId = "menu_3",
            name = "ketchup",
            unitPrice = 8000.0,
            quantity = 1
        )
    )

    MenuLiveTheme {
        OrderHistoryContent(
            orders = sampleOrders,
            getRestaurantName = { restaurantId ->
                if (restaurantId == "rest_1") "Cafe Javas" else "KFC"
            },
            getItems = { orderId ->
                if (orderId == "ord_1") sampleItems else emptyList()
            },
            getTotal = { orderId ->
                if (orderId == "ord_1") 18000.0 else 0.0
            },
            onOrderClick = {}
        )
    }
}
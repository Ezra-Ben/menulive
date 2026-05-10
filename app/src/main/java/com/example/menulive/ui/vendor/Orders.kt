package com.example.menulive.ui.vendor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.menulive.data.model.Order
import com.example.menulive.data.model.OrderItem
import com.example.menulive.ui.components.orders.SharedOrderCard
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.viewmodel.vendor.order.VendorOrderUiState
import com.example.menulive.viewmodel.vendor.order.VendorOrderViewModel
import androidx.compose.ui.tooling.preview.Preview
import com.example.menulive.data.model.OrderStatus

import com.example.menulive.data.model.OrderType

import java.util.Date

@Composable
fun OrdersScreen(
    viewModel: VendorOrderViewModel,
    onOrderClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val tabs = listOf("Incoming", "Active", "Completed")

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Orders",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        TabRow(selectedTabIndex = viewModel.selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = viewModel.selectedTab == index,
                    onClick = { viewModel.onTabSelected(index) },
                    text = { Text(title) }
                )
            }
        }

        val (orders, emptyMessage) = when (viewModel.selectedTab) {
            0 -> uiState.incomingOrders to "No incoming orders"
            1 -> uiState.activeOrders to "No active orders"
            else -> uiState.completedOrders to "No completed orders"
        }

        OrderList(
            orders = orders,
            emptyMessage = emptyMessage,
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
}

@Composable
fun OrderList(
    orders: List<Order>,
    emptyMessage: String,
    getItems: (String) -> List<OrderItem>,
    getTotal: (String) -> Double,
    onOrderClick: (String) -> Unit
) {
    if (orders.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyMessage,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(orders) { order ->
                SharedOrderCard(
                    order = order,
                    items = getItems(order.orderId),
                    total = getTotal(order.orderId),
                    title = "Order #${order.orderId}",
                    onClick = { onOrderClick(order.orderId) }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OrderListEmptyPreview() {
    MenuLiveTheme {
        OrderList(
            orders = emptyList(),
            emptyMessage = "No incoming orders",
            getItems = { emptyList() },
            getTotal = { 0.0 },
            onOrderClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OrderListIncomingPreview() {
    val sampleOrders = listOf(
        Order(
            orderId = "ord_1",
            restaurantId = "rest_1",
            customerId = "user_1",
            orderStatus = OrderStatus.PENDING,
            orderType = OrderType.DELIVERY,
            placedAt = Date()
        ),
        Order(
            orderId = "ord_2",
            restaurantId = "rest_1",
            customerId = "user_2",
            orderStatus = OrderStatus.PENDING,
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
        )
    )

    MenuLiveTheme {
        OrderList(
            orders = sampleOrders,
            emptyMessage = "",
            getItems = { orderId ->
                if (orderId == "ord_1") sampleItems else emptyList()
            },
            getTotal = { orderId ->
                if (orderId == "ord_1") 18000.0 else 5000.0
            },
            onOrderClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OrderListActivePreview() {
    val sampleOrders = listOf(
        Order(
            orderId = "ord_3",
            restaurantId = "rest_1",
            customerId = "user_1",
            orderStatus = OrderStatus.PREPARING,
            orderType = OrderType.DELIVERY,
            placedAt = Date()
        ),
        Order(
            orderId = "ord_4",
            restaurantId = "rest_1",
            customerId = "user_3",
            orderStatus = OrderStatus.READY,
            orderType = OrderType.PICKUP,
            placedAt = Date()
        )
    )

    MenuLiveTheme {
        OrderList(
            orders = sampleOrders,
            emptyMessage = "",
            getItems = { emptyList() },
            getTotal = { 12000.0 },
            onOrderClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OrderListCompletedPreview() {
    val sampleOrders = listOf(
        Order(
            orderId = "ord_5",
            restaurantId = "rest_1",
            customerId = "user_1",
            orderStatus = OrderStatus.COMPLETED,
            orderType = OrderType.DELIVERY,
            placedAt = Date()
        ),
        Order(
            orderId = "ord_6",
            restaurantId = "rest_1",
            customerId = "user_2",
            orderStatus = OrderStatus.REJECTED,
            orderType = OrderType.PICKUP,
            placedAt = Date()
        )
    )

    MenuLiveTheme {
        OrderList(
            orders = sampleOrders,
            emptyMessage = "",
            getItems = { emptyList() },
            getTotal = { 9000.0 },
            onOrderClick = {}
        )
    }
}
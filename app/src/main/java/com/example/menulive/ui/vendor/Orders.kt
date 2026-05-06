package com.example.menulive.ui.vendor
package com.example.menulive.ui.vendor


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.data.model.Order
import com.example.menulive.data.repository.local.OrderData
import com.example.menulive.ui.components.orders.SharedOrderCard
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.viewmodel.vendor.order.OrderViewModel



@Composable
fun OrdersScreen(
    viewModel: OrderViewModel = viewModel(),
    onOrderClick: (Int) -> Unit
) {
    val tabs = listOf("Incoming", "Active", "Completed")


    val handleOrderClick: (Int) -> Unit = {
        viewModel.selectOrder(it)
        onOrderClick(it)
    }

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

        val orders = when (viewModel.selectedTab) {
            0 -> viewModel.incomingOrders to "No incoming orders"
            1 -> viewModel.activeOrders to "No active orders"
            else -> viewModel.completedOrders to "No completed orders"
        }

        OrderList(
            orders = orders.first,
            emptyMessage = orders.second,
            onOrderClick = handleOrderClick
        )
    }
}

@Composable
fun OrderList(
    orders: List<Order>,
    emptyMessage: String,
    onOrderClick: (Int) -> Unit
) {
    if (orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
            onOrderClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OrderListPreview() {
    MenuLiveTheme {
        OrderList(
            orders = OrderData.orders.take(2),
            emptyMessage = "",
            onOrderClick = {}
        )
    }
}



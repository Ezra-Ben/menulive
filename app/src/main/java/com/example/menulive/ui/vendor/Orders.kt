package com.example.menulive.ui.vendor


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.data.model.Order
import com.example.menulive.ui.utils.statusColor
import com.example.menulive.ui.utils.statusText
import com.example.menulive.viewmodel.vendor.order.OrderViewModel

// ─── VendorOrdersScreen: tab host ─────────────────────────────────────────

@Composable
fun VendorOrdersScreen(
    viewModel: OrderViewModel = viewModel(),
    onOrderClick: (Int) -> Unit
) {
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

        when (viewModel.selectedTab) {
            0 -> VendorOrderList(
                orders = viewModel.incomingOrders,
                emptyMessage = "No incoming orders",
                onOrderClick = {
                    viewModel.selectOrder(it)
                    onOrderClick(it)
                }
            )
            1 -> VendorOrderList(
                orders = viewModel.activeOrders,
                emptyMessage = "No active orders",
                onOrderClick = {
                    viewModel.selectOrder(it)
                    onOrderClick(it)
                }
            )
            2 -> VendorOrderList(
                orders = viewModel.completedOrders,
                emptyMessage = "No completed orders",
                onOrderClick = {
                    viewModel.selectOrder(it)
                    onOrderClick(it)
                }
            )
        }
    }
}



@Composable
fun VendorOrderList(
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
                VendorOrderCard(order = order, onClick = { onOrderClick(order.orderId) })
            }
        }
    }
}


@Composable
fun VendorOrderCard(order: Order, onClick: () -> Unit) {
    val itemTeaser = order.items
        .take(2)
        .joinToString(", ") { it.name }
        .let { if (order.items.size > 2) "$it..." else it }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Order #${order.orderId}", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = statusText(order.orderStatus),
                    color = statusColor(order.orderStatus, MaterialTheme.colorScheme)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(itemTeaser, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(order.placedAt, style = MaterialTheme.typography.bodySmall)
                Text("UGX ${order.total}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

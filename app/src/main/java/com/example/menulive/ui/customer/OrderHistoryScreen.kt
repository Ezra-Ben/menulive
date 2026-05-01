package com.example.menulive.ui.customer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.data.model.Order
import com.example.menulive.data.repository.local.OrderData
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.ui.utils.statusColor
import com.example.menulive.ui.utils.statusText
import com.example.menulive.viewmodel.customer.order.OrderViewModel


@Composable
fun OrderHistoryScreen(
    viewModel: OrderViewModel = viewModel(),
    onOrderClick: (Int) -> Unit
) {

    OrderHistoryContent(
        orders = viewModel.orders,
        onOrderClick = { orderId ->
            viewModel.selectOrder(orderId)
            onOrderClick(orderId)
        }
    )
}


@Composable
fun OrderHistoryContent(
    orders: List<Order>,
    onOrderClick: (Int) -> Unit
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

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(orders) { order ->
                OrderHistoryCard(
                    order = order,
                    onClick = { onOrderClick(order.orderId) }
                )
            }
        }
    }
}


@Composable
fun OrderHistoryCard(
    order: Order,
    onClick: () -> Unit
) {
    val itemTeaser = order.items
        .take(2)
        .joinToString(", ") { it.name }
        .let { if (order.items.size > 2) "$it..." else it }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Restaurant #${order.restaurantId}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = statusText(order.orderStatus),
                    color = statusColor(order.orderStatus, MaterialTheme.colorScheme)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = itemTeaser)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = order.placedAt)
                Text(text = "Order #${order.orderId}")
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                thickness = DividerDefaults.Thickness
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total")
                Text("UGX ${order.total}")
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun OrderHistoryScreenPreview() {
    MenuLiveTheme {

        OrderHistoryContent(
            orders = OrderData.orders,
            onOrderClick = {}
        )
    }
}
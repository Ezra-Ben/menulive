package com.example.menulive.ui.customer.components.orders.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.data.model.Order
import com.example.menulive.data.model.OrderStatus
import com.example.menulive.data.model.OrderType
import com.example.menulive.data.repository.local.OrderData
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.ui.utils.statusColor
import com.example.menulive.ui.utils.statusText
import com.example.menulive.viewmodel.customer.order.OrderViewModel

@Composable
fun OrderDetailsScreen(
    viewModel: OrderViewModel = viewModel(),
    onBackClick: () -> Unit
) {
    val order = viewModel.selectedOrder
    if (order == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("No order selected")
                Button(onClick = onBackClick) { Text("Go Back") }
            }
        }
        return
    }


    OrderDetailsContent(
        order = order,
        onBackClick = onBackClick,
        onMarkAsReceived = { orderId -> viewModel.markAsReceived(orderId) }
    )
}

@Composable
fun OrderDetailsContent(
    order: Order,
    onBackClick: () -> Unit, // Define this here
    onMarkAsReceived: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onBackClick) {
            Text("← Back")
        }

        Text(
            text = "Order Details",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Order #${order.orderId}")
                Text("Restaurant #${order.restaurantId}")
                Text("Placed: ${order.placedAt}")
                Text("Type: ${order.orderType.name}")
                Text(
                    text = statusText(order.orderStatus),
                    color = statusColor(order.orderStatus, MaterialTheme.colorScheme)
                )

                if (order.orderType == OrderType.PICKUP && order.estimatedPickupTime != null) {
                    Text("Estimated pickup: ${order.estimatedPickupTime}")
                }

                if (order.orderType == OrderType.DELIVERY && order.estimatedDeliveryTime != null) {
                    Text("Estimated delivery: ${order.estimatedDeliveryTime}")
                }

                if (order.completedAt != null) {
                    Text("Completed at: ${order.completedAt}")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Items", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(order.items) { orderItem ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(orderItem.name)
                        Text("${orderItem.quantity}")
                        Text("UGX ${orderItem.subtotal}")
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Total", style = MaterialTheme.typography.titleMedium)
            Text("UGX ${order.total}", style = MaterialTheme.typography.titleMedium)
        }

        if (order.orderStatus == OrderStatus.DISPATCHED && order.deliveryPerson != null) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Delivery Contact", style = MaterialTheme.typography.titleMedium)
                    Text("Name: ${order.deliveryPerson.name}")
                    Text("Phone: ${order.deliveryPerson.phoneNumber}")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onMarkAsReceived(order.orderId) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Mark as Received")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OrderDetailsScreenPreview() {
    val sampleOrder = OrderData.orders.first()

    MenuLiveTheme {

        OrderDetailsContent(
            order = sampleOrder,
            onBackClick = {},
            onMarkAsReceived = {}
        )
    }
}
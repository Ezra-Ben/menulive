package com.example.menulive.ui.customer.components.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.menulive.data.model.*
import com.example.menulive.ui.components.orders.OrderItemRow
import com.example.menulive.ui.components.orders.StatusHistoryRow
import com.example.menulive.ui.components.orders.statusColor
import com.example.menulive.ui.components.orders.statusText
import com.example.menulive.viewmodel.customer.orders.OrderDetailUiState
import com.example.menulive.viewmodel.customer.orders.OrderViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.ui.tooling.preview.Preview
import com.example.menulive.data.model.OrderStatus
import com.example.menulive.data.model.OrderType
import com.example.menulive.data.model.StatusUpdate
import com.example.menulive.ui.theme.MenuLiveTheme

import java.util.Date

@Composable
fun OrderDetailsScreen(
    viewModel: OrderViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.detailUiState.collectAsState()

    if (uiState.order == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("No order selected")
                Button(onClick = onBackClick) { Text("Go Back") }
            }
        }
        return
    }

    OrderDetailsContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onMarkAsReceived = { viewModel.markAsReceived(it) }
    )
}

@Composable
fun OrderDetailsContent(
    uiState: OrderDetailUiState,
    onBackClick: () -> Unit,
    onMarkAsReceived: (String) -> Unit
) {
    val order = uiState.order ?: return
    val formatter = SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onBackClick) { Text("← Back") }

        Text("Order Details", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(16.dp))


        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Order #${order.orderId}")
                Text("Placed: ${formatter.format(order.placedAt)}")
                Text("Type: ${order.orderType.name}")
                Text(
                    text = statusText(order.orderStatus),
                    color = statusColor(order.orderStatus, MaterialTheme.colorScheme)
                )
                if (order.orderType == OrderType.PICKUP && order.estimatedPickupTime != null) {
                    Text("Estimated pickup: ${formatter.format(order.estimatedPickupTime)}")
                }
                if (order.orderType == OrderType.DELIVERY && order.estimatedDeliveryTime != null) {
                    Text("Estimated delivery: ${formatter.format(order.estimatedDeliveryTime)}")
                }
                if (order.completedAt != null) {
                    Text("Completed: ${formatter.format(order.completedAt)}")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))


        Text("Items", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            items(uiState.items) { orderItem ->
                OrderItemRow(
                    name = orderItem.name,
                    quantity = orderItem.quantity,
                    price = orderItem.subtotal
                )
            }


            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Order Timeline", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(order.statusHistory) { update ->
                StatusHistoryRow(
                    update = update,
                    isCurrent = update.status == order.orderStatus
                )
            }
        }


        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Total", style = MaterialTheme.typography.titleMedium)
            Text("UGX ${uiState.total}", style = MaterialTheme.typography.titleMedium)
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
fun OrderDetailsPreview() {
    val sampleOrder = Order(
        orderId = "ord_1",
        restaurantId = "rest_1",
        customerId = "user_1",
        orderStatus = OrderStatus.PREPARING,
        orderType = OrderType.DELIVERY,
        placedAt = Date(),
        statusHistory = listOf(
            StatusUpdate(OrderStatus.PENDING, Date()),
            StatusUpdate(OrderStatus.CONFIRMED, Date()),
            StatusUpdate(OrderStatus.PREPARING, Date())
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
        OrderDetailsContent(
            uiState = OrderDetailUiState(
                order = sampleOrder,
                items = sampleItems,
                total = 18000.0
            ),
            onBackClick = {},
            onMarkAsReceived = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OrderDetailsDispatchedPreview() {
    val sampleOrder = Order(
        orderId = "ord_1",
        restaurantId = "rest_1",
        customerId = "user_1",
        orderStatus = OrderStatus.DISPATCHED,
        orderType = OrderType.DELIVERY,
        placedAt = Date(),
        deliveryPerson = DeliveryPerson(
            id = "dp_1",
            name = "John Doe",
            phoneNumber = "+256 700 000 000"
        ),
        statusHistory = listOf(
            StatusUpdate(OrderStatus.PENDING, Date()),
            StatusUpdate(OrderStatus.DISPATCHED, Date())
        )
    )

    MenuLiveTheme {
        OrderDetailsContent(
            uiState = OrderDetailUiState(
                order = sampleOrder,
                items = emptyList(),
                total = 0.0
            ),
            onBackClick = {},
            onMarkAsReceived = {}
        )
    }
}
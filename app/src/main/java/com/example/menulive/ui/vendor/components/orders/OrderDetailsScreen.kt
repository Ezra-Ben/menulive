package com.example.menulive.ui.vendor.components.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.menulive.viewmodel.vendor.orders.VendorOrderDetailUiState
import com.example.menulive.viewmodel.vendor.orders.VendorOrderViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.ui.tooling.preview.Preview
import com.example.menulive.data.model.OrderStatus
import com.example.menulive.data.model.OrderType
import com.example.menulive.data.model.StatusUpdate
import com.example.menulive.ui.theme.MenuLiveTheme
import java.util.Date

@Composable
fun OrderDetailScreen(
    viewModel: VendorOrderViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.detailUiState.collectAsState()

    if (uiState.order == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Order not found")
                Button(onClick = onBackClick) { Text("Go Back") }
            }
        }
        return
    }

    OrderDetailContent(
        uiState = uiState,
        nextStatusLabel = viewModel.nextStatusLabel(uiState.order!!.orderStatus),
        showDispatchForm = viewModel.showDispatchForm(uiState.order!!.orderStatus),
        deliveryName = viewModel.deliveryName,
        deliveryPhone = viewModel.deliveryPhone,
        onNameChange = viewModel::onDeliveryNameChange,
        onPhoneChange = viewModel::onDeliveryPhoneChange,
        onBackClick = onBackClick,
        onAccept = { viewModel.acceptOrder(uiState.order!!.orderId) },
        onReject = {
            viewModel.rejectOrder(uiState.order!!.orderId)
            onBackClick()
        },
        onMoveToNextStatus = { viewModel.moveToNextStatus(uiState.order!!.orderId) },
        onDispatch = { name, phone ->
            viewModel.dispatchOrder(uiState.order!!.orderId, name, phone)
        }
    )
}

@Composable
fun OrderDetailContent(
    uiState: VendorOrderDetailUiState,
    nextStatusLabel: String?,
    showDispatchForm: Boolean,
    deliveryName: String,
    deliveryPhone: String,
    onBackClick: () -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onMoveToNextStatus: () -> Unit,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onDispatch: (String, String) -> Unit
) {
    val order = uiState.order ?: return
    val formatter = SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onBackClick) { Text("← Back") }

        Text(
            "Order #${order.orderId}",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = statusText(order.orderStatus),
            color = statusColor(order.orderStatus, MaterialTheme.colorScheme),
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))


        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Type: ${order.orderType.name}")
                if (order.orderType == OrderType.DELIVERY &&
                    order.estimatedDeliveryTime != null) {
                    // ✅ formatted Date
                    Text("Est. delivery: ${formatter.format(order.estimatedDeliveryTime)}")
                }
                if (order.orderType == OrderType.PICKUP &&
                    order.estimatedPickupTime != null) {
                    Text("Est. pickup: ${formatter.format(order.estimatedPickupTime)}")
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

            items(uiState.items) { item ->
                OrderItemRow(
                    name = item.name,
                    quantity = item.quantity,
                    price = item.subtotal
                )
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "UGX ${uiState.total}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Status History", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(order.statusHistory) { update ->
                StatusHistoryRow(
                    update = update,
                    isCurrent = update.status == order.orderStatus
                )
            }

            if (showDispatchForm) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    DispatchForm(
                        deliveryName = deliveryName,
                        deliveryPhone = deliveryPhone,
                        onNameChange = onNameChange,
                        onPhoneChange = onPhoneChange,
                        onConfirm = { onDispatch(deliveryName, deliveryPhone) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                when {
                    order.orderStatus == OrderStatus.PENDING -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onReject,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) { Text("Reject") }

                            Button(
                                onClick = onAccept,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) { Text("Accept") }
                        }
                    }
                    nextStatusLabel != null -> {
                        Button(
                            onClick = onMoveToNextStatus,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) { Text(nextStatusLabel) }
                    }
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun VendorOrderDetailPendingPreview() {
    val sampleOrder = Order(
        orderId = "ord_1",
        restaurantId = "rest_1",
        customerId = "user_1",
        orderStatus = OrderStatus.PENDING,
        orderType = OrderType.DELIVERY,
        placedAt = Date(),
        statusHistory = listOf(
            StatusUpdate(OrderStatus.PENDING, Date())
        )
    )

    MenuLiveTheme {
        OrderDetailContent(
            uiState = VendorOrderDetailUiState(
                order = sampleOrder,
                items = listOf(
                    OrderItem(
                        orderItemId = "item_1",
                        orderId = "ord_1",
                        menuItemId = "menu_1",
                        name = "Rolex",
                        unitPrice = 5000.0,
                        quantity = 2
                    )
                ),
                total = 10000.0
            ),
            nextStatusLabel = null,
            showDispatchForm = false,
            deliveryName = "",
            deliveryPhone = "",
            onBackClick = {},
            onAccept = {},
            onReject = {},
            onMoveToNextStatus = {},
            onNameChange = {},
            onPhoneChange = {},
            onDispatch = { _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun VendorOrderDetailPreparingPreview() {
    val sampleOrder = Order(
        orderId = "ord_1",
        restaurantId = "rest_1",
        customerId = "user_1",
        orderStatus = OrderStatus.CONFIRMED,
        orderType = OrderType.PICKUP,
        placedAt = Date(),
        statusHistory = listOf(
            StatusUpdate(OrderStatus.PENDING, Date()),
            StatusUpdate(OrderStatus.CONFIRMED, Date())
        )
    )

    MenuLiveTheme {
        OrderDetailContent(
            uiState = VendorOrderDetailUiState(
                order = sampleOrder,
                items = listOf(
                    OrderItem(
                        orderItemId = "item_1",
                        orderId = "ord_1",
                        menuItemId = "menu_1",
                        name = "Chips",
                        unitPrice = 8000.0,
                        quantity = 1
                    )
                ),
                total = 8000.0
            ),
            nextStatusLabel = "Start Preparing",
            showDispatchForm = false,
            deliveryName = "",
            deliveryPhone = "",
            onBackClick = {},
            onAccept = {},
            onReject = {},
            onMoveToNextStatus = {},
            onNameChange = {},
            onPhoneChange = {},
            onDispatch = { _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun VendorOrderDetailDispatchPreview() {
    val sampleOrder = Order(
        orderId = "ord_1",
        restaurantId = "rest_1",
        customerId = "user_1",
        orderStatus = OrderStatus.READY,
        orderType = OrderType.DELIVERY,
        placedAt = Date(),
        statusHistory = listOf(
            StatusUpdate(OrderStatus.PENDING, Date()),
            StatusUpdate(OrderStatus.CONFIRMED, Date()),
            StatusUpdate(OrderStatus.READY, Date())
        )
    )

    MenuLiveTheme {
        OrderDetailContent(
            uiState = VendorOrderDetailUiState(
                order = sampleOrder,
                items = emptyList(),
                total = 0.0
            ),
            nextStatusLabel = null,
            showDispatchForm = true,
            deliveryName = "John Doe",
            deliveryPhone = "+256 700 000 000",
            onBackClick = {},
            onAccept = {},
            onReject = {},
            onMoveToNextStatus = {},
            onNameChange = {},
            onPhoneChange = {},
            onDispatch = { _, _ -> }
        )
    }
}

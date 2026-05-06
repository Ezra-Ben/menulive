package com.example.menulive.ui.vendor.components.order

package com.example.menulive.ui.vendor.components.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.data.model.*
import com.example.menulive.data.repository.local.OrderData
import com.example.menulive.ui.components.orders.OrderItemRow
import com.example.menulive.ui.components.orders.StatusHistoryRow
import com.example.menulive.ui.components.orders.statusColor
import com.example.menulive.ui.components.orders.statusText
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.viewmodel.vendor.order.OrderViewModel

@Composable
fun OrderDetailScreen(
    viewModel: OrderViewModel = viewModel(),
    onBackClick: () -> Unit
) {
    val order = viewModel.selectedOrder

    if (order == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Order not found")
                Button(onClick = onBackClick) { Text("Go Back") }
            }
        }
        return
    }




    OrderDetailContent(
        order = order,
        nextStatusLabel = viewModel.nextStatusLabel(order.orderStatus),
        showDispatchForm = viewModel.showDispatchForm(order.orderStatus),
        deliveryName = viewModel.deliveryName,
        deliveryPhone = viewModel.deliveryPhone,
        onNameChange = viewModel::onDeliveryNameChange,
        onPhoneChange = viewModel::onDeliveryPhoneChange,
        onBackClick = onBackClick,
        onAccept = { viewModel.acceptOrder(order.orderId) },
        onReject = {
            viewModel.rejectOrder(order.orderId)
            onBackClick()
        },
        onMoveToNextStatus = { viewModel.moveToNextStatus(order.orderId) },
        onDispatch = { name, phone ->
            viewModel.dispatchOrder(order.orderId, name, phone)
        }
    )
}

@Composable
fun OrderDetailContent(
    order: Order,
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onBackClick) { Text("← Back") }

        Text("Order #${order.orderId}", style = MaterialTheme.typography.headlineSmall)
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
                if (order.orderType == OrderType.DELIVERY && order.estimatedDeliveryTime != null) {
                    Text("Est. delivery: ${order.estimatedDeliveryTime}")
                }
                if (order.orderType == OrderType.PICKUP && order.estimatedPickupTime != null) {
                    Text("Est. pickup: ${order.estimatedPickupTime}")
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
            items(order.items) { item ->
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
                    Text("UGX ${order.total}", style = MaterialTheme.typography.titleMedium)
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
fun OrderDetailPendingPreview() {
    MenuLiveTheme {
        OrderDetailContent(
            order = OrderData.orders.first { it.orderStatus == OrderStatus.PENDING },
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
fun OrderDetailDispatchPreview() {
    MenuLiveTheme {
        OrderDetailContent(
            order = OrderData.orders.first { it.orderStatus == OrderStatus.READY },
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
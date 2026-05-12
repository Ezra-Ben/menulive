package com.example.menulive.ui.vendor.components.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
import com.example.menulive.data.model.OrderStatus
import com.example.menulive.data.model.OrderType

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
            "Order #${order.orderId.takeLast(6).uppercase()}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = statusText(order.orderStatus),
            color = statusColor(order.orderStatus, MaterialTheme.colorScheme),
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Customer Details Section
        uiState.customer?.let { customer ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Customer Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(customer.fullName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(customer.phoneNumber, style = MaterialTheme.typography.bodyMedium)
                    }

                    if (order.orderType == OrderType.DELIVERY) {
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(top = 4.dp)) {
                            Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                customer.savedAddress ?: "No address provided",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }


        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Order Info", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Type: ${order.orderType.name}")
                if (order.orderType == OrderType.DELIVERY &&
                    order.estimatedDeliveryTime != null) {
                    Text("Est. delivery: ${formatter.format(order.estimatedDeliveryTime)}")
                }
                if (order.orderType == OrderType.PICKUP &&
                    order.estimatedPickupTime != null) {
                    Text("Est. pickup: ${formatter.format(order.estimatedPickupTime)}")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Items", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
                    Text("Total Amount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "UGX ${"%,d".format(uiState.total)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Order Timeline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
                Spacer(modifier = Modifier.height(24.dp))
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
                            ) { Text("Accept Order") }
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
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

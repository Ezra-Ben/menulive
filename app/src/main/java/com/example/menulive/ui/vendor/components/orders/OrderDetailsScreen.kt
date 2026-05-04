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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.data.model.Order
import com.example.menulive.ui.utils.statusColor
import com.example.menulive.ui.utils.statusText
import com.example.menulive.viewmodel.VendorViewModel

// ─── VendorOrderDetailScreen ──────────────────────────────────────────────

@Composable
fun OrderDetailScreen(
    viewModel: VendorViewModel = viewModel(),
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

    VendorOrderDetailContent(
        order = order,
        nextStatusLabel = viewModel.nextStatusLabel(order.orderStatus),
        showDispatchForm = viewModel.showDispatchForm(order.orderStatus),
        onBackClick = onBackClick,
        onAccept = { viewModel.acceptOrder(order.orderID) },
        onReject = {
            viewModel.rejectOrder(order.orderID)
            onBackClick() // go back after rejecting
        },
        onMoveToNextStatus = { viewModel.moveToNextStatus(order.orderID) },
        onDispatch = { name, phone ->
            viewModel.dispatchOrder(order.orderID, name, phone)
        }
    )
}

// ─── VendorOrderDetailContent: pure UI ───────────────────────────────────

@Composable
fun VendorOrderDetailContent(
    order: Order,
    nextStatusLabel: String?,
    showDispatchForm: Boolean,
    onBackClick: () -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onMoveToNextStatus: () -> Unit,
    onDispatch: (String, String) -> Unit
) {
    // Local state for dispatch form fields
    var deliveryName by remember { mutableStateOf("") }
    var deliveryPhone by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // ── Back + title ─────────────────────────────────────
        TextButton(onClick = onBackClick) { Text("← Back") }

        Text("Order #${order.orderID}", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = statusText(order.orderStatus),
            color = statusColor(order.orderStatus, MaterialTheme.colorScheme),
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ── Order meta ───────────────────────────────────────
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

        // ── Items list ───────────────────────────────────────
        Text("Items", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(order.items) { food ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(food.name)
                        Text("UGX ${food.price}")
                    }
                }
            }

            // ── Total ────────────────────────────────────────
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

            // ── Status history ───────────────────────────────
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Status History", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(order.statusHistory) { update ->
                StatusHistoryRow(update = update, isCurrent = update.status == order.orderStatus)
            }

            // ── Dispatch form (shown when status is READY) ───
            if (showDispatchForm) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    DispatchForm(
                        deliveryName = deliveryName,
                        deliveryPhone = deliveryPhone,
                        onNameChange = { deliveryName = it },
                        onPhoneChange = { deliveryPhone = it },
                        onConfirm = { onDispatch(deliveryName, deliveryPhone) },
                        canConfirm = deliveryName.isNotBlank() && deliveryPhone.isNotBlank()
                    )
                }
            }

            // ── Action buttons ───────────────────────────────
            item {
                Spacer(modifier = Modifier.height(16.dp))
                when {
                    // Incoming: accept or reject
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
                            ) {
                                Text("Reject")
                            }
                            Button(
                                onClick = onAccept,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Accept")
                            }
                        }
                    }

                    // Active: move up button (CONFIRMED or PREPARING)
                    nextStatusLabel != null -> {
                        Button(
                            onClick = onMoveToNextStatus,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(nextStatusLabel)
                        }
                    }

                    // DISPATCHED or COMPLETED: no action buttons
                }
            }
        }
    }
}

// ─── Status history row ───────────────────────────────────────────────────

@Composable
fun StatusHistoryRow(update: StatusUpdate, isCurrent: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Dot indicator
        Surface(
            modifier = Modifier.size(10.dp),
            shape = RoundedCornerShape(50),
            color = if (isCurrent)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        ) {}

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = statusText(update.status),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isCurrent)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = update.time,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

// ─── Dispatch form ────────────────────────────────────────────────────────

@Composable
fun DispatchForm(
    deliveryName: String,
    deliveryPhone: String,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onConfirm: () -> Unit,
    canConfirm: Boolean
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Delivery Person Details", style = MaterialTheme.typography.titleMedium)

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = deliveryName,
                onValueChange = onNameChange,
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = deliveryPhone,
                onValueChange = onPhoneChange,
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onConfirm,
                enabled = canConfirm,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Confirm Dispatch")
            }
        }
    }
}

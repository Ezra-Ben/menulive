package com.example.menulive.ui.vendor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.data.model.Order
import com.example.menulive.data.model.OrderItem
import com.example.menulive.data.model.OrderStatus
import com.example.menulive.ui.components.orders.statusColor
import com.example.menulive.viewmodel.rememberAppViewModelFactory
import com.example.menulive.viewmodel.vendor.orders.VendorOrderViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorOrdersScreen(
    vendorUserId: String,
    onOrderClick: (String) -> Unit
) {
    val appFactory = rememberAppViewModelFactory(userId = vendorUserId)
    val viewModel: VendorOrderViewModel = viewModel(factory = appFactory)
    val uiState by viewModel.uiState.collectAsState()

    val tabs = listOf("Incoming", "Active", "History")
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Orders", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(
                selectedTabIndex = viewModel.selectedTab,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = viewModel.selectedTab == index,
                        onClick = { viewModel.onTabSelected(index) },
                        text = { Text(title) }
                    )
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                val orders = when (viewModel.selectedTab) {
                    0 -> uiState.incomingOrders
                    1 -> uiState.activeOrders
                    else -> uiState.completedOrders
                }

                if (orders.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No orders to show", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(orders) { order ->
                            OrderCard(
                                order = order,
                                total = uiState.totalByOrderId[order.orderId] ?: 0,
                                items = uiState.itemsByOrderId[order.orderId] ?: emptyList(),
                                onClick = {
                                    viewModel.selectOrder(order.orderId)
                                    onOrderClick(order.orderId)
                                },
                                onAccept = { viewModel.acceptOrder(order.orderId) },
                                onReject = { viewModel.rejectOrder(order.orderId) },
                                onNextStatus = { viewModel.moveToNextStatus(order.orderId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderCard(
    order: Order,
    total: Int,
    items: List<OrderItem>,
    onClick: () -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onNextStatus: () -> Unit
) {
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val colorScheme = MaterialTheme.colorScheme
    
    val itemsSummary = items.joinToString(", ") { it.name }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Order #${order.orderId.takeLast(4).uppercase()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = timeFormat.format(order.placedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                StatusBadge(status = order.orderStatus, colorScheme = colorScheme)
            }

            Spacer(modifier = Modifier.height(8.dp))
            
            if (itemsSummary.isNotEmpty()) {
                Text(
                    text = itemsSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            
            Text(
                text = "${items.size} items • ${"%,d".format(total)} UGX",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (order.orderStatus == OrderStatus.PENDING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reject")
                    }
                    Button(
                        onClick = onAccept,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Accept")
                    }
                }
            } else if (order.orderStatus != OrderStatus.COMPLETED && order.orderStatus != OrderStatus.REJECTED) {
                Button(
                    onClick = onNextStatus,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val label = when(order.orderStatus) {
                        OrderStatus.CONFIRMED -> "Start Preparing"
                        OrderStatus.PREPARING -> "Mark as Ready"
                        OrderStatus.READY -> "Dispatch Order"
                        else -> "Next Status"
                    }
                    Text(label)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: OrderStatus, colorScheme: ColorScheme) {
    val color = statusColor(status, colorScheme)
    Surface(
        color = color.copy(alpha = 0.1f),
        contentColor = color,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = status.name,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

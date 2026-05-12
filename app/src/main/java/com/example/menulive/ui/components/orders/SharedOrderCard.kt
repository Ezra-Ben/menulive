package com.example.menulive.ui.components.orders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.menulive.data.model.Order
import com.example.menulive.data.model.OrderItem
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun SharedOrderCard(
    order: Order,
    items: List<OrderItem>,
    total: Int,
    title: String,
    onClick: () -> Unit
) {
    val totalItems = items.sumOf { it.quantity }
    val itemTeaser = items.take(2).joinToString(", ") { it.name }
        .let { if (items.size > 2) "$it..." else it }
        .ifEmpty { "No items" }

    val formattedDate = SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault())
        .format(order.placedAt)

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
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = statusText(order.orderStatus),
                    color = statusColor(order.orderStatus, MaterialTheme.colorScheme)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$totalItems ${if (totalItems == 1) "item" else "items"}: $itemTeaser",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = formattedDate, style = MaterialTheme.typography.bodySmall)
                Text(text = "UGX $total", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

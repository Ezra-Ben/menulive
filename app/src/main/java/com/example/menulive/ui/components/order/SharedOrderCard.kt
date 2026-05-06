package com.example.menulive.ui.components.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.menulive.data.model.Order

@Composable
fun SharedOrderCard(
    order: Order,
    title: String,
    onClick: () -> Unit
) {
    val itemTeaser = order.items.take(2).joinToString(", ") { it.name }
        .let { if (order.items.size > 2) "$it..." else it }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = statusText(order.orderStatus),
                    color = statusColor(order.orderStatus, MaterialTheme.colorScheme)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = itemTeaser, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "${order.placedAt}", style = MaterialTheme.typography.bodySmall)
                Text(text = "UGX ${order.total}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
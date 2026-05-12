package com.example.menulive.ui.components.orders

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun OrderItemRow(name: String, quantity: Int = 1, price: Int) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    )) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = name, style = MaterialTheme.typography.bodyLarge)
                if (quantity > 1) Text(text = "Qty: $quantity", style = MaterialTheme.typography.bodySmall)
            }
            Text(text = "UGX ${"%,d".format(price)}", style = MaterialTheme.typography.titleSmall)
        }
    }
}

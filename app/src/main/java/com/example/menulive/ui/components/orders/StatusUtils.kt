package com.example.menulive.ui.components.orders



import androidx.compose.ui.graphics.Color
import com.example.menulive.data.model.OrderStatus
import androidx.compose.material3.ColorScheme


fun statusColor(status: OrderStatus, colorScheme: ColorScheme): Color {
    return when (status) {
        OrderStatus.PENDING    -> colorScheme.outline
        OrderStatus.CONFIRMED  -> colorScheme.primary
        OrderStatus.REJECTED   -> colorScheme.error
        OrderStatus.PREPARING  -> colorScheme.tertiary
        OrderStatus.READY      -> colorScheme.secondary
        OrderStatus.DISPATCHED -> colorScheme.primaryContainer
        OrderStatus.COMPLETED  -> colorScheme.secondaryContainer
    }
}

fun statusText(status: OrderStatus): String {
    return when (status) {
        OrderStatus.PENDING -> "Pending"
        OrderStatus.CONFIRMED -> "Confirmed"
        OrderStatus.REJECTED -> "Rejected"
        OrderStatus.PREPARING -> "Preparing"
        OrderStatus.READY -> "Ready"
        OrderStatus.DISPATCHED -> "Dispatched"
        OrderStatus.COMPLETED -> "Completed"
    }
}
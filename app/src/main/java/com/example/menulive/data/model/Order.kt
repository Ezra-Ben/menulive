package com.example.menulive.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey
    val orderId: String = "",
    val customerUserId: String = "",
    val restaurantId: String = "",
    val items: List<CartItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val pickupTime: Date? = null,
    val paymentMethod: String = "",
    val paymentStatus: String = "",
    val orderStatus: OrderStatus = OrderStatus.PENDING,
    val createdAt: Date = Date()
)

enum class OrderStatus {
    PENDING,
    CONFIRMED,
    REJECTED,
    PREPARING,
    READY,
    DISPATCHED,
    COMPLETED
}

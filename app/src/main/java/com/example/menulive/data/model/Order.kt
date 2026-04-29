package com.example.menulive.data.model

import java.util.Date

data class Order(
    val orderId: String,
    val customerUserId: String,
    val restaurantId: String,
    val items: List<CartItem>,
    val totalAmount: Double,
    val pickupTime: Date?,
    val paymentMethod: String,
    val paymentStatus: String,
    val orderStatus: OrderStatus,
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

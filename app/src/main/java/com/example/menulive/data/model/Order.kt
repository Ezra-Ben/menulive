package com.example.menulive.data.model

import java.util.Date

data class Order(
    val orderId: Int,
    val customerUserId: Int,
    val restaurantId: Int ,
    val items: List<CartItem>,
    val totalAmount: Double,
    val orderType: OrderType,
    val pickupTime: Date?,
    val paymentMethod: String,
    val paymentStatus: String,
    val orderStatus: OrderStatus,
    val placedAt: Date = Date(),
    val statusHistory: List<StatusUpdate> = listOf(StatusUpdate(OrderStatus.PENDING, placedAt))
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

data class StatusUpdate(
    val status: OrderStatus,
    val time: Date
)

data class DeliveryPerson(
    val name: String,
    val phoneNumber: String
)
enum class OrderType {
    PICKUP,
    DELIVERY
}



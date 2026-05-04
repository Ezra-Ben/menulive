package com.example.menulive.data.model

import java.util.Date


enum class OrderType {
    PICKUP,
    DELIVERY
}


enum class OrderStatus {
    PENDING,
    CONFIRMED,
    REJECTED,
    PREPARING,
    READY,
    DISPATCHED,
    COMPLETED,

}


data class Order(
    val orderId:Int,
    val restaurantId: Int,
    val customerId:Int,
    val orderStatus: OrderStatus,
    val orderType: OrderType,
    val  items:List<OrderItem>,
    val placedAt: Date,
    val estimatedPickupTime: String? = null,
    val estimatedDeliveryTime: String? = null,
    val deliveryPerson: DeliveryPerson? = null,
    val completedAt: String? = null,
    val statusHistory: List<StatusUpdate> = listOf(StatusUpdate(OrderStatus.PENDING, placedAt))

){ val total: Double get() = items.sumOf { it.subtotal }
}

data class OrderItem(
    val menuItemId: Int,
    val name: String,
    val unitPrice: Double,
    val quantity: Int
) {
    val subtotal: Double get() = unitPrice * quantity
}

data class DeliveryPerson(
    val name: String,
    val phoneNumber: String
)

data class StatusUpdate(
    val status: OrderStatus,
    val time: Date
)



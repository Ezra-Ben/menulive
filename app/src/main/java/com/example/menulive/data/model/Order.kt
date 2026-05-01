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
    val placedAt: String,
    val estimatedPickupTime: String? = null,
    val estimatedDeliveryTime: String? = null,
    val completedAt: String? = null,

    val deliveryPerson: DeliveryPerson? = null

){
    val total: Double get() = items.sumOf { it.subtotal }
}

data class OrderItem(
    val menuItemId: Int,
    val name: String,
    val unitPrice: Double,
    val quantity: Int
) {
    val subtotal: Double get() = unitPrice * quantity
}

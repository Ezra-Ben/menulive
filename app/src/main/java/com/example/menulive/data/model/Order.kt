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
    val orderID:String,
    val restaurantId: Int,
    val customerId:Int,
    val orderStatus: OrderStatus,
    val items:List<Food>,
    val total:Int,
    val orderType: OrderType,

    val placedAt: String,
    val estimatedPickupTime: String? = null,
    val estimatedDeliveryTime: String? = null,
    val completedAt: String? = null,

    val deliveryPerson: DeliveryPerson? = null




)
data class DeliveryPerson (
    val id :Int,
    val name:String,
    val phoneNumber:String

)


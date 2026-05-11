package com.example.menulive.data.model

import androidx.room.Entity
import androidx.room.Embedded
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey
    val orderId:String,
    val restaurantId: String,
    val customerId:String,
    val orderStatus: OrderStatus,
    val orderType: OrderType,
    val placedAt: Date,
    val estimatedPickupTime: Date? = null,
    val estimatedDeliveryTime: Date? = null,
    @Embedded(prefix = "dp_") val deliveryPerson: DeliveryPerson? = null,
    val completedAt: Date? = null,
    val statusHistory: List<StatusUpdate> = emptyList()
){
}



@Entity(tableName = "order_items")
data class OrderItem(
    @PrimaryKey
    val orderItemId: String,
    val orderId : String,
    val menuItemId: String,
    val name: String,
    val unitPrice: Double,
    val quantity: Int
) {
    val subtotal: Double get() = unitPrice * quantity
}


data class StatusUpdate(
    val status: OrderStatus,
    val time: Date
)
data class DeliveryPerson (
    val id :String,
    val name:String,
    val phoneNumber:String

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




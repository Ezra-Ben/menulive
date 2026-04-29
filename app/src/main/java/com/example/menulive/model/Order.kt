package com.example.menulive.model



enum class OrderStatus {
    CANCELLED,
    WAITING,
    PREPARING,
    READY,
    DISPATCHED
}


data class Order(
    val restaurantName:String,
    var orderStatus: OrderStatus,
    val menuItem:String,
    var timePlaced:String,
    val orderID:String,
    val total:Int,
)

package com.example.menulive.data.repository.local

import androidx.compose.runtime.mutableStateListOf
import com.example.menulive.data.model.*


object OrderData {
    val orders = mutableStateListOf(

        Order(
            orderId = 1,
            restaurantId = 1,
            customerId = 101,
            orderStatus = OrderStatus.PENDING,
            orderType = OrderType.PICKUP,
            items = listOf(
                OrderItem(1, "Chips", 8000.00, 1),
                OrderItem(2, "Chicken", 12000.00, 1)
            ),
            placedAt = "Today, 2:30 PM",
            estimatedPickupTime = "Today, 2:50 PM"
        ),

        Order(
            orderId = 2,
            restaurantId = 2,
            customerId = 102,
            orderStatus = OrderStatus.PREPARING,
            orderType = OrderType.DELIVERY,
            items = listOf(
                OrderItem(3, "Pizza", 18000.00, 1)
            ),
            placedAt = "Today, 1:45 PM",
            estimatedDeliveryTime = "Today, 2:45 PM"
        ),

        Order(
            orderId = 3,
            restaurantId = 3,
            customerId = 103,
            orderStatus = OrderStatus.DISPATCHED,
            orderType = OrderType.DELIVERY,
            items = listOf(
                OrderItem(4, "Burger", 7000.00, 2)
            ),
            placedAt = "Today, 12:30 PM",
            estimatedDeliveryTime = "Today, 1:30 PM",
            deliveryPerson = DeliveryPerson(
                id = 9,
                name = "James Kato",
                phoneNumber = "0771234567"
            )
        ),

        Order(
            orderId = 4,
            restaurantId = 1,
            customerId = 104,
            orderStatus = OrderStatus.COMPLETED,
            orderType = OrderType.PICKUP,
            items = listOf(
                OrderItem(5, "Chapati", 2000.00, 4)
            ),
            placedAt = "Mar 7, 2026",
            estimatedPickupTime = "Mar 7, 2026",
            completedAt = "Mar 7, 2026"
        ),

        Order(
            orderId = 5,
            restaurantId = 2,
            customerId = 105,
            orderStatus = OrderStatus.REJECTED,
            orderType = OrderType.PICKUP,
            items = listOf(
                OrderItem(6, "Rolex", 9000.00, 1)
            ),
            placedAt = "Today, 11:00 AM"
        )
    )
}

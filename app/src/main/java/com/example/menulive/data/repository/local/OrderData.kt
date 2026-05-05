package com.example.menulive.data.repository.local

import androidx.compose.runtime.mutableStateListOf
import com.example.menulive.data.model.*
import java.util.Calendar
import java.util.Date


object OrderData {

    private fun date(year: Int, month: Int, day: Int, hour: Int, minute: Int): Date {
        return Calendar.getInstance().apply {
            set(year, month - 1, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }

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
            placedAt = date(2026, 5, 5, 14, 30),
            estimatedPickupTime = date(2026, 5, 5, 14, 50)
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
            placedAt = date(2026, 5, 5, 13, 45),
            estimatedDeliveryTime = date(2026, 5, 5, 14, 45)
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
            placedAt = date(2026, 5, 5, 12, 30),
            estimatedDeliveryTime = date(2026, 5, 5, 13, 30),
            deliveryPerson = DeliveryPerson(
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
            placedAt = date(2026, 3, 7, 10, 0),
            estimatedPickupTime = date(2026, 3, 7, 10, 30),
            completedAt = date(2026, 3, 7, 10, 45)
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
            placedAt = date(2026, 5, 5, 11, 0)
        )
    )
}

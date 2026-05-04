package com.example.menulive.data

import androidx.compose.runtime.mutableStateListOf
import com.example.menulive.data.model.*


object OrderData {
    val orders = mutableStateListOf(

        Order(
            orderId = 1,
            restaurantId = 1,
            customerUserId = 101,
            orderStatus = OrderStatus.PENDING,
            items = listOf(
                MenuItem(1, "Chips", 5000, 1, 0, MenuItemStatus.AVAILABLE),
                Food(2, "Chicken Tikka", 15000, 1, 0, FoodStatus.AVAILABLE)
            ),
            total = 20000,
            orderType = OrderType.PICKUP,
            placedAt = "Today, 2:30 PM",
            estimatedPickupTime = "Today, 3:00 PM"
        ),


        Order(
            orderID = "ML2604002",
            restaurantId = 2,
            customerId = 102,
            orderStatus = OrderStatus.PREPARING,
            items = listOf(
                Food(3, "Paneer Kofta", 12000, 2, 0, FoodStatus.AVAILABLE),
                Food(4, "Cheese Naan", 6000, 2, 0, FoodStatus.AVAILABLE),
                Food(10, "Paneer tikka masala", 12000, 2, 0, FoodStatus.AVAILABLE),
            ),
            total = 18000,
            orderType = OrderType.DELIVERY,
            placedAt = "Today, 1:45 PM",
            estimatedDeliveryTime = "Today, 2:45 PM"
        ),


        Order(
            orderID = "ML2604003",
            restaurantId = 3,
            customerId = 103,
            orderStatus = OrderStatus.DISPATCHED,
            items = listOf(
                Food(5, "Beef Burger", 10000, 3, 0, FoodStatus.AVAILABLE),
                Food(6, "Fries", 4000, 3, 0, FoodStatus.AVAILABLE)
            ),
            total = 14000,
            orderType = OrderType.DELIVERY,
            placedAt = "Today, 12:30 PM",
            estimatedDeliveryTime = "Today, 1:30 PM",
            deliveryPerson = DeliveryPerson(
                id = 9,
                name = "James Kato",
                phoneNumber = "0771234567"
            )
        ),


        Order(
            orderID = "ML2604004",
            restaurantId = 1,
            customerId = 104,
            orderStatus = OrderStatus.COMPLETED,
            items = listOf(
                Food(7, "Rice & Beans", 8000, 1, 0, FoodStatus.AVAILABLE)
            ),
            total = 8000,
            orderType = OrderType.PICKUP,
            placedAt = "Mar 7, 2026",
            estimatedPickupTime = "Mar 7, 2026",
            completedAt = "Mar 7, 2026"
        ),


        Order(
            orderID = "ML2604005",
            restaurantId = 2,
            customerId = 105,
            orderStatus = OrderStatus.REJECTED,
            items = listOf(
                Food(8, "Chicken Wrap", 9000, 2, 0, FoodStatus.AVAILABLE)
            ),
            total = 9000,
            orderType = OrderType.PICKUP,
            placedAt = "Today, 11:00 AM"
        )

    )
}

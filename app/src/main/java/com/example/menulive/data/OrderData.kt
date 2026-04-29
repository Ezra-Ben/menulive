package com.example.menulive.data

import com.example.menulive.model.Order
import com.example.menulive.model.OrderStatus

var orders= mutableListOf<Order>(Order(
    restaurantName = "Cafe Javas",
    orderStatus = OrderStatus.PREPARING,
    menuItem = "Chicken Burger, Fries, Soda",
    timePlaced = "10:30 AM",
    orderID = "#12345",
    total = 25000
),
    Order(
        restaurantName = "KFC",
        orderStatus = OrderStatus.READY,
        menuItem = "Zinger Burger",
        timePlaced = "11:15 AM",
        orderID = "#12346",
        total = 32000
    ),
    Order(
        restaurantName = "African Delights",
        orderStatus = OrderStatus.WAITING,
        menuItem = "Grilled Chicken, Rice & Beans",
        timePlaced = "2:30 PM",
        orderID = "#12347",
        total = 39900
    ),
    Order(
        restaurantName = "Snack Hub",
        orderStatus = OrderStatus.DISPATCHED,
        menuItem = "Samosas (3 items)",
        timePlaced = "3:05 PM",
        orderID = "#12348",
        total = 15000
    )
)

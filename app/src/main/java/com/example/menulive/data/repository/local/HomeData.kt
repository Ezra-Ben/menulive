package com.example.menulive.data.repository.local

import com.example.menulive.R
import com.example.menulive.data.model.AvailabilityStatus
import com.example.menulive.data.model.Category
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.model.Restaurant

object HomeData {

    val restaurants = listOf(
        Restaurant(
            restaurantId = "res_1",
            ownerUserId = "vendor_1",
            name = "Chicken Palace",
            imageUrl = R.drawable.restaurant2.toString(),
            description = "The best grilled chicken in town.",
            rating = 4.5,
            distance = 1.2,
            physicalAddress = "Kampala Road, Nakasero",
            latitude = 0.3476,
            longitude = 32.5825,
            openingHours = "08:00 - 22:00",
            contactNumber = "+256 700 000 001",
            categories = listOf("Fast Food", "Chicken")
        ),
        Restaurant(
            restaurantId = "res_2",
            ownerUserId = "vendor_2",
            name = "African Delights",
            imageUrl = R.drawable.restaurant1.toString(),
            description = "Authentic local dishes prepared with love.",
            rating = 4.3,
            distance = 0.5,
            physicalAddress = "Wandegeya Market, Level 2",
            latitude = 0.3320,
            longitude = 32.5710,
            openingHours = "07:00 - 21:00",
            contactNumber = "+256 700 000 002",
            categories = listOf("Local Food", "Traditional")
        )
    )

    val menuItems = listOf(
        MenuItem(
            menuItemId = "item_1",
            restaurantId = "res_1",
            name = "Grilled Chicken",
            description = "Succulent chicken thigh grilled to perfection.",
            category = "Chicken",
            imageUrl = R.drawable.chicken.toString(),
            price = 15000.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            quantityRemaining = 20,
            isActive = true
        ),
        MenuItem(
            menuItemId = "item_2",
            restaurantId = "res_2",
            name = "Rice & Beans",
            description = "Organic brown beans served with basmati rice.",
            category = "Main Course",
            imageUrl = R.drawable.rice.toString(),
            price = 8000.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            quantityRemaining = 50,
            isActive = true
        ),
        MenuItem(
            menuItemId = "item_3",
            restaurantId = "res_2",
            name = "Chicken Stew",
            description = "Home-style chicken stew with local spices.",
            category = "Main Course",
            imageUrl = R.drawable.chicken.toString(),
            price = 12000.0,
            availabilityStatus = AvailabilityStatus.PREPARING,
            quantityRemaining = 10,
            isActive = true
        )
    )

    val categories = listOf(
        Category(1, "Main Food", "🍲"),
        Category(2, "Fast Food", "🍔"),
        Category(3, "Drinks", "🥤"),
        Category(4, "Snacks", "🍟")
    )
}
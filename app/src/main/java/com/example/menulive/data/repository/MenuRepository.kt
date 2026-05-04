package com.example.menulive.data.repository

import com.example.menulive.data.model.AvailabilityStatus
import com.example.menulive.data.model.MenuItem

class MenuRepository {

    fun getMenuItems(vendorId: String): List<MenuItem> {
        return listOf(
            MenuItem(
                menuItemId = "m1",
                restaurantId = vendorId,
                name = "Rolex",
                description = "",
                category = "",
                imageUrl = "",
                price = 5000.0,
                availabilityStatus = AvailabilityStatus.AVAILABLE,
                quantityRemaining = 3,
                isActive = true
            ),
            MenuItem(
                menuItemId = "m2",
                restaurantId = vendorId,
                name = "Pilau",
                description = "",
                category = "",
                imageUrl = "",
                price = 8000.0,
                availabilityStatus = AvailabilityStatus.AVAILABLE,
                quantityRemaining = 10,
                isActive = true
            ),
            MenuItem(
                menuItemId = "m3",
                restaurantId = vendorId,
                name = "Chapati",
                description = "",
                category = "",
                imageUrl = "",
                price = 2000.0,
                availabilityStatus = AvailabilityStatus.NOT_AVAILABLE,
                quantityRemaining = 0,
                isActive = true
            )
        )
    }
}

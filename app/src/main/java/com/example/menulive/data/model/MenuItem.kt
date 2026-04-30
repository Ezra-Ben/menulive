package com.example.menulive.data.model

data class MenuItem(
    val menuItemId: String,
    val restaurantId: String,
    val name: String,
    val description: String,
    val category: String,
    val imageUrl: String,
    val price: Double,
    val availabilityStatus: AvailabilityStatus,
    val quantityRemaining: Int,
    val isActive: Boolean
)

enum class AvailabilityStatus {
    AVAILABLE,
    NOT_AVAILABLE,
    PREPARING
}

package com.example.menulive.data.model

data class Restaurant(
    val restaurantId: String,
    val ownerUserId: String,
    val name: String,
    val imageUrl: String,
    val description: String,
    val rating: Double,
    val distance: Double,
    val physicalAddress: String,
    val latitude: Double,
    val longitude: Double,
    val openingHours: String,
    val contactNumber: String,
    val categories: List<String>
)

// Temporary mock restaurants
val mockRestaurants = listOf(
    Restaurant(
        restaurantId = "rest_001",
        ownerUserId = "user_001",
        name = "African Delights",
        imageUrl = "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800",
        description = "Authentic African cuisine in Kampala",
        rating = 4.5,
        distance = 0.5,
        physicalAddress = "Kampala, Nakasero",
        latitude = 0.3136,
        longitude = 32.5811,
        openingHours = "8:00 AM - 10:00 PM",
        contactNumber = "+256 700 000 000",
        categories = listOf("Local Food", "Main Dishes")
    )

)
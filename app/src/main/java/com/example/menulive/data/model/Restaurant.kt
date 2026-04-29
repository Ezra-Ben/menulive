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

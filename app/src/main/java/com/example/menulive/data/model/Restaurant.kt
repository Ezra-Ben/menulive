package com.example.menulive.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "restaurants")
data class Restaurant(
    @PrimaryKey
    val restaurantId: String = "",
    val ownerUserId: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val rating: Double = 0.0,
    val distance: Double = 0.0,
    val physicalAddress: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val openingHours: String = "",
    val contactNumber: String = "",
    val categories: List<String> = emptyList(),
    val createdAt: Date = Date()
)

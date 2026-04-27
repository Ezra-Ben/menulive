package com.example.menulive.model

data class Food(
    val id: Int,
    val name: String,
    val price: Int,
    val restaurantId: Int,
    val image: Int,
    val status: FoodStatus
)

enum class FoodStatus {
    AVAILABLE,
    NOT_AVAILABLE,
    PREPARING
}
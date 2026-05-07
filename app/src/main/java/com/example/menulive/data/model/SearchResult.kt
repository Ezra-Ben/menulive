package com.example.menulive.data.model

import com.example.menulive.model.Food
import com.example.menulive.model.Restaurant
sealed class SearchResult {

    data class RestaurantResult(val restaurant: Restaurant) : SearchResult()

    data class FoodResult(val food: Food) : SearchResult()
}
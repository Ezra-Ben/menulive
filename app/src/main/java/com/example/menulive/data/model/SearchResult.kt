package com.example.menulive.data.model

import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.model.Restaurant
sealed class SearchResult {

    data class RestaurantResult(val restaurant: Restaurant) : SearchResult()

    data class MenuItemResult(val menuItem: MenuItem) : SearchResult()
}
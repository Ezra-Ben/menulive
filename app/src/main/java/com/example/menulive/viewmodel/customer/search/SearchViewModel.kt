package com.example.menulive.viewmodel.customer.search

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.menulive.data.model.SearchResult
import com.example.menulive.data.repository.local.HomeData

class SearchViewModel: ViewModel(){
    var searchText by mutableStateOf("")
        private set

    fun onSearchTextChange(text:String){
        searchText=text
    }

    fun getResults(): List<SearchResult> {

        if (searchText.isBlank()) return emptyList()

        val restaurantResults = HomeData.restaurants
            .filter { it.name.contains(searchText, true) }
            .map { SearchResult.RestaurantResult(it) }

        val menuItemResults = HomeData.menuItems
            .filter { it.name.contains(searchText, true) }
            .map { SearchResult.MenuItemResult(it) }

        return restaurantResults + menuItemResults
    }
    fun getRestaurantById(id: Int) =
        HomeData.restaurants.find { it.restaurantId == id }
}
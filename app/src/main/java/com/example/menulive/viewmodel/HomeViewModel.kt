package com.example.menulive.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.HomeData
import com.example.menulive.model.Category
import com.example.menulive.model.Food
import com.example.menulive.model.FoodStatus
import com.example.menulive.model.Restaurant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val categories: List<Category> = emptyList(),
    val filteredFoods: List<Food> = emptyList(),
    val restaurants: List<Restaurant> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: String = "All"
)

class HomeViewModel : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow("All")

    private val foods = MutableStateFlow(HomeData.foods)
    private val restaurants = MutableStateFlow(HomeData.restaurants)
    private val categories = MutableStateFlow(HomeData.categories)

    val uiState: StateFlow<HomeUiState> = combine(
        categories,
        foods,
        restaurants,
        searchQuery,
        selectedFilter
    ) {
            categoryList: List<Category>,
            foodList: List<Food>,
            restaurantList: List<Restaurant>,
            query: String,
            filter: String ->

        val searchedFoods =
            if (query.isBlank()) {
                foodList
            } else {
                foodList.filter { food ->

                    val restaurant =
                        restaurantList.find {
                            it.id == food.restaurantId
                        }

                    food.name.contains(query, ignoreCase = true) ||
                            food.category.contains(query, ignoreCase = true) ||
                            restaurant?.name?.contains(query, ignoreCase = true) == true
                }
            }

        val finalFoods =
            when (filter) {

                "Top Rated" ->
                    searchedFoods.sortedByDescending {
                        it.rating
                    }

                "Nearest" ->
                    searchedFoods.sortedBy { food ->
                        restaurantList.find {
                            it.id == food.restaurantId
                        }?.distance ?: Double.MAX_VALUE
                    }

                "Affordable" ->
                    searchedFoods.sortedBy {
                        it.price
                    }

                "Available" ->
                    searchedFoods.filter {
                        it.status == FoodStatus.AVAILABLE
                    }

                else -> searchedFoods
            }

        val finalRestaurants =
            when (filter) {

                "Top Rated" ->
                    restaurantList.sortedByDescending {
                        it.rating
                    }

                "Nearest" ->
                    restaurantList.sortedBy {
                        it.distance
                    }

                else -> restaurantList
            }

        HomeUiState(
            categories = categoryList,
            filteredFoods = finalFoods,
            restaurants = finalRestaurants,
            searchQuery = query,
            selectedFilter = filter
        )

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onFilterSelected(filter: String) {
        selectedFilter.value = filter
    }
}
package com.example.menulive.viewmodel.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.Category
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.model.Restaurant
import com.example.menulive.data.repository.local.HomeData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class RestaurantFilter {
    ALL,
    RATING,
    DISTANCE
}

data class HomeUiState(
    val categories: List<Category> = emptyList(),
    val filteredMenuItems: List<MenuItem> = emptyList(),
    val restaurants: List<Restaurant> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: RestaurantFilter = RestaurantFilter.ALL
)

class HomeViewModel : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter =
        MutableStateFlow(RestaurantFilter.ALL)

    private val menuItems =
        MutableStateFlow(HomeData.menuItems)

    private val restaurants =
        MutableStateFlow(HomeData.restaurants)

    private val categories =
        MutableStateFlow(HomeData.categories)

    val uiState: StateFlow<HomeUiState> = combine(
        categories,
        menuItems,
        restaurants,
        searchQuery,
        selectedFilter

    ) { categoryList, itemList, restaurantList, query, filter ->

        val filteredFoods =
            if (query.isBlank()) {
                itemList
            } else {
                itemList.filter { item ->

                    val restaurant =
                        restaurantList.find {
                            it.restaurantId == item.restaurantId
                        }

                    item.name.contains(query, true) ||
                            item.category.contains(query, true) ||
                            restaurant?.name?.contains(query, true) == true
                }
            }

        val filteredRestaurants =
            when (filter) {

                RestaurantFilter.RATING ->
                    restaurantList.sortedByDescending {
                        it.rating
                    }

                RestaurantFilter.DISTANCE ->
                    restaurantList.sortedBy {
                        it.distance
                    }

                RestaurantFilter.ALL ->
                    restaurantList
            }

        HomeUiState(
            categories = categoryList,
            filteredMenuItems = filteredFoods,
            restaurants = filteredRestaurants,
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

    fun onFilterSelected(filter: RestaurantFilter) {
        selectedFilter.value = filter
    }
}
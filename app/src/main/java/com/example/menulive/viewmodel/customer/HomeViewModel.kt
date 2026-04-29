package com.example.menulive.viewmodel.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.repository.local.HomeData
import com.example.menulive.data.model.Category
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.model.Restaurant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val categories: List<Category> = emptyList(),
    val filteredFoods: List<MenuItem> = emptyList(),
    val restaurants: List<Restaurant> = emptyList(),
    val searchQuery: String = "",
    val selectedNavigationItem: Int = 0
)

class HomeViewModel : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedNavigationItem = MutableStateFlow(0)

    private val _foods = MutableStateFlow(HomeData.menuItems)
    private val _restaurants = MutableStateFlow(HomeData.restaurants)
    private val _categories = MutableStateFlow(HomeData.categories)

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val uiState: StateFlow<HomeUiState> = combine(
        _categories,
        _foods,
        _restaurants,
        _searchQuery,
        _selectedNavigationItem
    ) { categories, foods, restaurants, query, navItem ->

        val filtered = if (query.isBlank()) {
            foods
        } else {
            foods.filter { food ->
                val restaurant = restaurants.find { it.restaurantId == food.restaurantId }

                food.name.contains(query, true) ||
                        restaurant?.name?.contains(query, true) == true
            }
        }

        HomeUiState(
            categories = categories,
            filteredFoods = filtered,
            restaurants = restaurants,
            searchQuery = query,
            selectedNavigationItem = navItem
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onNavigationItemSelect(index: Int) {
        _selectedNavigationItem.value = index
    }
}

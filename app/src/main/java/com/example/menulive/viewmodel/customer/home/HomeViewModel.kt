package com.example.menulive.viewmodel.customer.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.repository.MenuRepository
import com.example.menulive.data.repository.RestaurantRepository
import com.example.menulive.data.model.Category
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.model.Restaurant
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HomeUiState(
    val categories: List<Category> = emptyList(),
    val filteredFoods: List<MenuItem> = emptyList(),
    val restaurants: List<Restaurant> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryId: Int? = null,
    val selectedNavigationItem: Int = 0
)

class HomeViewModel(
    private val restaurantRepository: RestaurantRepository,
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    private val _selectedNavigationItem = MutableStateFlow(0)

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        // Start syncing discovery data that is visible on the Home Screen
        viewModelScope.launch {
            restaurantRepository.syncCategories().collect()
        }
        viewModelScope.launch {
            restaurantRepository.syncRestaurants().collect()
        }
    }

    val uiState: StateFlow<HomeUiState> = combine(
        combine(
            restaurantRepository.allCategories,
            menuRepository.allMenuItems,
            restaurantRepository.allRestaurants
        ) { c, f, r -> Triple(c, f, r) },
        _searchQuery,
        _selectedCategoryId,
        _selectedNavigationItem
    ) { data, query, selectedCatId, navItem ->
        val (categories, foods, restaurants) = data

        val filtered = foods.filter { food ->
            val restaurant = restaurants.find { it.restaurantId == food.restaurantId }

            val matchesQuery = if (query.isBlank()) true else {
                food.name.contains(query, ignoreCase = true) ||
                        restaurant?.name?.contains(query, ignoreCase = true) == true
            }

            val matchesCategory = if (selectedCatId == null) true else {
                food.categoryId == selectedCatId
            }

            matchesQuery && matchesCategory
        }

        HomeUiState(
            categories = categories,
            filteredFoods = filtered,
            restaurants = restaurants,
            searchQuery = query,
            selectedCategoryId = selectedCatId,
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

    fun onCategorySelect(categoryId: Int) {
        _selectedCategoryId.value = if (_selectedCategoryId.value == categoryId) null else categoryId
    }

    fun onNavigationItemSelect(index: Int) {
        _selectedNavigationItem.value = index
    }
}

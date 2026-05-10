package com.example.menulive.viewmodel.customer.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.Category
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.model.Restaurant
import com.example.menulive.data.repository.MenuRepository
import com.example.menulive.data.repository.RestaurantRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class RestaurantUiState(
    val restaurant: Restaurant? = null,
    val menuItems: List<MenuItem> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Int? = null
) {
    val filteredItems: List<MenuItem>
        get() = if (selectedCategoryId == null) {
            menuItems
        } else {
            menuItems.filter { it.categoryId == selectedCategoryId }
        }
}

class RestaurantViewModel(
    private val restaurantId: String,
    private val restaurantRepository: RestaurantRepository,
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val selectedCategoryId = MutableStateFlow<Int?>(null)

    init {
        // Real-time sync for THIS SPECIFIC restaurant's menu items
        // This ensures the user sees the latest availability while browsing.
        viewModelScope.launch {
            menuRepository.syncMenuItemsByRestaurant(restaurantId).collect()
        }
    }

    val uiState: StateFlow<RestaurantUiState> = combine(
        restaurantRepository.getRestaurantById(restaurantId),
        menuRepository.getMenuItemsByRestaurant(restaurantId),
        restaurantRepository.allCategories,
        selectedCategoryId
    ) { restaurant, menuItems, categories, selectedId ->
        val menuCategoryIds = menuItems.map { it.categoryId }.toSet()
        val categoryOptions = categories.filter { it.id in menuCategoryIds }

        RestaurantUiState(
            restaurant = restaurant,
            menuItems = menuItems,
            categories = categoryOptions,
            selectedCategoryId = selectedId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RestaurantUiState()
    )

    fun selectCategory(categoryId: Int?) {
        selectedCategoryId.value = if (selectedCategoryId.value == categoryId) null else categoryId
    }
}

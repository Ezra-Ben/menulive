package com.example.menulive.viewmodel.customer

import androidx.lifecycle.ViewModel
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.repository.local.HomeData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RestaurantFoodsUiState(
    val menuItems: List<MenuItem> = emptyList()
)

class RestaurantFoodsViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow(RestaurantFoodsUiState())

    val uiState: StateFlow<RestaurantFoodsUiState> =
        _uiState.asStateFlow()

    fun loadFoods(restaurantId: String) {

        _uiState.value =
            RestaurantFoodsUiState(
                menuItems =
                    HomeData.menuItems.filter { item ->

                        item.restaurantId == restaurantId
                    }
            )
    }
}
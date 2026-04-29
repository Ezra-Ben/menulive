package com.example.menulive.viewmodel

import androidx.lifecycle.ViewModel
import com.example.menulive.data.HomeData
import com.example.menulive.model.Food
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RestaurantFoodsUiState(
    val foods: List<Food> = emptyList()
)

class RestaurantFoodsViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow(RestaurantFoodsUiState())

    val uiState: StateFlow<RestaurantFoodsUiState> =
        _uiState.asStateFlow()

    fun loadFoods(restaurantId: Int) {

        _uiState.value =
            RestaurantFoodsUiState(
                foods = HomeData.foods.filter {
                    it.restaurantId == restaurantId
                }
            )
    }
}
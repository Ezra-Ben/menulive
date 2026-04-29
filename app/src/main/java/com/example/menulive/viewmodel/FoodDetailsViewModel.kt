package com.example.menulive.viewmodel

import androidx.lifecycle.ViewModel
import com.example.menulive.data.HomeData
import com.example.menulive.model.Food
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class FoodDetailsUiState(
    val food: Food? = null,
    val quantity: Int = 1
)

class FoodDetailsViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow(FoodDetailsUiState())

    val uiState: StateFlow<FoodDetailsUiState> =
        _uiState.asStateFlow()

    fun loadFood(foodId: Int) {
        val selectedFood =
            HomeData.foods.find { it.id == foodId }

        _uiState.value =
            _uiState.value.copy(food = selectedFood)
    }

    fun increaseQuantity() {
        _uiState.value =
            _uiState.value.copy(
                quantity = _uiState.value.quantity + 1
            )
    }

    fun decreaseQuantity() {
        if (_uiState.value.quantity > 1) {
            _uiState.value =
                _uiState.value.copy(
                    quantity = _uiState.value.quantity - 1
                )
        }
    }
}
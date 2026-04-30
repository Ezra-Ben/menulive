package com.example.menulive.viewmodel.customer

import androidx.lifecycle.ViewModel
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.repository.local.HomeData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class FoodDetailsUiState(
    val food: MenuItem? = null,
    val quantity: Int = 1
)

class FoodDetailsViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow(FoodDetailsUiState())

    val uiState: StateFlow<FoodDetailsUiState> =
        _uiState.asStateFlow()

    fun loadFood(foodId: String) {

        val selectedFood =
            HomeData.menuItems.find {
                it.menuItemId == foodId
            }

        _uiState.value =
            _uiState.value.copy(
                food = selectedFood
            )
    }

    fun increaseQuantity() {

        _uiState.value =
            _uiState.value.copy(
                quantity =
                    _uiState.value.quantity + 1
            )
    }

    fun decreaseQuantity() {

        if (_uiState.value.quantity > 1) {

            _uiState.value =
                _uiState.value.copy(
                    quantity =
                        _uiState.value.quantity - 1
                )
        }
    }
}
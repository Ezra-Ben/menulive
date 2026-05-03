package com.example.menulive.viewmodel.customer.home

import androidx.lifecycle.ViewModel
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.repository.local.HomeData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MenuItemUiState(
    val item: MenuItem? = null,
    val quantity: Int = 1
)

class MenuItemViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow(MenuItemUiState())

    val uiState: StateFlow<MenuItemUiState> =
        _uiState.asStateFlow()

    fun loadItem(itemId: String) {

        val selectedItem =
            HomeData.menuItems.find {
                it.menuItemId == itemId
            }

        _uiState.value =
            _uiState.value.copy(
                item = selectedItem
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
package com.example.menulive.viewmodel.vendor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.AvailabilityStatus
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.repository.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MenuUiState(
    val menuItems : List<MenuItem> = emptyList(),
    val isLoading : Boolean        = false,
    val error     : String?        = null
)

class MenuViewModel(
    private val menuRepository: MenuRepository,
    private val restaurantId  : String
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    init {
        loadMenuItems()
    }

    private fun loadMenuItems() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            menuRepository.getMenuItemsByRestaurant(restaurantId).collect { items ->
                println("Loaded ${items.size} menu items for restaurant $restaurantId")
                _uiState.value = _uiState.value.copy(
                    menuItems = items,
                    isLoading = false
                )
            }
        }
    }

    fun addMenuItem(item: MenuItem) {
        viewModelScope.launch {
            menuRepository.insertMenuItem(item)
        }
    }

    fun updateMenuItem(item: MenuItem) {
        viewModelScope.launch {
            menuRepository.updateMenuItem(item)
        }
    }

    fun deleteMenuItem(item: MenuItem) {
        viewModelScope.launch {
            menuRepository.deleteMenuItem(item)
        }
    }
}
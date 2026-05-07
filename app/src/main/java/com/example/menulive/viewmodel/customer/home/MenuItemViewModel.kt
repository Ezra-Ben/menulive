package com.example.menulive.viewmodel.customer.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.repository.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MenuItemUiState(
    val item: MenuItem? = null,
    val quantity: Int = 1,
    val isLoading: Boolean = false
)

class MenuItemViewModel(
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuItemUiState())
    val uiState: StateFlow<MenuItemUiState> = _uiState.asStateFlow()

    fun loadItem(itemId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val selectedItem = menuRepository.getMenuItemById(itemId)
            _uiState.value = _uiState.value.copy(
                item = selectedItem,
                isLoading = false
            )
        }
    }

    fun increaseQuantity() {
        _uiState.value = _uiState.value.copy(
            quantity = _uiState.value.quantity + 1
        )
    }

    fun decreaseQuantity() {
        if (_uiState.value.quantity > 1) {
            _uiState.value = _uiState.value.copy(
                quantity = _uiState.value.quantity - 1
            )
        }
    }
}

class MenuItemViewModelFactory(
    private val menuRepository: MenuRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MenuItemViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MenuItemViewModel(menuRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

package com.example.menulive.viewmodel.vendor.menu

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.repository.MenuRepository
import com.example.menulive.data.repository.RestaurantRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MenuUiState(
    val menuItems : List<MenuItem> = emptyList(),
    val isLoading : Boolean        = false,
    val restaurantId: String?      = null,
    val error     : String?        = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class MenuViewModel(
    private val menuRepository: MenuRepository,
    private val restaurantRepository: RestaurantRepository,
    private val vendorUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    init {
        loadMenuData()
    }

    private fun loadMenuData() {
        restaurantRepository.getRestaurantByOwnerUserId(vendorUserId)
            .flatMapLatest { restaurant ->
                if (restaurant == null) {
                    flowOf(MenuUiState(isLoading = false))
                } else {
                    menuRepository.getMenuItemsByRestaurant(restaurant.restaurantId)
                        .map { items ->
                            MenuUiState(
                                menuItems = items,
                                restaurantId = restaurant.restaurantId,
                                isLoading = false
                            )
                        }
                }
            }
            .onEach { _uiState.value = it }
            .launchIn(viewModelScope)
    }

    fun addMenuItem(item: MenuItem, imageUri: Uri?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val finalImageUrl = imageUri?.let {
                    menuRepository.uploadImage(it, item.restaurantId)
                } ?: item.imageUrl

                menuRepository.insertMenuItem(item.copy(imageUrl = finalImageUrl))
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun updateMenuItem(item: MenuItem, imageUri: Uri?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val finalImageUrl = imageUri?.let {
                    menuRepository.uploadImage(it, item.restaurantId)
                } ?: item.imageUrl

                menuRepository.updateMenuItem(item.copy(imageUrl = finalImageUrl))
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun deleteMenuItem(item: MenuItem) {
        viewModelScope.launch {
            menuRepository.deleteMenuItem(item)
        }
    }
}

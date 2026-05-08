package com.example.menulive.viewmodel.vendor.profile

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.Category
import com.example.menulive.data.model.Restaurant
import com.example.menulive.data.repository.RestaurantRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class RestaurantProfileViewModel(
    private val restaurantRepository: RestaurantRepository
) : ViewModel() {

    // ── hardcoded for testing, swap when auth is ready ──
    private val vendorUserId = "user_1"

    var categories by mutableStateOf<List<String>>(emptyList())
        private set
    var categoryInput by mutableStateOf("")
        private set

    fun onCategoryInputChange(value: String) { categoryInput = value }

    fun addCategory() {
        val trimmed = categoryInput.trim()
        if (trimmed.isNotBlank() && !categories.contains(trimmed)) {
            categories = categories + trimmed
            categoryInput = ""  // clear input after adding
        }
    }

    fun removeCategory(category: String) {
        categories = categories - category
    }


    val restaurantState: StateFlow<Restaurant?> =
        restaurantRepository.getRestaurantByOwnerUserId(vendorUserId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

    var name by mutableStateOf("")
        private set
    var description by mutableStateOf("")
        private set
    var contactNumber by mutableStateOf("")
        private set
    var physicalAddress by mutableStateOf("")
        private set
    var openingHours by mutableStateOf("")
        private set
    var imageUrl by mutableStateOf("")
        private set



    init {
        viewModelScope.launch {
            restaurantState
                .filterNotNull()
                .first()
                .let { restaurant ->
                    name = restaurant.name
                    description = restaurant.description
                    contactNumber = restaurant.contactNumber
                    physicalAddress = restaurant.physicalAddress
                    openingHours = restaurant.openingHours
                    imageUrl = restaurant.imageUrl
                    categories = restaurant.categories
                }
        }
    }


    val hasChanges: Boolean
        get() {
            val r = restaurantState.value ?: return false
            return name != r.name ||
                    description != r.description ||
                    contactNumber != r.contactNumber ||
                    physicalAddress != r.physicalAddress ||
                    openingHours != r.openingHours ||
                    imageUrl != r.imageUrl ||
                    categories != r.categories
        }

    fun saveChanges() {
        val current = restaurantState.value ?: return
        viewModelScope.launch {
            restaurantRepository.updateRestaurant(
                current.copy(
                    name = name,
                    description = description,
                    contactNumber = contactNumber,
                    physicalAddress = physicalAddress,
                    openingHours = openingHours,
                    imageUrl = imageUrl,
                    categories = categories
                )
            )
        }
    }

    fun discardChanges() {
        val r = restaurantState.value ?: return
        name = r.name
        description = r.description
        contactNumber = r.contactNumber
        physicalAddress = r.physicalAddress
        openingHours = r.openingHours
        imageUrl = r.imageUrl
        categories = r.categories
        categoryInput = ""
    }
    fun onNameChange(value: String) { name = value }
    fun onDescriptionChange(value: String) { description = value }
    fun onContactNumberChange(value: String) { contactNumber = value }
    fun onPhysicalAddressChange(value: String) { physicalAddress = value }
    fun onOpeningHoursChange(value: String) { openingHours = value }
    fun onImageUrlChange(value: String) { imageUrl = value }






}

class RestaurantProfileViewModelFactory(
    private val restaurantRepository: RestaurantRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RestaurantProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RestaurantProfileViewModel(restaurantRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
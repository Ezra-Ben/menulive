package com.example.menulive.viewmodel.vendor.profile

import kotlin.text.get



import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.menulive.data.model.Category
import com.example.menulive.data.repository.local.HomeData

class RestaurantProfileViewModel : ViewModel() {

    val vendorUserId = 1


    val restaurant = HomeData.restaurants.find { it.ownerUserId == vendorUserId }


    var name by mutableStateOf(restaurant?.name ?: "")
        private set
    var description by mutableStateOf(restaurant?.description ?: "")
        private set
    var contactNumber by mutableStateOf(restaurant?.contactNumber ?: "")
        private set
    var physicalAddress by mutableStateOf(restaurant?.physicalAddress ?: "")
        private set
    var openingHours by mutableStateOf(restaurant?.openingHours ?: "")
        private set
    var imageUrl by mutableStateOf(restaurant?.imageUrl ?: "")
        private set
    var selectedCategories by mutableStateOf(restaurant?.categories ?: emptyList())
        private set


    val availableCategories: List<Category> = listOf(Category.TRADITIONALFOOD, Category.FASTFOOD,Category.DRINKS,Category.SNACKS)


    val hasChanges: Boolean
        get() = restaurant != null && (
                name != restaurant.name ||
                        description != restaurant.description ||
                        contactNumber != restaurant.contactNumber ||
                        physicalAddress != restaurant.physicalAddress ||
                        openingHours != restaurant.openingHours ||
                        imageUrl != restaurant.imageUrl ||
                        selectedCategories != restaurant.categories
                )

    fun onNameChange(value: String) { name = value }
    fun onDescriptionChange(value: String) { description = value }
    fun onContactNumberChange(value: String) { contactNumber = value }
    fun onPhysicalAddressChange(value: String) { physicalAddress = value }
    fun onOpeningHoursChange(value: String) { openingHours = value }
    fun onImageUrlChange(value: String) { imageUrl = value }

    fun toggleCategory(category: Category) {
        selectedCategories = if (selectedCategories.contains(category)) {
            selectedCategories - category
        } else {
            selectedCategories + category
        }
    }

    fun saveChanges() {
        val index = HomeData.restaurants.indexOfFirst { it.ownerUserId == vendorUserId }
        if (index != -1) {
            HomeData.restaurants[index] = HomeData.restaurants[index].copy(
                name = name,
                description = description,
                contactNumber = contactNumber,
                physicalAddress = physicalAddress,
                openingHours = openingHours,
                imageUrl = imageUrl,
                categories = selectedCategories
            )
        }
    }

    fun discardChanges() {
        name = restaurant?.name ?: ""
        description = restaurant?.description ?: ""
        contactNumber = restaurant?.contactNumber ?: ""
        physicalAddress = restaurant?.physicalAddress ?: ""
        openingHours = restaurant?.openingHours ?: ""
        imageUrl = restaurant?.imageUrl ?: ""
        selectedCategories = restaurant?.categories ?: emptyList()
    }
}
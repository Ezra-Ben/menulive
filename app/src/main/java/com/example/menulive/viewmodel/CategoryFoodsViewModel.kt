package com.example.menulive.viewmodel

import androidx.lifecycle.ViewModel
import com.example.menulive.data.HomeData
import com.example.menulive.model.Food
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CategoryFoodsUiState(
    val foods: List<Food> = emptyList()
)

class CategoryFoodsViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow(CategoryFoodsUiState())

    val uiState: StateFlow<CategoryFoodsUiState> =
        _uiState.asStateFlow()

    fun loadFoods(categoryName: String) {

        _uiState.value =
            CategoryFoodsUiState(
                foods = HomeData.foods.filter {
                    it.category.equals(
                        categoryName,
                        ignoreCase = true
                    )
                }
            )
    }
}
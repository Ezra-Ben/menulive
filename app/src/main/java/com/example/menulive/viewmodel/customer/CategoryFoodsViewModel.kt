package com.example.menulive.viewmodel.customer

import androidx.lifecycle.ViewModel
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.repository.local.HomeData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CategoryFoodsUiState(
    val menuItems: List<MenuItem> = emptyList()
)

class CategoryFoodsViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow(CategoryFoodsUiState())

    val uiState: StateFlow<CategoryFoodsUiState> =
        _uiState.asStateFlow()

    fun loadFoods(categoryName: String) {

        _uiState.value =
            CategoryFoodsUiState(
                menuItems =
                    HomeData.menuItems.filter { item ->

                        item.category.equals(
                            categoryName,
                            ignoreCase = true
                        )
                    }
            )
    }
}
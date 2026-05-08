package com.example.menulive.viewmodel.customer.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.SearchResult
import com.example.menulive.data.repository.MenuRepository
import com.example.menulive.data.repository.RestaurantRepository
import kotlinx.coroutines.flow.*

data class SearchUiState(
    val query: String = "",
    val results: List<SearchResult> = emptyList()
)

class SearchViewModel(
    private val menuRepository: MenuRepository,
    private val restaurantRepository: RestaurantRepository
) : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<SearchUiState> = combine(
        query,
        menuRepository.allMenuItems,
        restaurantRepository.allRestaurants
    ) { searchQuery, menuItems, restaurants ->
        val trimmed = searchQuery.trim()
        if (trimmed.isBlank()) {
            SearchUiState(query = searchQuery)
        } else {
            val results =
                restaurants
                    .filter { it.name.contains(trimmed, ignoreCase = true) }
                    .map { SearchResult.RestaurantResult(it) } +
                        menuItems
                            .filter { it.name.contains(trimmed, ignoreCase = true) }
                            .map { SearchResult.MenuItemResult(it) }

            SearchUiState(
                query = searchQuery,
                results = results
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SearchUiState()
    )

    fun onSearchTextChange(newQuery: String) {
        query.value = newQuery
    }


    fun getRestaurantName(restaurantId: String): String {
        return uiState.value.results
            .filterIsInstance<SearchResult.RestaurantResult>()
            .find { it.restaurant.restaurantId == restaurantId }
            ?.restaurant?.name ?: "Unknown Restaurant"
    }
}

class SearchViewModelFactory(
    private val menuRepository: MenuRepository,
    private val restaurantRepository: RestaurantRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SearchViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SearchViewModel(menuRepository, restaurantRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
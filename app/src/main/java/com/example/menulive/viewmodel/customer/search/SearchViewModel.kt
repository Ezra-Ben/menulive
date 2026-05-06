package com.example.menulive.viewmodel.customer.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.model.Restaurant
import com.example.menulive.data.repository.MenuRepository
import com.example.menulive.data.repository.RestaurantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SearchUiState(
    val query: String = "",
    val filteredMenuItems: List<MenuItem> = emptyList(),
    val filteredRestaurants: List<Restaurant> = emptyList()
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
        val trimmedQuery = searchQuery.trim()
        if (trimmedQuery.isBlank()) {
            SearchUiState(query = searchQuery)
        } else {
            val matchingMenuItems = menuItems.filter {
                it.name.contains(trimmedQuery, ignoreCase = true)
            }
            val matchingRestaurants = restaurants.filter {
                it.name.contains(trimmedQuery, ignoreCase = true)
            }
            SearchUiState(
                query = searchQuery,
                filteredMenuItems = matchingMenuItems,
                filteredRestaurants = matchingRestaurants
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SearchUiState()
    )

    fun updateQuery(newQuery: String) {
        query.value = newQuery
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

class SearchViewModel: ViewModel(){
    var searchText by mutableStateOf("")
        private set

    fun onSearchTextChange(text:String){
        searchText=text
    }

    fun getResults(): List<SearchResult> {

        if (searchText.isBlank()) return emptyList()

        val restaurantResults = HomeData.restaurants
            .filter { it.name.contains(searchText, true) }
            .map { SearchResult.RestaurantResult(it) }

        val menuItemResults = HomeData.menuItems
            .filter { it.name.contains(searchText, true) }
            .map { SearchResult.MenuItemResult(it) }

        return restaurantResults + menuItemResults
    }
    fun getRestaurantById(id: Int) =
        HomeData.restaurants.find { it.restaurantId == id }
}
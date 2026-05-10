package com.example.menulive.ui.customer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.menulive.data.model.SearchResult
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.viewmodel.customer.search.SearchUiState
import com.example.menulive.viewmodel.customer.search.SearchViewModel
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onRestaurantClick: (String) -> Unit,
    onMenuItemClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    SearchContent(
        uiState = uiState,
        onSearchChange = { viewModel.onSearchTextChange(it) },
        getRestaurantName = { viewModel.getRestaurantName(it) },
        onRestaurantClick = onRestaurantClick,
        onMenuItemClick = onMenuItemClick
    )
}

@Composable
fun SearchContent(
    uiState: SearchUiState,
    onSearchChange: (String) -> Unit,
    getRestaurantName: (String) -> String,
    onRestaurantClick: (String) -> Unit,
    onMenuItemClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = uiState.query,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search food or restaurant") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.query.isBlank()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "Start typing to search",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        } else if (uiState.results.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No results for \"${uiState.query}\"",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.results) { result ->
                    SearchResultItem(
                        result = result,
                        getRestaurantName = getRestaurantName,
                        onRestaurantClick = onRestaurantClick,
                        onMenuItemClick = onMenuItemClick
                    )
                }
            }
        }
    }
}

@Composable
fun SearchResultItem(
    result: SearchResult,
    getRestaurantName: (String) -> String,
    onRestaurantClick: (String) -> Unit,
    onMenuItemClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable{
                when (result) {
                is SearchResult.RestaurantResult ->
                    onRestaurantClick(result.restaurant.restaurantId)
                is SearchResult.MenuItemResult ->
                    onMenuItemClick(result.menuItem.menuItemId)
            }

            },

        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            when (result) {
                is SearchResult.RestaurantResult -> {
                    Text(
                        result.restaurant.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Restaurant",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                is SearchResult.MenuItemResult -> {
                    Text(
                        result.menuItem.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(

                        getRestaurantName(result.menuItem.restaurantId),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        "UGX ${result.menuItem.price}",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SearchScreenPreview() {
    val sampleState = SearchUiState(
        query = "Rolex",
        results = emptyList()
    )
    MenuLiveTheme {
        SearchContent(
            uiState = sampleState,
            onSearchChange = {},
            getRestaurantName = { "Cafe Javas" },
            onRestaurantClick = {},
            onMenuItemClick = {}
        )
    }
}
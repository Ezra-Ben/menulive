package com.example.menulive.ui.components.location

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.menulive.viewmodel.location.LocationViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraMoveStartedReason
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.rememberCameraPositionState


@Composable
fun SavedAddressesContent(
    userId: String,
    currentAddress: String?,
    viewModel: LocationViewModel,
    onLocationConfirmed: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    
    // Track if the user is currently typing to avoid the map-pin sync overwriting their input
    var isUserTyping by remember { mutableStateOf(false) }

    // 1. Initial Load: Load user's saved location from the database
    LaunchedEffect(userId) {
        viewModel.loadUserLocation(userId)
    }

    // 2. Nav Arg population: Only fallback if DB hasn't loaded anything
    LaunchedEffect(currentAddress) {
        if (currentAddress != null && searchQuery.isEmpty()) {
            searchQuery = currentAddress
        }
    }

    // 3. SYNC: Update the search bar text when the ViewModel's address updates (from map drag or DB load)
    LaunchedEffect(uiState.address) {
        if (!isUserTyping && uiState.address != null) {
            searchQuery = uiState.address!!
        }
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(
                uiState.latitude ?: 0.3476,
                uiState.longitude ?: 32.5825
            ),
            15f
        )
    }

    // 4. MAP CAMERA: Move camera when state updates (from search selection or initial DB load)
    LaunchedEffect(uiState.latitude, uiState.longitude) {
        if (uiState.latitude != null && uiState.longitude != null) {
            cameraPositionState.position = CameraPosition.fromLatLngZoom(
                LatLng(uiState.latitude!!, uiState.longitude!!),
                17f
            )
        }
    }

    // 5. NAVIGATION: Only exit screen when confirm button is pressed and save is complete
    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) {
            onLocationConfirmed()
            viewModel.resetState()
        }
    }

    // 6. MAP DRAG: Handle map movement to update the address
    LaunchedEffect(cameraPositionState.isMoving) {
        if (!cameraPositionState.isMoving) {
            // Only sync if the map was moved by a USER GESTURE (dragging)
            // This prevents a loop where searching moves the map, which then overwrites the search text.
            if (cameraPositionState.cameraMoveStartedReason == CameraMoveStartedReason.GESTURE) {
                isUserTyping = false
                val target = cameraPositionState.position.target
                viewModel.updateLocationFromMap(target.latitude, target.longitude)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Delivery Address",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { newVal ->
                searchQuery = newVal
                isUserTyping = true // Block map-to-text sync while typing
                viewModel.searchAddress(newVal)
            },
            placeholder = { Text("Search for your area/street...") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            },
            singleLine = true
        )

        // B. Search Results Dropdown
        if (uiState.searchSuggestions.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column {
                    uiState.searchSuggestions.forEach { suggestion ->
                        ListItem(
                            headlineContent = {
                                Text(suggestion.description, fontSize = 14.sp)
                            },
                            modifier = Modifier.clickable {
                                isUserTyping = false 
                                searchQuery = suggestion.description
                                viewModel.selectPlace(suggestion)
                            }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }

        // Show detailed error if API fails
        uiState.error?.let { errorMsg ->
            Text(
                text = "Error: $errorMsg",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // C. Map with a static centre pin
        Box(
            modifier = Modifier
                .height(250.dp)
                .fillMaxWidth()
                .background(Color.LightGray, MaterialTheme.shapes.medium)
        ) {
            GoogleMap(
                modifier = Modifier.matchParentSize(),
                cameraPositionState = cameraPositionState,
                // Ensure we reset typing mode if user touches the map
                onMapClick = { isUserTyping = false }
            )

            // Static centre pin
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Map pin",
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp)
                    .offset(y = (-20).dp),
                tint = MaterialTheme.colorScheme.error
            )
        }

        // Address label below map (verification of what is being confirmed)
        uiState.address?.let { addr ->
            Text(
                text = addr,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.primary
            )
        }

        // D. Confirm Button
        Button(
            onClick = {
                viewModel.saveManualLocation(
                    userId,
                    uiState.latitude ?: 0.0,
                    uiState.longitude ?: 0.0,
                    uiState.address ?: searchQuery
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            shape = MaterialTheme.shapes.medium,
            enabled = !uiState.isLoading && (uiState.latitude != null || searchQuery.isNotEmpty())
        ) {
            Text("Confirm & Save Address")
        }
    }
}

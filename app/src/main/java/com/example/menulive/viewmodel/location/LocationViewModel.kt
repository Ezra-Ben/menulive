package com.example.menulive.viewmodel.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.repository.LocationRepository
import com.example.menulive.data.repository.PlaceDetails
import com.example.menulive.data.repository.PlaceSuggestion
import com.example.menulive.data.repository.UserRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LocationUiState(
    val isLoading: Boolean = false,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val error: String? = null,
    val isComplete: Boolean = false,
    val searchSuggestions: List<PlaceSuggestion> = emptyList(),
    val selectedPlaceDetails: PlaceDetails? = null
)

@OptIn(FlowPreview::class)
class LocationViewModel(
    private val locationRepository: LocationRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    init {
        viewModelScope.launch {
            _searchQuery
                .debounce(300L)
                .distinctUntilChanged()
                .filter { it.length >= 3 }
                .collect { query ->
                    _uiState.update { it.copy(isLoading = true) }
                    try {
                        val suggestions = locationRepository.fetchPredictions(query)
                        _uiState.update { it.copy(searchSuggestions = suggestions, isLoading = false) }
                    } catch (e: Exception) {
                        _uiState.update { it.copy(isLoading = false, error = e.message) }
                    }
                }
        }
    }

    // Load initial user location from database
    fun loadUserLocation(userId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            // Collect the first non-null emission from the user flow
            val user = userRepository.getUser(userId).filterNotNull().firstOrNull()
            if (user != null && user.latitude != 0.0 && user.longitude != 0.0) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        address = user.savedAddress,
                        latitude = user.latitude,
                        longitude = user.longitude
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun searchAddress(query: String) {
        _searchQuery.value = query
        if (query.isEmpty()) {
            _uiState.update { it.copy(searchSuggestions = emptyList(), isLoading = false) }
        }
    }

    // Updated to NOT save to DB and NOT set isComplete = true immediately
    fun selectPlace(suggestion: PlaceSuggestion) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, searchSuggestions = emptyList()) }
            try {
                val details = locationRepository.fetchPlace(suggestion.placeId)
                if (details != null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            address = details.address,
                            latitude = details.latitude,
                            longitude = details.longitude,
                            selectedPlaceDetails = details,
                            isComplete = false // Prevent screen from closing automatically
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Could not fetch place details. Please try again."
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun updateLocationFromMap(lat: Double, lng: Double) {
        viewModelScope.launch {
            val address = locationRepository.reverseGeocode(lat, lng)
            _uiState.update {
                it.copy(latitude = lat, longitude = lng, address = address)
            }
        }
    }

    // Preserved for signup / manual enable flow
    fun autoDetectAndSaveLocation(userId: String, onComplete: () -> Unit = {}) {
        if (userId.isBlank()) {
            _uiState.update { it.copy(error = "User session expired. Please sign in again.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, isComplete = false) }
            try {
                val coords = locationRepository.getCurrentLocation()

                if (coords != null) {
                    val (lat, lng) = coords
                    val address = locationRepository.reverseGeocode(lat, lng) ?: "Unknown Location"

                    userRepository.updateUserLocation(
                        userId = userId,
                        lat = lat,
                        lng = lng,
                        address = address
                    )

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            address = address,
                            latitude = lat,
                            longitude = lng,
                            isComplete = true
                        )
                    }
                    onComplete()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Unable to fetch GPS coordinates."
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun saveManualLocation(userId: String, lat: Double, lng: Double, address: String) {
        if (lat == 0.0 && lng == 0.0) {
            _uiState.update { it.copy(error = "No valid location selected.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                userRepository.updateUserLocation(userId, lat, lng, address)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        address = address,
                        latitude = lat,
                        longitude = lng,
                        isComplete = true // This will trigger navigation in the UI
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun resetState() {
        _uiState.value = LocationUiState()
    }
}

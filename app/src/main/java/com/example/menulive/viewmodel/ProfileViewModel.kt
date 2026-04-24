package com.example.menulive.viewmodel

import androidx.lifecycle.ViewModel
import com.example.menulive.data.ProfileDataSource
import com.example.menulive.data.ProfileMenuItemData
import com.example.menulive.data.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ProfileUiState(
    val user: UserProfile? = null,
    val menuItems: List<ProfileMenuItemData> = emptyList(),
    val isNotificationsEnabled: Boolean = true
)

class ProfileViewModel : ViewModel() {
    private val dataSource = ProfileDataSource()

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
    }

    private fun loadProfileData() {
        val user = dataSource.getUserProfile()
        val items = dataSource.getMenuItems()
        _uiState.value = ProfileUiState(user = user, menuItems = items)
    }

    // UDF: This is an ACTION (Event) sent from the UI
    fun toggleNotifications() {
        // Business logic happens here in the ViewModel
        _uiState.update { currentState ->
            currentState.copy(isNotificationsEnabled = !currentState.isNotificationsEnabled)
        }
    }
}

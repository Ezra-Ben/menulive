package com.example.menulive.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.User
import com.example.menulive.data.repository.UserRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: User? = null,
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val isSaving: Boolean = false,
    val saveError: String? = null,
    val saveSuccess: Boolean = false,
    val isNotificationsEnabled: Boolean = true
)

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val userId: String
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        // Start real-time sync for this user's profile to keep local cache updated
        viewModelScope.launch {
            userRepository.syncUser(userId).collect()
        }
        loadProfileData()
    }

    private fun loadProfileData() {
        viewModelScope.launch {
            userRepository.getUser(userId).collect { user ->
                _uiState.update { currentState ->
                    currentState.copy(
                        user = user,
                        fullName = user?.fullName.orEmpty(),
                        email = user?.email.orEmpty(),
                        phoneNumber = user?.phoneNumber.orEmpty()
                    )
                }
            }
        }
    }

    fun updateFullName(value: String) {
        _uiState.update { currentState ->
            currentState.copy(fullName = value)
        }
    }

    fun updateEmail(value: String) {
        _uiState.update { currentState ->
            currentState.copy(email = value)
        }
    }

    fun updatePhoneNumber(value: String) {
        _uiState.update { currentState ->
            currentState.copy(phoneNumber = value)
        }
    }

    fun saveProfile() {
        val currentState = _uiState.value
        val currentUser = currentState.user ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveError = null, saveSuccess = false) }
            try {
                val updatedUser = currentUser.copy(
                    fullName = currentState.fullName.trim(),
                    email = currentState.email.trim(),
                    phoneNumber = currentState.phoneNumber.trim()
                )
                userRepository.updateUser(updatedUser)
                _uiState.update { it.copy(isSaving = false, saveSuccess = true, user = updatedUser) }
            } catch (ex: Exception) {
                _uiState.update { it.copy(isSaving = false, saveError = ex.message) }
            }
        }
    }

    fun clearSaveState() {
        _uiState.update { it.copy(saveSuccess = false, saveError = null) }
    }

    // UDF: This is an ACTION (Event) sent from the UI
    fun toggleNotifications() {
        _uiState.update { currentState ->
            currentState.copy(isNotificationsEnabled = !currentState.isNotificationsEnabled)
        }
    }
}

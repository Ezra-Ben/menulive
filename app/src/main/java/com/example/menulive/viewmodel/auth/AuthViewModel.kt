package com.example.menulive.viewmodel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.User
import com.example.menulive.data.model.UserRole
import com.example.menulive.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.UUID

data class AuthUiState(
    val currentUser: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false
)

class AuthViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signIn(phoneNumber: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            // In a real app, we'd verify password. For this demo, we find user by phone.
            // Since our DAO only has getUserById, we'd usually have getUserByPhone.
            // For now, we'll simulate finding user 'user_1' if phone is provided.
            val user = userRepository.getUser("user_1").firstOrNull()
            if (user != null) {
                _uiState.value = _uiState.value.copy(
                    currentUser = user,
                    isAuthenticated = true,
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    error = "User not found",
                    isLoading = false
                )
            }
        }
    }

    fun signUp(email: String, phoneNumber: String, role: UserRole) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val newUser = User(
                userId = UUID.randomUUID().toString(),
                fullName = "New User", // Placeholder
                email = email,
                phoneNumber = phoneNumber,
                role = role
            )
            userRepository.saveUser(newUser)
            _uiState.value = _uiState.value.copy(
                currentUser = newUser,
                isAuthenticated = true,
                isLoading = false
            )
        }
    }

    fun logout() {
        _uiState.value = AuthUiState()
    }
}

class AuthViewModelFactory(private val userRepository: UserRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

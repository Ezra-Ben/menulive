package com.example.menulive.viewmodel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.User
import com.example.menulive.data.model.UserRole
import com.example.menulive.data.repository.UserRepository
import com.example.menulive.data.local.utility.PasswordHasher
import com.example.menulive.ui.components.navigation.customerNavItems
import com.example.menulive.ui.components.navigation.util.NavDestination
import com.example.menulive.ui.components.navigation.vendorNavItems
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import com.example.menulive.data.repository.RestaurantRepository


data class AuthUiState(
    val currentUser: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false,
    val vendorRestaurantId: String? = null
)
enum class AuthNavEvent {
    HOME,
    VENDOR_DASHBOARD,
    ENABLE_LOCATION
}

class AuthViewModel(private val userRepository: UserRepository,private val restaurantRepository: RestaurantRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    private suspend fun loadVendorRestaurantId(ownerUserId: String) {
        val restaurant = restaurantRepository.getRestaurantByOwnerId(ownerUserId)
        _uiState.value = _uiState.value.copy(vendorRestaurantId = restaurant?.restaurantId)
    }
    fun signIn(phoneNumber: String, password: String) {
        if (phoneNumber.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Please fill all fields")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val user = userRepository.getUserByPhone(phoneNumber)
            if (user != null && PasswordHasher.verify(password, user.password)) {
                _uiState.value = _uiState.value.copy(
                    currentUser = user,
                    isAuthenticated = true,
                    isLoading = false
                )
                if (user.role == UserRole.VENDOR) {
                    loadVendorRestaurantId(user.userId)
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    error = "Invalid phone number or password",
                    isLoading = false
                )
            }
        }
    }

    fun signUp(fullName: String, email: String, phoneNumber: String, password: String, role: UserRole) {
        if (fullName.isBlank() || phoneNumber.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Please fill all required fields")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val existingUser = userRepository.getUserByPhone(phoneNumber)
            if (existingUser != null) {
                _uiState.value = _uiState.value.copy(
                    error = "User with this phone number already exists",
                    isLoading = false
                )
                return@launch
            }

            val newUser = User(
                userId = UUID.randomUUID().toString(),
                fullName = fullName,
                email = email,
                phoneNumber = phoneNumber,
                password = PasswordHasher.hash(password),
                role = role
            )
            userRepository.saveUser(newUser)
            _uiState.value = _uiState.value.copy(
                currentUser = newUser,
                isAuthenticated = true,
                isLoading = false
            )
            if (newUser.role == UserRole.VENDOR) {
                loadVendorRestaurantId(newUser.userId)
            }
        }
    }
    fun getPostSignInEvent(role: UserRole): AuthNavEvent {
        return if (role == UserRole.VENDOR) {
            AuthNavEvent.VENDOR_DASHBOARD
        } else {
            AuthNavEvent.HOME
        }
    }

    fun getPostSignUpEvent(): AuthNavEvent {
        return AuthNavEvent.ENABLE_LOCATION
    }

    fun getPostLocationEvent(): AuthNavEvent {
        val user = _uiState.value.currentUser
        return if (user?.role == UserRole.VENDOR) {
            AuthNavEvent.VENDOR_DASHBOARD
        } else {
            AuthNavEvent.HOME
        }
    }

    fun logout() {
        _uiState.value = AuthUiState()
    }

    fun getNavItems(): List<NavDestination> {
        return if (_uiState.value.currentUser?.role == UserRole.VENDOR) {
            vendorNavItems
        } else {
            customerNavItems
        }
    }
}
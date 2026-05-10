package com.example.menulive.viewmodel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.User
import com.example.menulive.data.model.UserRole
import com.example.menulive.data.repository.AuthRepository
import com.example.menulive.data.repository.PreferenceRepository
import com.example.menulive.data.repository.UserRepository
import com.example.menulive.ui.components.navigation.customerNavItems
import com.example.menulive.ui.components.navigation.util.NavDestination
import com.example.menulive.ui.components.navigation.vendorNavItems
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AuthUiState(
    val currentUser: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false,
    val isOnboardingCompleted: Boolean = false
)

enum class AuthNavEvent {
    HOME,
    VENDOR_DASHBOARD,
    ENABLE_LOCATION
}

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val preferenceRepository: PreferenceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState(
        isOnboardingCompleted = preferenceRepository.isOnboardingCompleted()
    ))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var userSyncJob: Job? = null

    init {
        // Observe Firebase Auth state and sync with Room/UI state
        viewModelScope.launch {
            authRepository.currentUserState.collect { firebaseUser ->
                if (firebaseUser != null) {
                    startUserSync(firebaseUser.uid)
                } else {
                    userSyncJob?.cancel()
                    _uiState.update { it.copy(currentUser = null, isAuthenticated = false) }
                }
            }
        }
    }

    private fun startUserSync(userId: String) {
        userSyncJob?.cancel()
        userSyncJob = viewModelScope.launch {
            userRepository.getUser(userId).collect { user ->
                if (user != null) {
                    _uiState.update { it.copy(currentUser = user, isAuthenticated = true) }
                }
            }
        }
    }

    fun completeOnboarding() {
        preferenceRepository.setOnboardingCompleted(true)
        _uiState.update { it.copy(isOnboardingCompleted = true) }
    }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "Please fill all fields") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepository.signIn(email, password)
            result.onSuccess {
                // Success handled by auth state listener
                _uiState.update { it.copy(isLoading = false) }
            }.onFailure { e ->
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun signUp(fullName: String, email: String, phoneNumber: String, password: String, role: UserRole) {
        if (fullName.isBlank() || phoneNumber.isBlank() || password.isBlank() || email.isBlank()) {
            _uiState.update { it.copy(error = "Please fill all required fields") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepository.signUp(email, password, fullName, phoneNumber, role)
            result.onSuccess { user ->
                _uiState.update { 
                    it.copy(
                        currentUser = user,
                        isAuthenticated = true,
                        isLoading = false
                    ) 
                }
            }.onFailure { e ->
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun onGoogleSignInSuccess(firebaseUser: FirebaseUser, role: UserRole) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepository.handleGoogleSignIn(firebaseUser, role)
            result.onSuccess { user ->
                _uiState.update { 
                    it.copy(
                        currentUser = user,
                        isAuthenticated = true,
                        isLoading = false
                    ) 
                }
            }.onFailure { e ->
                _uiState.update { it.copy(error = e.message, isLoading = false) }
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
        viewModelScope.launch {
            authRepository.signOut()
            userSyncJob?.cancel()
            _uiState.update { it.copy(currentUser = null, isAuthenticated = false) }
        }
    }

    fun getNavItems(): List<NavDestination> {
        return if (_uiState.value.currentUser?.role == UserRole.VENDOR) {
            vendorNavItems
        } else {
            customerNavItems
        }
    }
}

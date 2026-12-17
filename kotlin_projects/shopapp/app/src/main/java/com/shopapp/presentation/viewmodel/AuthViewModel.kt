package com.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopapp.data.remote.ApiError
import com.shopapp.domain.model.LoggedUser
import com.shopapp.domain.repository.AuthRepository
import com.shopapp.presentation.ui.auth.AuthUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _currentUser = MutableStateFlow<LoggedUser?>(null)
    val currentUser: StateFlow<LoggedUser?> = _currentUser.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _isStaff = MutableStateFlow(false)
    val isStaff: StateFlow<Boolean> = _isStaff.asStateFlow()

    private val _isCheckingSession = MutableStateFlow(true)
    val isCheckingSession: StateFlow<Boolean> = _isCheckingSession.asStateFlow()

    init {
        restoreSession()
        observeSession()
    }

    fun restoreSession() {
        viewModelScope.launch {
            _isCheckingSession.value = true
            val loggedIn = authRepository.isLoggedIn.first()
            val user = if (loggedIn) authRepository.getStoredUser() else null
            _currentUser.value = user
            _isAuthenticated.value = loggedIn && user != null
            _isStaff.value = user?.isStaff ?: false
            _isCheckingSession.value = false
        }
    }

    private fun observeSession() {
        viewModelScope.launch {
            combine(
                authRepository.isLoggedIn,
                authRepository.storedUser,
            ) { loggedIn, user ->
                loggedIn to user
            }.collect { (loggedIn, user) ->
                if (!_isCheckingSession.value) {
                    _currentUser.value = if (loggedIn) user else null
                    _isAuthenticated.value = loggedIn && user != null
                    _isStaff.value = if (loggedIn) (user?.isStaff ?: false) else false
                }
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            authRepository.login(username, password)
                .onSuccess { user ->
                    _currentUser.value = user
                    _isAuthenticated.value = true
                    _isStaff.value = user.isStaff
                    _uiState.value = AuthUiState.Success(user)
                }
                .onFailure { error ->
                    _uiState.value = error.toAuthError()
                }
        }
    }

    fun register(
        username: String,
        email: String,
        password: String,
        password2: String,
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            authRepository.register(username, email, password, password2)
                .onSuccess { user ->
                    _currentUser.value = user
                    _isAuthenticated.value = true
                    _isStaff.value = user.isStaff
                    _uiState.value = AuthUiState.Success(user)
                }
                .onFailure { error ->
                    _uiState.value = error.toAuthError()
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _currentUser.value = null
            _isAuthenticated.value = false
            _isStaff.value = false
            _uiState.value = AuthUiState.Idle
        }
    }

    fun clearError() {
        if (_uiState.value is AuthUiState.Error) {
            _uiState.value = AuthUiState.Idle
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }

    private fun Throwable.toAuthError(): AuthUiState.Error = when (this) {
        is ApiError -> AuthUiState.Error(
            message = message,
            fieldErrors = fieldErrors,
        )
        else -> AuthUiState.Error(
            message = message ?: "Error de conexión. Verifica tu red e intenta de nuevo.",
        )
    }
}

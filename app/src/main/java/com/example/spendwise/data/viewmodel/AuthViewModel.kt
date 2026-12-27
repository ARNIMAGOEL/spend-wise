package com.example.spendwise.viewmodel

import androidx.lifecycle.ViewModel
import com.example.spendwise.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AuthState {
    data object Idle : AuthState
    data object Loading : AuthState
    data object Success : AuthState
    data class Error(val message: String) : AuthState
}

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun register(
        email: String,
        password: String
    ) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value =
                AuthState.Error("Email and password cannot be empty")
            return
        }

        _authState.value = AuthState.Loading

        repository.register(email, password) { result ->
            _authState.value = result.fold(
                onSuccess = {
                    AuthState.Success
                },
                onFailure = {
                    AuthState.Error(
                        it.message ?: "Registration failed"
                    )
                }
            )
        }
    }

    fun login(
        email: String,
        password: String
    ) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value =
                AuthState.Error("Email and password cannot be empty")
            return
        }

        _authState.value = AuthState.Loading

        repository.login(email, password) { result ->
            _authState.value = result.fold(
                onSuccess = {
                    AuthState.Success
                },
                onFailure = {
                    AuthState.Error(
                        it.message ?: "Login failed"
                    )
                }
            )
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }

    fun logout() {
        repository.logout()
    }

    fun isUserLoggedIn(): Boolean {
        return repository.currentUser != null
    }
}
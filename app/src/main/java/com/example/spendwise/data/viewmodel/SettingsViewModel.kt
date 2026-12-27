
package com.example.spendwise.ui.settings

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class SettingsUiState {
    data object Idle : SettingsUiState()
    data object LoggedOut : SettingsUiState()
}

class SettingsViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _uiState =
        MutableStateFlow<SettingsUiState>(
            SettingsUiState.Idle
        )

    val uiState: StateFlow<SettingsUiState> =
        _uiState.asStateFlow()

    val currentUserEmail: String?
        get() = auth.currentUser?.email

    fun logout() {
        auth.signOut()
        _uiState.value = SettingsUiState.LoggedOut
    }
}

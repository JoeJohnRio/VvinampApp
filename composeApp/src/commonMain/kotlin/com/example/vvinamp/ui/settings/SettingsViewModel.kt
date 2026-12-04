package com.example.vvinamp.ui.settings

import com.example.vvinamp.util.KmpLogger
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.auth.AuthStore
import com.example.domain.usecase.AuthUseCases
import com.example.vvinamp.ui.theme.AppColorTheme
import com.example.vvinamp.ui.theme.ThemeSettings
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(
    private val authUseCases: AuthUseCases,
    private val themeSettings: ThemeSettings,
    // Clears what the app-wide view models still hold about the account.
    private val onLoggedOut: () -> Unit = {}
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    val theme: StateFlow<AppColorTheme> = themeSettings.theme

    private val _events = MutableSharedFlow<SettingsUiEvent>()
    val events = _events.asSharedFlow()

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.OnThemeSelected -> themeSettings.select(event.theme)

            is SettingsEvent.OnLogoutClicked -> {
                viewModelScope.launch {
                    withContext(NonCancellable) {
                        // Reset app-wide view models before logout tears down this screen's scope.
                        onLoggedOut()
                        authUseCases.logout.invoke()
                    }
                }
            }
        }
    }
}
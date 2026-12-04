package com.example.vvinamp.ui.settings

import com.example.vvinamp.ui.theme.AppColorTheme

sealed class SettingsEvent {
    data object OnLogoutClicked: SettingsEvent()
    data class OnThemeSelected(val theme: AppColorTheme): SettingsEvent()
}
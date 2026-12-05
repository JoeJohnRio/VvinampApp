package com.example.vvinamp.ui.theme

import com.example.vvinamp.util.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The chosen colour theme. It belongs to the device, not the account, so logging out keeps it. */
class ThemeSettings(private val appSettings: AppSettings) {
    // Read right away, so the first frame already has the saved colours.
    private val _theme = MutableStateFlow(savedTheme())
    val theme: StateFlow<AppColorTheme> = _theme.asStateFlow()

    fun select(theme: AppColorTheme) {
        _theme.value = theme
        appSettings.putString(KEY, theme.name)
    }

    /** Home offers the themes until someone closes that row. */
    val isHomeRowClosed: Boolean get() = appSettings.getBoolean(HOME_ROW_CLOSED_KEY, false)

    fun closeHomeRow() = appSettings.putBoolean(HOME_ROW_CLOSED_KEY, true)

    private fun savedTheme(): AppColorTheme {
        val name = appSettings.getString(KEY, AppColorTheme.Green.name)
        return AppColorTheme.entries.find { it.name == name } ?: AppColorTheme.Green
    }

    private companion object {
        const val KEY = "color_theme"
        const val HOME_ROW_CLOSED_KEY = "theme_home_row_closed"
    }
}

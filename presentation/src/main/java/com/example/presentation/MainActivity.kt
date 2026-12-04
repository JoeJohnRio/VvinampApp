package com.example.presentation

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.vvinamp.App
import com.example.vvinamp.ui.theme.AppColorTheme
import com.example.vvinamp.ui.theme.ThemeSettings
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val themeSettings: ThemeSettings by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSystemBars(themeSettings.theme.value)
        setContent {
            val theme by themeSettings.theme.collectAsState()
            LaunchedEffect(theme) { setSystemBars(theme) }
            App()
        }
    }

    // Icons follow the app's theme, not the phone's light or dark mode. The status bar stays transparent so artist
    // and album art run to the top; the button bar is solid so nothing scrolls under it.
    private fun setSystemBars(theme: AppColorTheme) {
        if (theme.isLight) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK),
                navigationBarStyle = SystemBarStyle.light(theme.bottomBarArgb, Color.BLACK)
            )
        } else {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(theme.bottomBarArgb)
            )
        }
    }
}

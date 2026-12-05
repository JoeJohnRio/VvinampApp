package com.example.vvinamp.ui.settings
import com.example.vvinamp.ui.theme.Skin
import vvinampapp.composeapp.generated.resources.*

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.vvinamp.navigation.router.BottomNavRouter
import com.example.vvinamp.ui.theme.AppColorTheme
import com.example.vvinamp.ui.theme.TSHeadlineMediumWhite
import com.example.vvinamp.ui.theme.TSLabelMediumWhite
import com.example.vvinamp.ui.widget.ButtonSolidCloseIconAndText
import com.example.vvinamp.ui.widget.TopBarCustom

@Composable
fun EntryProviderScope<NavKey>.SettingsScreen(
    bottomNavRouter: BottomNavRouter
) {
    Scaffold(
        topBar = {
            TopBarCustom(
                title = "Settings",
                onBackClick = {
                    bottomNavRouter.navigateBack()
                }
            )
        }
    ) { paddingValues ->
        Column(
            Modifier
                .fillMaxSize(1f)
                .padding(paddingValues)
        ) {
            SettingsContent()
        }
    }
}

@Composable
fun SettingsContent(
    settingsViewModel: SettingsViewModel = koinViewModel()
) {
    val theme by settingsViewModel.theme.collectAsStateWithLifecycle()

    ThemePicker(
        selected = theme,
        onSelect = { settingsViewModel.onEvent(SettingsEvent.OnThemeSelected(it)) }
    )

    ButtonSolidCloseIconAndText(
        modifier = Modifier.padding(16.dp),
        onClick = {
            settingsViewModel.onEvent(SettingsEvent.OnLogoutClicked)
        },
        text = "Logout",
        textColor = MaterialTheme.colorScheme.error,
        containerColor = MaterialTheme.colorScheme.errorContainer,
        imageVector = Icons.AutoMirrored.Filled.Logout,
        iconTint = MaterialTheme.colorScheme.error,
    )
}

@Composable
private fun ThemePicker(
    selected: AppColorTheme,
    onSelect: (AppColorTheme) -> Unit
) {
    Text(
        text = "Theme",
        style = TSHeadlineMediumWhite().copy(fontSize = 16.sp),
        modifier = Modifier
            .padding(start = 16.dp, top = 16.dp)
            .semantics { heading() }
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .selectableGroup()
    ) {
        AppColorTheme.entries.chunked(THEMES_PER_ROW).forEach { themes ->
            Row {
                themes.forEach { theme ->
                    ThemeOption(
                        theme = theme,
                        isSelected = theme == selected,
                        onClick = { onSelect(theme) },
                        modifier = Modifier.weight(1f)
                    )
                }
                // Keeps a shorter last row in line with the others.
                repeat(THEMES_PER_ROW - themes.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private const val THEMES_PER_ROW = 4

@Composable
private fun ThemeOption(
    theme: AppColorTheme,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // A square swatch tells the skin apart from the colour themes. Skin '01's corners are only slightly round.
        val swatchShape = when (theme.skin) {
            null -> CircleShape
            Skin.Gloss -> RoundedCornerShape(8.dp)
            else -> RectangleShape
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(theme.colorScheme.primary, swatchShape)
                // A white ring tells the light theme apart from the dark ones.
                .then(
                    if (theme.isLight) Modifier.border(8.dp, theme.colorScheme.surfaceDim, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = theme.colorScheme.onPrimary
                )
            }
        }
        Text(text = theme.label, style = TSLabelMediumWhite().copy(fontSize = 12.sp))
    }
}

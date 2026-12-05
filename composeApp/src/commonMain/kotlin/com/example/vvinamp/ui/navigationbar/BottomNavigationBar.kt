package com.example.vvinamp.ui.navigationbar

import com.example.vvinamp.ui.theme.AppColours
import com.example.vvinamp.ui.theme.GlossTaskbar
import com.example.vvinamp.ui.theme.isGloss
import com.example.vvinamp.ui.theme.bevel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vvinamp.navigation.NavigationState
import com.example.vvinamp.ui.theme.TSLabelMediumWhite

@Composable
fun BottomNavigationBar(
    modifier: Modifier = Modifier,
    items: List<BottomNavigationBarItem>,
    navigationState: NavigationState,
    onItemClick: (BottomNavigationBarItem) -> Unit
) {
    val density = LocalDensity.current
    val topInsetPx = with(density) { 16.dp.toPx().toInt() }

    NavigationBar(
        // Solid, so the list behind doesn't show through the labels. Drawn before the offset, so it also
        // fills the 4dp the bar is lifted by.
        modifier = modifier
            .then(if (isGloss) Modifier.background(GlossTaskbar) else Modifier.background(MaterialTheme.colorScheme.surfaceDim).bevel())
            .offset(y = (-4).dp),
        windowInsets = WindowInsets(      // left, top, right, bottom
                left = 0,
                top = 0,
                right = 0,
                bottom = 8   // dp in px below
            ),
        containerColor = Color.Transparent,
    ) {
        items.forEach { item ->
            val isSelected = item.page == navigationState.topLevelRoute

            NavigationBarItem(
                selected = isSelected,
                // The open tab lights up in the accent colour, without Material's pill behind it.
                // Skin '01's taskbar: white tabs, and a green button behind the open one.
                colors = if (isGloss) NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    unselectedIconColor = Color.White,
                    indicatorColor = AppColours.GlossStart
                ) else NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = Color.Transparent
                ),
                onClick = { onItemClick(item) },
                icon = {
                    if (item.imageVector != null) {
                        Icon(imageVector = item.imageVector, contentDescription = null)
                    } else if (item.painter != null) {
                        Icon(painter = item.painter.invoke(), contentDescription = null)
                    }
                },
                label = {
                    Text(
                        text = item.tabName,
                        style = TSLabelMediumWhite().run {
                            when {
                                isGloss -> copy(color = Color.White, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                isSelected -> copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                                else -> this
                            }
                        }.copy(
                            fontSize = 11.sp
                        )
                    )
                }
            )
        }
    }
}
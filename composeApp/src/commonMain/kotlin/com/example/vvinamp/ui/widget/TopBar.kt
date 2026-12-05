package com.example.vvinamp.ui.widget
import androidx.compose.ui.graphics.Color
import com.example.vvinamp.ui.theme.titleBarButton
import com.example.vvinamp.ui.theme.titleBar
import com.example.vvinamp.ui.theme.isGloss
import com.example.vvinamp.ui.theme.TitleBarColors
import vvinampapp.composeapp.generated.resources.*

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import org.jetbrains.compose.resources.painterResource
import com.example.vvinamp.util.preview.previewSafeString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.vvinamp.ui.theme.TSBodyMediumWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    title: String,
    fontFamily: FontFamily = FontFamily.Cursive,
    fontSize: TextUnit = 25.sp,
    fontWeight: FontWeight = FontWeight.SemiBold,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    height: Dp = TopAppBarDefaults.TopAppBarExpandedHeight,
    /** Takes the title's place. */
    titleContent: (@Composable () -> Unit)? = null
) {
    Column(Modifier.titleBar()) { TitleBarColors {
        TopAppBar(
            expandedHeight = height,
            colors = if (isGloss) TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent) else TopAppBarDefaults.topAppBarColors(),
            title = titleContent ?: {
                Text(
                    text = title,
                    fontSize = fontSize,
                    fontFamily = fontFamily,
                    color = MaterialTheme.colorScheme.inversePrimary,
                    fontWeight = fontWeight
                )
            },
            actions = {
                IconButton(
                    onClick = { onSearchClick() }
                ) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "Search", modifier = Modifier.titleBarButton())
                }
                IconButton(
                    onClick = {
                        onSettingsClick()
                    }
                ) {
                    Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", modifier = Modifier.titleBarButton())
                }
            }
        )
    } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun TopBarCustom(
    title: String = previewSafeString(Res.string.title_create_account, "Create account"),
    style: TextStyle = TSBodyMediumWhite(),
    onBackClick: () -> Unit = {},
    colors: TopAppBarColors = TopAppBarDefaults.centerAlignedTopAppBarColors().copy(
        containerColor = MaterialTheme.colorScheme.onPrimary
    )
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = style
            )
        },
        colors = colors,
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        },
    )
}

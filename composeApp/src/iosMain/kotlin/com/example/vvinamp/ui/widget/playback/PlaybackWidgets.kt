package com.example.vvinamp.ui.widget.playback

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Text
import androidx.compose.ui.unit.TextUnit

@Composable
actual fun CustomPositionText(
    player: Any?,
    dragProgress: Float?,
    color: Color,
    fontSize: TextUnit
) {
    Text("0:00", color = color, fontSize = fontSize)
}

@Composable
actual fun CustomDurationText(
    player: Any?,
    color: Color,
    fontSize: TextUnit
) {
    Text("0:00", color = color, fontSize = fontSize)
}

@Composable
actual fun CustomProgressSlider(
    player: Any?,
    dragProgress: MutableState<Float?>,
    modifier: Modifier
) {
    // TODO: iOS implementation
}

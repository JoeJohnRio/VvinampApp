package com.example.vvinamp.ui.widget.playback

import androidx.annotation.OptIn
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.indicators.ProgressIndicator

@OptIn(UnstableApi::class)
@Composable
actual fun CustomProgressSlider(
    player: Any?,
    dragProgress: MutableState<Float?>,
    modifier: Modifier
) {
    val realPlayer = player as? Player ?: return
    var sliderWidthPx by remember { mutableIntStateOf(0) }

    // Media3's ProgressIndicator polls the player and exposes its position as a 0f..1f progress value.
    ProgressIndicator(
        player = realPlayer,
        totalTickCount = sliderWidthPx
    ) {
        PlayerSeekBar(
            value = dragProgress.value ?: currentPositionProgress,
            onValueChange = { dragProgress.value = it },
            onValueChangeFinished = {
                dragProgress.value?.let { updateCurrentPositionProgress(it) }
                dragProgress.value = null
            },
            modifier = modifier.onSizeChanged { size -> sliderWidthPx = size.width },
            enabled = changingProgressEnabled,
        )
    }
}

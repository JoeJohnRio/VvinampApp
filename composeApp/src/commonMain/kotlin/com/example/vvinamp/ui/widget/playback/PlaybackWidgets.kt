package com.example.vvinamp.ui.widget.playback

import com.example.vvinamp.ui.theme.bevel
import com.example.vvinamp.ui.theme.displayText
import com.example.vvinamp.ui.theme.isSkinned
import com.example.vvinamp.util.takesMouseDrag
import com.example.vvinamp.ui.theme.roundShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** [dragProgress] is where the seek bar is being dragged to, 0f..1f, or null when it isn't being dragged. */
@Composable
expect fun CustomPositionText(
    player: Any?,
    dragProgress: Float?,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = 12.sp
)

@Composable
expect fun CustomDurationText(
    player: Any?,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = 12.sp
)

@Composable
expect fun CustomProgressSlider(
    player: Any?,
    dragProgress: MutableState<Float?>,
    modifier: Modifier = Modifier
)

private val SeekThumbSize = 12.dp
private val SkinThumbWidth = 28.dp

/**
 * Seek bar shared by the Android and web players: a thin track and a small round thumb like Spotify's, or on a skin a
 * wide metal slider in a groove.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerSeekBar(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val isSkin = isSkinned
    val thumbWidth = if (isSkin) SkinThumbWidth else SeekThumbSize
    // Material pads sliders to 48dp tall by default, which pushes the time labels away from the bar.
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            modifier = modifier.extendedBy(thumbWidth).takesMouseDrag(),
            enabled = enabled,
            thumb = {
                Box(
                    modifier = Modifier
                        .size(width = thumbWidth, height = if (isSkin) 20.dp else SeekThumbSize)
                        .background(
                            if (isSkin) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onBackground,
                            roundShape()
                        )
                        .bevel(shape = roundShape())
                )
            },
            track = { sliderState ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isSkin) 10.dp else 4.dp)
                        .background(
                            if (isSkin) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceVariant,
                            roundShape()
                        )
                        .bevel(raised = false, shape = roundShape())
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(sliderState.value.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(
                                if (isSkin) displayText.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onBackground,
                                roundShape()
                            )
                    )
                }
            },
        )
    }
}

// Material insets the track by half a thumb on each side so the thumb can reach both ends.
// Widening the slider by one thumb lines the track up with the title and time labels, like Spotify.
private fun Modifier.extendedBy(thumbWidth: Dp): Modifier = layout { measurable, constraints ->
    if (!constraints.hasBoundedWidth) {
        val placeable = measurable.measure(constraints)
        return@layout layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
    val extra = thumbWidth.roundToPx()
    val placeable = measurable.measure(
        constraints.copy(
            minWidth = constraints.minWidth + extra,
            maxWidth = constraints.maxWidth + extra,
        )
    )
    layout(placeable.width - extra, placeable.height) { placeable.place(-extra / 2, 0) }
}

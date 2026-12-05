package com.example.vvinamp.ui.main.player

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vvinamp.ui.main.playback.PlaybackUiState
import com.example.vvinamp.ui.theme.TSBodyMediumWhite
import com.example.vvinamp.ui.theme.bevel
import com.example.vvinamp.ui.widget.playback.CustomDurationText
import com.example.vvinamp.ui.widget.playback.CustomPositionText
import com.example.vvinamp.ui.widget.playback.CustomProgressSlider
import com.example.vvinamp.util.SpotifyMarquee
import com.example.vvinamp.util.orErrorNoText
import kotlin.math.ceil

/** The skin's version of the title, times and seek bar: one dark display sunk into the metal, with the slider under it. */
@Composable
fun SkinDisplay(
    uiState: PlaybackUiState,
    player: Any?,
    onAddToPlaylistClicked: () -> Unit,
    onOpenArtist: (String) -> Unit,
) {
    val digits = MaterialTheme.colorScheme.primary
    val dragProgress = remember { mutableStateOf<Float?>(null) }
    // A YouTube song has its own time and seek bar inside the video.
    val hasTime = uiState.youtubeEmbedId == null && player != null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .bevel(raised = false)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        if (hasTime) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CustomPositionText(player = player, dragProgress = dragProgress.value, color = digits, fontSize = 44.sp)
                Spacer(Modifier.width(16.dp))
                LevelBars(isPlaying = uiState.isPlaying, modifier = Modifier.weight(1f).height(32.dp))
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SpotifyMarquee(
                    text = uiState.currentTrack?.title.orErrorNoText(),
                    style = TSBodyMediumWhite().copy(fontSize = 20.sp, color = digits),
                    // The display is cut off hard at its edge.
                    fadeEdges = false
                )
                val artistId = uiState.currentTrack?.artistId
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .then(if (artistId != null) Modifier.clickable { onOpenArtist(artistId) } else Modifier),
                        text = uiState.currentTrack?.artistName.orErrorNoText(),
                        style = TSBodyMediumWhite().copy(fontSize = 16.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (hasTime) CustomDurationText(player = player, color = digits, fontSize = 16.sp)
                }
            }
            Spacer(Modifier.width(12.dp))
            IconButton(modifier = Modifier.size(32.dp), onClick = onAddToPlaylistClicked) {
                Icon(
                    tint = digits,
                    imageVector = Icons.Filled.AddCircle,
                    contentDescription = "Add to playlist",
                )
            }
        }
    }

    if (hasTime) {
        Spacer(Modifier.height(16.dp))
        CustomProgressSlider(player = player, dragProgress = dragProgress, modifier = Modifier.fillMaxWidth())
    }
}

private const val BarCount = 14
private const val BlocksPerBar = 8

// shortcut: the bars move on a timer while a song plays; they don't read the sound. Feed them from an audio analyser
// (AnalyserNode on web, Visualizer on Android) if they should follow the music.
@Composable
private fun LevelBars(isPlaying: Boolean, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val peak = MaterialTheme.colorScheme.tertiary
    val levels = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "levels")
        List(BarCount) { bar ->
            transition.animateFloat(
                initialValue = 0.15f,
                // Lower on the right, as the treble is in most songs.
                targetValue = 1f - bar * 0.045f,
                animationSpec = infiniteRepeatable(
                    tween(durationMillis = 260 + bar * 67 % 230, easing = LinearEasing),
                    RepeatMode.Reverse
                ),
                label = "level"
            )
        }
    } else null

    Canvas(modifier) {
        val gap = 2.dp.toPx()
        val block = Size((size.width - gap * (BarCount - 1)) / BarCount, (size.height - gap * (BlocksPerBar - 1)) / BlocksPerBar)
        repeat(BarCount) { bar ->
            val lit = levels?.let { ceil(it[bar].value * BlocksPerBar).toInt() } ?: 1
            repeat(lit) { row ->
                drawRect(
                    color = if (row == BlocksPerBar - 1) peak else color,
                    topLeft = Offset(bar * (block.width + gap), size.height - block.height - row * (block.height + gap)),
                    size = block
                )
            }
        }
    }
}

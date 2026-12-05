package com.example.vvinamp.ui.main.player
import com.example.vvinamp.ui.theme.LocalAppColorTheme
import com.example.vvinamp.ui.theme.Skin
import com.example.vvinamp.ui.theme.SkinButton
import com.example.vvinamp.ui.theme.isSkinned
import vvinampapp.composeapp.generated.resources.*

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.vvinamp.ui.main.playback.PlaybackUiEvent
import com.example.vvinamp.ui.main.playback.PlaybackUiState
import com.example.vvinamp.ui.theme.TSDisplayMediumWhite
import com.example.vvinamp.ui.theme.TSLabelMediumWhite
import com.example.vvinamp.ui.widget.playback.CustomProgressSlider
import com.example.vvinamp.ui.widget.playback.CustomDurationText
import com.example.vvinamp.ui.widget.playback.CustomPositionText
import com.example.vvinamp.util.orErrorNoText

@Composable
fun TrackPlayerComponent(
    uiState: PlaybackUiState,
    onEvent: (PlaybackUiEvent) -> Unit,
    onAddToPlaylistClicked: () -> Unit,
    player: Any?,
    onOpenArtist: (String) -> Unit = {},
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        if (isSkinned) {
            SkinDisplay(
                uiState = uiState,
                player = player,
                onAddToPlaylistClicked = onAddToPlaylistClicked,
                onOpenArtist = onOpenArtist
            )

            Spacer(modifier = Modifier.height(16.dp))
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column() {
                    Text(
                        text = uiState.currentTrack?.title.orErrorNoText(),
                        style = TSDisplayMediumWhite().copy(
                            fontSize = 22.sp
                        )
                    )

                    val artistId = uiState.currentTrack?.artistId
                    Text(
                        modifier = if (artistId != null) Modifier.clickable { onOpenArtist(artistId) } else Modifier,
                        text = uiState.currentTrack?.artistName.orErrorNoText(),
                        style = TSLabelMediumWhite().copy(
                            fontSize = 16.sp
                        )
                    )
                }

                IconButton(
                    modifier = Modifier
                        .size(32.dp),
                    onClick = onAddToPlaylistClicked
                ) {
                    Icon(
                        tint = MaterialTheme.colorScheme.inversePrimary,
                        imageVector = Icons.Filled.AddCircle,
                        contentDescription = "Detail",
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // shortcut: embedded tracks use YouTube's own seek bar. Poll getCurrentTime to drive this slider instead.
            if (uiState.youtubeEmbedId == null) {
                PlayerProgressBar(player)

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        PlayerControls(
            uiState = uiState,
            onEvent = onEvent
        )
    }
}

@Composable
fun PlayerProgressBar(player: Any?) {
    if (player != null) {
        // Shared so the time label follows the finger while the bar is dragged.
        val dragProgress = remember { mutableStateOf<Float?>(null) }

        CustomProgressSlider(
            player = player,
            dragProgress = dragProgress,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CustomPositionText(
                player = player,
                dragProgress = dragProgress.value,
            )

            CustomDurationText(
                player = player,
            )
        }
    }
}

@Composable
fun PlayerControls(uiState: PlaybackUiState, onEvent: (PlaybackUiEvent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ControlButton(
            icon = Icons.Default.Shuffle,
            contentDescription = "Shuffle",
            isOn = uiState.isShuffle,
            onClick = { onEvent(PlaybackUiEvent.ToggleShuffleClicked) }
        )
        ControlButton(
            icon = Icons.Default.SkipPrevious,
            contentDescription = "Previous",
            onClick = { onEvent(PlaybackUiEvent.SkipToPrevious) }
        )
        PlayPauseButton(
            isPlaying = uiState.isPlaying,
            onClick = { onEvent(PlaybackUiEvent.TogglePlayback) }
        )
        ControlButton(
            icon = Icons.Default.SkipNext,
            contentDescription = "Next",
            onClick = { onEvent(PlaybackUiEvent.SkipToNext) }
        )
        ControlButton(
            icon = Icons.Default.Repeat,
            contentDescription = "Repeat",
            isOn = uiState.isLooping,
            onClick = { onEvent(PlaybackUiEvent.ToggleLoopClicked) }
        )
    }
}

/** [isOn] is for buttons that stay on, like shuffle; null for ones that just do something. */
@Composable
private fun ControlButton(
    icon: ImageVector,
    contentDescription: String,
    isOn: Boolean? = null,
    onClick: () -> Unit
) {
    val tint = when (isOn) {
        null -> MaterialTheme.colorScheme.inversePrimary
        true -> MaterialTheme.colorScheme.primary
        false -> if (isSkinned) MaterialTheme.colorScheme.surfaceBright else MaterialTheme.colorScheme.outline
    }
    if (isSkinned) {
        SkinButton(onClick = onClick, modifier = Modifier.size(width = 52.dp, height = 48.dp), isOn = isOn == true) {
            Icon(tint = tint, imageVector = icon, contentDescription = contentDescription)
        }
    } else {
        IconButton(modifier = Modifier.size(32.dp), onClick = onClick) {
            Icon(tint = tint, imageVector = icon, contentDescription = contentDescription)
        }
    }
}

@Composable
private fun PlayPauseButton(isPlaying: Boolean, onClick: () -> Unit) {
    val icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow
    val contentDescription = if (isPlaying) "Pause" else "Play"
    if (isSkinned) {
        SkinButton(onClick = onClick, modifier = Modifier.size(width = 80.dp, height = 48.dp)) {
            if (LocalAppColorTheme.current.skin == Skin.Arcade && !isPlaying) {
                // Sized in dp, so larger text settings don't push it out of the button. Screen readers just hear "Play".
                val fontSize = with(LocalDensity.current) { 18.dp.toSp() }
                Text(
                    text = "PRESS\nSTART",
                    modifier = Modifier.clearAndSetSemantics { this.contentDescription = contentDescription },
                    style = TSLabelMediumWhite().copy(
                        fontSize = fontSize,
                        lineHeight = fontSize,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            } else {
                Icon(
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary,
                    imageVector = icon,
                    contentDescription = contentDescription
                )
            }
        }
        return
    }

    val buttonColor = MaterialTheme.colorScheme.onBackground
    IconButton(
        modifier = Modifier
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
            }
            .drawBehind {
                drawCircle(buttonColor)
            }
            .size(64.dp),
        onClick = onClick
    ) {
        Icon(
            modifier = Modifier
                .graphicsLayer {
                    blendMode = BlendMode.DstOut
                },
            tint = Color.Black,
            imageVector = icon,
            contentDescription = contentDescription,
        )
    }
}

package com.example.vvinamp.ui.main.player
import androidx.compose.ui.draw.clip
import com.example.vvinamp.ui.theme.Skin
import com.example.vvinamp.ui.theme.LocalAppColorTheme
import com.example.vvinamp.ui.theme.cornerShape
import com.example.vvinamp.ui.theme.isGloss
import com.example.vvinamp.ui.theme.TitleBarColors
import com.example.vvinamp.ui.theme.titleBar
import com.example.vvinamp.ui.theme.titleBarRidges
import vvinampapp.composeapp.generated.resources.*

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.vvinamp.ui.main.playback.PlaybackUiEvent
import com.example.vvinamp.ui.main.playback.PlaybackUiState
import com.example.vvinamp.ui.main.playback.PlayingFrom
import com.example.vvinamp.ui.theme.TSDisplayMediumWhite
import com.example.vvinamp.ui.theme.TSLabelMediumWhite
import com.example.vvinamp.util.orErrorNoText

@Composable
fun PlayerTopBar(
    onEvent: (PlaybackUiEvent) -> Unit,
    uiState: PlaybackUiState,
    onCollapse: () -> Unit,
    onOpenArtist: (String) -> Unit = {},
    onOpenSource: (PlayingFrom) -> Unit = {},
) = TitleBarColors {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // Skin '01's player is a window with a blue title bar.
            .then(if (isGloss) Modifier.clip(cornerShape(6.dp)).titleBar().padding(horizontal = 8.dp, vertical = 6.dp) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            modifier = Modifier
                .size(24.dp),
            onClick = onCollapse
        ) {
            Icon(
                tint = MaterialTheme.colorScheme.inversePrimary,
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Collapse",
            )
        }

        val playingFrom = uiState.playingFrom
        // Tapping opens where the song is playing from (playlist, album or artist), like Spotify.
        // Without a source the second line is the artist's name, so it opens the artist page.
        val artistId = uiState.currentTrack?.artistId
        val openTarget: (() -> Unit)? = when {
            playingFrom?.id != null -> { { onOpenSource(playingFrom) } }
            playingFrom == null && artistId != null -> { { onOpenArtist(artistId) } }
            else -> null
        }
        // Keeps a skin's ridges from running through the text.
        val titleModifier = if (LocalAppColorTheme.current.skin == Skin.Metal) {
            Modifier.background(MaterialTheme.colorScheme.background).padding(horizontal = 8.dp)
        } else Modifier
        Column(
            modifier = Modifier
                .weight(1f)
                .then(if (openTarget != null) Modifier.clickable(onClick = openTarget) else Modifier)
                .titleBarRidges(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (playingFrom != null) "PLAYING FROM ${playingFrom.label}" else "NOW PLAYING",
                modifier = titleModifier,
                style = TSLabelMediumWhite().copy(
                    fontSize = 12.sp
                )
            )

            Text(
                text = playingFrom?.name ?: uiState.currentTrack?.artistName.orErrorNoText(),
                modifier = titleModifier,
                style = TSDisplayMediumWhite().copy(
                    fontSize = 12.sp
                )
            )
        }

        // The options sheet would cover the embedded player, which YouTube's terms don't allow.
        if (uiState.youtubeEmbedId == null) {
            IconButton(
                modifier = Modifier
                    .size(24.dp),
                onClick = {
                    onEvent(PlaybackUiEvent.ToggleTrackOptionSheet(true))
                }
            ) {
                Icon(
                    tint = MaterialTheme.colorScheme.inversePrimary,
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "Detail",
                )
            }
        } else {
            Spacer(Modifier.size(24.dp))
        }
    }
}
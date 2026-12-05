package com.example.vvinamp.ui.navigationbar
import com.example.vvinamp.ui.theme.bevel
import com.example.vvinamp.ui.theme.displayText
import com.example.vvinamp.ui.theme.isSkinned
import vvinampapp.composeapp.generated.resources.*

import com.example.vvinamp.ui.theme.cornerShape
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import com.example.vvinamp.util.preview.previewSafePainter
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.rememberAsyncImagePainter
import com.example.domain.entity.song.TrackDomain
import com.example.domain.entity.song.trackDummy

import com.example.vvinamp.ui.theme.TSDisplayMediumWhite
import com.example.vvinamp.ui.theme.TSLabelMediumWhite
import com.example.vvinamp.ui.widget.playback.LevelBars
import com.example.vvinamp.util.ExtractDominantColorEffect
import com.example.vvinamp.util.SpotifyMarquee
//import com.example.vvinamp.util.SimpleMarqueeText
import com.example.vvinamp.util.preview.PreviewTheme

@Composable
fun PlaybackCurrentSongComponent(
    currentlyPlaying: TrackDomain,
    backgroundColor: Color,
    onClickPlay: () -> Unit = {},
    onClickTrack: (TrackDomain) -> Unit = {},
    isPlaying: Boolean = false,
    onClickAdd: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .fillMaxWidth()
            .background(
                color = backgroundColor,
                shape = cornerShape(4.dp)
            )
            .bevel(raised = false, shape = cornerShape(4.dp))
            .clickable {
                onClickTrack(currentlyPlaying)
            }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier
                .size(38.dp)
                .clip(cornerShape(4.dp)),
            painter = rememberAsyncImagePainter(
                model = currentlyPlaying.albumCoverUrl,
                placeholder = previewSafePainter(Res.drawable.bg_image),
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.width(8.dp))

        Row(
            // On a skin the song shows on a small version of the player's display.
            modifier = Modifier
                .weight(1f)
                .then(
                    if (isSkinned) {
                        Modifier
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            .bevel(raised = false)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    } else Modifier
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                SpotifyMarquee(
                    text = currentlyPlaying.title,
                    style = TSDisplayMediumWhite().copy(
                        fontSize = 13.sp,
                        color = displayText
                    ),
                    fadeEdges = !isSkinned
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = currentlyPlaying.artistName,
                    style = TSLabelMediumWhite().copy(
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.inversePrimary
                    )
                )
            }

            if (isSkinned) {
                Spacer(Modifier.width(8.dp))
                LevelBars(isPlaying = isPlaying, modifier = Modifier.size(width = 40.dp, height = 30.dp))
            }
        }

        Spacer(Modifier.width(8.dp))

        IconButton(
            onClick = onClickAdd,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = Icons.Filled.AddCircle,
                tint = MaterialTheme.colorScheme.inversePrimary,
                contentDescription = "Add to playlist",
            )
        }

        Spacer(Modifier.width(18.dp))

        IconButton(
            onClick = { onClickPlay() },
            modifier = Modifier.size(32.dp) // Standard IconButton size
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause
                    else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = MaterialTheme.colorScheme.inversePrimary,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(Modifier.width(18.dp))
    }
}

@Preview
@Composable
fun PlaybackCurrentSongComponentPreview() {
    PreviewTheme {
        PlaybackCurrentSongComponent(currentlyPlaying = trackDummy.first(), MaterialTheme.colorScheme.primary)
    }
}

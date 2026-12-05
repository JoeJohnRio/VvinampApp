package com.example.vvinamp.ui.home.album
import com.example.vvinamp.ui.theme.bevel
import com.example.vvinamp.util.showToast
import vvinampapp.composeapp.generated.resources.*

import com.example.vvinamp.ui.theme.roundShape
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
import androidx.compose.material.icons.filled.ArrowCircleDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.data.util.dateToYear
import com.example.domain.entity.album.AlbumDomain
import com.example.domain.entity.album.dummyAlbumDomain

import com.example.vvinamp.ui.home.artist.VerticalVideoFeedPreview
import com.example.vvinamp.ui.theme.TSDisplayMediumWhite
import com.example.vvinamp.util.orErrorNoText
import com.example.vvinamp.util.preview.PreviewTheme
import com.example.vvinamp.util.preview.previewSafePainter

@Composable
fun AlbumDetailComponent(
    data: AlbumDomain?,
    onShuffleClick: () -> Unit = {},
    onPlayClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onArtistClick: (String) -> Unit = {},
    isShuffle: Boolean = false
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
    ) {
        Spacer(Modifier.height(8.dp))
        val artistId = data?.artistId
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (artistId != null) Modifier.clickable { onArtistClick(artistId) } else Modifier),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = data?.artistImage,
                contentDescription = null,
                placeholder = previewSafePainter(Res.drawable.bg_image),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(20.dp)
                    .clip(roundShape())
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = data?.artistName.orErrorNoText(),
                style = TSDisplayMediumWhite().copy(
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.inversePrimary
                )
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Album ∙ ${data?.releaseDate?.dateToYear()}",
            style = TSDisplayMediumWhite().copy(
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
        )


        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VerticalVideoFeedPreview(imageUrl = data?.artistImage.orEmpty())

            Spacer(modifier = Modifier.width(24.dp))

            IconButton(onClick = onAddClick) {
                Icon(
                    imageVector = Icons.Filled.AddCircle,
                    contentDescription = "Add to playlist",
                    tint = MaterialTheme.colorScheme.outline,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            IconButton(onClick = { showToast("Coming soon") }) {
                Icon(
                    imageVector = Icons.Default.ArrowCircleDown,
                    contentDescription = "Download",
                    tint = MaterialTheme.colorScheme.outline,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            IconButton(onClick = onShareClick) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    tint = MaterialTheme.colorScheme.outline,
                )
            }

            Spacer(modifier = Modifier.weight(1f)) // Pushes play/shuffle to the right

            IconButton(onClick = onShuffleClick) {
                Icon(
                    imageVector = Icons.Default.Shuffle, // Use a shuffle drawable
                    contentDescription = "Shuffle",
                    // Coloured while the player's shuffle mode is on, like the playlist page.
                    tint = if (isShuffle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp)) // Pushes play/shuffle to the right

            FloatingActionButton(
                onClick = onPlayClick,
                shape = roundShape(),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(56.dp).bevel(shape = roundShape())
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Play",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Preview
@Composable
fun AlbumDetailComponentPreview() {
    PreviewTheme {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            AlbumDetailComponent(
                data = dummyAlbumDomain,
            )
        }
    }
}

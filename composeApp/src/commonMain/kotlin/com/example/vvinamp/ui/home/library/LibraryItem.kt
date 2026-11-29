package com.example.vvinamp.ui.home.library
import vvinampapp.composeapp.generated.resources.bg_image
import vvinampapp.composeapp.generated.resources.Res
import com.example.vvinamp.util.preview.previewSafePainter
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.example.domain.entity.artist.ArtistProfileDomain
import vvinampapp.composeapp.generated.resources.*

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.entity.playlist.PlaylistMinimal
import com.example.domain.entity.playlist.playlistMinimalDummy

import com.example.vvinamp.ui.home.library.widget.image.PlaylistCover
import com.example.vvinamp.ui.theme.TSDisplayMediumWhite
import com.example.vvinamp.util.PaddingSizeUtil
import com.example.vvinamp.util.preview.PreviewContainer

@Composable
fun LibraryItem(
    playlistMinimal: PlaylistMinimal,
    onEvent: (LibraryUiEvent) -> Unit = {}
) {
    Row(
        modifier = Modifier.clickable {
            onEvent(LibraryUiEvent.onPlaylistClicked(playlistMinimal.id))
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlaylistCover(
            coverImage = playlistMinimal.coverImage,
            covers = playlistMinimal.albumCovers,
            modifier = Modifier
                .size(PaddingSizeUtil.LibraryItemSize)
        )

        Spacer(Modifier.width(12.dp))

        Column() {
            Text(
                text = playlistMinimal.title,
                style = TSDisplayMediumWhite().copy(
                    fontSize = 15.sp
                )
            )
            Spacer(Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (true) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        tint = MaterialTheme.colorScheme.primary,
                        contentDescription = null,
                    )

                    Spacer(Modifier.width(4.dp))
                }

                Text(
                    text = "Playlist • ${playlistMinimal.username}",
                    style = TSDisplayMediumWhite().copy(
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.surfaceBright
                    )
                )
            }
        }
    }
}

// A followed artist in the Library: round photo, name, and "Artist", like Spotify's list.
@Composable
fun LibraryArtistItem(
    artist: ArtistProfileDomain,
    onClick: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(artist.id) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = artist.profileImage,
            contentDescription = null,
            placeholder = previewSafePainter(Res.drawable.bg_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(PaddingSizeUtil.LibraryItemSize)
                .clip(CircleShape)
        )

        Spacer(Modifier.width(12.dp))

        Column {
            Text(
                text = artist.name,
                style = TSDisplayMediumWhite().copy(fontSize = 15.sp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Artist",
                style = TSDisplayMediumWhite().copy(
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.surfaceBright
                )
            )
        }
    }
}

@Preview
@Composable
fun LibraryItemPreview() {
    PreviewContainer {
        Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            LibraryItem(playlistMinimalDummy)
        }
    }
}
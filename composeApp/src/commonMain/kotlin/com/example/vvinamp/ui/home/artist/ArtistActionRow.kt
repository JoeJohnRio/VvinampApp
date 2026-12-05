package com.example.vvinamp.ui.home.artist
import com.example.vvinamp.ui.theme.bevel
import com.example.vvinamp.ui.theme.cornerShape
import com.example.vvinamp.ui.theme.roundShape
import androidx.compose.material.icons.filled.Share
import com.example.vvinamp.util.share
import com.example.vvinamp.util.ShareTarget
import vvinampapp.composeapp.generated.resources.*

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import com.example.domain.entity.artist.ArtistProfileDomain
import com.example.domain.entity.artist.artistProfileDummy

import com.example.vvinamp.ui.theme.LocalAppColorTheme
import com.example.vvinamp.ui.theme.Skin
import com.example.vvinamp.ui.theme.TSDisplayMediumWhite
import com.example.vvinamp.ui.theme.displayText
import com.example.vvinamp.ui.widget.ButtonVariableOutlined
import com.example.vvinamp.util.addCommas
import com.example.vvinamp.util.toCompactLabel
import com.example.vvinamp.util.preview.PreviewTheme
import com.example.vvinamp.util.preview.previewSafePainter

@Composable
fun ArtistActionsRow(
    artistProfile: ArtistProfileDomain,
    isFollowing: Boolean,
    onFollowClick: () -> Unit,
    onPlayClick: () -> Unit,
    onShuffleClick: () -> Unit,
    modifier: Modifier = Modifier,
    isShuffle: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp
            )
            .padding(
                top = 16.dp,
            )
    ) {
        // The import script fills monthlyListeners with the all-time plays of the artist's songs.
        val plays = artistProfile.monthlyListeners
        val isArcade = LocalAppColorTheme.current.skin == Skin.Arcade
        if (isArcade) {
            // Like a score, with every digit.
            Text(
                modifier = Modifier.padding(top = 8.dp),
                text = plays.addCommas(),
                style = TSDisplayMediumWhite().copy(fontSize = 40.sp, color = displayText)
            )
        }
        Text(
            modifier = Modifier.padding(bottom = 8.dp, top = if (isArcade) 0.dp else 8.dp),
            text = if (isArcade) "total plays" else "${plays.toLong().toCompactLabel()} total plays",
            style = TSDisplayMediumWhite().copy(
                fontSize = 12.sp
            )
        )
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VerticalVideoFeedPreview(imageUrl = artistProfile.profileImage.orEmpty())

            Spacer(modifier = Modifier.width(24.dp))

            ButtonVariableOutlined(
                text = if (isFollowing) "Following" else "Follow",
                onClick = onFollowClick,
                buttonHeight = 30.dp,
                contentPadding = PaddingValues(horizontal = 12.dp),
                shape = cornerShape(4.dp),
                textStyle = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.inversePrimary,
                    fontWeight = FontWeight.Bold
                ),
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(onClick = { share(ShareTarget.Artist(artistProfile.id, artistProfile.name)) }) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    tint = MaterialTheme.colorScheme.outline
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

@Composable
fun VerticalVideoFeedPreview(imageUrl: String) {
    Box(
        modifier = Modifier
            .height(40.dp)
            .width(32.dp)
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = cornerShape(8.dp)
            )
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            placeholder = previewSafePainter(Res.drawable.bg_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(
                    shape = cornerShape(8.dp)
                )
        )
    }
}

@Preview
@Composable
fun ArtistActionsRowPreview() {
    val michaelJacksonProfile = artistProfileDummy

    PreviewTheme {
        Column(
            modifier = Modifier.fillMaxSize(),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ArtistActionsRow(
                artistProfile = michaelJacksonProfile,
                isFollowing = false,
                onFollowClick = { /* Handle follow click */ },
                onPlayClick = { /* Handle play click */ },
                onShuffleClick = { /* Handle shuffle click */ }
            )
        }
    }
}
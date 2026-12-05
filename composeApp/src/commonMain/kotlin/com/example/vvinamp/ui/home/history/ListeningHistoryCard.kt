package com.example.vvinamp.ui.home.history

import com.example.vvinamp.ui.theme.bevel
import com.example.vvinamp.ui.theme.cornerShape
import com.example.vvinamp.ui.theme.isSkinned
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.example.domain.entity.ListeningHistoryDomain
import com.example.vvinamp.ui.home.HomeUiEvent
import com.example.vvinamp.ui.home.HomeViewModel
import com.example.vvinamp.ui.home.artist.ArtistEvent
import com.example.vvinamp.ui.home.library.widget.image.PlaylistCover
import com.example.vvinamp.ui.theme.TSBodyMediumWhite
import com.example.vvinamp.ui.widget.ImageSize
import com.example.vvinamp.util.PaddingSizeUtil

@Composable
fun ListeningHistoryCard(
    history: ListeningHistoryDomain,
    modifier: Modifier = Modifier,
    /** The song in the player. Only skins show it. */
    isCurrent: Boolean = false,
    onEvent: (HomeUiEvent) -> Unit
) {
    val isHighlighted = isCurrent && isSkinned
    Card(
        modifier = modifier.bevel(raised = false, shape = cornerShape(4.dp)).clickable {
            onEvent(HomeUiEvent.OnHistoryClicked(history))
        },
        shape = cornerShape(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlaylistCover(
                coverImage = "",
                covers = history.contentImage,
                modifier = Modifier
                    .size(PaddingSizeUtil.ListeningHistoryPhotoSize)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = history.contentName,
                    style = TSBodyMediumWhite().copy(
                        fontSize = 11.sp,
                        color = if (isHighlighted) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.inversePrimary
                    ),
                    // Two lines keeps every tile the cover's height, so a long title can't stretch its row.
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (history.progress > 0 && history.progress < 100) {
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = history.progress / 100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(cornerShape(2.dp)),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
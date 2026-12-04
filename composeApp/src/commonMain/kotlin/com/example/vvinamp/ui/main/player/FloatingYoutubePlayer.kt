package com.example.vvinamp.ui.main.player

import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.example.vvinamp.ui.main.playback.PlaybackUiEvent
import com.example.vvinamp.ui.main.playback.PlaybackUiState
import kotlin.math.roundToInt

// YouTube's minimum player size.
private val TileSize = 200.dp
private val TileMargin = 12.dp

private var openSheets by mutableIntStateOf(0)

/** Call next to a bottom sheet or dialog: the tile moves to the top while it's open. On web the video draws over everything. */
@Composable
fun KeepYoutubeTileClear() {
    DisposableEffect(Unit) {
        openSheets++
        onDispose { openSheets-- }
    }
}

/**
 * The one YouTube player. It sits over the cover while the player sheet is open and shrinks to a tile in the
 * corner as the sheet closes. It's outside the sheet so that closing it doesn't stop the song.
 */
@Composable
fun FloatingYoutubePlayer(
    videoId: String,
    uiState: PlaybackUiState,
    onEvent: (PlaybackUiEvent) -> Unit,
    sheetState: AnchoredDraggableState<BottomSheetState>,
    /** The cover's place in the sheet, in root coordinates. */
    cover: () -> Rect,
    /** Height of the mini player and bottom bar, which the tile sits above. */
    bottomBarHeight: () -> Int,
) {
    val topInset = WindowInsets.statusBars.getTop(LocalDensity.current)
    Box(Modifier.fillMaxSize()) {
        key(uiState.embedSession) {
            Box(
                Modifier
                    .layout { measurable, constraints ->
                        val tile = TileSize.toPx()
                        val margin = TileMargin.toPx()
                        val corner = Rect(
                            Offset(
                                constraints.maxWidth - tile - margin,
                                if (openSheets > 0) margin + topInset else constraints.maxHeight - bottomBarHeight() - tile - margin
                            ),
                            Size(tile, tile)
                        )
                        val closedOffset = sheetState.anchors.positionOf(BottomSheetState.COLLAPSED)
                        val closed = (sheetState.offset / closedOffset).let { if (it.isNaN()) 1f else it.coerceIn(0f, 1f) }
                        val bounds = lerp(cover(), corner, closed)

                        val placeable = measurable.measure(
                            Constraints.fixed(bounds.width.roundToInt(), bounds.height.roundToInt())
                        )
                        layout(constraints.maxWidth, constraints.maxHeight) {
                            val parent = coordinates?.positionInRoot() ?: Offset.Zero
                            placeable.place((bounds.topLeft - parent * (1f - closed)).round())
                        }
                    }
            ) {
                YoutubeEmbed(
                    videoId = videoId,
                    isPaused = uiState.isEmbedPaused,
                    command = uiState.embedCommand,
                    onPlayingChange = { onEvent(PlaybackUiEvent.OnEmbedPlayingChanged(it)) },
                    onEnded = { onEvent(PlaybackUiEvent.OnEmbedEnded) },
                    onError = { onEvent(PlaybackUiEvent.OnEmbedError(it)) },
                    modifier = Modifier.fillMaxSize(),
                    startSeconds = uiState.embedPositionSeconds,
                    onPosition = { onEvent(PlaybackUiEvent.OnEmbedPosition(it)) }
                )
            }
        }
    }
}

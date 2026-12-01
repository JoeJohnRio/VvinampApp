package com.example.vvinamp.ui.home.album

import com.example.domain.entity.search.SearchItemDomain
import com.example.vvinamp.ui.main.player.AddToPlaylistViewModel
import com.example.domain.entity.song.TrackDomain
import com.example.vvinamp.util.ShareTarget
import com.example.vvinamp.util.share
import com.example.vvinamp.ui.main.playback.PlayingFrom
import com.example.vvinamp.ui.theme.orThemeBackground
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import org.koin.compose.koinInject
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.entity.album.SimplifiedTrackDomain
import com.example.vvinamp.navigation.router.BottomNavRouter
import com.example.vvinamp.ui.home.artist.AnimatedTopNavigation
import com.example.vvinamp.ui.main.ScreenWrapper
import com.example.domain.entity.enum.PlaybackContextType
import com.example.vvinamp.ui.main.playback.PlaybackUiEvent
import com.example.vvinamp.ui.main.playback.PlaybackUiState
import com.example.vvinamp.ui.main.playback.PlaybackViewModel
import com.example.vvinamp.util.ExtractDominantColorEffect
import com.example.vvinamp.util.PaddingSizeUtil
import com.example.vvinamp.util.orErrorNoText

@Composable
fun AlbumScreen(
    albumId: String,
    bottomNavRouter: BottomNavRouter,
    viewModel: AlbumViewModel = koinViewModel(),
    playbackViewModel: PlaybackViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackUiState by playbackViewModel.uiState.collectAsStateWithLifecycle(PlaybackUiState())

    LaunchedEffect(Unit) {
        viewModel.getAlbum(albumId)
    }

    ScreenWrapper(
        isLoading = uiState.isLoading,
        error = uiState.error,
        content = {
            AlbumContent(
                uiState = uiState,
                playbackUiState = playbackUiState,
                bottomNavRouter = bottomNavRouter,
                viewModel = viewModel,
                onSongClick = { track ->
                    // The backend has no album context, so the album's songs go in as an explicit queue.
                    playbackViewModel.onEvent(
                        PlaybackUiEvent.PlayContext(
                            contextType = PlaybackContextType.SEARCH_RESULTS,
                            trackIds = uiState.tracks.map { it.id },
                            offsetTrackId = track.id,
                            playingFrom = uiState.album?.let { PlayingFrom(PlayingFrom.ALBUM, it.title, it.id) }
                        )
                    )
                },
                // No start song: the backend picks the first, or a random one when shuffle is on.
                onPlayClick = {
                    if (uiState.tracks.isEmpty()) return@AlbumContent
                    playbackViewModel.onEvent(
                        PlaybackUiEvent.PlayContext(
                            contextType = PlaybackContextType.SEARCH_RESULTS,
                            trackIds = uiState.tracks.map { it.id },
                            offsetTrackId = "",
                            playingFrom = uiState.album?.let { PlayingFrom(PlayingFrom.ALBUM, it.title, it.id) }
                        )
                    )
                },
                onShuffleClick = { playbackViewModel.onEvent(PlaybackUiEvent.ToggleShuffleClicked) },
                // Opens the same options sheet as the player's ⋮, for this song.
                onSongMoreClick = { song ->
                    val album = uiState.album
                    val track = TrackDomain(
                        id = song.id,
                        artistName = song.artistName,
                        albumCoverUrl = song.albumCover.ifBlank { album?.coverArt.orEmpty() },
                        title = song.title,
                        duration = song.duration,
                        streamCount = 0,
                        explicit = false,
                        releaseDate = album?.releaseDate.orEmpty(),
                        albumId = album?.id
                    )
                    playbackViewModel.onEvent(PlaybackUiEvent.ToggleTrackOptionSheet(isShow = true, track = track))
                },
            )
        }
    )
}

@Composable
fun AlbumContent(
    uiState: AlbumUiState,
    bottomNavRouter: BottomNavRouter,
    viewModel: AlbumViewModel,
    onSongClick: (SimplifiedTrackDomain) -> Unit,
    playbackUiState: PlaybackUiState = PlaybackUiState(),
    onSongMoreClick: (SimplifiedTrackDomain) -> Unit = {},
    addToPlaylistViewModel: AddToPlaylistViewModel = koinInject(),
    onPlayClick: () -> Unit = {},
    onShuffleClick: () -> Unit = {}
) {
    val scrollState = rememberLazyListState()
    val headerHeightPx = with(LocalDensity.current) { 400.dp.toPx() }
    val topBarStartPx = with(LocalDensity.current) { 255.dp.toPx() }
    val topBarEndPx = with(LocalDensity.current) { 265.dp.toPx() }
    val topBarNameStartPx = with(LocalDensity.current) { 265.dp.toPx() }
    val topBarNameEndPx = with(LocalDensity.current) { 270.dp.toPx() }

    val topBarRange = remember { topBarEndPx - topBarStartPx }
    val topBarNameRange = remember { topBarNameEndPx - topBarNameStartPx }

    data class ScrollProgress(
        val topBarProgress: Float,
        val topBarNameProgress: Float,
        val collapseFraction: Float
    )

    val scrollProgress by remember {
        derivedStateOf {
            val isScrolledPastFirst = scrollState.firstVisibleItemIndex > 0

            if (isScrolledPastFirst) {
                ScrollProgress(1f, 1f, 1f)
            } else {
                val currentScroll = scrollState.firstVisibleItemScrollOffset.toFloat()

                ScrollProgress(
                    topBarProgress = ((currentScroll - topBarStartPx) / topBarRange).coerceIn(
                        0f,
                        1f
                    ),
                    topBarNameProgress = ((currentScroll - topBarNameStartPx) / topBarNameRange).coerceIn(
                        0f,
                        1f
                    ),
                    collapseFraction = (currentScroll / headerHeightPx).coerceIn(0f, 1f)
                )
            }
        }
    }

    ExtractDominantColorEffect(
        imageUrl = uiState.album?.coverArt,
        onColorExtracted = { color ->
            viewModel.updateDominantColor(color)
        }
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            AlbumHeroImage(
                innerPadding = innerPadding,
                albumDomain = uiState.album,
                artistNameProgress = scrollProgress.topBarProgress,
                collapseFraction = scrollProgress.collapseFraction,
                modifier = Modifier
                    .height(innerPadding.calculateTopPadding() + PaddingSizeUtil.AlbumHeroSize)
                    .graphicsLayer {
                        val offset = if (scrollState.firstVisibleItemIndex == 0) {
                            -scrollState.firstVisibleItemScrollOffset.toFloat()
                        } else {
                            -headerHeightPx
                        }
                        translationY = offset
                    }
                    .background(Brush.verticalGradient(
                        0f to uiState.dominantColor.orThemeBackground(),
                        1f to MaterialTheme.colorScheme.background
                    )),
            )

            LazyColumn(
                state = scrollState,
                modifier = Modifier
                    .fillMaxSize()
            ) {
                item {
                    Spacer(Modifier.height(innerPadding.calculateTopPadding() + PaddingSizeUtil.AlbumHeroSize))
                }

                item {
                    AlbumDetailComponent(
                        data = uiState.album,
                        onShareClick = {
                            uiState.album?.let { share(ShareTarget.Album(it.id, it.title, it.artistName)) }
                        },
                        onArtistClick = { bottomNavRouter.navigateToArtistPage(it) },
                        onPlayClick = onPlayClick,
                        onShuffleClick = onShuffleClick,
                        isShuffle = playbackUiState.isShuffle,
                        // Adds every song on the album to the playlist picked next.
                        onAddClick = {
                            uiState.album?.let {
                                addToPlaylistViewModel.openAlbum(SearchItemDomain.AlbumSearch(it.id, it.title, it.coverArt, it.artistName))
                            }
                        }
                    )
                }

                item {
                    AlbumSongsComponent(
                        uiState,
                        onSongClick,
                        playbackUiState = playbackUiState,
                        onSongMoreClick = onSongMoreClick
                    )
                }

                // Room for the mini player and bottom bar, so the last song can scroll above them.
                item {
                    Spacer(Modifier.height(100.dp + innerPadding.calculateBottomPadding()).fillMaxWidth())
                }
            }


            AnimatedTopNavigation(
                innerPadding = innerPadding,
                title = uiState.album?.title.orErrorNoText(),
                topBarAlpha = scrollProgress.topBarProgress,
                topBarNameAlpha = scrollProgress.topBarNameProgress,
                topBarColor = uiState.dominantColor.orThemeBackground(),
                onBackClick = {
                    bottomNavRouter.navigateBack()
                }
            )
        }
    }
}
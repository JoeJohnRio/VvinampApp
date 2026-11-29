package com.example.vvinamp.ui.home.library

import org.koin.compose.koinInject
import com.example.vvinamp.ui.home.artist.FollowViewModel
import com.example.domain.entity.playlist.LibraryCategory
import com.example.domain.entity.artist.ArtistProfileDomain
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.domain.entity.playlist.PlaylistMinimal
import com.example.domain.entity.playlist.playlistMinimalListDummy
import com.example.vvinamp.navigation.router.BottomNavRouter
import com.example.vvinamp.ui.main.ScreenWrapper
import com.example.vvinamp.ui.theme.TSBodyMediumWhite
import com.example.vvinamp.ui.theme.TSDisplayMediumWhite
import com.example.vvinamp.ui.widget.ButtonVariableOutlined
import com.example.vvinamp.util.preview.PreviewTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LibraryScreen(
    bottomNavRouter: BottomNavRouter,
    viewModel: LibraryViewModel = koinViewModel(),
    followViewModel: FollowViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()
    val pagingItems = viewModel.myPlaylists.collectAsLazyPagingItems()
    val followedArtists by followViewModel.followedArtists.collectAsState()

    // Reloaded each time Artists is picked, so artists followed elsewhere show up.
    LaunchedEffect(uiState.libraryCategory) {
        if (uiState.libraryCategory == LibraryCategory.ARTIST) followViewModel.loadFollowedArtists()
    }

    // The view model outlives this screen, so reload when coming back from creating or deleting a playlist.
    LaunchedEffect(Unit) {
        pagingItems.refresh()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is LibraryEvent.NavigateToPlaylistDetail -> {
                    bottomNavRouter.navigateToPlaylistDetail(event.playlistId)
                }
                LibraryEvent.NavigateToCreatePlaylist -> {
                    bottomNavRouter.navigateToCreatePlaylist()
                }
                LibraryEvent.NavigateToSearchResult -> {
                    bottomNavRouter.navigateToSearch()
                }
            }
        }
    }

    ScreenWrapper(
        isLoading = uiState.isLoading,
        error = uiState.error,
        content = {
            LibraryContent(
                uiState = uiState,
                pagingItems = pagingItems,
                onEvent = {
                    viewModel.onEvent(it)
                },
                followedArtists = followedArtists,
                onArtistClick = { bottomNavRouter.navigateToArtistPage(it) }
            )

            if (uiState.isSortSheetVisible) {
                SortBottomSheet(
                    currentSort = uiState.currentSort,
                    onSortSelected = { selectedSort ->
                        viewModel.updateSort(selectedSort)
                    },
                    onDismiss = { viewModel.hideSortSheet() }
                )
            }

            if (uiState.isCreatePlaylistOptionSheetVisible) {
                CreatePlaylistBottomSheet(
                    onEvent = { viewModel.onEvent(it) },
                    onDismiss = { viewModel.hideCreatePlaylistSheet() }
                )
            }
        }
    )
}

@Composable
fun LibraryContent(
    uiState: LibraryUiState,
    pagingItems: LazyPagingItems<PlaylistMinimal>,
    onEvent: (LibraryUiEvent) -> Unit,
    followedArtists: List<ArtistProfileDomain>? = null,
    onArtistClick: (String) -> Unit = {}
) {
    Scaffold(
        topBar = {
            LibraryTopBar(onEvent = onEvent, selected = uiState.libraryCategory)
        }
    ) { contentPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (uiState.isLibraryViewModeGrid) 3 else 1),
            state = rememberLazyGridState(),
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(contentPadding),
            // Same bottom room as Home, so the last playlist clears the mini player and the tab bar.
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                LibrarySortBar(
                    onEvent = onEvent,
                    sortBy = uiState.currentSort.label,
                    isLibraryViewModeGrid = uiState.isLibraryViewModeGrid
                )
            }

            // shortcut: only Artists has its own list; the other filters still show every playlist.
            if (uiState.libraryCategory == LibraryCategory.ARTIST) {
                followedArtistItems(followedArtists, onArtistClick, onEvent)
            } else {
                items(
                    count = pagingItems.itemCount,
                    key = pagingItems.itemKey { it.id }
                ) { index ->
                    val playlist = pagingItems[index]
                    if (playlist != null) {
                        if (uiState.isLibraryViewModeGrid) {
                            LibraryGridItem(playlist, onEvent)
                        } else {
                            LibraryItem(playlist, onEvent)
                        }
                    }
                }

                val refresh = pagingItems.loadState.refresh
                item(span = { GridItemSpan(maxLineSpan) }) {
                    when {
                        refresh is LoadState.Loading && pagingItems.itemCount == 0 -> LibraryLoading()

                        refresh is LoadState.Error -> LibraryMessage(
                            title = "Couldn't load your playlists",
                            body = "Check your connection and try again.",
                            buttonText = "Retry",
                            onClick = { pagingItems.retry() }
                        )

                        refresh is LoadState.NotLoading && pagingItems.itemCount == 0 -> LibraryMessage(
                            title = "No playlists yet",
                            body = "Create one, then add songs from Search or the recommendations.",
                            buttonText = "Create playlist",
                            onClick = { onEvent(LibraryUiEvent.onCreateNewPlaylistClicked) }
                        )

                        else -> Unit
                    }
                }
            }
        }
    }
}

// The artists the user follows, or a loading spinner or a hint while there are none.
private fun LazyGridScope.followedArtistItems(
    artists: List<ArtistProfileDomain>?,
    onArtistClick: (String) -> Unit,
    onEvent: (LibraryUiEvent) -> Unit
) {
    when {
        artists == null -> item(span = { GridItemSpan(maxLineSpan) }) { LibraryLoading() }
        artists.isEmpty() -> item(span = { GridItemSpan(maxLineSpan) }) {
            LibraryMessage(
                title = "No artists yet",
                body = "Follow an artist from their page or the player, and they'll show up here.",
                buttonText = "Search",
                onClick = { onEvent(LibraryUiEvent.onSearchClicked) }
            )
        }
        // Always a list, even in grid view: one artist per row.
        else -> items(count = artists.size, key = { "artist_${artists[it].id}" }, span = { GridItemSpan(maxLineSpan) }) {
            LibraryArtistItem(artists[it], onArtistClick)
        }
    }
}

@Composable
private fun LibraryLoading() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun LibraryMessage(
    title: String,
    body: String,
    buttonText: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = TSDisplayMediumWhite().copy(fontSize = 18.sp),
            textAlign = TextAlign.Center
        )
        Text(
            text = body,
            style = TSBodyMediumWhite().copy(color = MaterialTheme.colorScheme.outline),
            textAlign = TextAlign.Center
        )
        ButtonVariableOutlined(
            text = buttonText,
            modifier = Modifier.padding(top = 4.dp),
            onClick = onClick
        )
    }
}

@Preview
@Composable
fun LibraryScreenPreview() {
    val fakeFlow = remember { MutableStateFlow(PagingData.from(playlistMinimalListDummy)) }
    val pagingItems = fakeFlow.collectAsLazyPagingItems()

    PreviewTheme {
        LibraryContent(
            uiState = LibraryUiState(),
            pagingItems = pagingItems,
            onEvent = {}
        )
    }
}

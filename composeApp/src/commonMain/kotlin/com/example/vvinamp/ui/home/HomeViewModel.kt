package com.example.vvinamp.ui.home

import androidx.lifecycle.viewModelScope
import com.example.data.repository.auth.AuthStore
import com.example.domain.entity.ListeningHistoryDomain
import com.example.domain.entity.enum.ContentTypeDomain
import com.example.domain.entity.song.dummyRecommendedTracks
import com.example.domain.usecase.AuthUseCases
import com.example.domain.usecase.GetRecommendedTracksUseCase
import com.example.domain.usecase.HistoryUseCase
import com.example.domain.usecase.PlaylistUseCase
import com.example.domain.util.NetworkMonitor
import com.example.vvinamp.base.BaseViewModel
import com.example.vvinamp.ui.theme.ThemeSettings
import com.example.vvinamp.util.singleSharedFlowJoel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    val networkMonitor: NetworkMonitor,
    val historyUseCase: HistoryUseCase,
    private val authUseCases: AuthUseCases,
    private val authStore: AuthStore,
    private val themeSettings: ThemeSettings,
    private val getRecommendedTracksUseCase: GetRecommendedTracksUseCase? = null,
    private val playlistUseCase: PlaylistUseCase? = null
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(showThemeRow = !themeSettings.isHomeRowClosed))
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<HomeEvent>()
    val events = _events.asSharedFlow()

    private val _refreshListState: MutableSharedFlow<Unit> = singleSharedFlowJoel()
    val refreshListState = _refreshListState.asSharedFlow()

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.OnHistoryClicked -> {
                viewModelScope.launch {
                    when(event.history.contentTypeDomain) {
                        ContentTypeDomain.TRACK -> {
                            _events.emit(HomeEvent.PlayTrack(event.history))
                        }
                        ContentTypeDomain.PLAYLIST -> {
                            _events.emit(HomeEvent.NavigateToPlaylistScreen(event.history))
                        }
                        ContentTypeDomain.ALBUM -> {
                            _events.emit(HomeEvent.NavigateToAlbumScreen(event.history))
                        }
                        ContentTypeDomain.ARTIST -> {
                            _events.emit(HomeEvent.NavigateToArtistScreen(event.history))
                        }
                        else -> {}
                    }
                }
            }

            is HomeUiEvent.OnRecommendedTrackClicked -> {
                viewModelScope.launch {
                    _events.emit(HomeEvent.PlayRecommendedTrack(event.track))
                }
            }

            is HomeUiEvent.OnPlaylistClicked -> {
                viewModelScope.launch {
                    _events.emit(HomeEvent.NavigateToPlaylistDetail(event.playlistId))
                }
            }

            is HomeUiEvent.OnThemeSelected -> themeSettings.select(event.theme)

            HomeUiEvent.OnThemeRowClosed -> {
                themeSettings.closeHomeRow()
                _uiState.update { it.copy(showThemeRow = false) }
            }

            HomeUiEvent.OnSettingsClicked -> {
                viewModelScope.launch {
                    _events.emit(HomeEvent.NavigateToSettingsScreen)
                }
            }

            HomeUiEvent.OnSearchClicked -> {
                viewModelScope.launch {
                    _events.emit(HomeEvent.NavigateToSearchResultScreen)
                }
            }
        }
    }

    init {
        observeNetworkStatus()
        observeDeletedPlaylists()
        fetchUserDetailsIfNeeded()
    }

    private fun observeDeletedPlaylists() {
        playlistUseCase?.deletePlaylistUseCase?.deletedIds
            ?.onEach { deleted ->
                _uiState.update { it.copy(listHistory = it.listHistory.withoutDeletedPlaylists(deleted)) }
            }
            ?.launchIn(viewModelScope)
    }

    private fun fetchUserDetailsIfNeeded() {
        viewModelScope.launch {
            val session = authStore.getSession().first()
            val username = session?.username
            val email = session?.email
            if (username != null) {
                _uiState.update { it.copy(username = username) }
            } else if (email != null) {
                _uiState.update { it.copy(username = email.substringBefore("@")) }
            }

            // If we have tokens but no user ID/name, fetch details
            if (session?.accessToken != null && session.userId == null) {
                authUseCases.getCurrentUserDetail().onSuccess { userDetails ->
                    authStore.saveUser(
                        userId = userDetails.id,
                        username = userDetails.username,
                        email = userDetails.email,
                        profilePicture = userDetails.profilePicture
                    )
                    _uiState.update { it.copy(username = userDetails.username) }
                }
            }
        }
    }

    private fun observeNetworkStatus() {
        networkMonitor.networkState
            .onEach { if (it.shouldRefresh) onRefresh() }
            .launchIn(viewModelScope)
    }

    private var recommendedRequested = false

    /**
     * Called each time Home appears. Recently Played refreshes, because something may have just been played.
     * Recommendations load once: the server picks a new random set on every request, so refetching would
     * swap the songs each time Home is shown.
     */
    fun onHomeShown() {
        getListeningHistory()
        if (!recommendedRequested) getRecommendedTracks()
    }

    fun loadHomeData() {
        getListeningHistory()
        getRecommendedTracks()
    }

    fun getListeningHistory() {
        viewModelScope.launch {
            val result = historyUseCase.getListRecentHistoryUseCase.invoke()

            result.onSuccess { data ->
                val deleted = playlistUseCase?.deletePlaylistUseCase?.deletedIds?.value.orEmpty()
                _uiState.update {
                    it.copy(
                        isHistoryLoading = false,
                        listHistory = data.withoutDeletedPlaylists(deleted),
                        error = null
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isHistoryLoading = false,
                        // A failed refresh keeps the list already on screen; only a failed first load is an error.
                        error = if (it.listHistory.isEmpty()) it.error ?: "Failed to get history data" else it.error,
                    )
                }
            }
        }
    }

    fun getRecommendedTracks() {
        recommendedRequested = true
        viewModelScope.launch {
            val result = getRecommendedTracksUseCase?.invoke()
            result?.onSuccess { tracks ->
                if (tracks.isNotEmpty()) {
                    _uiState.update { it.copy(recommendedTracks = tracks, isRecommendedLoading = false) }
                } else {
                    _uiState.update { it.copy(recommendedTracks = dummyRecommendedTracks, isRecommendedLoading = false) }
                }
            }?.onFailure {
                _uiState.update {
                    if (it.recommendedTracks.isEmpty()) {
                        it.copy(recommendedTracks = dummyRecommendedTracks, isRecommendedLoading = false)
                    } else {
                        it.copy(isRecommendedLoading = false)
                    }
                }
            } ?: run {
                _uiState.update {
                    if (it.recommendedTracks.isEmpty()) {
                        it.copy(recommendedTracks = dummyRecommendedTracks, isRecommendedLoading = false)
                    } else {
                        it.copy(isRecommendedLoading = false)
                    }
                }
            }
        }
    }

    fun onRefresh() = launch {
        loadHomeData()
        _refreshListState.emit(Unit)
    }
}

private fun List<ListeningHistoryDomain>.withoutDeletedPlaylists(deletedIds: Set<String>): List<ListeningHistoryDomain> =
    if (deletedIds.isEmpty()) this else filterNot { it.contentTypeDomain == ContentTypeDomain.PLAYLIST && it.contentId in deletedIds }

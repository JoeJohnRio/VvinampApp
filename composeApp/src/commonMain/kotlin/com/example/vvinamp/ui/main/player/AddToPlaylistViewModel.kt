package com.example.vvinamp.ui.main.player

import com.example.domain.entity.search.SearchItemDomain
import com.example.domain.usecase.AlbumUseCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.domain.entity.playlist.PlaylistMinimal
import com.example.domain.entity.song.TrackDomain
import com.example.domain.usecase.PlaylistUseCase
import com.example.domain.usecase.excludingDeleted
import com.example.vvinamp.util.isDuplicateTrackError
import com.example.vvinamp.util.showToast
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Adds a song, or every song on an album, to one of the user's playlists. */
class AddToPlaylistViewModel(
    private val useCase: PlaylistUseCase,
    private val albumUseCase: AlbumUseCase
) : ViewModel() {

    private val _track = MutableStateFlow<TrackDomain?>(null)
    /** The song the playlist picker is open for, or null when it's closed. */
    val track = _track.asStateFlow()

    private val _isAdding = MutableStateFlow(false)
    val isAdding = _isAdding.asStateFlow()

    private val session = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val myPlaylists: Flow<PagingData<PlaylistMinimal>> = session
        .flatMapLatest { useCase.getMyPlaylistUseCase.invoke() }
        .cachedIn(viewModelScope)
        .excludingDeleted(useCase.deletePlaylistUseCase.deletedIds)

    private val _album = MutableStateFlow<SearchItemDomain.AlbumSearch?>(null)
    /** The album the playlist picker is open for; picking a playlist adds all its songs. */
    val album = _album.asStateFlow()

    fun open(track: TrackDomain) {
        _track.value = track
    }

    fun openAlbum(album: SearchItemDomain.AlbumSearch) {
        _album.value = album
    }

    fun dismiss() {
        _track.value = null
        _album.value = null
    }

    /** Closes the sheet and drops cached playlists from the previous account on logout. */
    fun clear() {
        dismiss()
        session.update { it + 1 }
    }

    fun add(playlistId: String, playlistTitle: String) {
        _album.value?.let { addAlbum(it, playlistId, playlistTitle); return }
        val track = _track.value ?: return
        if (_isAdding.value) return

        viewModelScope.launch {
            _isAdding.value = true
            // A YouTube search result that was never saved has its YouTube ID here instead of a song ID.
            val result = if (isValidYoutubeId(track.id)) {
                useCase.addYoutubeTrackToPlaylistUseCase.invoke(
                    playlistId = playlistId,
                    youtubeId = track.id,
                    title = track.title,
                    artistName = track.artistName,
                    thumbnailUrl = track.albumCoverUrl,
                    duration = track.duration
                )
            } else {
                useCase.addSongToPlaylistUseCase.invoke(playlistId = playlistId, trackId = track.id)
            }
            _isAdding.value = false

            val alreadyThere = result.exceptionOrNull()?.isDuplicateTrackError() == true
            if (result.isSuccess || alreadyThere) _track.value = null
            when {
                result.isSuccess -> showToast("Added to $playlistTitle")
                alreadyThere -> showToast("Already in $playlistTitle")
                else -> showToast("Couldn't add: ${result.exceptionOrNull()?.message ?: "try again"}")
            }
        }
    }

    // shortcut: one request per song, since the backend adds a single song at a time. Albums here are short.
    private fun addAlbum(album: SearchItemDomain.AlbumSearch, playlistId: String, playlistTitle: String) {
        if (_isAdding.value) return
        viewModelScope.launch {
            _isAdding.value = true
            val songs = albumUseCase.getAlbum(album.id).getOrNull()?.tracks
            if (songs == null) {
                _isAdding.value = false
                showToast("Couldn't load the album's songs")
                return@launch
            }
            var added = 0
            var alreadyThere = 0
            for (song in songs) {
                val result = useCase.addSongToPlaylistUseCase.invoke(playlistId = playlistId, trackId = song.id)
                when {
                    result.isSuccess -> added++
                    result.exceptionOrNull()?.isDuplicateTrackError() == true -> alreadyThere++
                }
            }
            _isAdding.value = false
            _album.value = null
            val failed = songs.size - added - alreadyThere
            showToast(
                when {
                    failed > 0 -> "Added $added of ${songs.size} songs to $playlistTitle"
                    added == 0 -> "Already in $playlistTitle"
                    added == 1 -> "Added 1 song to $playlistTitle"
                    else -> "Added $added songs to $playlistTitle"
                }
            )
        }
    }
}

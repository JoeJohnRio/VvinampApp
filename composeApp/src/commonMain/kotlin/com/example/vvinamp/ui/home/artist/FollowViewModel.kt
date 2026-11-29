package com.example.vvinamp.ui.home.artist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.entity.artist.ArtistProfileDomain
import com.example.domain.usecase.ArtistUseCase
import com.example.vvinamp.util.showToast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Who the user follows, shared by the artist page, the player's artist card and the Library, so
 * following in one place shows everywhere. One instance app-wide, like the player's view model.
 */
class FollowViewModel(
    private val artistUseCase: ArtistUseCase,
    // A parameter so tests can see the messages without the app's toast setup.
    private val showMessage: (String) -> Unit = ::showToast
) : ViewModel() {

    private val _following = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    /** Artist id to whether the user follows them; an artist not in the map isn't known yet. */
    val following = _following.asStateFlow()

    private val _followedArtists = MutableStateFlow<List<ArtistProfileDomain>?>(null)
    /** The artists the user follows, most recently followed first; null until loaded. */
    val followedArtists = _followedArtists.asStateFlow()

    private val saving = mutableSetOf<String>()

    /** From data that already says whether the user follows the artist, such as the artist page. */
    fun setKnown(artistId: String, isFollowed: Boolean) {
        if (artistId !in saving) _following.update { it + (artistId to isFollowed) }
    }

    /** Asks the backend; used where nothing else has loaded the artist, such as the player's card. */
    fun load(artistId: String) {
        viewModelScope.launch {
            artistUseCase.follows.isFollowing(artistId).onSuccess { setKnown(artistId, it) }
        }
    }

    /** Switches straight away and saves in the background; switches back if saving fails. */
    fun toggle(artistId: String) {
        if (!saving.add(artistId)) return
        val follow = _following.value[artistId] != true
        _following.update { it + (artistId to follow) }
        viewModelScope.launch {
            artistUseCase.follows.setFollowing(artistId, follow)
                .onSuccess { loadFollowedArtists() }
                .onFailure {
                    _following.update { it + (artistId to !follow) }
                    showMessage(if (follow) "Couldn't follow, try again" else "Couldn't unfollow, try again")
                }
            saving.remove(artistId)
        }
    }

    fun clear() {
        _following.value = emptyMap()
        _followedArtists.value = null
    }

    fun loadFollowedArtists() {
        viewModelScope.launch {
            artistUseCase.follows.getFollowedArtists()
                .onSuccess { artists ->
                    _followedArtists.value = artists
                    _following.update { known -> known + artists.associate { it.id to true } }
                }
                .onFailure {
                    if (_followedArtists.value == null) _followedArtists.value = emptyList()
                    showMessage("Couldn't load the artists you follow")
                }
        }
    }
}

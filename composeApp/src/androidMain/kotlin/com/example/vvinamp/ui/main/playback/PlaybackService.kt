package com.example.vvinamp.ui.main.playback

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

@UnstableApi
class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null
    private lateinit var lastPlayback: SharedPreferences
    private val handler = Handler(Looper.getMainLooper())

    // A force-stop skips every callback, so the position is also saved every few seconds while playing.
    private val savePeriodically = object : Runnable {
        override fun run() {
            mediaSession?.player?.let(::saveLastPlayback)
            handler.postDelayed(this, SAVE_INTERVAL_MS)
        }
    }

    override fun onCreate() {
        super.onCreate()
        lastPlayback = getSharedPreferences("last_playback", MODE_PRIVATE)
        val player = ExoPlayer.Builder(this, SpectrumRenderersFactory(this)).build()
        player.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) = saveLastPlayback(player)

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                saveLastPlayback(player)
                handler.removeCallbacks(savePeriodically)
                if (isPlaying) handler.postDelayed(savePeriodically, SAVE_INTERVAL_MS)
            }
        })
        mediaSession = MediaSession.Builder(this, player)
            .setCallback(object : MediaSession.Callback {
                // Called when play is pressed after a restart and the player is empty: load the last song.
                override fun onPlaybackResumption(
                    mediaSession: MediaSession,
                    controller: MediaSession.ControllerInfo,
                    isForPlayback: Boolean
                ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
                    val uri = lastPlayback.getString(KEY_URI, null)
                        ?: return Futures.immediateFailedFuture(UnsupportedOperationException("Nothing played yet"))
                    val metadata = MediaMetadata.Builder()
                        .setTitle(lastPlayback.getString(KEY_TITLE, null))
                        .setArtist(lastPlayback.getString(KEY_ARTIST, null))
                        .setArtworkUri(lastPlayback.getString(KEY_ARTWORK, null)?.toUri())
                        .build()
                    val item = MediaItem.Builder().setUri(uri).setMediaMetadata(metadata).build()
                    return Futures.immediateFuture(
                        MediaSession.MediaItemsWithStartPosition(listOf(item), 0, lastPlayback.getLong(KEY_POSITION, 0))
                    )
                }
            })
            .build()
    }

    // Remembers the song and position for onPlaybackResumption; an emptied player (sign-out) forgets it.
    private fun saveLastPlayback(player: Player) {
        val item = player.currentMediaItem
        val uri = item?.localConfiguration?.uri
        lastPlayback.edit {
            if (item == null || uri == null) {
                clear()
                return@edit
            }
            putString(KEY_URI, uri.toString())
            putString(KEY_TITLE, item.mediaMetadata.title?.toString())
            putString(KEY_ARTIST, item.mediaMetadata.artist?.toString())
            putString(KEY_ARTWORK, item.mediaMetadata.artworkUri?.toString())
            putLong(KEY_POSITION, player.currentPosition)
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onDestroy() {
        handler.removeCallbacks(savePeriodically)
        mediaSession?.run {
            saveLastPlayback(player)
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }

    private companion object {
        const val SAVE_INTERVAL_MS = 5_000L
        const val KEY_URI = "uri"
        const val KEY_TITLE = "title"
        const val KEY_ARTIST = "artist"
        const val KEY_ARTWORK = "artwork"
        const val KEY_POSITION = "position"
    }
}

/** The default player parts, with the sound also going to [SoundSpectrum]. */
@UnstableApi
private class SpectrumRenderersFactory(context: Context) : DefaultRenderersFactory(context) {
    override fun buildAudioSink(
        context: Context,
        enableFloatOutput: Boolean,
        enableAudioOutputPlaybackParams: Boolean
    ): AudioSink? =
        super.buildAudioSink(context, enableFloatOutput, enableAudioOutputPlaybackParams)?.let(SoundSpectrum::listenTo)
}

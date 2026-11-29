package com.example.domain.entity.playbackinfo

data class PlaybackInfoDomain(
    val hlsUrl: String,
    val mp3Fallback: String?,
    val durationMs: Int?,
    val youtubeId: String? = null,
    // Only set by the direct play query; lets the player share a song however it was started.
    val albumId: String? = null,
)
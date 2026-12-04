package com.example.vvinamp.ui.main.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
actual fun YoutubeEmbed(
    videoId: String,
    isPaused: Boolean,
    command: Int,
    onPlayingChange: (Boolean) -> Unit,
    onEnded: () -> Unit,
    onError: (Int) -> Unit,
    modifier: Modifier,
    startSeconds: Int,
    onPosition: (Int) -> Unit,
) {
}

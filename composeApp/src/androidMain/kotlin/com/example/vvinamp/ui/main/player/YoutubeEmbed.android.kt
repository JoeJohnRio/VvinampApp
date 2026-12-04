package com.example.vvinamp.ui.main.player

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

private fun embedPage(videoId: String, origin: String, startSeconds: Int, isPaused: Boolean): String = """
    <!doctype html>
    <html>
    <head>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <style>html, body, #player { margin: 0; width: 100%; height: 100%; background: #000; }</style>
    </head>
    <body>
    <div id="player"></div>
    <script>
    var player;
    var wantPaused = $isPaused;
    function onYouTubeIframeAPIReady() {
        player = new YT.Player('player', {
            width: '100%',
            height: '100%',
            videoId: '$videoId',
            playerVars: { autoplay: ${if (isPaused) 0 else 1}, playsinline: 1, rel: 0, start: $startSeconds, origin: '$origin' },
            events: {
                // A pause asked for before the player was ready would otherwise be lost.
                onReady: function (event) { if (wantPaused) event.target.pauseVideo(); },
                onStateChange: function (event) { VvinampBridge.onState(event.data); },
                onError: function (event) { VvinampBridge.onError(event.data); }
            }
        });
        setInterval(function () {
            // Before it starts, the player reports 0, which would lose the saved position.
            if (player && player.getPlayerState && [1, 2].includes(player.getPlayerState())) VvinampBridge.onTime(Math.floor(player.getCurrentTime()));
        }, 1000);
    }
    function setPaused(isPaused) {
        wantPaused = isPaused;
        if (!player || !player.pauseVideo) return;
        if (isPaused) { player.pauseVideo(); } else { player.playVideo(); }
    }
    </script>
    <!-- After the script above: once cached, it calls onYouTubeIframeAPIReady straight away. -->
    <script src="https://www.youtube.com/iframe_api"></script>
    </body>
    </html>
""".trimIndent()

@SuppressLint("SetJavaScriptEnabled")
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
    val currentOnPlayingChange by rememberUpdatedState(onPlayingChange)
    val currentOnEnded by rememberUpdatedState(onEnded)
    val currentOnError by rememberUpdatedState(onError)
    val currentOnPosition by rememberUpdatedState(onPosition)

    LaunchedEffect(videoId) {
        if (!isValidYoutubeId(videoId)) currentOnError(YOUTUBE_ERROR_INVALID_ID)
    }
    if (!isValidYoutubeId(videoId)) return

    var webView by remember { mutableStateOf<WebView?>(null) }

    // YouTube's terms don't allow playing in the background, and a WebView would carry on by itself.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        webView?.evaluateJavascript("if (window.setPaused) setPaused(true);", null)
    }
    LaunchedEffect(webView, isPaused, command) {
        webView?.evaluateJavascript("if (window.setPaused) setPaused($isPaused);", null)
    }

    key(videoId) {
        AndroidView(
            modifier = modifier,
            factory = { context ->
                WebView(context).apply {
                    webView = this
                    // With the default wrap-content size, the page's 100% height is 0 and the video is black.
                    layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
                    setBackgroundColor(Color.BLACK)
                    settings.javaScriptEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false

                    addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun onState(state: Int) {
                                post { dispatchYoutubeState(state, currentOnPlayingChange, currentOnEnded) }
                            }

                            @JavascriptInterface
                            fun onTime(seconds: Int) {
                                post { currentOnPosition(seconds) }
                            }

                            @JavascriptInterface
                            fun onError(code: Int) {
                                post { currentOnError(code) }
                            }
                        },
                        "VvinampBridge",
                    )

                    // YouTube identifies WebView clients by Referer, which needs an HTTPS base URL (error 153 without it).
                    val origin = "https://${context.packageName}"
                    loadDataWithBaseURL(origin, embedPage(videoId, origin, startSeconds, isPaused), "text/html", "utf-8", null)
                }
            },
            onRelease = {
                if (webView === it) webView = null
                it.destroy()
                // The player is gone, so nothing is playing any more.
                currentOnPlayingChange(false)
            },
        )
    }
}

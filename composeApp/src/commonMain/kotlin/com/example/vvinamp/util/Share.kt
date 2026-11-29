package com.example.vvinamp.util

import com.example.domain.entity.song.TrackDomain

// What a Share button shares. The links use the web app's own routes (see BrowserNavigationSync), so
// a link opens the same page in any browser, with or without the Android app.
sealed interface ShareTarget {
    data class Playlist(val id: String, val title: String, val isPublic: Boolean) : ShareTarget
    data class Album(val id: String, val title: String, val artistName: String) : ShareTarget
    data class Artist(val id: String, val name: String) : ShareTarget
    data class YoutubeSong(val videoId: String, val title: String, val artistName: String) : ShareTarget
}

// shortcut: there's no song page yet, so a catalogue song shares its album (every album has one song
// today). A YouTube song shares the video, since the app has no page for it.
fun TrackDomain.shareTarget(youtubeVideoId: String?): ShareTarget? =
    youtubeVideoId?.let { ShareTarget.YoutubeSong(it, title, artistName) }
        ?: albumId?.let { ShareTarget.Album(it, title, artistName) }
        ?: artistId?.let { ShareTarget.Artist(it, artistName) }

fun ShareTarget.shareText(): String = when (this) {
    is ShareTarget.Playlist -> "$title, a playlist on Vvinamp"
    is ShareTarget.Album -> "$title by $artistName on Vvinamp"
    is ShareTarget.Artist -> "$name on Vvinamp"
    is ShareTarget.YoutubeSong -> "$title by $artistName"
}

// The link for [appUrl], the address the web app is served from.
fun ShareTarget.shareLink(appUrl: String): String = when (this) {
    is ShareTarget.Playlist -> "$appUrl#playlist/$id"
    is ShareTarget.Album -> "$appUrl#album/$id"
    is ShareTarget.Artist -> "$appUrl#artist/$id"
    is ShareTarget.YoutubeSong -> "https://www.youtube.com/watch?v=$videoId"
}

fun share(target: ShareTarget) {
    val note = if (target is ShareTarget.Playlist && !target.isPublic) {
        "Only you can open this link while the playlist is private."
    } else {
        null
    }
    openShareSheet(target.shareText(), target.shareLink(appUrl()), note)
}

// The web app's address. On web it's the page's own address, so links made on localhost stay local.
expect fun appUrl(): String

// Opens the device's share sheet, or copies the link where there's none. [note] is shown as a message too.
expect fun openShareSheet(text: String, link: String, note: String?)

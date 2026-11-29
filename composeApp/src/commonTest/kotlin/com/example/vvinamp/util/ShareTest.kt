package com.example.vvinamp.util

import com.example.domain.entity.song.TrackDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ShareTest {
    private val app = "https://vvinamp.vercel.app/"

    private fun track(albumId: String? = null, artistId: String? = null) = TrackDomain(
        id = "t1", artistName = "Juicy Luicy", albumCoverUrl = "", title = "Lantas", duration = 0,
        streamCount = 0, explicit = false, releaseDate = "", artistId = artistId, albumId = albumId
    )

    @Test
    fun linksOpenTheWebAppsOwnRoutes() {
        assertEquals("${app}#playlist/p1", ShareTarget.Playlist("p1", "Mix", isPublic = true).shareLink(app))
        assertEquals("${app}#album/a1", ShareTarget.Album("a1", "Lantas", "Juicy Luicy").shareLink(app))
        assertEquals("${app}#artist/r1", ShareTarget.Artist("r1", "Juicy Luicy").shareLink(app))
    }

    @Test
    fun youtubeSongSharesTheVideo() {
        val target = track(albumId = "a1").shareTarget(youtubeVideoId = "dQw4w9WgXcQ")
        assertEquals("https://www.youtube.com/watch?v=dQw4w9WgXcQ", target?.shareLink(app))
    }

    @Test
    fun catalogueSongSharesItsAlbumOrElseItsArtist() {
        assertEquals(ShareTarget.Album("a1", "Lantas", "Juicy Luicy"), track(albumId = "a1", artistId = "r1").shareTarget(null))
        assertEquals(ShareTarget.Artist("r1", "Juicy Luicy"), track(artistId = "r1").shareTarget(null))
        assertNull(track().shareTarget(null))
    }

    @Test
    fun textNamesWhatIsShared() {
        assertEquals("Lantas by Juicy Luicy on Vvinamp", ShareTarget.Album("a1", "Lantas", "Juicy Luicy").shareText())
        assertEquals("Mix, a playlist on Vvinamp", ShareTarget.Playlist("p1", "Mix", isPublic = false).shareText())
    }
}

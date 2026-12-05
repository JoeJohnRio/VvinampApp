package com.example.vvinamp.ui.main.playback

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RecentSoundTest {

    private val recent = RecentSound().apply {
        start(sampleRate = 1000, channels = 2)
        setPlaying(true)
    }

    /** One sample per millisecond; each sample's value is its own time, so a reading shows which moment it came from. */
    private fun addMillis(range: IntRange) {
        val pcm = ByteBuffer.allocate(range.count() * 4).order(ByteOrder.LITTLE_ENDIAN)
        range.forEach { pcm.putShort(it.toShort()).putShort(it.toShort()) }
        pcm.flip()
        recent.add(pcm, timeUs = range.first * 1000L)
    }

    private fun heardAt(millis: Int, laterMillis: Int = 0): List<Int>? {
        recent.heard(millis * 1000L, nowNanos = 0)
        val out = FloatArray(4)
        return if (recent.copyHeard(out, laterMillis * 1_000_000L)) out.map { (it * 32768).toInt() } else null
    }

    @Test
    fun `gives the sound being heard, not the newest`() {
        addMillis(0..799)

        assertEquals(listOf(296, 297, 298, 299), heardAt(300))
    }

    @Test
    fun `keeps moving between two reports from the player`() {
        addMillis(0..799)

        assertEquals(listOf(306, 307, 308, 309), heardAt(300, laterMillis = 10))
    }

    @Test
    fun `still matches after the oldest sound is overwritten`() {
        (0..4).forEach { addMillis(it * 1000..it * 1000 + 999) }

        assertEquals(listOf(4496, 4497, 4498, 4499), heardAt(4500))
        assertEquals(null, heardAt(1000))
    }

    @Test
    fun `has nothing to give while paused, after a seek, or for a format it can't read`() {
        addMillis(0..799)
        recent.setPlaying(false)
        assertEquals(null, heardAt(300))

        recent.setPlaying(true)
        recent.clear()
        assertEquals(null, heardAt(300))

        recent.start(sampleRate = 0, channels = 2)
        addMillis(0..799)
        assertFalse(recent.copyHeard(FloatArray(4), 0))
    }

    @Test
    fun `a pause and play in the same spot carries on`() {
        addMillis(0..799)
        recent.setPlaying(false)
        recent.setPlaying(true)

        assertTrue(heardAt(300) != null)
    }
}

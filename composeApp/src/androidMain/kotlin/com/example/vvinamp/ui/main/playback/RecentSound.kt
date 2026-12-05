package com.example.vvinamp.ui.main.playback

import java.nio.ByteBuffer

private const val KeptSeconds = 2

/** The last two seconds of sound sent to the output, as mono. Written by the player's thread and read by the UI's. */
internal class RecentSound {
    @get:Synchronized
    var sampleRate = 0
        private set
    private var channels = 1
    private var ring = ShortArray(0)

    /** Where the next sample goes, and the time in the song it will have. */
    private var next = 0
    private var nextTimeUs = 0L
    private var filled = 0

    private var isPlaying = false
    private var heardTimeUs = 0L
    private var heardAtNanos = 0L

    /** [sampleRate] is 0 for a format that can't be read. */
    @Synchronized
    fun start(sampleRate: Int, channels: Int) {
        this.channels = channels
        if (sampleRate != this.sampleRate) {
            this.sampleRate = sampleRate
            ring = ShortArray(sampleRate * KeptSeconds)
            clear()
        }
    }

    @Synchronized
    fun add(pcm: ByteBuffer, timeUs: Long) {
        if (sampleRate == 0) return
        val sound = pcm.asShortBuffer()
        val frames = sound.remaining() / channels
        repeat(frames) {
            var sum = 0
            repeat(channels) { sum += sound.get() }
            ring[next] = (sum / channels).toShort()
            next = (next + 1) % ring.size
        }
        filled = minOf(filled + frames, ring.size)
        nextTimeUs = timeUs + frames * 1_000_000L / sampleRate
    }

    @Synchronized
    fun heard(timeUs: Long, nowNanos: Long) {
        heardTimeUs = timeUs
        heardAtNanos = nowNanos
    }

    @Synchronized
    fun setPlaying(isPlaying: Boolean) {
        this.isPlaying = isPlaying
    }

    @Synchronized
    fun clear() {
        next = 0
        filled = 0
    }

    /** Fills [out] with the sound up to the moment being heard. False when nothing plays or that moment isn't kept. */
    @Synchronized
    fun copyHeard(out: FloatArray, nowNanos: Long): Boolean {
        if (!isPlaying || sampleRate == 0) return false
        val nowUs = heardTimeUs + (nowNanos - heardAtNanos) / 1000
        // How many samples at the end of the ring haven't been heard yet.
        val ahead = ((nextTimeUs - nowUs) * sampleRate / 1_000_000).coerceAtLeast(0)
        if (ahead + out.size > filled) return false
        val first = next - ahead.toInt() - out.size
        for (i in out.indices) out[i] = ring[(first + i).mod(ring.size)] / 32768f
        return true
    }
}

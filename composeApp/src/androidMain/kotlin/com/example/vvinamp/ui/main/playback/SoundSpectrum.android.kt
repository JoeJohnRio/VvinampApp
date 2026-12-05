package com.example.vvinamp.ui.main.playback

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.ForwardingAudioSink
import java.nio.ByteBuffer

private const val SameFrameNanos = 4_000_000L

actual object SoundSpectrum {
    private val recent = RecentSound()
    private val samples = FloatArray(SPECTRUM_SAMPLES)
    private val decibels = FloatArray(SPECTRUM_BINS)

    /** Wraps the player's output, which still gets the same sound. The spectrum is only worked out in [update]. */
    @OptIn(UnstableApi::class)
    fun listenTo(sink: AudioSink): AudioSink = ListeningAudioSink(sink, recent)

    private var readAtNanos = 0L
    private var isReadable = false

    actual fun update(): Boolean {
        val now = System.nanoTime()
        // Home and the small player both ask on every frame; the second gets the first one's reading.
        if (now - readAtNanos < SameFrameNanos) return isReadable
        readAtNanos = now
        isReadable = recent.copyHeard(samples, now)
        if (isReadable) spectrumDecibels(samples, decibels)
        return isReadable
    }

    actual val binHz: Float get() = recent.sampleRate.toFloat() / SPECTRUM_SAMPLES

    actual fun decibels(bin: Int): Float = decibels[bin]
}

// The sound arrives here up to a second before it's heard. Each piece comes with its time, and the player keeps asking
// which time is being heard, so the two can be matched.
@UnstableApi
private class ListeningAudioSink(sink: AudioSink, private val recent: RecentSound) : ForwardingAudioSink(sink) {
    private var lastBufferTimeUs = C.TIME_UNSET

    override fun configure(inputFormat: Format, specifiedBufferSize: Int, outputChannels: IntArray?) {
        super.configure(inputFormat, specifiedBufferSize, outputChannels)
        val isReadable = inputFormat.sampleMimeType == MimeTypes.AUDIO_RAW && inputFormat.pcmEncoding == C.ENCODING_PCM_16BIT
        recent.start(if (isReadable) inputFormat.sampleRate else 0, inputFormat.channelCount)
    }

    override fun handleBuffer(buffer: ByteBuffer, presentationTimeUs: Long, encodedAccessUnitCount: Int): Boolean {
        // While the output is full, the same buffer comes again until all of it fits.
        if (presentationTimeUs != lastBufferTimeUs) {
            lastBufferTimeUs = presentationTimeUs
            recent.add(buffer.duplicate().order(buffer.order()), presentationTimeUs)
        }
        return super.handleBuffer(buffer, presentationTimeUs, encodedAccessUnitCount)
    }

    override fun getCurrentPositionUs(sourceEnded: Boolean): Long {
        val positionUs = super.getCurrentPositionUs(sourceEnded)
        if (positionUs != AudioSink.CURRENT_POSITION_NOT_SET) recent.heard(positionUs, System.nanoTime())
        return positionUs
    }

    override fun play() {
        super.play()
        recent.setPlaying(true)
    }

    override fun pause() {
        super.pause()
        recent.setPlaying(false)
    }

    override fun flush() {
        super.flush()
        forget()
    }

    override fun reset() {
        super.reset()
        forget()
    }

    private fun forget() {
        lastBufferTimeUs = C.TIME_UNSET
        recent.clear()
    }
}

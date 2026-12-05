package com.example.vvinamp.ui.main.playback

import kotlin.math.PI
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FftTest {

    private val out = FloatArray(SPECTRUM_BINS)

    private fun tone(bin: Int, amplitude: Float) =
        FloatArray(SPECTRUM_SAMPLES) { amplitude * sin(2 * PI * bin * it / SPECTRUM_SAMPLES).toFloat() }

    @Test
    fun `a tone is loudest at its own pitch`() {
        listOf(2, 20, 500, 1000).forEach { bin ->
            spectrumDecibels(tone(bin, 1f), out)

            assertEquals(bin, out.indices.maxBy { out[it] })
        }
    }

    @Test
    fun `a full-volume tone reads the same as in a browser`() {
        spectrumDecibels(tone(100, 1f), out)

        // Half of the amplitude lands on each of two mirrored bins, times 0.42 for the window: 20 * log10(0.21).
        assertEquals(-13.56f, out[100], 0.05f)
    }

    @Test
    fun `half the volume is 6 decibels less and other pitches stay quiet`() {
        spectrumDecibels(tone(100, 0.5f), out)

        assertEquals(-19.58f, out[100], 0.05f)
        assertTrue(out[300] < -90f)
    }

    @Test
    fun `silence is silent`() {
        spectrumDecibels(FloatArray(SPECTRUM_SAMPLES), out)

        assertTrue(out.all { it < -150f })
    }
}

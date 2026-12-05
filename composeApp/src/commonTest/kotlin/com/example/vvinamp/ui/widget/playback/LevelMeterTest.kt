package com.example.vvinamp.ui.widget.playback

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LevelMeterTest {

    private val binHz = 44_100f / 2048

    /** A spectrum with one loud pitch. */
    private fun levelsFor(hz: Float) = spectrumLevels(20, binHz) { bin ->
        if (abs(bin * binHz - hz) < binHz) -15f else Float.NEGATIVE_INFINITY
    }

    private fun FloatArray.loudest() = indices.maxBy { this[it] }

    @Test
    fun `silence leaves every bar empty`() {
        val levels = spectrumLevels(20, binHz) { Float.NEGATIVE_INFINITY }

        assertTrue(levels.all { it == 0f })
    }

    @Test
    fun `a low note lights the left and a high note the right`() {
        assertTrue(levelsFor(80f).loudest() < 4)
        assertTrue(levelsFor(10_000f).loudest() > 16)
    }

    @Test
    fun `every bar can be reached at any bar count`() {
        listOf(6, 20, 40).forEach { count ->
            val levels = spectrumLevels(count, binHz) { -10f }
            assertTrue(levels.all { it == 1f }, "$count bars: ${levels.toList()}")
        }
    }

    @Test
    fun `the timer keeps every bar in range`() {
        (0L..5_000L step 16).forEach { millis ->
            assertTrue(timerLevels(20, millis).all { it in 0f..1f })
        }
    }

    @Test
    fun `a bar jumps up, sinks back, and its cap falls slower`() {
        val meter = LevelMeter(1)
        meter.advance(floatArrayOf(1f), seconds = 0.016f)
        assertEquals(1f, meter.levels[0])

        meter.advance(null, seconds = 0.2f)
        assertTrue(meter.levels[0] < meter.caps[0])
        assertTrue(meter.caps[0] < 1f)

        repeat(40) { meter.advance(null, seconds = 0.1f) }
        assertTrue(meter.isAtRest)
    }
}

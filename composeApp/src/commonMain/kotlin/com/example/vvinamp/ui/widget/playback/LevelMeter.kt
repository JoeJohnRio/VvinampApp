package com.example.vvinamp.ui.widget.playback

import com.example.vvinamp.ui.main.playback.SPECTRUM_BINS
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

private const val LowestHz = 50f
private const val HighestHz = 14_000f

// The decibels an empty and a full bar stand for in the bass, measured on six songs from the catalogue so that a typical
// moment fills about half. Music drops off faster and faster towards the treble, by about TrebleDb at the last bar.
private const val QuietDb = -48f
private const val LoudDb = -18f
private const val TrebleDb = -30f

/** Groups a spectrum into [count] bars of 0f..1f, from bass to treble. Each bar covers the same musical interval. */
internal fun spectrumLevels(count: Int, binHz: Float, decibels: (Int) -> Float): FloatArray {
    val step = (HighestHz / LowestHz).pow(1f / count)
    return FloatArray(count) { bar ->
        val from = LowestHz * step.pow(bar) / binHz
        val to = from * step
        // The bass bars are narrower than a bin, so they take a value between two bins.
        var loudest = decibelsBetween(from, decibels)
        for (bin in from.toInt() + 1..min(to.toInt(), SPECTRUM_BINS - 1)) loudest = max(loudest, decibels(bin))
        val treble = bar.toFloat() / count
        val quiet = QuietDb + TrebleDb * treble * treble
        ((loudest - quiet) / (LoudDb - QuietDb)).coerceIn(0f, 1f)
    }
}

private fun decibelsBetween(position: Float, decibels: (Int) -> Float): Float {
    val bin = floor(position).toInt().coerceIn(0, SPECTRUM_BINS - 2)
    // Silence is minus infinity, which can't be mixed.
    val low = max(decibels(bin), -200f)
    val high = max(decibels(bin + 1), -200f)
    return low + (high - low) * (position - bin).coerceIn(0f, 1f)
}

/** For songs whose sound can't be read: bars that go up and down at their own speeds, lower towards the treble. */
internal fun timerLevels(count: Int, millis: Long): FloatArray = FloatArray(count) { bar ->
    val halfPeriod = 260 + bar * 67 % 230
    val wave = 1f - abs(millis % (2 * halfPeriod) / halfPeriod.toFloat() - 1f)
    val top = 1f - 0.6f * bar / count
    0.15f + (top - 0.15f) * wave
}

private const val LevelFallPerSecond = 2.2f
private const val CapFallPerSecond = 0.35f

/** Bars that jump up with the sound and sink back, each with a cap that marks its recent peak and falls slower. */
internal class LevelMeter(val count: Int) {
    val levels = FloatArray(count)
    val caps = FloatArray(count)

    val isAtRest: Boolean get() = levels.all { it == 0f } && caps.all { it == 0f }

    /** [targets] is null when nothing plays. */
    fun advance(targets: FloatArray?, seconds: Float) {
        repeat(count) { bar ->
            levels[bar] = max(targets?.get(bar) ?: 0f, levels[bar] - LevelFallPerSecond * seconds)
            caps[bar] = max(levels[bar], caps[bar] - CapFallPerSecond * seconds)
        }
    }

    fun reset() {
        levels.fill(0f)
        caps.fill(0f)
    }
}

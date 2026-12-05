package com.example.vvinamp.ui.main.playback

actual object SoundSpectrum {
    actual fun update(): Boolean = false
    actual val binHz: Float = 0f
    actual fun decibels(bin: Int): Float = Float.NEGATIVE_INFINITY
}

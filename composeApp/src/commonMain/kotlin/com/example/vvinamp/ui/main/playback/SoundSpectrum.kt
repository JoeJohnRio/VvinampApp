package com.example.vvinamp.ui.main.playback

/** How loud each pitch is in the sound being heard right now. */
expect object SoundSpectrum {
    /** Takes a new reading. False when the sound can't be read, as with YouTube songs and on iOS. */
    fun update(): Boolean

    /** The step in pitch from one bin to the next. */
    val binHz: Float

    /** Loudness in decibels, from about -100 (silent) to 0, for bins below [SPECTRUM_BINS]. */
    fun decibels(bin: Int): Float
}

/** How many samples each reading looks at: 46 ms of a 44.1 kHz song. A power of two, as [fft] needs. */
const val SPECTRUM_SAMPLES = 2048
const val SPECTRUM_BINS = SPECTRUM_SAMPLES / 2

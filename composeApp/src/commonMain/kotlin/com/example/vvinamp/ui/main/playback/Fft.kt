package com.example.vvinamp.ui.main.playback

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

// The Blackman window fades both ends out; cut-off waves would otherwise light up every pitch.
private val window = FloatArray(SPECTRUM_SAMPLES) {
    val turn = 2 * PI * it / SPECTRUM_SAMPLES
    (0.42 - 0.5 * cos(turn) + 0.08 * cos(2 * turn)).toFloat()
}

/**
 * The loudness of each pitch in [samples] (-1f..1f), in decibels, written to [out]. The result matches the browser's
 * AnalyserNode, so both platforms share one range for the bars. [samples] holds [SPECTRUM_SAMPLES].
 */
internal fun spectrumDecibels(samples: FloatArray, out: FloatArray) {
    val n = samples.size
    val re = FloatArray(n) { samples[it] * window[it] }
    val im = FloatArray(n)
    fft(re, im)
    for (bin in out.indices) {
        val magnitude = sqrt(re[bin] * re[bin] + im[bin] * im[bin]) / n
        out[bin] = 20 * log10(max(magnitude, 1e-10f))
    }
}

/** An in-place radix-2 fast Fourier transform. */
internal fun fft(re: FloatArray, im: FloatArray) {
    val n = re.size
    require(n == im.size && n > 0 && n and (n - 1) == 0)

    // Put the samples in bit-reversed order.
    var j = 0
    for (i in 1 until n) {
        var bit = n shr 1
        while (j and bit != 0) {
            j = j xor bit
            bit = bit shr 1
        }
        j = j xor bit
        if (i < j) {
            re[i] = re[j].also { re[j] = re[i] }
            im[i] = im[j].also { im[j] = im[i] }
        }
    }

    // Combine pairs, then pairs of pairs, and so on.
    var half = 1
    while (half < n) {
        for (k in 0 until half) {
            val angle = -PI * k / half
            val cos = cos(angle).toFloat()
            val sin = sin(angle).toFloat()
            for (a in k until n step 2 * half) {
                val b = a + half
                val real = re[b] * cos - im[b] * sin
                val imaginary = re[b] * sin + im[b] * cos
                re[b] = re[a] - real
                im[b] = im[a] - imaginary
                re[a] += real
                im[a] += imaginary
            }
        }
        half *= 2
    }
}

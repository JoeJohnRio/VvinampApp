@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.vvinamp.ui.main.playback

import org.w3c.dom.HTMLAudioElement

actual object SoundSpectrum {
    private var audioElement: HTMLAudioElement? = null

    private var step = 0f
    actual val binHz: Float get() = step

    /** Call before the first song loads. Until [update] is called, the song plays exactly as it would without this. */
    fun attach(audioElement: HTMLAudioElement) {
        if (!canReadSound()) return
        this.audioElement = audioElement
        // Songs come from another site. Without this the browser hides their sound from us, and plays silence instead.
        audioElement.crossOrigin = "anonymous"
    }

    actual fun update(): Boolean {
        step = audioElement?.let { readSpectrum(it, SPECTRUM_SAMPLES) } ?: 0f
        return step > 0f
    }

    actual fun decibels(bin: Int): Float = decibelsAt(bin)
}

// Browsers on iPhone and iPad can stop the music when the screen locks if the sound goes through an AudioContext.
// An iPad calls itself a Mac, but Macs have no touch screen.
@JsFun(
    """() => !!window.AudioContext
        && !/iPhone|iPad|iPod/.test(navigator.userAgent)
        && !(navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1)"""
)
private external fun canReadSound(): Boolean

// Returns the step between bins in Hz, or 0 while the sound can't be read. Once connected, the song is only heard through
// the context, so it's connected only after the context runs, and the context is woken whenever the song plays.
@JsFun(
    """(audio, samples) => {
        // A YouTube song is playing instead, inside its own video.
        if (audio.paused) return 0;
        let s = window.vvinampSpectrum;
        if (!s) {
            const context = new AudioContext();
            const wake = () => {
                if (context.state !== 'running' && !audio.paused) context.resume().catch(() => {});
            };
            s = window.vvinampSpectrum = { context };
            audio.addEventListener('play', wake);
            context.addEventListener('statechange', wake);
            wake();
        }
        if (s.context.state !== 'running') return 0;
        if (!s.analyser) {
            s.analyser = s.context.createAnalyser();
            s.analyser.fftSize = samples;
            s.analyser.smoothingTimeConstant = 0;
            s.bins = new Float32Array(s.analyser.frequencyBinCount);
            s.context.createMediaElementSource(audio).connect(s.analyser);
            s.analyser.connect(s.context.destination);
        }
        s.analyser.getFloatFrequencyData(s.bins);
        return s.context.sampleRate / samples;
    }"""
)
private external fun readSpectrum(audio: HTMLAudioElement, samples: Int): Float

@JsFun("(bin) => window.vvinampSpectrum.bins[bin]")
private external fun decibelsAt(bin: Int): Float

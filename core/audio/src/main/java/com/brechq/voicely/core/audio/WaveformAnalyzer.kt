package com.brechq.voicely.core.audio

import kotlin.math.sqrt

class WaveformAnalyzer(
    private val barCount: Int = 28,
    private val speechThreshold: Float = 0.04f,
) {
    private val bars = ArrayDeque<Float>(barCount)

    @Volatile
    private var speechDetectedSinceReset: Boolean = false

    init {
        reset()
    }

    @Synchronized
    fun pushSamples(samples: ShortArray, length: Int = samples.size): List<Float> {
        val safeLen = length.coerceIn(0, samples.size)
        if (safeLen == 0) return currentBars()

        var sumSquares = 0.0
        for (i in 0 until safeLen) {
            val normalized = samples[i] / 32768.0
            sumSquares += normalized * normalized
        }
        val rms = sqrt(sumSquares / safeLen).toFloat()
        // Boost low vocal energy into visually readable [0..1] range
        val level = (rms * 4.2f).coerceIn(0f, 1f)
        if (level >= speechThreshold) {
            speechDetectedSinceReset = true
        }

        if (bars.size >= barCount) {
            bars.removeFirst()
        }
        bars.addLast(level)
        return bars.toList()
    }

    @Synchronized
    fun currentBars(): List<Float> = bars.toList()

    fun hasSpeechSinceLastReset(): Boolean = speechDetectedSinceReset

    fun resetSpeechFlag() {
        speechDetectedSinceReset = false
    }

    @Synchronized
    fun reset() {
        bars.clear()
        repeat(barCount) { bars.addLast(0f) }
        speechDetectedSinceReset = false
    }
}

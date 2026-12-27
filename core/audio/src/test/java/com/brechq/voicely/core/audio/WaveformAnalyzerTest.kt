package com.brechq.voicely.core.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WaveformAnalyzerTest {

    @Test
    fun silenceDoesNotTriggerSpeechGate() {
        val analyzer = WaveformAnalyzer(barCount = 28)
        val bars = analyzer.pushSamples(ShortArray(512) { 0 })
        assertEquals(28, bars.size)
        assertEquals(0f, bars.last(), 0.0001f)
        assertFalse(analyzer.hasSpeechSinceLastReset())
    }

    @Test
    fun loudSamplesTriggerSpeechGateAndResetProperly() {
        val analyzer = WaveformAnalyzer(barCount = 22)
        val loud = ShortArray(512) { if (it % 2 == 0) 12_000 else -12_000 }
        val bars = analyzer.pushSamples(loud)
        assertEquals(22, bars.size)
        assertTrue(bars.last() > 0.5f)
        assertTrue(analyzer.hasSpeechSinceLastReset())

        analyzer.resetSpeechFlag()
        assertFalse(analyzer.hasSpeechSinceLastReset())
    }
}

package com.brechq.voicely.core.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class WavFileWriterTest {

    @Test
    fun writePcm16Wav_producesValidRiffHeaderAndExpectedSize() {
        val tempFile = File.createTempFile("voicely_test_", ".wav")
        try {
            val samples = ShortArray(1600) { i -> (i % 100 * 100).toShort() }
            WavFileWriter.writePcm16Wav(samples, tempFile, sampleRate = 16_000)

            val bytes = tempFile.readBytes()
            assertEquals(44 + samples.size * 2, bytes.size)

            assertEquals("RIFF", String(bytes, 0, 4, Charsets.US_ASCII))
            assertEquals("WAVE", String(bytes, 8, 4, Charsets.US_ASCII))
            assertEquals("fmt ", String(bytes, 12, 4, Charsets.US_ASCII))
            assertEquals("data", String(bytes, 36, 4, Charsets.US_ASCII))

            val header = ByteBuffer.wrap(bytes, 0, 44).order(ByteOrder.LITTLE_ENDIAN)
            assertEquals(1.toShort(), header.getShort(20)) // PCM format
            assertEquals(1.toShort(), header.getShort(22)) // Mono
            assertEquals(16_000, header.getInt(24)) // Sample rate
            assertEquals(16.toShort(), header.getShort(34)) // Bits per sample
            assertEquals(samples.size * 2, header.getInt(40)) // Data chunk size
            assertTrue(tempFile.length() > 44L)
        } finally {
            tempFile.delete()
        }
    }
}

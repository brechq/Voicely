package com.brechq.voicely.core.audio

import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

object WavFileWriter {

    const val HEADER_SIZE_BYTES = 44

    fun createHeader(
        pcmDataSizeBytes: Int,
        sampleRate: Int = AudioConfig.SAMPLE_RATE_HZ,
        channels: Int = AudioConfig.CHANNEL_COUNT,
        bitsPerSample: Int = AudioConfig.BITS_PER_SAMPLE,
    ): ByteArray {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = (channels * bitsPerSample / 8).toShort()
        val totalDataLen = pcmDataSizeBytes + 36

        val buffer = ByteBuffer.allocate(HEADER_SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put('R'.code.toByte())
        buffer.put('I'.code.toByte())
        buffer.put('F'.code.toByte())
        buffer.put('F'.code.toByte())
        buffer.putInt(totalDataLen)
        buffer.put('W'.code.toByte())
        buffer.put('A'.code.toByte())
        buffer.put('V'.code.toByte())
        buffer.put('E'.code.toByte())
        buffer.put('f'.code.toByte())
        buffer.put('m'.code.toByte())
        buffer.put('t'.code.toByte())
        buffer.put(' '.code.toByte())
        buffer.putInt(16) // PCM subchunk size
        buffer.putShort(1) // AudioFormat = 1 (PCM)
        buffer.putShort(channels.toShort())
        buffer.putInt(sampleRate)
        buffer.putInt(byteRate)
        buffer.putShort(blockAlign)
        buffer.putShort(bitsPerSample.toShort())
        buffer.put('d'.code.toByte())
        buffer.put('a'.code.toByte())
        buffer.put('t'.code.toByte())
        buffer.put('a'.code.toByte())
        buffer.putInt(pcmDataSizeBytes)
        return buffer.array()
    }

    fun writePcm16Wav(
        samples: ShortArray,
        outputFile: File,
        sampleRate: Int = AudioConfig.SAMPLE_RATE_HZ,
        sampleCount: Int = samples.size,
    ) {
        val safeCount = sampleCount.coerceIn(0, samples.size)
        val pcmBytes = ByteArray(safeCount * 2)
        val byteBuffer = ByteBuffer.wrap(pcmBytes).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until safeCount) {
            byteBuffer.putShort(samples[i])
        }

        outputFile.parentFile?.mkdirs()
        BufferedOutputStream(FileOutputStream(outputFile)).use { out ->
            out.write(createHeader(pcmBytes.size, sampleRate = sampleRate))
            out.write(pcmBytes)
            out.flush()
        }
    }
}

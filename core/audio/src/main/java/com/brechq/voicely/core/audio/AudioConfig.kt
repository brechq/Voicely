package com.brechq.voicely.core.audio

object AudioConfig {
    const val SAMPLE_RATE_HZ = 16_000
    const val CHANNEL_COUNT = 1
    const val BITS_PER_SAMPLE = 16
    const val MAX_RECORDING_SECONDS = 30 * 60
    const val MAX_SAMPLES = SAMPLE_RATE_HZ * MAX_RECORDING_SECONDS
}

data class RecordingArtifact(
    val filePath: String,
    val sampleCount: Int,
    val durationSeconds: Int,
)

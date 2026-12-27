package com.brechq.voicely.core.whisper

import java.io.File

sealed interface TranscriptionError {
    data class UnsupportedAbi(val abiSummary: String) : TranscriptionError
    data object ModelNotFound : TranscriptionError
    data class ModelLoadFailed(val reason: String) : TranscriptionError
    data class TranscriptionFailed(val reason: String) : TranscriptionError
    data object EmptyAudio : TranscriptionError

    fun userMessage(): String = when (this) {
        is UnsupportedAbi -> "On-device Whisper requires an arm64-v8a Android device (detected: $abiSummary)."
        ModelNotFound -> "No Whisper model is installed yet. Download one in the Models tab."
        is ModelLoadFailed -> "Failed to load model: $reason"
        is TranscriptionFailed -> "Transcription failed: $reason"
        EmptyAudio -> "No speech detected in audio."
    }
}

sealed interface TranscriptionOutcome {
    data class Success(
        val text: String,
        val processingTimeMs: Long,
    ) : TranscriptionOutcome

    data class Failure(
        val error: TranscriptionError,
    ) : TranscriptionOutcome
}

interface SpeechTranscriptionEngine {
    fun isRuntimeSupported(): Boolean
    fun supportedAbiSummary(): String
    suspend fun ensureModelLoaded(modelFile: File): Result<Unit>
    suspend fun transcribe(wavFile: File, languageCode: String): TranscriptionOutcome
    suspend fun release()
    suspend fun releaseIfPathMatches(path: String)
}

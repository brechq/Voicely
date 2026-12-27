package com.brechq.voicely.core.whisper

import com.brechq.voicely.core.audio.MicrophoneRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

enum class DictationPhase {
    IDLE,
    PREPARING_MODEL,
    RECORDING,
    FINALIZING,
    IMPORTING,
}

data class DictationUiSnapshot(
    val phase: DictationPhase = DictationPhase.IDLE,
    val committedText: String = "",
    val partialText: String = "",
    val lastDurationSeconds: Int = 0,
    val errorMessage: String? = null,
) {
    val isBusy: Boolean
        get() = phase == DictationPhase.PREPARING_MODEL ||
            phase == DictationPhase.FINALIZING ||
            phase == DictationPhase.IMPORTING
    val isRecording: Boolean
        get() = phase == DictationPhase.RECORDING
}

/**
 * Coordinates live microphone recording, periodic speech-gated partial Whisper inference,
 * final full-pass commit on stop, and offline imported audio transcription.
 */
class LiveDictationCoordinator(
    private val engine: SpeechTranscriptionEngine,
    private val cacheDir: File,
    private val scope: CoroutineScope,
    private val partialIntervalMs: Long = 3_000L,
    private val startCapture: (CoroutineScope) -> Result<Unit>,
    private val hasRecentSpeech: () -> Boolean,
    private val clearSpeechFlag: () -> Unit,
    private val snapshotRecentWav: (File) -> Boolean,
    private val stopAndSaveWav: (File) -> Int?,
    private val cancelCapture: () -> Unit,
) {
    constructor(
        engine: SpeechTranscriptionEngine,
        recorder: MicrophoneRecorder,
        cacheDir: File,
        scope: CoroutineScope,
        partialIntervalMs: Long = 3_000L,
    ) : this(
        engine = engine,
        cacheDir = cacheDir,
        scope = scope,
        partialIntervalMs = partialIntervalMs,
        startCapture = { recorder.start(it) },
        hasRecentSpeech = { recorder.hasRecentSpeech() },
        clearSpeechFlag = { recorder.clearSpeechFlag() },
        snapshotRecentWav = { dest -> recorder.snapshotRecentWav(dest, maxSeconds = 25) },
        stopAndSaveWav = { dest -> recorder.stopAndSaveWav(dest)?.durationSeconds },
        cancelCapture = { recorder.cancel() },
    )

    private val _state = MutableStateFlow(DictationUiSnapshot())
    val state: StateFlow<DictationUiSnapshot> = _state.asStateFlow()

    private val partialBusy = AtomicBoolean(false)
    private var partialJob: Job? = null
    private var activeJob: Job? = null
    private val sessionIdPrefix = System.identityHashCode(this).toString()

    fun startRecording(modelFile: File, languageCode: String) {
        if (_state.value.isRecording || _state.value.isBusy) return
        if (!engine.isRuntimeSupported()) {
            _state.value = _state.value.copy(
                phase = DictationPhase.IDLE,
                errorMessage = TranscriptionError.UnsupportedAbi(engine.supportedAbiSummary()).userMessage(),
            )
            return
        }

        _state.value = _state.value.copy(
            phase = DictationPhase.PREPARING_MODEL,
            partialText = "",
            errorMessage = null,
        )

        activeJob = scope.launch {
            val loaded = engine.ensureModelLoaded(modelFile)
            if (loaded.isFailure) {
                _state.value = _state.value.copy(
                    phase = DictationPhase.IDLE,
                    errorMessage = loaded.exceptionOrNull()?.message
                        ?: TranscriptionError.ModelLoadFailed("Unknown error").userMessage(),
                )
                return@launch
            }

            val captureStarted = startCapture(scope)
            if (captureStarted.isFailure) {
                _state.value = _state.value.copy(
                    phase = DictationPhase.IDLE,
                    errorMessage = captureStarted.exceptionOrNull()?.message
                        ?: "Could not start microphone.",
                )
                return@launch
            }

            _state.value = _state.value.copy(
                phase = DictationPhase.RECORDING,
                partialText = "",
                errorMessage = null,
            )

            partialJob?.cancel()
            partialJob = scope.launch {
                val partialWav = File(cacheDir, "voicely_partial_$sessionIdPrefix.wav")
                while (isActive && _state.value.phase == DictationPhase.RECORDING) {
                    delay(partialIntervalMs)
                    if (!isActive || _state.value.phase != DictationPhase.RECORDING) break
                    if (!hasRecentSpeech() || !partialBusy.compareAndSet(false, true)) continue
                    try {
                        clearSpeechFlag()
                        val wrote = snapshotRecentWav(partialWav)
                        if (wrote) {
                            when (val out = engine.transcribe(partialWav, languageCode)) {
                                is TranscriptionOutcome.Success -> {
                                    if (_state.value.phase == DictationPhase.RECORDING && out.text.isNotBlank()) {
                                        _state.value = _state.value.copy(partialText = out.text)
                                    }
                                }
                                is TranscriptionOutcome.Failure -> {
                                    // Keep recording alive; final pass reports errors if persistent
                                }
                            }
                        }
                    } finally {
                        partialWav.delete()
                        partialBusy.set(false)
                    }
                }
            }
        }
    }

    fun stopAndFinalize(
        languageCode: String,
        onFinalized: (String) -> Unit = {},
    ) {
        if (_state.value.phase != DictationPhase.RECORDING) return
        partialJob?.cancel()
        partialJob = null

        val finalWav = File(cacheDir, "voicely_final_$sessionIdPrefix.wav")
        val durationSeconds = stopAndSaveWav(finalWav)
        if (durationSeconds == null) {
            finalWav.delete()
            _state.value = _state.value.copy(
                phase = DictationPhase.IDLE,
                partialText = "",
            )
            return
        }

        _state.value = _state.value.copy(
            phase = DictationPhase.FINALIZING,
            lastDurationSeconds = durationSeconds,
        )

        activeJob = scope.launch {
            try {
                when (val out = engine.transcribe(finalWav, languageCode)) {
                    is TranscriptionOutcome.Success -> {
                        val finalized = out.text
                        val combined = appendText(_state.value.committedText, finalized)
                        _state.value = _state.value.copy(
                            phase = DictationPhase.IDLE,
                            committedText = combined,
                            partialText = "",
                            errorMessage = null,
                        )
                        if (finalized.isNotBlank()) {
                            onFinalized(finalized)
                        }
                    }
                    is TranscriptionOutcome.Failure -> {
                        _state.value = _state.value.copy(
                            phase = DictationPhase.IDLE,
                            partialText = "",
                            errorMessage = out.error.userMessage(),
                        )
                    }
                }
            } finally {
                finalWav.delete()
            }
        }
    }

    fun transcribeImportedWav(
        modelFile: File,
        wavFile: File,
        durationSeconds: Int,
        languageCode: String,
    ) {
        if (_state.value.isRecording || _state.value.isBusy) return
        if (!engine.isRuntimeSupported()) {
            wavFile.delete()
            _state.value = _state.value.copy(
                phase = DictationPhase.IDLE,
                errorMessage = TranscriptionError.UnsupportedAbi(engine.supportedAbiSummary()).userMessage(),
            )
            return
        }

        _state.value = _state.value.copy(
            phase = DictationPhase.IMPORTING,
            errorMessage = null,
        )

        activeJob = scope.launch {
            try {
                val loaded = engine.ensureModelLoaded(modelFile)
                if (loaded.isFailure) {
                    _state.value = _state.value.copy(
                        phase = DictationPhase.IDLE,
                        errorMessage = loaded.exceptionOrNull()?.message
                            ?: TranscriptionError.ModelLoadFailed("Unknown error").userMessage(),
                    )
                    return@launch
                }
                when (val out = engine.transcribe(wavFile, languageCode)) {
                    is TranscriptionOutcome.Success -> {
                        val combined = appendText(_state.value.committedText, out.text)
                        _state.value = _state.value.copy(
                            phase = DictationPhase.IDLE,
                            committedText = combined,
                            partialText = "",
                            lastDurationSeconds = durationSeconds,
                            errorMessage = if (out.text.isBlank()) TranscriptionError.EmptyAudio.userMessage() else null,
                        )
                    }
                    is TranscriptionOutcome.Failure -> {
                        _state.value = _state.value.copy(
                            phase = DictationPhase.IDLE,
                            errorMessage = out.error.userMessage(),
                        )
                    }
                }
            } finally {
                wavFile.delete()
            }
        }
    }

    fun clearTranscript() {
        _state.value = _state.value.copy(
            committedText = "",
            partialText = "",
            lastDurationSeconds = 0,
            errorMessage = null,
        )
    }

    fun dismissError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun cancelActive() {
        partialJob?.cancel()
        partialJob = null
        activeJob?.cancel()
        activeJob = null
        cancelCapture()
        File(cacheDir, "voicely_partial_$sessionIdPrefix.wav").delete()
        File(cacheDir, "voicely_final_$sessionIdPrefix.wav").delete()
        _state.value = _state.value.copy(
            phase = DictationPhase.IDLE,
            partialText = "",
        )
    }

    private fun appendText(existing: String, addition: String): String {
        val a = existing.trim()
        val b = addition.trim()
        if (b.isEmpty()) return a
        if (a.isEmpty()) return b
        return "$a $b"
    }
}

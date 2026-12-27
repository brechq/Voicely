package com.brechq.voicely.core.whisper

import android.content.Context
import android.os.Build
import dev.ffmpegkit.whisper.Whisper
import dev.ffmpegkit.whisper.WhisperConfig
import dev.ffmpegkit.whisper.WhisperModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Thread-safe, ABI-guarded wrapper over dev.ffmpegkit-maintained:whisper-android:1.0.0.
 * Serializes all JNI calls on a dedicated single-thread dispatcher under a Mutex.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class WhisperAndroidEngine(
    private val context: Context,
) : SpeechTranscriptionEngine {

    private val mutex = Mutex()
    private val nativeDispatcher = Dispatchers.Default.limitedParallelism(1)

    private var loadedModel: WhisperModel? = null
    private var loadedPath: String? = null

    override fun isRuntimeSupported(): Boolean =
        Build.SUPPORTED_ABIS.any { it.equals("arm64-v8a", ignoreCase = true) }

    override fun supportedAbiSummary(): String =
        Build.SUPPORTED_ABIS.joinToString(", ").ifBlank { "unknown" }

    override suspend fun ensureModelLoaded(modelFile: File): Result<Unit> = mutex.withLock {
        withContext(nativeDispatcher) {
            if (!isRuntimeSupported()) {
                return@withContext Result.failure(
                    IllegalStateException(
                        TranscriptionError.UnsupportedAbi(supportedAbiSummary()).userMessage(),
                    ),
                )
            }
            if (!modelFile.exists() || modelFile.length() == 0L) {
                return@withContext Result.failure(
                    IllegalStateException(TranscriptionError.ModelNotFound.userMessage()),
                )
            }

            val current = loadedModel
            if (current != null && current.isValid && loadedPath == modelFile.absolutePath) {
                return@withContext Result.success(Unit)
            }

            releaseLocked()

            try {
                val model = Whisper.loadModel(context.applicationContext, modelFile.absolutePath)
                loadedModel = model
                loadedPath = modelFile.absolutePath
                Result.success(Unit)
            } catch (e: UnsatisfiedLinkError) {
                Result.failure(
                    IllegalStateException(
                        TranscriptionError.UnsupportedAbi(supportedAbiSummary()).userMessage(),
                        e,
                    ),
                )
            } catch (e: Throwable) {
                Result.failure(
                    IllegalStateException(
                        e.message?.takeIf { it.isNotBlank() } ?: "Could not initialize native Whisper model.",
                        e,
                    ),
                )
            }
        }
    }

    override suspend fun transcribe(wavFile: File, languageCode: String): TranscriptionOutcome =
        mutex.withLock {
            withContext(nativeDispatcher) {
                if (!isRuntimeSupported()) {
                    return@withContext TranscriptionOutcome.Failure(
                        TranscriptionError.UnsupportedAbi(supportedAbiSummary()),
                    )
                }
                val model = loadedModel
                if (model == null || !model.isValid) {
                    return@withContext TranscriptionOutcome.Failure(TranscriptionError.ModelNotFound)
                }
                if (!wavFile.exists() || wavFile.length() <= 44L) {
                    return@withContext TranscriptionOutcome.Failure(TranscriptionError.EmptyAudio)
                }

                try {
                    val threads = Runtime.getRuntime().availableProcessors().coerceIn(2, 6)
                    val config = WhisperConfig(
                        language = if (languageCode.isBlank()) "auto" else languageCode,
                        translate = false,
                        threads = threads,
                        maxSegmentLength = 0,
                        printTimestamps = false,
                    )
                    val result = Whisper.transcribe(model, wavFile.absolutePath, config)
                    val cleaned = cleanTranscript(result.text)
                    TranscriptionOutcome.Success(
                        text = cleaned,
                        processingTimeMs = result.processingTimeMs,
                    )
                } catch (e: UnsatisfiedLinkError) {
                    TranscriptionOutcome.Failure(
                        TranscriptionError.UnsupportedAbi(supportedAbiSummary()),
                    )
                } catch (e: Throwable) {
                    TranscriptionOutcome.Failure(
                        TranscriptionError.TranscriptionFailed(
                            e.message?.takeIf { it.isNotBlank() } ?: "Native inference error",
                        ),
                    )
                }
            }
        }

    override suspend fun release() = mutex.withLock {
        withContext(nativeDispatcher) {
            releaseLocked()
        }
    }

    override suspend fun releaseIfPathMatches(path: String) = mutex.withLock {
        withContext(nativeDispatcher) {
            if (loadedPath == path) {
                releaseLocked()
            }
        }
    }

    private fun releaseLocked() {
        val current = loadedModel
        loadedModel = null
        loadedPath = null
        if (current != null && current.isValid) {
            runCatching { Whisper.releaseModel(current) }
        }
    }

    companion object {
        private val NON_SPEECH_TOKEN_REGEX = Regex("\\[[A-Z_\\s]+]|\\([a-z\\s]+\\)")

        fun cleanTranscript(raw: String): String {
            val withoutNoise = raw.replace(NON_SPEECH_TOKEN_REGEX, " ")
            return withoutNoise
                .replace(Regex("\\s+"), " ")
                .trim()
        }
    }
}

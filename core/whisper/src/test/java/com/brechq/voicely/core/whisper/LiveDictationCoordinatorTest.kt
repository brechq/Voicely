package com.brechq.voicely.core.whisper

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

@OptIn(ExperimentalCoroutinesApi::class)
class LiveDictationCoordinatorTest {

    private class FakeEngine(
        var supported: Boolean = true,
        var nextText: String = "hello world",
        var failError: TranscriptionError? = null,
    ) : SpeechTranscriptionEngine {
        override fun isRuntimeSupported(): Boolean = supported
        override fun supportedAbiSummary(): String = if (supported) "arm64-v8a" else "x86_64"
        override suspend fun ensureModelLoaded(modelFile: File): Result<Unit> = Result.success(Unit)
        override suspend fun transcribe(wavFile: File, languageCode: String): TranscriptionOutcome {
            val err = failError
            return if (err != null) {
                TranscriptionOutcome.Failure(err)
            } else {
                TranscriptionOutcome.Success(nextText, 42L)
            }
        }
        override suspend fun release() {}
        override suspend fun releaseIfPathMatches(path: String) {}
    }

    @Test
    fun startEmitPartialStopFinalizeCommitsTranscript() = runTest {
        val tempDir = createTempDirectory("voicely_coord_test").toFile()
        val fakeModel = File(tempDir, "ggml-base-q5_1.bin").apply { writeBytes(ByteArray(128)) }
        val engine = FakeEngine(nextText = "partial preview")
        val coordinator = LiveDictationCoordinator(
            engine = engine,
            cacheDir = tempDir,
            scope = this,
            partialIntervalMs = 500L,
            startCapture = { Result.success(Unit) },
            hasRecentSpeech = { true },
            clearSpeechFlag = {},
            snapshotRecentWav = { f -> f.writeBytes(ByteArray(128)); true },
            stopAndSaveWav = { f -> f.writeBytes(ByteArray(128)); 2 },
            cancelCapture = {},
        )

        coordinator.startRecording(fakeModel, "en")
        runCurrent()
        assertEquals(DictationPhase.RECORDING, coordinator.state.value.phase)

        advanceTimeBy(550L)
        runCurrent()
        assertEquals("partial preview", coordinator.state.value.partialText)

        engine.nextText = "final committed transcript"
        var finalizedCallbackText = ""
        coordinator.stopAndFinalize("en") { finalizedCallbackText = it }
        runCurrent()

        assertEquals(DictationPhase.IDLE, coordinator.state.value.phase)
        assertEquals("final committed transcript", coordinator.state.value.committedText)
        assertEquals("final committed transcript", finalizedCallbackText)
        assertEquals("", coordinator.state.value.partialText)
        assertNull(coordinator.state.value.errorMessage)
        tempDir.deleteRecursively()
    }

    @Test
    fun unsupportedAbiReportsClearErrorWithoutStartingCapture() = runTest {
        val tempDir = createTempDirectory("voicely_abi_test").toFile()
        val fakeModel = File(tempDir, "ggml-base-q5_1.bin").apply { writeBytes(ByteArray(128)) }
        var captureCalled = false
        val coordinator = LiveDictationCoordinator(
            engine = FakeEngine(supported = false),
            cacheDir = tempDir,
            scope = this,
            partialIntervalMs = 500L,
            startCapture = { captureCalled = true; Result.success(Unit) },
            hasRecentSpeech = { false },
            clearSpeechFlag = {},
            snapshotRecentWav = { false },
            stopAndSaveWav = { null },
            cancelCapture = {},
        )

        coordinator.startRecording(fakeModel, "auto")
        runCurrent()
        assertEquals(false, captureCalled)
        assertTrue(coordinator.state.value.errorMessage!!.contains("arm64-v8a"))
        tempDir.deleteRecursively()
    }
}

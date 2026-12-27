package com.brechq.voicely.core.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.Arrays

class MicrophoneRecorder(
    private val barCount: Int = 28,
) {
    private val waveformAnalyzer = WaveformAnalyzer(barCount = barCount)
    private val bufferLock = Any()

    private var pcmBuffer = ShortArray(AudioConfig.SAMPLE_RATE_HZ * 10)
    private var totalSamplesWritten = 0

    private var audioRecord: AudioRecord? = null
    private var captureJob: Job? = null
    private var startTimeMs: Long = 0L

    private val _amplitudes = MutableStateFlow(List(barCount) { 0f })
    val amplitudes: StateFlow<List<Float>> = _amplitudes.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds: StateFlow<Int> = _elapsedSeconds.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    fun hasRecentSpeech(): Boolean = waveformAnalyzer.hasSpeechSinceLastReset()

    fun clearSpeechFlag() {
        waveformAnalyzer.resetSpeechFlag()
    }

    fun recordedSampleCount(): Int = synchronized(bufferLock) { totalSamplesWritten }

    @SuppressLint("MissingPermission")
    fun start(scope: CoroutineScope): Result<Unit> {
        if (_isRecording.value) return Result.success(Unit)

        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val encoding = AudioFormat.ENCODING_PCM_16BIT
        val minBufBytes = AudioRecord.getMinBufferSize(
            AudioConfig.SAMPLE_RATE_HZ,
            channelConfig,
            encoding,
        )
        if (minBufBytes <= 0) {
            return Result.failure(IllegalStateException("Audio input is unavailable on this device"))
        }

        val bufferSizeBytes = maxOf(minBufBytes * 2, AudioConfig.SAMPLE_RATE_HZ)
        val record = createAudioRecord(bufferSizeBytes)
            ?: return Result.failure(IllegalStateException("Could not initialize microphone"))

        synchronized(bufferLock) {
            pcmBuffer = ShortArray(AudioConfig.SAMPLE_RATE_HZ * 10)
            totalSamplesWritten = 0
        }
        waveformAnalyzer.reset()
        _amplitudes.value = waveformAnalyzer.currentBars()
        _elapsedSeconds.value = 0

        return runCatching {
            record.startRecording()
            if (record.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
                record.release()
                error("Microphone permission denied or hardware busy")
            }
            audioRecord = record
            startTimeMs = System.currentTimeMillis()
            _isRecording.value = true

            captureJob = scope.launch(Dispatchers.IO) {
                val readBuf = ShortArray(1024)
                while (isActive && _isRecording.value) {
                    val readCount = record.read(readBuf, 0, readBuf.size)
                    if (readCount > 0) {
                        appendSamples(readBuf, readCount)
                        _amplitudes.value = waveformAnalyzer.pushSamples(readBuf, readCount)
                        val elapsed = ((System.currentTimeMillis() - startTimeMs) / 1000L).toInt()
                        if (elapsed != _elapsedSeconds.value) {
                            _elapsedSeconds.value = elapsed
                        }
                    } else if (readCount == AudioRecord.ERROR_INVALID_OPERATION ||
                        readCount == AudioRecord.ERROR_BAD_VALUE
                    ) {
                        break
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun createAudioRecord(bufferSizeBytes: Int): AudioRecord? {
        val sources = listOf(
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            MediaRecorder.AudioSource.MIC,
        )
        for (source in sources) {
            val candidate = runCatching {
                AudioRecord(
                    source,
                    AudioConfig.SAMPLE_RATE_HZ,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSizeBytes,
                )
            }.getOrNull()
            if (candidate != null && candidate.state == AudioRecord.STATE_INITIALIZED) {
                return candidate
            }
            candidate?.release()
        }
        return null
    }

    private fun appendSamples(samples: ShortArray, count: Int) {
        synchronized(bufferLock) {
            if (totalSamplesWritten >= AudioConfig.MAX_SAMPLES) return
            val allowedCount = minOf(count, AudioConfig.MAX_SAMPLES - totalSamplesWritten)
            val required = totalSamplesWritten + allowedCount
            if (required > pcmBuffer.size) {
                val newSize = minOf(
                    AudioConfig.MAX_SAMPLES,
                    maxOf(required, pcmBuffer.size * 2),
                )
                pcmBuffer = Arrays.copyOf(pcmBuffer, newSize)
            }
            System.arraycopy(samples, 0, pcmBuffer, totalSamplesWritten, allowedCount)
            totalSamplesWritten += allowedCount
        }
    }

    /**
     * Snapshots the most recent [maxSeconds] of recorded PCM into [destFile] without stopping capture.
     */
    fun snapshotRecentWav(destFile: File, maxSeconds: Int = 25): Boolean {
        val slice = synchronized(bufferLock) {
            if (totalSamplesWritten < AudioConfig.SAMPLE_RATE_HZ / 2) return false
            val maxSamples = maxSeconds * AudioConfig.SAMPLE_RATE_HZ
            val start = (totalSamplesWritten - maxSamples).coerceAtLeast(0)
            Arrays.copyOfRange(pcmBuffer, start, totalSamplesWritten)
        }
        WavFileWriter.writePcm16Wav(slice, destFile, sampleRate = AudioConfig.SAMPLE_RATE_HZ)
        return true
    }

    fun stopAndSaveWav(destFile: File): RecordingArtifact? {
        val wasRecording = _isRecording.value
        _isRecording.value = false
        captureJob?.cancel()
        captureJob = null
        releaseRecord()

        val snapshot = synchronized(bufferLock) {
            if (!wasRecording && totalSamplesWritten == 0) {
                return null
            }
            if (totalSamplesWritten < AudioConfig.SAMPLE_RATE_HZ / 4) {
                return null
            }
            Arrays.copyOf(pcmBuffer, totalSamplesWritten)
        }

        waveformAnalyzer.reset()
        _amplitudes.value = waveformAnalyzer.currentBars()

        WavFileWriter.writePcm16Wav(snapshot, destFile, sampleRate = AudioConfig.SAMPLE_RATE_HZ)
        val durationSec = (snapshot.size / AudioConfig.SAMPLE_RATE_HZ).coerceAtLeast(1)
        return RecordingArtifact(
            filePath = destFile.absolutePath,
            sampleCount = snapshot.size,
            durationSeconds = durationSec,
        )
    }

    fun cancel() {
        _isRecording.value = false
        captureJob?.cancel()
        captureJob = null
        releaseRecord()
        synchronized(bufferLock) {
            totalSamplesWritten = 0
        }
        waveformAnalyzer.reset()
        _amplitudes.value = waveformAnalyzer.currentBars()
        _elapsedSeconds.value = 0
    }

    private fun releaseRecord() {
        val record = audioRecord
        audioRecord = null
        if (record != null) {
            runCatching {
                if (record.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    record.stop()
                }
            }
            runCatching { record.release() }
        }
    }
}

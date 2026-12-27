package com.brechq.voicely.core.audio

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.floor

class AudioImportException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Offline decoder converting WAV/MP3/M4A/AAC/OGG/FLAC files selected via Android SAF
 * into 16 kHz mono PCM16 WAV files for Whisper inference.
 */
class AudioFileImporter(
    private val context: Context,
) {
    suspend fun importToWav16kMono(uri: Uri, outputFile: File): RecordingArtifact =
        withContext(Dispatchers.IO) {
            val extractor = MediaExtractor()
            var codec: MediaCodec? = null
            try {
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                    extractor.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                } ?: throw AudioImportException("Unable to open the selected audio file.")

                var trackIndex = -1
                var inputFormat: MediaFormat? = null
                for (i in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(i)
                    val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                    if (mime.startsWith("audio/")) {
                        trackIndex = i
                        inputFormat = format
                        break
                    }
                }
                if (trackIndex < 0 || inputFormat == null) {
                    throw AudioImportException("No audio track found in the selected file.")
                }

                extractor.selectTrack(trackIndex)
                val mime = inputFormat.getString(MediaFormat.KEY_MIME)
                    ?: throw AudioImportException("Unsupported audio format.")

                var sampleRate = inputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                var channelCount = inputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)

                codec = MediaCodec.createDecoderByType(mime)
                codec.configure(inputFormat, null, null, 0)
                codec.start()

                val bufferInfo = MediaCodec.BufferInfo()
                val decodedMono = ShortArrayBuilder(initialCapacity = AudioConfig.SAMPLE_RATE_HZ * 15)
                var inputEos = false
                var outputEos = false
                val timeoutUs = 10_000L

                while (!outputEos) {
                    if (!inputEos) {
                        val inputIndex = codec.dequeueInputBuffer(timeoutUs)
                        if (inputIndex >= 0) {
                            val inputBuffer = codec.getInputBuffer(inputIndex) ?: continue
                            val sampleSize = extractor.readSampleData(inputBuffer, 0)
                            if (sampleSize < 0) {
                                codec.queueInputBuffer(
                                    inputIndex,
                                    0,
                                    0,
                                    0L,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM,
                                )
                                inputEos = true
                            } else {
                                codec.queueInputBuffer(
                                    inputIndex,
                                    0,
                                    sampleSize,
                                    extractor.sampleTime,
                                    0,
                                )
                                extractor.advance()
                            }
                        }
                    }

                    val outputIndex = codec.dequeueOutputBuffer(bufferInfo, timeoutUs)
                    when {
                        outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            val outFormat = codec.outputFormat
                            if (outFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                                sampleRate = outFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                            }
                            if (outFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                                channelCount = outFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                            }
                        }
                        outputIndex >= 0 -> {
                            val outBuffer = codec.getOutputBuffer(outputIndex)
                            if (outBuffer != null && bufferInfo.size > 0) {
                                outBuffer.position(bufferInfo.offset)
                                outBuffer.limit(bufferInfo.offset + bufferInfo.size)
                                appendDownmixedMono(outBuffer, channelCount, decodedMono)
                            }
                            codec.releaseOutputBuffer(outputIndex, false)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                outputEos = true
                            }
                        }
                    }
                    if (decodedMono.size > AudioConfig.MAX_SAMPLES * 4) {
                        break
                    }
                }

                if (decodedMono.size == 0) {
                    throw AudioImportException("The selected audio file contains no decodable audio.")
                }

                val monoSamples = decodedMono.toShortArray()
                val resampled = resampleLinear(
                    input = monoSamples,
                    sourceRate = sampleRate,
                    targetRate = AudioConfig.SAMPLE_RATE_HZ,
                )

                val cappedSamples = if (resampled.size > AudioConfig.MAX_SAMPLES) {
                    resampled.copyOf(AudioConfig.MAX_SAMPLES)
                } else {
                    resampled
                }

                WavFileWriter.writePcm16Wav(
                    samples = cappedSamples,
                    outputFile = outputFile,
                    sampleRate = AudioConfig.SAMPLE_RATE_HZ,
                )
                RecordingArtifact(
                    filePath = outputFile.absolutePath,
                    sampleCount = cappedSamples.size,
                    durationSeconds = (cappedSamples.size / AudioConfig.SAMPLE_RATE_HZ).coerceAtLeast(1),
                )
            } catch (e: AudioImportException) {
                throw e
            } catch (e: Exception) {
                throw AudioImportException("Could not decode audio file: ${e.message ?: "unknown error"}", e)
            } finally {
                runCatching { codec?.stop() }
                runCatching { codec?.release() }
                runCatching { extractor.release() }
            }
        }

    private fun appendDownmixedMono(
        buffer: ByteBuffer,
        channelCount: Int,
        out: ShortArrayBuilder,
    ) {
        val channels = channelCount.coerceAtLeast(1)
        val shortBuffer = buffer.slice().order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        val totalShorts = shortBuffer.remaining()
        val frames = totalShorts / channels
        for (f in 0 until frames) {
            var acc = 0
            for (c in 0 until channels) {
                acc += shortBuffer.get().toInt()
            }
            out.add((acc / channels).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort())
        }
    }

    internal fun resampleLinear(
        input: ShortArray,
        sourceRate: Int,
        targetRate: Int,
    ): ShortArray {
        if (input.isEmpty() || sourceRate <= 0 || sourceRate == targetRate) return input
        val ratio = sourceRate.toDouble() / targetRate.toDouble()
        val outSize = (input.size / ratio).toInt().coerceAtLeast(1)
        val output = ShortArray(outSize)
        for (i in 0 until outSize) {
            val srcPos = i * ratio
            val idx0 = floor(srcPos).toInt().coerceIn(0, input.lastIndex)
            val idx1 = (idx0 + 1).coerceAtMost(input.lastIndex)
            val frac = (srcPos - idx0).toFloat()
            val sample = input[idx0] + (input[idx1] - input[idx0]) * frac
            output[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return output
    }

    private class ShortArrayBuilder(initialCapacity: Int) {
        private var data = ShortArray(initialCapacity.coerceAtLeast(1024))
        var size: Int = 0
            private set

        fun add(value: Short) {
            if (size >= data.size) {
                data = data.copyOf(data.size * 2)
            }
            data[size++] = value
        }

        fun toShortArray(): ShortArray = data.copyOf(size)
    }
}

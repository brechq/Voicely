package com.brechq.voicely.core.models

import android.content.Context
import android.os.StatFs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

sealed interface ModelDownloadState {
    data object NotInstalled : ModelDownloadState
    data class Downloading(
        val bytesDownloaded: Long,
        val totalBytes: Long,
    ) : ModelDownloadState {
        val progress: Float
            get() = if (totalBytes > 0L) {
                (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
    }

    data class Installed(val fileSizeBytes: Long) : ModelDownloadState
    data class Error(val message: String) : ModelDownloadState
}

class ModelManager(
    private val context: Context,
    private val onModelDeleted: (String) -> Unit = {},
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val modelsDir: File = File(context.filesDir, "models").apply { mkdirs() }
    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val activeCalls = ConcurrentHashMap<String, Call>()

    private val _states = MutableStateFlow<Map<String, ModelDownloadState>>(emptyMap())
    val states: StateFlow<Map<String, ModelDownloadState>> = _states.asStateFlow()

    init {
        refreshInstalledStates()
    }

    fun refreshInstalledStates() {
        val updated = buildMap<String, ModelDownloadState> {
            ModelCatalog.ALL.forEach { spec ->
                val current = _states.value[spec.id]
                if (current is ModelDownloadState.Downloading) {
                    put(spec.id, current)
                } else {
                    val file = getModelFile(spec)
                    if (file != null && file.exists() && file.length() > 1024L * 1024L) {
                        put(spec.id, ModelDownloadState.Installed(file.length()))
                    } else {
                        put(spec.id, ModelDownloadState.NotInstalled)
                    }
                }
            }
        }
        _states.value = updated
    }

    fun getModelFile(spec: ModelSpec): File? {
        if (!spec.isAvailable || spec.fileName.isBlank()) return null
        return File(modelsDir, spec.fileName)
    }

    fun getInstalledModelFile(modelId: String?): File? {
        val spec = ModelCatalog.findById(modelId) ?: return null
        val file = getModelFile(spec) ?: return null
        return file.takeIf { it.exists() && it.length() > 1024L * 1024L }
    }

    fun firstInstalledModelId(): String? =
        ModelCatalog.ALL.firstOrNull { getInstalledModelFile(it.id) != null }?.id

    fun startDownload(
        spec: ModelSpec,
        onInstalled: (ModelSpec) -> Unit = {},
    ) {
        val url = spec.downloadUrl ?: return
        val destFile = getModelFile(spec) ?: return
        if (activeJobs.containsKey(spec.id)) return

        val requiredWithMargin = spec.sizeBytes + 50L * 1024L * 1024L
        val availableBytes = runCatching {
            StatFs(modelsDir.absolutePath).availableBytes
        }.getOrDefault(Long.MAX_VALUE)

        if (availableBytes < requiredWithMargin) {
            setState(
                spec.id,
                ModelDownloadState.Error("Not enough storage space. Need about ${spec.sizeLabel} free."),
            )
            return
        }

        val partFile = File(modelsDir, "${spec.fileName}.part")
        setState(spec.id, ModelDownloadState.Downloading(0L, spec.sizeBytes))

        val job = scope.launch {
            try {
                if (partFile.exists()) partFile.delete()
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Voicely-Android/1.0")
                    .build()

                val call = client.newCall(request)
                activeCalls[spec.id] = call

                call.execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IOException("Download failed (HTTP ${response.code})")
                    }
                    val body = response.body ?: throw IOException("Empty server response")
                    val contentLength = body.contentLength().takeIf { it > 0L } ?: spec.sizeBytes
                    var downloaded = 0L
                    var lastEmitMs = 0L

                    body.byteStream().use { input ->
                        FileOutputStream(partFile).use { output ->
                            val buffer = ByteArray(32 * 1024)
                            while (isActive) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                val now = System.currentTimeMillis()
                                if (now - lastEmitMs >= 100L || downloaded == contentLength) {
                                    lastEmitMs = now
                                    setState(
                                        spec.id,
                                        ModelDownloadState.Downloading(downloaded, contentLength),
                                    )
                                }
                            }
                            output.flush()
                        }
                    }

                    if (!isActive) {
                        partFile.delete()
                        setState(spec.id, ModelDownloadState.NotInstalled)
                        return@launch
                    }

                    val expectedMin = (contentLength * 0.95).toLong()
                    if (downloaded < expectedMin) {
                        partFile.delete()
                        throw IOException("Incomplete download (${formatMb(downloaded)} of ${formatMb(contentLength)})")
                    }

                    if (destFile.exists()) destFile.delete()
                    if (!partFile.renameTo(destFile)) {
                        partFile.copyTo(destFile, overwrite = true)
                        partFile.delete()
                    }
                    setState(spec.id, ModelDownloadState.Installed(destFile.length()))
                    onInstalled(spec)
                }
            } catch (e: CancellationException) {
                partFile.delete()
                setState(spec.id, ModelDownloadState.NotInstalled)
                throw e
            } catch (e: Exception) {
                partFile.delete()
                if (isActive) {
                    setState(
                        spec.id,
                        ModelDownloadState.Error(
                            e.message?.takeIf { it.isNotBlank() } ?: "Download failed. Check your connection.",
                        ),
                    )
                } else {
                    setState(spec.id, ModelDownloadState.NotInstalled)
                }
            } finally {
                activeCalls.remove(spec.id)
                activeJobs.remove(spec.id)
            }
        }
        activeJobs[spec.id] = job
    }

    fun cancelDownload(modelId: String) {
        activeCalls.remove(modelId)?.cancel()
        activeJobs.remove(modelId)?.cancel()
        ModelCatalog.findById(modelId)?.let { spec ->
            File(modelsDir, "${spec.fileName}.part").delete()
        }
        setState(modelId, ModelDownloadState.NotInstalled)
    }

    fun deleteModel(modelId: String): Boolean {
        cancelDownload(modelId)
        val spec = ModelCatalog.findById(modelId) ?: return false
        val file = getModelFile(spec) ?: return false
        val deleted = if (file.exists()) file.delete() else true
        if (deleted) {
            setState(modelId, ModelDownloadState.NotInstalled)
            onModelDeleted(modelId)
        }
        return deleted
    }

    private fun setState(modelId: String, state: ModelDownloadState) {
        _states.update { current -> current + (modelId to state) }
    }

    private fun formatMb(bytes: Long): String = "${bytes / (1024 * 1024)} MB"
}

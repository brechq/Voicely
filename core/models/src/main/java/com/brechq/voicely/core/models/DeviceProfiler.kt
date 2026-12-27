package com.brechq.voicely.core.models

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

enum class SpeedTier(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High");

    companion object {
        fun fromLabel(label: String?): SpeedTier =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: MEDIUM
    }
}

data class DeviceProfile(
    val ramGb: Int,
    val cpuCores: Int,
    val speedTier: SpeedTier,
    val benchmarkMs: Long,
    val primaryAbi: String,
    val isArm64: Boolean,
    val matchedTierCount: Int,
    val recommendedModelId: String,
)

data class ModelRecommendation(
    val matchedTierCount: Int,
    val recommendedModelId: String,
    val compatibleTierIds: Set<String>,
)

class DeviceProfiler(
    private val context: Context,
) {
    suspend fun scanAndBenchmark(): DeviceProfile = withContext(Dispatchers.Default) {
        val ramGb = readTotalRamGb()
        val cpuCores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val abis = Build.SUPPORTED_ABIS.toList()
        val primaryAbi = abis.firstOrNull().orEmpty().ifEmpty { "unknown" }
        val isArm64 = abis.any { it.equals("arm64-v8a", ignoreCase = true) }

        val benchmarkMs = runBoundedMatrixBenchmark()
        val speedTier = classifyBenchmark(benchmarkMs, cpuCores)
        val recommendation = recommend(ramGb, cpuCores, speedTier)

        DeviceProfile(
            ramGb = ramGb,
            cpuCores = cpuCores,
            speedTier = speedTier,
            benchmarkMs = benchmarkMs,
            primaryAbi = primaryAbi,
            isArm64 = isArm64,
            matchedTierCount = recommendation.matchedTierCount,
            recommendedModelId = recommendation.recommendedModelId,
        )
    }

    private fun readTotalRamGb(): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(info)
        val bytes = info.totalMem
        if (bytes <= 0L) return 4
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        return gb.roundToInt().coerceAtLeast(1)
    }

    /**
     * Bounded FP32 matrix-multiply micro-benchmark capped at 500ms wall time.
     * Measures raw CPU throughput on the current device without external calls or bloat.
     */
    private fun runBoundedMatrixBenchmark(): Long {
        val n = 64
        val a = FloatArray(n * n) { ((it % 17) + 1) * 0.05f }
        val b = FloatArray(n * n) { ((it % 13) + 1) * 0.04f }
        val c = FloatArray(n * n)

        val startNs = System.nanoTime()
        val maxNs = 500_000_000L
        var pass = 0
        while (pass < 12 && (System.nanoTime() - startNs) < maxNs) {
            for (i in 0 until n) {
                val iOff = i * n
                for (k in 0 until n) {
                    val aik = a[iOff + k]
                    val kOff = k * n
                    for (j in 0 until n) {
                        c[iOff + j] += aik * b[kOff + j]
                    }
                }
            }
            pass++
        }
        // Prevent dead-code elimination by reading accumulator checksum
        if (c[0] == Float.NaN) return 500L
        val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
        // Normalize to 12 passes if wall-time cap triggered early
        return if (pass in 1..11) (elapsedMs * 12L) / pass else elapsedMs
    }

    companion object {
        fun classifyBenchmark(benchmarkMs: Long, cpuCores: Int): SpeedTier = when {
            benchmarkMs < 85L && cpuCores >= 6 -> SpeedTier.HIGH
            benchmarkMs < 220L && cpuCores >= 4 -> SpeedTier.MEDIUM
            else -> SpeedTier.LOW
        }

        fun recommend(
            ramGb: Int,
            cpuCores: Int,
            speedTier: SpeedTier,
        ): ModelRecommendation = when {
            ramGb >= 6 && speedTier == SpeedTier.HIGH -> ModelRecommendation(
                matchedTierCount = 3,
                recommendedModelId = ModelCatalog.BALANCED_ID,
                compatibleTierIds = setOf(
                    ModelCatalog.LIGHT_ID,
                    ModelCatalog.BALANCED_ID,
                    ModelCatalog.HEAVY_ID,
                ),
            )
            ramGb >= 4 && speedTier != SpeedTier.LOW && cpuCores >= 4 -> ModelRecommendation(
                matchedTierCount = 2,
                recommendedModelId = ModelCatalog.BALANCED_ID,
                compatibleTierIds = setOf(
                    ModelCatalog.LIGHT_ID,
                    ModelCatalog.BALANCED_ID,
                ),
            )
            else -> ModelRecommendation(
                matchedTierCount = 1,
                recommendedModelId = ModelCatalog.LIGHT_ID,
                compatibleTierIds = setOf(ModelCatalog.LIGHT_ID),
            )
        }
    }
}

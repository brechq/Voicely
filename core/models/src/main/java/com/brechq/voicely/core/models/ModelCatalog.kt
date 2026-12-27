package com.brechq.voicely.core.models

enum class ModelTier(val badgeLabel: String) {
    LIGHT("LIGHT"),
    BALANCED("BALANCED"),
    HEAVY("HEAVY"),
    VARIATION("VARIATION"),
}

enum class ModelEngineType {
    WHISPER_GGML,
    ONNX_UNAVAILABLE,
}

data class ModelSpec(
    val id: String,
    val name: String,
    val tier: ModelTier,
    val fileName: String,
    val sizeBytes: Long,
    val sizeLabel: String,
    val formatLabel: String,
    val summary: String,
    val downloadUrl: String?,
    val minRamGb: Int,
    val engineType: ModelEngineType = ModelEngineType.WHISPER_GGML,
    val languageCoverage: String = "99 languages (multilingual)",
    val unavailableReason: String? = null,
) {
    val isAvailable: Boolean get() = engineType == ModelEngineType.WHISPER_GGML && downloadUrl != null
}

/**
 * Verified model catalog pointing to official ggerganov/whisper.cpp GGML quantized artifacts.
 * Exact byte sizes verified against Hugging Face API.
 */
object ModelCatalog {
    const val LIGHT_ID = "whisper-base-q5_1"
    const val BALANCED_ID = "whisper-small-q5_1"
    const val HEAVY_ID = "whisper-large-v3-turbo-q5_0"
    const val TINY_ID = "whisper-tiny-q5_1"
    const val MEDIUM_ID = "whisper-medium-q5_0"

    val RECOMMENDED_TIERS: List<ModelSpec> = listOf(
        ModelSpec(
            id = LIGHT_ID,
            name = "Whisper Base",
            tier = ModelTier.LIGHT,
            fileName = "ggml-base-q5_1.bin",
            sizeBytes = 59_707_625L,
            sizeLabel = "60 MB",
            formatLabel = "GGML Q5_1",
            summary = "60 MB · Fastest replies · Best for older phones",
            downloadUrl = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-base-q5_1.bin",
            minRamGb = 2,
        ),
        ModelSpec(
            id = BALANCED_ID,
            name = "Whisper Small",
            tier = ModelTier.BALANCED,
            fileName = "ggml-small-q5_1.bin",
            sizeBytes = 190_085_487L,
            sizeLabel = "190 MB",
            formatLabel = "GGML Q5_1",
            summary = "190 MB · Recommended · Good speed and accuracy",
            downloadUrl = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-small-q5_1.bin",
            minRamGb = 4,
        ),
        ModelSpec(
            id = HEAVY_ID,
            name = "Large v3 Turbo",
            tier = ModelTier.HEAVY,
            fileName = "ggml-large-v3-turbo-q5_0.bin",
            sizeBytes = 574_041_195L,
            sizeLabel = "574 MB",
            formatLabel = "GGML Q5_0",
            summary = "574 MB · Most accurate · Uses more memory",
            downloadUrl = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-large-v3-turbo-q5_0.bin",
            minRamGb = 6,
        ),
    )

    val VARIATIONS: List<ModelSpec> = listOf(
        ModelSpec(
            id = TINY_ID,
            name = "Whisper Tiny",
            tier = ModelTier.VARIATION,
            fileName = "ggml-tiny-q5_1.bin",
            sizeBytes = 32_152_673L,
            sizeLabel = "32 MB",
            formatLabel = "GGML Q5_1",
            summary = "32 MB · GGML Q5_1 · Ultra light",
            downloadUrl = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny-q5_1.bin",
            minRamGb = 2,
        ),
        ModelSpec(
            id = MEDIUM_ID,
            name = "Whisper Medium",
            tier = ModelTier.VARIATION,
            fileName = "ggml-medium-q5_0.bin",
            sizeBytes = 539_212_467L,
            sizeLabel = "539 MB",
            formatLabel = "GGML Q5_0",
            summary = "539 MB · GGML Q5_0 · High accuracy",
            downloadUrl = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-medium-q5_0.bin",
            minRamGb = 6,
        ),
        ModelSpec(
            id = "sensevoice-small-onnx",
            name = "SenseVoice Small",
            tier = ModelTier.VARIATION,
            fileName = "",
            sizeBytes = 158_000_000L,
            sizeLabel = "158 MB",
            formatLabel = "ONNX Int8",
            summary = "158 MB · ONNX Int8 · Asian + Multi",
            downloadUrl = null,
            minRamGb = 4,
            engineType = ModelEngineType.ONNX_UNAVAILABLE,
            languageCoverage = "Chinese, English, Japanese, Korean, Cantonese",
            unavailableReason = "SenseVoice Small uses ONNX Int8 archives and requires a separate runtime (such as sherpa-onnx). This Voicely build bundles whisper.cpp (GGML) only.",
        ),
        ModelSpec(
            id = "parakeet-tdt-0.6b-onnx",
            name = "Parakeet TDT 0.6B",
            tier = ModelTier.VARIATION,
            fileName = "",
            sizeBytes = 640_000_000L,
            sizeLabel = "640 MB",
            formatLabel = "ONNX Int8",
            summary = "640 MB · ONNX Int8 · Streaming",
            downloadUrl = null,
            minRamGb = 6,
            engineType = ModelEngineType.ONNX_UNAVAILABLE,
            languageCoverage = "English and European languages (v2/v3)",
            unavailableReason = "Parakeet TDT 0.6B uses ONNX Token-and-Duration Transducer archives and requires a separate runtime (such as sherpa-onnx). This Voicely build bundles whisper.cpp (GGML) only.",
        ),
    )

    val ALL: List<ModelSpec> = RECOMMENDED_TIERS + VARIATIONS

    fun findById(id: String?): ModelSpec? = id?.let { target -> ALL.firstOrNull { it.id == target } }
}

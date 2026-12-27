package com.brechq.voicely.core.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelCatalogTest {

    @Test
    fun recommendedTiersContainVerifiedWhisperGgmlUrlsAndSizes() {
        assertEquals(3, ModelCatalog.RECOMMENDED_TIERS.size)
        val ids = ModelCatalog.RECOMMENDED_TIERS.map { it.id }
        assertEquals(
            listOf(ModelCatalog.LIGHT_ID, ModelCatalog.BALANCED_ID, ModelCatalog.HEAVY_ID),
            ids,
        )
        ModelCatalog.RECOMMENDED_TIERS.forEach { spec ->
            assertTrue("${spec.id} must be available", spec.isAvailable)
            assertTrue("${spec.id} url must be https", spec.downloadUrl!!.startsWith("https://huggingface.co/ggerganov/whisper.cpp/"))
            assertTrue("${spec.id} size must be positive", spec.sizeBytes > 10_000_000L)
        }
    }

    @Test
    fun onnxModelsAreMarkedUnavailableWithExplanation() {
        val onnxModels = ModelCatalog.VARIATIONS.filter { it.engineType == ModelEngineType.ONNX_UNAVAILABLE }
        assertEquals(2, onnxModels.size)
        onnxModels.forEach { spec ->
            assertFalse("${spec.name} should be unavailable", spec.isAvailable)
            assertNotNull("${spec.name} needs explanation", spec.unavailableReason)
            assertTrue(spec.unavailableReason!!.isNotBlank())
        }
    }
}

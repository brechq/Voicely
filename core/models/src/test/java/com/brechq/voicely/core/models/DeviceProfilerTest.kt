package com.brechq.voicely.core.models

import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceProfilerTest {

    @Test
    fun lowRamOrLowSpeedRecommendsOnlyLightTier() {
        val recLowRam = DeviceProfiler.recommend(ramGb = 3, cpuCores = 4, speedTier = SpeedTier.MEDIUM)
        assertEquals(1, recLowRam.matchedTierCount)
        assertEquals(ModelCatalog.LIGHT_ID, recLowRam.recommendedModelId)

        val recLowSpeed = DeviceProfiler.recommend(ramGb = 8, cpuCores = 4, speedTier = SpeedTier.LOW)
        assertEquals(1, recLowSpeed.matchedTierCount)
        assertEquals(ModelCatalog.LIGHT_ID, recLowSpeed.recommendedModelId)
    }

    @Test
    fun midRangeDeviceMatchesTwoTiersAndRecommendsBalanced() {
        val rec = DeviceProfiler.recommend(ramGb = 4, cpuCores = 8, speedTier = SpeedTier.MEDIUM)
        assertEquals(2, rec.matchedTierCount)
        assertEquals(ModelCatalog.BALANCED_ID, rec.recommendedModelId)
    }

    @Test
    fun highSpecDeviceMatchesAllThreeTiers() {
        val rec = DeviceProfiler.recommend(ramGb = 8, cpuCores = 8, speedTier = SpeedTier.HIGH)
        assertEquals(3, rec.matchedTierCount)
        assertEquals(ModelCatalog.BALANCED_ID, rec.recommendedModelId)
    }
}

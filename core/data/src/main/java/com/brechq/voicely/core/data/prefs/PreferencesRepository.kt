package com.brechq.voicely.core.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.voicelyDataStore: DataStore<Preferences> by preferencesDataStore(name = "voicely_prefs")

data class VoicelyPreferences(
    val selectedModelId: String? = null,
    val selectedLanguageCode: String = "auto",
    val ramGb: Int? = null,
    val cpuCores: Int? = null,
    val speedTier: String? = null,
    val benchmarkMs: Long? = null,
    val lastScannedAtMillis: Long? = null,
)

interface PreferencesRepository {
    val preferences: Flow<VoicelyPreferences>
    suspend fun setSelectedModelId(modelId: String?)
    suspend fun setSelectedLanguageCode(languageCode: String)
    suspend fun saveDeviceBenchmark(
        ramGb: Int,
        cpuCores: Int,
        speedTier: String,
        benchmarkMs: Long,
        scannedAtMillis: Long,
    )
}

class DataStorePreferencesRepository(
    private val context: Context,
) : PreferencesRepository {

    private object Keys {
        val SELECTED_MODEL_ID = stringPreferencesKey("selected_model_id")
        val SELECTED_LANGUAGE_CODE = stringPreferencesKey("selected_language_code")
        val RAM_GB = intPreferencesKey("device_ram_gb")
        val CPU_CORES = intPreferencesKey("device_cpu_cores")
        val SPEED_TIER = stringPreferencesKey("device_speed_tier")
        val BENCHMARK_MS = longPreferencesKey("device_benchmark_ms")
        val LAST_SCANNED_AT = longPreferencesKey("device_last_scanned_at")
    }

    override val preferences: Flow<VoicelyPreferences> = context.voicelyDataStore.data.map { prefs ->
        VoicelyPreferences(
            selectedModelId = prefs[Keys.SELECTED_MODEL_ID],
            selectedLanguageCode = prefs[Keys.SELECTED_LANGUAGE_CODE] ?: "auto",
            ramGb = prefs[Keys.RAM_GB],
            cpuCores = prefs[Keys.CPU_CORES],
            speedTier = prefs[Keys.SPEED_TIER],
            benchmarkMs = prefs[Keys.BENCHMARK_MS],
            lastScannedAtMillis = prefs[Keys.LAST_SCANNED_AT],
        )
    }

    override suspend fun setSelectedModelId(modelId: String?) {
        context.voicelyDataStore.edit { prefs ->
            if (modelId == null) {
                prefs.remove(Keys.SELECTED_MODEL_ID)
            } else {
                prefs[Keys.SELECTED_MODEL_ID] = modelId
            }
        }
    }

    override suspend fun setSelectedLanguageCode(languageCode: String) {
        context.voicelyDataStore.edit { prefs ->
            prefs[Keys.SELECTED_LANGUAGE_CODE] = languageCode
        }
    }

    override suspend fun saveDeviceBenchmark(
        ramGb: Int,
        cpuCores: Int,
        speedTier: String,
        benchmarkMs: Long,
        scannedAtMillis: Long,
    ) {
        context.voicelyDataStore.edit { prefs ->
            prefs[Keys.RAM_GB] = ramGb
            prefs[Keys.CPU_CORES] = cpuCores
            prefs[Keys.SPEED_TIER] = speedTier
            prefs[Keys.BENCHMARK_MS] = benchmarkMs
            prefs[Keys.LAST_SCANNED_AT] = scannedAtMillis
        }
    }
}

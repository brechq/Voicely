package com.brechq.voicely.ui.models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.brechq.voicely.AppContainer
import com.brechq.voicely.core.data.prefs.PreferencesRepository
import com.brechq.voicely.core.models.DeviceProfiler
import com.brechq.voicely.core.models.ModelCatalog
import com.brechq.voicely.core.models.ModelDownloadState
import com.brechq.voicely.core.models.ModelManager
import com.brechq.voicely.core.models.ModelSpec
import com.brechq.voicely.core.models.SpeedTier
import com.brechq.voicely.core.models.WhisperLanguages
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ModelsUiState(
    val ramGb: Int? = null,
    val cpuCores: Int? = null,
    val speedTier: SpeedTier = SpeedTier.MEDIUM,
    val benchmarkMs: Long? = null,
    val isScanning: Boolean = false,
    val matchedTierCount: Int = 3,
    val recommendedModelId: String = ModelCatalog.BALANCED_ID,
    val selectedModelId: String? = null,
    val selectedLanguageCode: String = WhisperLanguages.AUTO.code,
    val downloadStates: Map<String, ModelDownloadState> = emptyMap(),
    val languageSearchQuery: String = "",
    val pendingRemoveModel: ModelSpec? = null,
    val infoUnavailableModel: ModelSpec? = null,
) {
    val languageFilterLabel: String
        get() = WhisperLanguages.filterLabel(selectedLanguageCode)

    val specSummary: String
        get() = if (ramGb != null && cpuCores != null) {
            "$ramGb GB RAM · $cpuCores Cores · $matchedTierCount tier${if (matchedTierCount == 1) "" else "s"} matched"
        } else {
            "Tap Edit to benchmark your phone"
        }
}

sealed interface ModelsEvent {
    data class ShowMessage(val message: String) : ModelsEvent
}

class ModelsViewModel(
    private val deviceProfiler: DeviceProfiler,
    private val modelManager: ModelManager,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val isScanningFlow = MutableStateFlow(false)
    private val searchQueryFlow = MutableStateFlow("")
    private val pendingRemoveFlow = MutableStateFlow<ModelSpec?>(null)
    private val infoUnavailableFlow = MutableStateFlow<ModelSpec?>(null)

    private val _events = Channel<ModelsEvent>(Channel.BUFFERED)
    val events: Flow<ModelsEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<ModelsUiState> = combine(
        preferencesRepository.preferences,
        modelManager.states,
        isScanningFlow,
        searchQueryFlow,
        combine(pendingRemoveFlow, infoUnavailableFlow) { a, b -> a to b },
    ) { prefs, downloads, scanning, query, (pendingRemove, infoUnavailable) ->
        val speed = SpeedTier.fromLabel(prefs.speedTier)
        val recommendation = if (prefs.ramGb != null && prefs.cpuCores != null) {
            DeviceProfiler.recommend(prefs.ramGb!!, prefs.cpuCores!!, speed)
        } else {
            null
        }
        ModelsUiState(
            ramGb = prefs.ramGb,
            cpuCores = prefs.cpuCores,
            speedTier = speed,
            benchmarkMs = prefs.benchmarkMs,
            isScanning = scanning,
            matchedTierCount = recommendation?.matchedTierCount ?: 3,
            recommendedModelId = recommendation?.recommendedModelId ?: ModelCatalog.BALANCED_ID,
            selectedModelId = prefs.selectedModelId,
            selectedLanguageCode = prefs.selectedLanguageCode,
            downloadStates = downloads,
            languageSearchQuery = query,
            pendingRemoveModel = pendingRemove,
            infoUnavailableModel = infoUnavailable,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ModelsUiState(),
    )

    init {
        modelManager.refreshInstalledStates()
        viewModelScope.launch {
            val prefs = preferencesRepository.preferences.first()
            if (prefs.ramGb == null || prefs.cpuCores == null) {
                runDeviceScan()
            }
        }
    }

    fun runDeviceScan() {
        if (isScanningFlow.value) return
        viewModelScope.launch {
            isScanningFlow.value = true
            try {
                val profile = deviceProfiler.scanAndBenchmark()
                preferencesRepository.saveDeviceBenchmark(
                    ramGb = profile.ramGb,
                    cpuCores = profile.cpuCores,
                    speedTier = profile.speedTier.label,
                    benchmarkMs = profile.benchmarkMs,
                    scannedAtMillis = System.currentTimeMillis(),
                )
            } finally {
                isScanningFlow.value = false
            }
        }
    }

    fun onLanguageQueryChange(query: String) {
        searchQueryFlow.value = query
    }

    fun selectLanguage(code: String) {
        viewModelScope.launch {
            preferencesRepository.setSelectedLanguageCode(code)
            searchQueryFlow.value = ""
        }
    }

    fun downloadModel(spec: ModelSpec) {
        if (!spec.isAvailable) {
            infoUnavailableFlow.value = spec
            return
        }
        modelManager.startDownload(spec) { installed ->
            viewModelScope.launch {
                val current = preferencesRepository.preferences.first()
                if (current.selectedModelId == null || modelManager.getInstalledModelFile(current.selectedModelId) == null) {
                    preferencesRepository.setSelectedModelId(installed.id)
                }
                _events.send(ModelsEvent.ShowMessage("${installed.name} is ready offline."))
            }
        }
    }

    fun cancelDownload(modelId: String) {
        modelManager.cancelDownload(modelId)
    }

    fun selectModel(spec: ModelSpec) {
        if (modelManager.getInstalledModelFile(spec.id) == null) return
        viewModelScope.launch {
            preferencesRepository.setSelectedModelId(spec.id)
            _events.send(ModelsEvent.ShowMessage("Active model set to ${spec.name}."))
        }
    }

    fun requestRemove(spec: ModelSpec) {
        pendingRemoveFlow.value = spec
    }

    fun dismissRemove() {
        pendingRemoveFlow.value = null
    }

    fun confirmRemove() {
        val target = pendingRemoveFlow.value ?: return
        pendingRemoveFlow.value = null
        modelManager.deleteModel(target.id)
        viewModelScope.launch {
            val prefs = preferencesRepository.preferences.first()
            if (prefs.selectedModelId == target.id) {
                preferencesRepository.setSelectedModelId(modelManager.firstInstalledModelId())
            }
            _events.send(ModelsEvent.ShowMessage("Removed ${target.name}."))
        }
    }

    fun showUnavailableInfo(spec: ModelSpec) {
        infoUnavailableFlow.value = spec
    }

    fun dismissUnavailableInfo() {
        infoUnavailableFlow.value = null
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ModelsViewModel(
                        deviceProfiler = container.deviceProfiler,
                        modelManager = container.modelManager,
                        preferencesRepository = container.preferencesRepository,
                    ) as T
                }
            }
    }
}

package com.brechq.voicely.ui.record

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.brechq.voicely.AppContainer
import com.brechq.voicely.core.audio.AudioFileImporter
import com.brechq.voicely.core.data.notes.NotesRepository
import com.brechq.voicely.core.data.prefs.PreferencesRepository
import com.brechq.voicely.core.models.ModelCatalog
import com.brechq.voicely.core.models.ModelManager
import com.brechq.voicely.core.models.ModelSpec
import com.brechq.voicely.core.models.WhisperLanguages
import com.brechq.voicely.core.whisper.DictationPhase
import com.brechq.voicely.core.whisper.DictationUiSnapshot
import com.brechq.voicely.core.whisper.LiveDictationCoordinator
import com.brechq.voicely.core.whisper.WhisperAndroidEngine
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class RecordUiState(
    val dictation: DictationUiSnapshot = DictationUiSnapshot(),
    val amplitudes: List<Float> = List(28) { 0f },
    val elapsedSeconds: Int = 0,
    val activeModel: ModelSpec? = null,
    val selectedLanguageCode: String = WhisperLanguages.AUTO.code,
    val isRuntimeSupported: Boolean = true,
    val unsupportedAbiReason: String? = null,
) {
    val languageShortLabel: String
        get() = WhisperLanguages.byCode(selectedLanguageCode).shortLabel

    val hasInstalledModel: Boolean
        get() = activeModel != null

    val hasTranscriptToActOn: Boolean
        get() = dictation.committedText.isNotBlank() || dictation.partialText.isNotBlank()

    val fullTranscriptText: String
        get() = listOf(dictation.committedText.trim(), dictation.partialText.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
}

sealed interface RecordEvent {
    data class ShowMessage(val message: String) : RecordEvent
}

class RecordViewModel(
    private val context: Context,
    private val notesRepository: NotesRepository,
    private val preferencesRepository: PreferencesRepository,
    private val modelManager: ModelManager,
    private val audioFileImporter: AudioFileImporter,
    private val whisperEngine: WhisperAndroidEngine,
    container: AppContainer,
) : ViewModel() {

    private val recorder = container.createRecorder(barCount = 28)
    private val coordinator: LiveDictationCoordinator =
        container.createDictationCoordinator(recorder, viewModelScope)

    private val _events = Channel<RecordEvent>(Channel.BUFFERED)
    val events: Flow<RecordEvent> = _events.receiveAsFlow()

    private val localImportError = MutableStateFlow<String?>(null)

    private val runtimeSupported = whisperEngine.isRuntimeSupported()
    private val abiSummary = whisperEngine.supportedAbiSummary()

    val uiState: StateFlow<RecordUiState> = combine(
        coordinator.state,
        recorder.amplitudes,
        recorder.elapsedSeconds,
        preferencesRepository.preferences,
        modelManager.states,
    ) { dictation, amplitudes, elapsed, prefs, _ ->
        val resolvedModelId = prefs.selectedModelId?.takeIf {
            modelManager.getInstalledModelFile(it) != null
        } ?: modelManager.firstInstalledModelId()
        val model = ModelCatalog.findById(resolvedModelId)
        val mergedError = localImportError.value ?: dictation.errorMessage
        RecordUiState(
            dictation = dictation.copy(errorMessage = mergedError),
            amplitudes = amplitudes,
            elapsedSeconds = elapsed,
            activeModel = model,
            selectedLanguageCode = prefs.selectedLanguageCode,
            isRuntimeSupported = runtimeSupported,
            unsupportedAbiReason = if (!runtimeSupported) {
                "On-device Whisper requires an arm64-v8a device (detected: $abiSummary)."
            } else {
                null
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RecordUiState(
            isRuntimeSupported = runtimeSupported,
            unsupportedAbiReason = if (!runtimeSupported) {
                "On-device Whisper requires an arm64-v8a device (detected: $abiSummary)."
            } else {
                null
            },
        ),
    )

    fun toggleRecording() {
        localImportError.value = null
        val current = uiState.value
        if (current.dictation.phase == DictationPhase.RECORDING) {
            coordinator.stopAndFinalize(current.selectedLanguageCode)
            return
        }
        if (current.dictation.isBusy) return

        val model = current.activeModel
        val modelFile = modelManager.getInstalledModelFile(model?.id)
        if (model == null || modelFile == null) {
            viewModelScope.launch {
                _events.send(RecordEvent.ShowMessage("Download a Whisper model in the Models tab first."))
            }
            return
        }
        coordinator.startRecording(modelFile, current.selectedLanguageCode)
    }

    fun importAudioUri(uri: Uri) {
        localImportError.value = null
        val current = uiState.value
        if (current.dictation.isRecording || current.dictation.isBusy) return

        val model = current.activeModel
        val modelFile = modelManager.getInstalledModelFile(model?.id)
        if (model == null || modelFile == null) {
            viewModelScope.launch {
                _events.send(RecordEvent.ShowMessage("Download a Whisper model before importing audio."))
            }
            return
        }

        viewModelScope.launch {
            val cacheWav = File(context.cacheDir, "voicely_import_${System.currentTimeMillis()}.wav")
            try {
                val artifact = audioFileImporter.importToWav16kMono(uri, cacheWav)
                coordinator.transcribeImportedWav(
                    modelFile = modelFile,
                    wavFile = cacheWav,
                    durationSeconds = artifact.durationSeconds,
                    languageCode = current.selectedLanguageCode,
                )
            } catch (e: Exception) {
                cacheWav.delete()
                localImportError.value = e.message ?: "Failed to import audio file."
            }
        }
    }

    fun selectLanguage(code: String) {
        viewModelScope.launch {
            preferencesRepository.setSelectedLanguageCode(code)
        }
    }

    fun saveTranscriptAsNote() {
        val current = uiState.value
        val text = current.dictation.committedText.trim()
        if (text.isEmpty()) {
            viewModelScope.launch {
                _events.send(RecordEvent.ShowMessage("Nothing finalized to save yet."))
            }
            return
        }
        viewModelScope.launch {
            notesRepository.createNote(
                title = "",
                content = text,
                languageCode = current.selectedLanguageCode,
                modelName = current.activeModel?.name ?: "Whisper",
                durationSeconds = current.dictation.lastDurationSeconds,
            )
            _events.send(RecordEvent.ShowMessage("Saved to Notes."))
        }
    }

    fun clearTranscript() {
        localImportError.value = null
        coordinator.clearTranscript()
    }

    fun dismissError() {
        localImportError.value = null
        coordinator.dismissError()
    }

    fun onAppBackgrounded() {
        if (coordinator.state.value.isRecording) {
            coordinator.cancelActive()
        }
    }

    override fun onCleared() {
        coordinator.cancelActive()
        super.onCleared()
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RecordViewModel(
                        context = container.appContext,
                        notesRepository = container.notesRepository,
                        preferencesRepository = container.preferencesRepository,
                        modelManager = container.modelManager,
                        audioFileImporter = container.audioFileImporter,
                        whisperEngine = container.whisperEngine,
                        container = container,
                    ) as T
                }
            }
    }
}

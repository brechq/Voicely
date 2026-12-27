package com.brechq.voicely.ime

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.brechq.voicely.MainActivity
import com.brechq.voicely.VoicelyApplication
import com.brechq.voicely.core.audio.MicrophoneRecorder
import com.brechq.voicely.core.design.theme.VoicelyTheme
import com.brechq.voicely.core.models.ModelCatalog
import com.brechq.voicely.core.models.ModelSpec
import com.brechq.voicely.core.models.WhisperLanguages
import com.brechq.voicely.core.whisper.DictationPhase
import com.brechq.voicely.core.whisper.LiveDictationCoordinator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class ImeUiState(
    val activeModel: ModelSpec? = null,
    val languageCode: String = WhisperLanguages.AUTO.code,
    val hasMicPermission: Boolean = false,
    val isSensitiveField: Boolean = false,
    val isRuntimeSupported: Boolean = true,
)

class VoicelyInputMethodService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var recorder: MicrophoneRecorder
    private lateinit var coordinator: LiveDictationCoordinator
    private val imeState = MutableStateFlow(ImeUiState())
    private var lastPartialCommitted: String = ""

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        val container = (application as VoicelyApplication).container
        recorder = container.createRecorder(barCount = 22)
        coordinator = container.createDictationCoordinator(recorder, serviceScope)

        imeState.value = imeState.value.copy(
            isRuntimeSupported = container.whisperEngine.isRuntimeSupported(),
        )

        serviceScope.launch {
            container.preferencesRepository.preferences.collectLatest { prefs ->
                container.modelManager.refreshInstalledStates()
                val resolvedId = prefs.selectedModelId?.takeIf {
                    container.modelManager.getInstalledModelFile(it) != null
                } ?: container.modelManager.firstInstalledModelId()
                imeState.value = imeState.value.copy(
                    activeModel = ModelCatalog.findById(resolvedId),
                    languageCode = prefs.selectedLanguageCode,
                )
            }
        }

        // Mirror live partial transcription into InputConnection composing text
        serviceScope.launch {
            coordinator.state.collectLatest { snapshot ->
                if (snapshot.phase == DictationPhase.RECORDING &&
                    snapshot.partialText.isNotBlank() &&
                    snapshot.partialText != lastPartialCommitted
                ) {
                    lastPartialCommitted = snapshot.partialText
                    currentInputConnection?.setComposingText(snapshot.partialText, 1)
                }
            }
        }
    }

    override fun onCreateInputView(): View {
        window?.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(this)
            decor.setViewTreeViewModelStoreOwner(this)
            decor.setViewTreeSavedStateRegistryOwner(this)
        }

        return ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnLifecycleDestroyed(lifecycle))
            setContent {
                val ui by imeState.collectAsState()
                val dictation by coordinator.state.collectAsState()
                val amplitudes by recorder.amplitudes.collectAsState()
                val elapsed by recorder.elapsedSeconds.collectAsState()

                VoicelyTheme {
                    VoicelyImeKeyboardContent(
                        imeState = ui,
                        dictation = dictation,
                        amplitudes = amplitudes,
                        elapsedSeconds = elapsed,
                        onToggleMic = ::handleToggleMic,
                        onInsertText = ::insertText,
                        onDeleteChar = ::deleteBackward,
                        onSpace = { insertText(" ") },
                        onDone = ::handleDoneAction,
                        onSwitchKeyboard = ::showInputMethodPicker,
                        onOpenAppModels = { openMainApp(MainActivity.TAB_MODELS) },
                        onOpenAppRecord = { openMainApp(MainActivity.TAB_RECORD) },
                    )
                }
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        val container = (application as VoicelyApplication).container
        container.modelManager.refreshInstalledStates()
        val sensitive = SensitiveFieldDetector.isSensitiveInputType(info?.inputType ?: 0)
        val hasMic = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED

        if (sensitive && coordinator.state.value.isRecording) {
            stopAndCancelDictation()
        }

        val currentModelId = imeState.value.activeModel?.id?.takeIf {
            container.modelManager.getInstalledModelFile(it) != null
        } ?: container.modelManager.firstInstalledModelId()

        imeState.value = imeState.value.copy(
            isSensitiveField = sensitive,
            hasMicPermission = hasMic,
            activeModel = ModelCatalog.findById(currentModelId),
            isRuntimeSupported = container.whisperEngine.isRuntimeSupported(),
        )
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        stopAndCancelDictation()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        super.onFinishInputView(finishingInput)
    }

    override fun onWindowHidden() {
        stopAndCancelDictation()
        super.onWindowHidden()
    }

    override fun onDestroy() {
        stopAndCancelDictation()
        serviceScope.cancel()
        store.clear()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        super.onDestroy()
    }

    private fun handleToggleMic() {
        val state = imeState.value
        if (state.isSensitiveField || !state.isRuntimeSupported) return

        if (!state.hasMicPermission) {
            openMainApp(MainActivity.TAB_RECORD)
            return
        }

        val container = (application as VoicelyApplication).container
        if (coordinator.state.value.phase == DictationPhase.RECORDING) {
            coordinator.stopAndFinalize(state.languageCode) { finalized ->
                commitFinalizedText(finalized)
            }
            return
        }

        val modelFile = container.modelManager.getInstalledModelFile(state.activeModel?.id)
        if (modelFile == null) {
            openMainApp(MainActivity.TAB_MODELS)
            return
        }

        lastPartialCommitted = ""
        coordinator.startRecording(modelFile, state.languageCode)
    }

    private fun commitFinalizedText(text: String) {
        val ic = currentInputConnection ?: return
        ic.finishComposingText()
        val before = ic.getTextBeforeCursor(1, 0)
        val needsLeadingSpace = !before.isNullOrEmpty() && !before.last().isWhitespace()
        val toCommit = if (needsLeadingSpace) " $text" else text
        ic.commitText(toCommit, 1)
        lastPartialCommitted = ""
        coordinator.clearTranscript()
    }

    private fun insertText(text: String) {
        val ic = currentInputConnection ?: return
        ic.finishComposingText()
        ic.commitText(text, 1)
    }

    private fun deleteBackward() {
        val ic = currentInputConnection ?: return
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            ic.deleteSurroundingText(1, 0)
        }
    }

    private fun handleDoneAction() {
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo
        val actionId = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        if (actionId != EditorInfo.IME_ACTION_NONE && actionId != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(actionId)
        } else {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    private fun showInputMethodPicker() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showInputMethodPicker()
    }

    private fun openMainApp(tab: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(MainActivity.EXTRA_START_TAB, tab)
        }
        startActivity(intent)
    }

    private fun stopAndCancelDictation() {
        if (::coordinator.isInitialized) {
            if (lastPartialCommitted.isNotEmpty()) {
                currentInputConnection?.finishComposingText()
                lastPartialCommitted = ""
            }
            coordinator.cancelActive()
        }
    }
}

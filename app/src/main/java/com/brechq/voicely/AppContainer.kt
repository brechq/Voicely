package com.brechq.voicely

import android.content.Context
import com.brechq.voicely.core.audio.AudioFileImporter
import com.brechq.voicely.core.audio.MicrophoneRecorder
import com.brechq.voicely.core.data.notes.NotesRepository
import com.brechq.voicely.core.data.notes.RoomNotesRepository
import com.brechq.voicely.core.data.notes.VoicelyDatabase
import com.brechq.voicely.core.data.prefs.DataStorePreferencesRepository
import com.brechq.voicely.core.data.prefs.PreferencesRepository
import com.brechq.voicely.core.models.DeviceProfiler
import com.brechq.voicely.core.models.ModelCatalog
import com.brechq.voicely.core.models.ModelManager
import com.brechq.voicely.core.whisper.LiveDictationCoordinator
import com.brechq.voicely.core.whisper.WhisperAndroidEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: VoicelyDatabase = VoicelyDatabase.build(appContext)
    val notesRepository: NotesRepository = RoomNotesRepository(database.noteDao())
    val preferencesRepository: PreferencesRepository = DataStorePreferencesRepository(appContext)
    val deviceProfiler: DeviceProfiler = DeviceProfiler(appContext)
    val audioFileImporter: AudioFileImporter = AudioFileImporter(appContext)
    val whisperEngine: WhisperAndroidEngine = WhisperAndroidEngine(appContext)

    val modelManager: ModelManager = ModelManager(
        context = appContext,
        onModelDeleted = { deletedId ->
            val path = ModelCatalog.findById(deletedId)?.let { modelManager.getModelFile(it)?.absolutePath }
            if (path != null) {
                appScope.launch {
                    whisperEngine.releaseIfPathMatches(path)
                }
            }
        },
    )

    fun createRecorder(barCount: Int = 28): MicrophoneRecorder =
        MicrophoneRecorder(barCount = barCount)

    fun createDictationCoordinator(
        recorder: MicrophoneRecorder,
        scope: CoroutineScope,
    ): LiveDictationCoordinator = LiveDictationCoordinator(
        engine = whisperEngine,
        recorder = recorder,
        cacheDir = appContext.cacheDir,
        scope = scope,
    )
}

package com.brechq.voicely.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.brechq.voicely.core.data.notes.NoteEntity
import com.brechq.voicely.core.data.notes.NotesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotesUiState(
    val query: String = "",
    val notes: List<NoteEntity> = emptyList(),
    val editingNote: NoteEntity? = null,
    val pendingDeleteNote: NoteEntity? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModel(
    private val notesRepository: NotesRepository,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val editingFlow = MutableStateFlow<NoteEntity?>(null)
    private val pendingDeleteFlow = MutableStateFlow<NoteEntity?>(null)

    private val notesFlow = queryFlow.flatMapLatest { q ->
        notesRepository.searchNotes(q)
    }

    val uiState: StateFlow<NotesUiState> = combine(
        queryFlow,
        notesFlow,
        editingFlow,
        pendingDeleteFlow,
    ) { query, notes, editing, pendingDelete ->
        NotesUiState(
            query = query,
            notes = notes,
            editingNote = editing,
            pendingDeleteNote = pendingDelete,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotesUiState(),
    )

    fun onQueryChange(query: String) {
        queryFlow.value = query
    }

    fun startEditing(note: NoteEntity) {
        editingFlow.value = note
    }

    fun dismissEditing() {
        editingFlow.value = null
    }

    fun saveEdit(note: NoteEntity, title: String, content: String) {
        val trimmedContent = content.trim()
        if (trimmedContent.isEmpty()) return
        val resolvedTitle = title.trim().ifEmpty {
            trimmedContent.lineSequence().firstOrNull()?.take(48)?.trim().orEmpty().ifEmpty { "Voice Note" }
        }
        viewModelScope.launch {
            notesRepository.updateNote(note.copy(title = resolvedTitle, content = trimmedContent))
            editingFlow.value = null
        }
    }

    fun requestDelete(note: NoteEntity) {
        pendingDeleteFlow.value = note
    }

    fun dismissDelete() {
        pendingDeleteFlow.value = null
    }

    fun confirmDelete() {
        val target = pendingDeleteFlow.value ?: return
        viewModelScope.launch {
            notesRepository.deleteNote(target.id)
            pendingDeleteFlow.value = null
        }
    }

    companion object {
        fun factory(repository: NotesRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return NotesViewModel(repository) as T
                }
            }
    }
}

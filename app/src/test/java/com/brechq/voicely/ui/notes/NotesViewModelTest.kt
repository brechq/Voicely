package com.brechq.voicely.ui.notes

import com.brechq.voicely.core.data.notes.NoteEntity
import com.brechq.voicely.core.data.notes.NotesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeNotesRepository : NotesRepository {
        private val items = MutableStateFlow<List<NoteEntity>>(emptyList())
        private var nextId = 1L

        override fun observeAllNotes(): Flow<List<NoteEntity>> = items

        override fun searchNotes(query: String): Flow<List<NoteEntity>> = items.map { list ->
            if (query.isBlank()) list
            else list.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.content.contains(query, ignoreCase = true)
            }
        }

        override suspend fun getById(id: Long): NoteEntity? = items.value.firstOrNull { it.id == id }

        override suspend fun createNote(
            title: String,
            content: String,
            languageCode: String,
            modelName: String,
            durationSeconds: Int,
        ): Long {
            val id = nextId++
            val now = 1000L + id
            items.value = listOf(
                NoteEntity(id, title.ifBlank { content.take(20) }, content, languageCode, modelName, durationSeconds, now, now),
            ) + items.value
            return id
        }

        override suspend fun updateNote(note: NoteEntity) {
            items.value = items.value.map { if (it.id == note.id) note else it }
        }

        override suspend fun deleteNote(id: Long) {
            items.value = items.value.filterNot { it.id == id }
        }
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun searchEditAndConfirmDeleteWorkEndToEnd() = runTest {
        val repo = FakeNotesRepository()
        repo.createNote("Standup", "Ship quantized Whisper small build", "en", "Whisper Small", 12)
        repo.createNote("Grocery", "Buy coffee beans and milk", "en", "Whisper Base", 5)

        val vm = NotesViewModel(repo)
        val collector = backgroundScope.launch { vm.uiState.collect {} }
        runCurrent()
        assertEquals(2, vm.uiState.value.notes.size)

        vm.onQueryChange("whisper")
        runCurrent()
        assertEquals(1, vm.uiState.value.notes.size)
        val target = vm.uiState.value.notes.first()
        assertEquals("Standup", target.title)

        vm.startEditing(target)
        runCurrent()
        assertNotNull(vm.uiState.value.editingNote)
        vm.saveEdit(target, "Release Plan", "Ship quantized Whisper small build before Friday")
        runCurrent()
        assertNull(vm.uiState.value.editingNote)
        assertEquals("Release Plan", vm.uiState.value.notes.first().title)

        vm.requestDelete(vm.uiState.value.notes.first())
        runCurrent()
        assertNotNull(vm.uiState.value.pendingDeleteNote)
        vm.confirmDelete()
        runCurrent()
        assertNull(vm.uiState.value.pendingDeleteNote)
        assertEquals(0, vm.uiState.value.notes.size)

        collector.cancel()
    }
}

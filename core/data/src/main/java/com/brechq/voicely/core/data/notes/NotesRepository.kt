package com.brechq.voicely.core.data.notes

import kotlinx.coroutines.flow.Flow

interface NotesRepository {
    fun observeAllNotes(): Flow<List<NoteEntity>>
    fun searchNotes(query: String): Flow<List<NoteEntity>>
    suspend fun getById(id: Long): NoteEntity?
    suspend fun createNote(
        title: String,
        content: String,
        languageCode: String,
        modelName: String,
        durationSeconds: Int,
    ): Long
    suspend fun updateNote(note: NoteEntity)
    suspend fun deleteNote(id: Long)
}

class RoomNotesRepository(
    private val dao: NoteDao,
) : NotesRepository {

    override fun observeAllNotes(): Flow<List<NoteEntity>> = dao.observeAllNotes()

    override fun searchNotes(query: String): Flow<List<NoteEntity>> =
        if (query.isBlank()) dao.observeAllNotes() else dao.searchNotes(query.trim())

    override suspend fun getById(id: Long): NoteEntity? = dao.getById(id)

    override suspend fun createNote(
        title: String,
        content: String,
        languageCode: String,
        modelName: String,
        durationSeconds: Int,
    ): Long {
        val now = System.currentTimeMillis()
        val resolvedTitle = title.trim().ifEmpty {
            content.trim()
                .lineSequence()
                .firstOrNull()
                ?.take(48)
                ?.trim()
                .orEmpty()
                .ifEmpty { "Voice Note" }
        }
        return dao.insert(
            NoteEntity(
                title = resolvedTitle,
                content = content.trim(),
                languageCode = languageCode,
                modelName = modelName,
                durationSeconds = durationSeconds,
                createdAtMillis = now,
                updatedAtMillis = now,
            ),
        )
    }

    override suspend fun updateNote(note: NoteEntity) {
        dao.update(note.copy(updatedAtMillis = System.currentTimeMillis()))
    }

    override suspend fun deleteNote(id: Long) {
        dao.deleteById(id)
    }
}

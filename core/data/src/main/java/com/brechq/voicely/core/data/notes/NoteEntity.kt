package com.brechq.voicely.core.data.notes

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val content: String,
    val languageCode: String,
    val modelName: String,
    val durationSeconds: Int,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
)

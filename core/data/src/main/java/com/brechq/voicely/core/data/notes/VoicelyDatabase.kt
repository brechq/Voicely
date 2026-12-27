package com.brechq.voicely.core.data.notes

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [NoteEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class VoicelyDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        fun build(context: Context): VoicelyDatabase = Room.databaseBuilder(
            context.applicationContext,
            VoicelyDatabase::class.java,
            "voicely_notes.db",
        ).build()
    }
}

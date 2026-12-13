package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.NoteEntity

@Database(entities = [NoteEntity::class], version = 2, exportSchema = false)
abstract class LogitDatabase : RoomDatabase() {
  abstract fun noteDao(): NoteDao

  companion object {
    @Volatile private var INSTANCE: LogitDatabase? = null

    fun getInstance(context: Context): LogitDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                LogitDatabase::class.java,
                "logit_notes.db",
              )
              .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
              .fallbackToDestructiveMigration(true)
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}

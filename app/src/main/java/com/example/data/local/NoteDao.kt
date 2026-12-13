package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.NoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
  @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
  fun observeNotes(): Flow<List<NoteEntity>>

  @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
  suspend fun getAllSnapshot(): List<NoteEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertNote(note: NoteEntity): Long

  @Update
  suspend fun updateNote(note: NoteEntity)

  @Query("UPDATE notes SET isPinned = :pinned, updatedAt = :updatedAt WHERE id = :id")
  suspend fun setPinned(id: Long, pinned: Boolean, updatedAt: Long)

  @Query("DELETE FROM notes WHERE id = :id")
  suspend fun deleteById(id: Long)
}

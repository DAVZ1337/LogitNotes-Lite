package com.example.data.local

import com.example.data.model.NoteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class NoteRepository(private val noteDao: NoteDao) {
  val notes: Flow<List<NoteEntity>> = noteDao.observeNotes()

  suspend fun saveNote(note: NoteEntity): Long =
    withContext(Dispatchers.IO) {
      val now = System.currentTimeMillis()
      if (note.id == 0L) {
        noteDao.insertNote(note.copy(createdAt = now, updatedAt = now))
      } else {
        noteDao.updateNote(note.copy(updatedAt = now))
        note.id
      }
    }

  suspend fun togglePin(note: NoteEntity) =
    withContext(Dispatchers.IO) {
      noteDao.setPinned(
        id = note.id,
        pinned = !note.isPinned,
        updatedAt = System.currentTimeMillis(),
      )
    }

  suspend fun deleteById(id: Long) =
    withContext(Dispatchers.IO) { noteDao.deleteById(id) }

  suspend fun duplicateNote(note: NoteEntity, defaultCopyTitle: String, copySuffix: String): Long =
    withContext(Dispatchers.IO) {
      val now = System.currentTimeMillis()
      val copyTitle =
        if (note.title.isBlank()) defaultCopyTitle else "${note.title.trim()} $copySuffix"
      noteDao.insertNote(
        note.copy(
          id = 0L,
          title = copyTitle,
          isPinned = false,
          createdAt = now,
          updatedAt = now,
        )
      )
    }

  suspend fun exportAllAsPlainText(headerTitle: String): String =
    withContext(Dispatchers.IO) {
      val notes = noteDao.getAllSnapshot()
      if (notes.isEmpty()) return@withContext ""
      buildString {
        appendLine(headerTitle)
        appendLine("========================")
        appendLine()
        notes.forEachIndexed { idx, note ->
          append(formatNoteForSharing(note))
          if (idx < notes.lastIndex) {
            appendLine()
            appendLine("------------------------")
            appendLine()
          }
        }
      }
    }

  fun formatNoteForSharing(note: NoteEntity): String = buildString {
    if (note.title.isNotBlank()) {
      appendLine(note.title.trim())
    }
    if (note.isChecklist) {
      note.parsedChecklist().forEach { item ->
        val mark = if (item.isDone) "[x]" else "[ ]"
        appendLine("$mark ${item.text}")
      }
    } else if (note.content.isNotBlank()) {
      appendLine(note.content.trim())
    }
  }.trim()
}

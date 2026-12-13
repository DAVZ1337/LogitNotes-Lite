package com.example.data.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Immutable
@Entity(
  tableName = "notes",
  indices = [Index(value = ["isPinned", "updatedAt"]), Index(value = ["updatedAt"])],
)
data class NoteEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String = "",
  val content: String = "",
  val checklistJson: String = "",
  val isChecklist: Boolean = false,
  val isPinned: Boolean = false,
  val colorIndex: Int = 0,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
) {
  fun parsedChecklist(): List<ChecklistItem> =
    if (!isChecklist || checklistJson.isBlank()) emptyList()
    else ChecklistItem.decodeList(checklistJson)

  fun noteColor(): NoteColor = NoteColor.fromIndex(colorIndex)

  fun isEffectivelyBlank(): Boolean =
    title.isBlank() && content.isBlank() && parsedChecklist().none { it.text.isNotBlank() }
}

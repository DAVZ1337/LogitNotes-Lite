package com.example

import com.example.data.model.ChecklistItem
import com.example.data.model.NoteEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun checklistEncodeAndDecodeRoundTrip() {
    val items =
      listOf(
        ChecklistItem(id = "1", text = "Comprar cuaderno", isDone = false),
        ChecklistItem(id = "2", text = "Revisar notas", isDone = true),
      )
    val encoded = ChecklistItem.encodeList(items)
    val decoded = ChecklistItem.decodeList(encoded)
    assertEquals(items, decoded)
  }

  @Test
  fun noteBlankDetectionWorksForTextAndChecklists() {
    assertTrue(NoteEntity(title = "  ", content = "").isEffectivelyBlank())
    assertFalse(NoteEntity(title = "", content = "Hola").isEffectivelyBlank())
    assertTrue(
      NoteEntity(
          isChecklist = true,
          checklistJson = ChecklistItem.encodeList(listOf(ChecklistItem(id = "1", text = " "))),
        )
        .isEffectivelyBlank()
    )
    assertFalse(
      NoteEntity(
          isChecklist = true,
          checklistJson = ChecklistItem.encodeList(listOf(ChecklistItem(id = "1", text = "Ok"))),
        )
        .isEffectivelyBlank()
    )
  }
}

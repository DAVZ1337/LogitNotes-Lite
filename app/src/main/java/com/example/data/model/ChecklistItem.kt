package com.example.data.model

import androidx.compose.runtime.Immutable
import java.util.UUID

@Immutable
data class ChecklistItem(
  val id: String = UUID.randomUUID().toString(),
  val text: String,
  val isDone: Boolean = false,
) {
  companion object {
    fun decodeList(raw: String): List<ChecklistItem> {
      if (raw.isBlank()) return emptyList()
      return raw
        .split('\n')
        .mapNotNull { line ->
          if (line.isEmpty()) return@mapNotNull null
          val parts = line.split('\t', limit = 3)
          if (parts.size < 3) return@mapNotNull null
          ChecklistItem(
            id = unescape(parts[1]).ifBlank { UUID.randomUUID().toString() },
            text = unescape(parts[2]),
            isDone = parts[0] == "1",
          )
        }
    }

    fun encodeList(items: List<ChecklistItem>): String {
      if (items.isEmpty()) return ""
      return items.joinToString("\n") { item ->
        val doneFlag = if (item.isDone) "1" else "0"
        "$doneFlag\t${escape(item.id)}\t${escape(item.text)}"
      }
    }

    private fun escape(value: String): String = buildString(value.length) {
      for (ch in value) {
        when (ch) {
          '\\' -> append("\\\\")
          '\n' -> append("\\n")
          '\r' -> append("\\r")
          '\t' -> append("\\t")
          else -> append(ch)
        }
      }
    }

    private fun unescape(value: String): String = buildString(value.length) {
      var i = 0
      while (i < value.length) {
        val ch = value[i]
        if (ch == '\\' && i + 1 < value.length) {
          when (value[i + 1]) {
            '\\' -> append('\\')
            'n' -> append('\n')
            'r' -> append('\r')
            't' -> append('\t')
            else -> append(value[i + 1])
          }
          i += 2
        } else {
          append(ch)
          i += 1
        }
      }
    }
  }
}

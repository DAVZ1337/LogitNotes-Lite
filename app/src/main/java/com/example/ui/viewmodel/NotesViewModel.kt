package com.example.ui.viewmodel

import android.app.Application
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.LogitDatabase
import com.example.data.local.NoteRepository
import com.example.data.local.PreferencesRepository
import com.example.data.model.ChecklistItem
import com.example.data.model.NoteEntity
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppScreen {
  data object Home : AppScreen
  data object Editor : AppScreen
  data object Settings : AppScreen
}

@Immutable
data class HomeUiState(
  val notes: List<NoteEntity> = emptyList(),
  val totalCount: Int = 0,
  val searchQuery: String = "",
  val preferences: UserPreferences = UserPreferences(),
  val isLoaded: Boolean = false,
)

@Immutable
data class EditorDraft(
  val id: Long = 0L,
  val title: String = "",
  val content: String = "",
  val isChecklist: Boolean = false,
  val checklistItems: List<ChecklistItem> = emptyList(),
  val isPinned: Boolean = false,
  val colorIndex: Int = 0,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
  val isDirty: Boolean = false,
) {
  fun toEntity(): NoteEntity =
    NoteEntity(
      id = id,
      title = title.trimEnd(),
      content = content,
      checklistJson = if (isChecklist) ChecklistItem.encodeList(checklistItems) else "",
      isChecklist = isChecklist,
      isPinned = isPinned,
      colorIndex = colorIndex,
      createdAt = createdAt,
      updatedAt = updatedAt,
    )

  fun isEffectivelyBlank(): Boolean =
    title.isBlank() && content.isBlank() && checklistItems.none { it.text.isNotBlank() }

  fun wordCount(): Int {
    val combined =
      if (isChecklist) {
        title + " " + checklistItems.joinToString(" ") { it.text }
      } else {
        "$title $content"
      }
    return combined.trim().split(Regex("\\s+")).count { it.isNotBlank() }
  }
}

sealed interface UiEvent {
  data class Message(@param:StringRes val messageRes: Int) : UiEvent
  data class ShareText(val title: String, val body: String) : UiEvent
}

@OptIn(FlowPreview::class)
class NotesViewModel(application: Application) : AndroidViewModel(application) {
  private val database = LogitDatabase.getInstance(application)
  private val noteRepository = NoteRepository(database.noteDao())
  private val prefsRepository = PreferencesRepository(application)

  private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
  val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val debouncedQuery = _searchQuery.debounce(200L).distinctUntilChanged()

  private val _editorDraft = MutableStateFlow(EditorDraft())
  val editorDraft: StateFlow<EditorDraft> = _editorDraft.asStateFlow()

  private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 4)
  val events = _events.asSharedFlow()

  private var autosaveJob: Job? = null

  val homeUiState: StateFlow<HomeUiState> =
    combine(noteRepository.notes, prefsRepository.preferencesFlow, debouncedQuery) {
        allNotes,
        prefs,
        query ->
        val q = query.trim().lowercase()
        val filtered =
          if (q.isEmpty()) {
            allNotes
          } else {
            allNotes.filter { note ->
              note.title.lowercase().contains(q) ||
                note.content.lowercase().contains(q) ||
                (note.isChecklist && note.checklistJson.lowercase().contains(q))
            }
          }

        val sorted =
          if (prefs.sortNewestFirst) {
            filtered
          } else {
            filtered.sortedWith(
              compareByDescending<NoteEntity> { it.isPinned }.thenBy { it.updatedAt }
            )
          }

        HomeUiState(
          notes = sorted,
          totalCount = allNotes.size,
          searchQuery = query,
          preferences = prefs,
          isLoaded = true,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(),
      )

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { prefsRepository.setThemeMode(mode) }
  }

  fun setSortNewestFirst(newestFirst: Boolean) {
    viewModelScope.launch { prefsRepository.setSortNewestFirst(newestFirst) }
  }

  fun openSettings() {
    _currentScreen.value = AppScreen.Settings
  }

  fun navigateHome() {
    _currentScreen.value = AppScreen.Home
  }

  fun saveQuickLog(rawText: String) {
    val text = rawText.trim()
    if (text.isEmpty()) return
    val lines = text.lines()
    val firstLine = lines.first().trim()
    val (title, content) =
      if (lines.size > 1) {
        firstLine.take(80) to lines.drop(1).joinToString("\n").trim()
      } else {
        "" to text
      }
    viewModelScope.launch {
      noteRepository.saveNote(NoteEntity(title = title, content = content))
      _events.tryEmit(UiEvent.Message(R.string.msg_quick_saved))
    }
  }

  fun openNewNote(asChecklist: Boolean = false) {
    autosaveJob?.cancel()
    val initialItems = if (asChecklist) listOf(ChecklistItem(text = "")) else emptyList()
    _editorDraft.value = EditorDraft(isChecklist = asChecklist, checklistItems = initialItems)
    _currentScreen.value = AppScreen.Editor
  }

  fun openNote(note: NoteEntity) {
    autosaveJob?.cancel()
    _editorDraft.value =
      EditorDraft(
        id = note.id,
        title = note.title,
        content = note.content,
        isChecklist = note.isChecklist,
        checklistItems = note.parsedChecklist(),
        isPinned = note.isPinned,
        colorIndex = note.colorIndex,
        createdAt = note.createdAt,
        updatedAt = note.updatedAt,
        isDirty = false,
      )
    _currentScreen.value = AppScreen.Editor
  }

  fun updateDraftTitle(title: String) {
    updateDraft { it.copy(title = title, isDirty = true) }
  }

  fun updateDraftContent(content: String) {
    updateDraft { it.copy(content = content, isDirty = true) }
  }

  fun toggleDraftPin() {
    updateDraft { it.copy(isPinned = !it.isPinned, isDirty = true) }
  }

  fun updateDraftColor(colorIndex: Int) {
    updateDraft { it.copy(colorIndex = colorIndex, isDirty = true) }
  }

  fun toggleDraftChecklistMode() {
    updateDraft { draft ->
      if (draft.isChecklist) {
        val text =
          draft.checklistItems.filter { it.text.isNotBlank() }.joinToString("\n") { it.text }
        draft.copy(isChecklist = false, content = text, isDirty = true)
      } else {
        val lines =
          draft.content
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { ChecklistItem(text = it) }
            .ifEmpty { listOf(ChecklistItem(text = "")) }
        draft.copy(isChecklist = true, checklistItems = lines, isDirty = true)
      }
    }
  }

  fun addChecklistItem() {
    updateDraft { draft ->
      draft.copy(checklistItems = draft.checklistItems + ChecklistItem(text = ""), isDirty = true)
    }
  }

  fun updateChecklistItemText(itemId: String, text: String) {
    updateDraft { draft ->
      draft.copy(
        checklistItems =
          draft.checklistItems.map { item ->
            if (item.id == itemId) item.copy(text = text) else item
          },
        isDirty = true,
      )
    }
  }

  fun toggleChecklistItemDone(itemId: String) {
    updateDraft { draft ->
      draft.copy(
        checklistItems =
          draft.checklistItems.map { item ->
            if (item.id == itemId) item.copy(isDone = !item.isDone) else item
          },
        isDirty = true,
      )
    }
  }

  fun removeChecklistItem(itemId: String) {
    updateDraft { draft ->
      val remaining = draft.checklistItems.filterNot { it.id == itemId }
      draft.copy(
        checklistItems = remaining.ifEmpty { listOf(ChecklistItem(text = "")) },
        isDirty = true,
      )
    }
  }

  private fun updateDraft(transform: (EditorDraft) -> EditorDraft) {
    _editorDraft.update(transform)
    scheduleAutosave()
  }

  private fun scheduleAutosave() {
    autosaveJob?.cancel()
    autosaveJob =
      viewModelScope.launch {
        delay(500L)
        persistDraftIfNeeded()
      }
  }

  private suspend fun persistDraftIfNeeded() {
    val draft = _editorDraft.value
    if (!draft.isDirty || draft.isEffectivelyBlank()) return
    val savedId = noteRepository.saveNote(draft.toEntity())
    _editorDraft.update { current ->
      current.copy(
        id = if (current.id == 0L) savedId else current.id,
        updatedAt = System.currentTimeMillis(),
        isDirty = false,
      )
    }
  }

  fun closeEditor() {
    autosaveJob?.cancel()
    val draft = _editorDraft.value
    viewModelScope.launch {
      if (draft.isDirty && !draft.isEffectivelyBlank()) {
        noteRepository.saveNote(draft.toEntity())
      } else if (draft.id != 0L && draft.isEffectivelyBlank()) {
        noteRepository.deleteById(draft.id)
      }
      _currentScreen.value = AppScreen.Home
    }
  }

  fun shareCurrentDraft() {
    val entity = _editorDraft.value.toEntity()
    val formatted = noteRepository.formatNoteForSharing(entity)
    if (formatted.isBlank()) {
      _events.tryEmit(UiEvent.Message(R.string.msg_note_empty))
      return
    }
    val fallbackTitle = getApplication<Application>().getString(R.string.share_default_title)
    _events.tryEmit(
      UiEvent.ShareText(title = entity.title.ifBlank { fallbackTitle }, body = formatted)
    )
  }

  fun shareNote(note: NoteEntity) {
    val formatted = noteRepository.formatNoteForSharing(note)
    if (formatted.isBlank()) return
    val fallbackTitle = getApplication<Application>().getString(R.string.share_default_title)
    _events.tryEmit(
      UiEvent.ShareText(title = note.title.ifBlank { fallbackTitle }, body = formatted)
    )
  }

  fun exportAllNotes() {
    viewModelScope.launch {
      val header = getApplication<Application>().getString(R.string.export_header)
      val exported = noteRepository.exportAllAsPlainText(header)
      if (exported.isBlank()) {
        _events.tryEmit(UiEvent.Message(R.string.msg_no_export_notes))
      } else {
        _events.tryEmit(UiEvent.ShareText(title = "LogitNotes Backup", body = exported))
      }
    }
  }

  fun togglePin(note: NoteEntity) {
    viewModelScope.launch { noteRepository.togglePin(note) }
  }

  fun deleteNote(note: NoteEntity) {
    viewModelScope.launch {
      noteRepository.deleteById(note.id)
      _events.tryEmit(UiEvent.Message(R.string.msg_deleted))
    }
  }

  fun deleteCurrentDraft() {
    autosaveJob?.cancel()
    val draft = _editorDraft.value
    viewModelScope.launch {
      if (draft.id != 0L) {
        noteRepository.deleteById(draft.id)
        _events.tryEmit(UiEvent.Message(R.string.msg_deleted))
      }
      _currentScreen.value = AppScreen.Home
    }
  }

  fun duplicateNote(note: NoteEntity) {
    viewModelScope.launch {
      val app = getApplication<Application>()
      noteRepository.duplicateNote(
        note = note,
        defaultCopyTitle = app.getString(R.string.copy_default),
        copySuffix = app.getString(R.string.copy_suffix),
      )
      _events.tryEmit(UiEvent.Message(R.string.msg_duplicated))
    }
  }
}

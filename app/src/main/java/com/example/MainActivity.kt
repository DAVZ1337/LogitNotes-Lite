package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NoteEditorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LogitNotesTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.NotesViewModel
import com.example.ui.viewmodel.UiEvent

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: NotesViewModel = viewModel()
      val homeState by viewModel.homeUiState.collectAsStateWithLifecycle()
      val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
      val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
      val editorDraft by viewModel.editorDraft.collectAsStateWithLifecycle()
      val snackbarHostState = remember { SnackbarHostState() }

      LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
          when (event) {
            is UiEvent.Message -> {
              snackbarHostState.currentSnackbarData?.dismiss()
              snackbarHostState.showSnackbar(getString(event.messageRes))
            }
            is UiEvent.ShareText -> {
              val sendIntent =
                Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_SUBJECT, event.title)
                  putExtra(Intent.EXTRA_TEXT, event.body)
                }
              startActivity(
                Intent.createChooser(sendIntent, getString(R.string.share_chooser_title))
              )
            }
          }
        }
      }

      val prefs = homeState.preferences
      LogitNotesTheme(themeMode = prefs.themeMode) {
        when (screen) {
          AppScreen.Home ->
            HomeScreen(
              uiState = homeState,
              searchQuery = searchQuery,
              snackbarHostState = snackbarHostState,
              onSearchQueryChange = viewModel::setSearchQuery,
              onOpenSettings = viewModel::openSettings,
              onQuickLogSave = viewModel::saveQuickLog,
              onNewNote = viewModel::openNewNote,
              onOpenNote = viewModel::openNote,
              onTogglePin = viewModel::togglePin,
              onDuplicate = viewModel::duplicateNote,
              onShare = viewModel::shareNote,
              onDelete = viewModel::deleteNote,
            )
          AppScreen.Editor ->
            NoteEditorScreen(
              draft = editorDraft,
              onBack = viewModel::closeEditor,
              onTitleChange = viewModel::updateDraftTitle,
              onContentChange = viewModel::updateDraftContent,
              onTogglePin = viewModel::toggleDraftPin,
              onSelectColor = viewModel::updateDraftColor,
              onToggleChecklistMode = viewModel::toggleDraftChecklistMode,
              onAddChecklistItem = viewModel::addChecklistItem,
              onChecklistTextChange = viewModel::updateChecklistItemText,
              onChecklistToggleDone = viewModel::toggleChecklistItemDone,
              onChecklistRemove = viewModel::removeChecklistItem,
              onShare = viewModel::shareCurrentDraft,
              onDelete = viewModel::deleteCurrentDraft,
            )
          AppScreen.Settings ->
            SettingsScreen(
              preferences = prefs,
              totalCount = homeState.totalCount,
              onBack = viewModel::navigateHome,
              onSelectTheme = viewModel::setThemeMode,
              onToggleSortNewest = viewModel::setSortNewestFirst,
              onExportAll = viewModel::exportAllNotes,
            )
        }
      }
    }
  }
}

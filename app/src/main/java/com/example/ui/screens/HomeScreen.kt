package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NoteEntity
import com.example.ui.components.NoteCard
import com.example.ui.icons.LogitIcons
import com.example.ui.viewmodel.HomeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  uiState: HomeUiState,
  searchQuery: String,
  snackbarHostState: SnackbarHostState,
  onSearchQueryChange: (String) -> Unit,
  onOpenSettings: () -> Unit,
  onQuickLogSave: (String) -> Unit,
  onNewNote: (Boolean) -> Unit,
  onOpenNote: (NoteEntity) -> Unit,
  onTogglePin: (NoteEntity) -> Unit,
  onDuplicate: (NoteEntity) -> Unit,
  onShare: (NoteEntity) -> Unit,
  onDelete: (NoteEntity) -> Unit,
) {
  var searchVisible by rememberSaveable { mutableStateOf(false) }
  var quickLogText by rememberSaveable { mutableStateOf("") }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
          ),
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
              painter = painterResource(id = R.drawable.logitnotes_lite_icon),
              contentDescription = null,
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.titleLarge,
            )
            if (uiState.totalCount > 0) {
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "${uiState.totalCount}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier =
                  Modifier.background(
                      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                      shape = RoundedCornerShape(6.dp),
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        },
        actions = {
          IconButton(
            onClick = {
              if (searchVisible) {
                searchVisible = false
                onSearchQueryChange("")
              } else {
                searchVisible = true
              }
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("search_toggle_button"),
          ) {
            Icon(
              imageVector = if (searchVisible) Icons.Filled.Close else Icons.Filled.Search,
              contentDescription =
                stringResource(
                  if (searchVisible) R.string.cd_close_search else R.string.cd_search_notes
                ),
            )
          }
          IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("settings_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Settings,
              contentDescription = stringResource(R.string.settings_title),
            )
          }
        },
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = { onNewNote(false) },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
        modifier = Modifier.testTag("create_note_fab"),
      ) {
        Icon(
          imageVector = Icons.Filled.Add,
          contentDescription = stringResource(R.string.new_note),
        )
      }
    },
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      if (searchVisible) {
        SearchBarField(query = searchQuery, onQueryChange = onSearchQueryChange)
      }

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          BasicTextField(
            value = quickLogText,
            onValueChange = { quickLogText = it },
            textStyle =
              MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface
              ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            maxLines = 3,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions =
              KeyboardActions(
                onSend = {
                  if (quickLogText.isNotBlank()) {
                    onQuickLogSave(quickLogText)
                    quickLogText = ""
                  }
                }
              ),
            modifier = Modifier.weight(1f).padding(vertical = 8.dp).testTag("quick_log_input"),
            decorationBox = { inner ->
              Box {
                if (quickLogText.isEmpty()) {
                  Text(
                    text = stringResource(R.string.quick_log_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                  )
                }
                inner()
              }
            },
          )
          if (quickLogText.isNotBlank()) {
            IconButton(
              onClick = {
                onQuickLogSave(quickLogText)
                quickLogText = ""
              },
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("quick_log_save_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = stringResource(R.string.cd_save_quick),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          } else {
            IconButton(
              onClick = { onNewNote(true) },
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("quick_checklist_button"),
            ) {
              Icon(
                imageVector = LogitIcons.CheckBoxUnchecked,
                contentDescription = stringResource(R.string.new_checklist),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      if (uiState.isLoaded && uiState.notes.isEmpty()) {
        EmptyNotesState(
          isFiltered = searchQuery.isNotBlank(),
          onCreateNote = { onNewNote(false) },
        )
      } else {
        LazyVerticalStaggeredGrid(
          columns = StaggeredGridCells.Adaptive(minSize = 160.dp),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
          verticalItemSpacing = 10.dp,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize().testTag("notes_grid"),
        ) {
          items(
            items = uiState.notes,
            key = { it.id },
            contentType = { if (it.isChecklist) 1 else 0 },
          ) { note ->
            NoteCard(
              note = note,
              onClick = { onOpenNote(note) },
              onTogglePin = { onTogglePin(note) },
              onDuplicate = { onDuplicate(note) },
              onShare = { onShare(note) },
              onDelete = { onDelete(note) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SearchBarField(query: String, onQueryChange: (String) -> Unit) {
  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    placeholder = { Text(stringResource(R.string.search_hint)) },
    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
    trailingIcon = {
      if (query.isNotEmpty()) {
        IconButton(onClick = { onQueryChange("") }) {
          Icon(
            Icons.Filled.Close,
            contentDescription = stringResource(R.string.cd_clear_search),
          )
        }
      }
    },
    singleLine = true,
    shape = MaterialTheme.shapes.medium,
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    modifier =
      Modifier.fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 4.dp)
        .testTag("search_input_field"),
  )
}

@Composable
private fun EmptyNotesState(
  isFiltered: Boolean,
  onCreateNote: () -> Unit,
) {
  Box(
    modifier = Modifier.fillMaxSize().padding(32.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.widthIn(max = 360.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.logitnotes_lite_icon),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(68.dp).clip(RoundedCornerShape(18.dp)),
      )
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text =
          if (isFiltered) stringResource(R.string.empty_filter_title)
          else stringResource(R.string.empty_all_title),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text =
          if (isFiltered) stringResource(R.string.empty_filter_subtitle)
          else stringResource(R.string.empty_all_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (!isFiltered) {
        Spacer(modifier = Modifier.height(20.dp))
        Button(
          onClick = onCreateNote,
          modifier = Modifier.testTag("empty_create_note_button"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.new_note))
        }
      }
    }
  }
}

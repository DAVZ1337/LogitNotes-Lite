package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NoteColor
import com.example.ui.icons.LogitIcons
import com.example.ui.theme.LocalLogitTokens
import com.example.ui.util.TimeFormatters
import com.example.ui.viewmodel.EditorDraft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
  draft: EditorDraft,
  onBack: () -> Unit,
  onTitleChange: (String) -> Unit,
  onContentChange: (String) -> Unit,
  onTogglePin: () -> Unit,
  onSelectColor: (Int) -> Unit,
  onToggleChecklistMode: () -> Unit,
  onAddChecklistItem: () -> Unit,
  onChecklistTextChange: (String, String) -> Unit,
  onChecklistToggleDone: (String) -> Unit,
  onChecklistRemove: (String) -> Unit,
  onShare: () -> Unit,
  onDelete: () -> Unit,
) {
  BackHandler { onBack() }

  val tokens = LocalLogitTokens.current
  val noteColor = NoteColor.fromIndex(draft.colorIndex)
  val canvasBg =
    if (noteColor == NoteColor.DEFAULT) MaterialTheme.colorScheme.background
    else tokens.cardColorFor(noteColor)

  val scrollState = rememberScrollState()
  val wordCount =
    remember(draft.title, draft.content, draft.checklistItems, draft.isChecklist) {
      draft.wordCount()
    }

  Scaffold(
    containerColor = canvasBg,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = canvasBg,
            scrolledContainerColor = canvasBg,
          ),
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("editor_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.action_save_back),
            )
          }
        },
        title = {},
        actions = {
          IconButton(
            onClick = onTogglePin,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("editor_pin_button"),
          ) {
            Icon(
              imageVector = if (draft.isPinned) LogitIcons.PinFilled else LogitIcons.PinOutlined,
              contentDescription =
                stringResource(
                  if (draft.isPinned) R.string.action_unpin else R.string.action_pin
                ),
              tint =
                if (draft.isPinned) tokens.pinAccent
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onToggleChecklistMode,
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("editor_checklist_toggle"),
          ) {
            Icon(
              imageVector =
                if (draft.isChecklist) LogitIcons.Notes else LogitIcons.CheckBoxUnchecked,
              contentDescription =
                stringResource(
                  if (draft.isChecklist) R.string.cd_convert_to_text
                  else R.string.cd_convert_to_list
                ),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onShare,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("editor_share_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Share,
              contentDescription = stringResource(R.string.action_share),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("editor_delete_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Delete,
              contentDescription = stringResource(R.string.action_delete),
              tint = MaterialTheme.colorScheme.error,
            )
          }
        },
      )
    },
    bottomBar = {
      Surface(color = canvasBg, modifier = Modifier.fillMaxWidth().imePadding()) {
        Column {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text =
                stringResource(R.string.editor_edited_at, TimeFormatters.formatFull(draft.updatedAt)),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val wordsText =
              if (wordCount == 1) stringResource(R.string.editor_word_singular, wordCount)
              else stringResource(R.string.editor_word_plural, wordCount)
            val statusText =
              stringResource(if (draft.isDirty) R.string.editor_saving else R.string.editor_saved)
            Text(
              text = "$wordsText · $statusText",
              style = MaterialTheme.typography.labelSmall,
              color =
                if (draft.isDirty) MaterialTheme.colorScheme.primary else tokens.successAccent,
            )
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.widthIn(max = 720.dp)
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          NoteColor.entries.forEach { color ->
            val selected = draft.colorIndex == color.index
            val swatchFill =
              if (color == NoteColor.DEFAULT) MaterialTheme.colorScheme.surface
              else tokens.cardColorFor(color)
            val colorLabel = stringResource(color.labelRes)
            Box(
              modifier =
                Modifier.size(30.dp)
                  .clip(CircleShape)
                  .background(swatchFill)
                  .border(
                    width = if (selected) 2.dp else 1.dp,
                    color =
                      if (selected) color.accent
                      else MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape,
                  )
                  .clickable { onSelectColor(color.index) }
                  .testTag("color_swatch_${color.index}"),
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = stringResource(R.string.cd_color_selected, colorLabel),
                  tint = color.accent,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }

        BasicTextField(
          value = draft.title,
          onValueChange = onTitleChange,
          textStyle =
            MaterialTheme.typography.headlineMedium.copy(
              color = MaterialTheme.colorScheme.onSurface
            ),
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          modifier = Modifier.fillMaxWidth().testTag("editor_title_input"),
          decorationBox = { innerTextField ->
            Box {
              if (draft.title.isEmpty()) {
                Text(
                  text = stringResource(R.string.editor_title_hint),
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                )
              }
              innerTextField()
            }
          },
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (draft.isChecklist) {
          draft.checklistItems.forEach { item ->
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Checkbox(
                checked = item.isDone,
                onCheckedChange = { onChecklistToggleDone(item.id) },
              )
              BasicTextField(
                value = item.text,
                onValueChange = { onChecklistTextChange(item.id, it) },
                textStyle =
                  MaterialTheme.typography.bodyLarge.copy(
                    color =
                      if (item.isDone) MaterialTheme.colorScheme.onSurfaceVariant
                      else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (item.isDone) TextDecoration.LineThrough else null,
                  ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                  Box {
                    if (item.text.isEmpty()) {
                      Text(
                        text = stringResource(R.string.checklist_item_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                      )
                    }
                    inner()
                  }
                },
              )
              IconButton(
                onClick = { onChecklistRemove(item.id) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = stringResource(R.string.cd_remove_item),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(6.dp))
          TextButton(
            onClick = onAddChecklistItem,
            modifier = Modifier.testTag("add_checklist_item_button"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.checklist_add_item))
          }
        } else {
          BasicTextField(
            value = draft.content,
            onValueChange = onContentChange,
            textStyle =
              MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface
              ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 280.dp)
                .testTag("editor_content_input"),
            decorationBox = { innerTextField ->
              Box {
                if (draft.content.isEmpty()) {
                  Text(
                    text = stringResource(R.string.editor_content_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                  )
                }
                innerTextField()
              }
            },
          )
        }

        Spacer(modifier = Modifier.height(32.dp))
      }
    }
  }
}

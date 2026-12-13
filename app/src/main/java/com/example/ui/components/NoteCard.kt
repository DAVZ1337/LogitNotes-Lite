package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NoteColor
import com.example.data.model.NoteEntity
import com.example.ui.icons.LogitIcons
import com.example.ui.theme.LocalLogitTokens
import com.example.ui.util.TimeFormatters

@Composable
fun NoteCard(
  note: NoteEntity,
  onClick: () -> Unit,
  onTogglePin: () -> Unit,
  onDuplicate: () -> Unit,
  onShare: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val tokens = LocalLogitTokens.current
  val noteColor = note.noteColor()
  val bgColor = tokens.cardColorFor(noteColor)
  val borderColor =
    if (noteColor == NoteColor.DEFAULT) {
      MaterialTheme.colorScheme.outlineVariant
    } else {
      noteColor.accent.copy(alpha = if (tokens.isDark) 0.45f else 0.55f)
    }

  val checklist = remember(note.checklistJson, note.isChecklist) { note.parsedChecklist() }
  val timeLabel =
    remember(note.updatedAt) { TimeFormatters.formatRelativeCompact(context, note.updatedAt) }
  var menuExpanded by remember { mutableStateOf(false) }

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag("note_card_${note.id}"),
    shape = MaterialTheme.shapes.medium,
    color = bgColor,
    border = BorderStroke(if (tokens.isDark) 1.dp else 1.25.dp, borderColor),
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
  ) {
    Column(modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (noteColor != NoteColor.DEFAULT) {
          Box(
            modifier =
              Modifier.size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(noteColor.accent)
          )
          Spacer(modifier = Modifier.width(6.dp))
        }
        if (note.isPinned) {
          Icon(
            imageVector = LogitIcons.PinFilled,
            contentDescription = stringResource(R.string.cd_pinned),
            tint = tokens.pinAccent,
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
        }
        if (note.isChecklist && checklist.isNotEmpty()) {
          val doneCount = checklist.count { it.isDone }
          Text(
            text = "$doneCount/${checklist.size}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier =
              Modifier.background(
                  color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                  shape = RoundedCornerShape(6.dp),
                )
                .padding(horizontal = 6.dp, vertical = 2.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
        }
        Spacer(modifier = Modifier.weight(1f))
        Box {
          IconButton(
            onClick = { menuExpanded = true },
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .size(36.dp)
                .testTag("note_menu_${note.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.MoreVert,
              contentDescription = stringResource(R.string.cd_note_options),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
          DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            DropdownMenuItem(
              text = {
                Text(
                  stringResource(
                    if (note.isPinned) R.string.action_unpin else R.string.action_pin
                  )
                )
              },
              leadingIcon = {
                Icon(
                  imageVector =
                    if (note.isPinned) LogitIcons.PinOutlined else LogitIcons.PinFilled,
                  contentDescription = null,
                )
              },
              onClick = {
                menuExpanded = false
                onTogglePin()
              },
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.action_share)) },
              leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onShare()
              },
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.action_duplicate)) },
              leadingIcon = { Icon(LogitIcons.Duplicate, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onDuplicate()
              },
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.action_delete)) },
              leadingIcon = {
                Icon(
                  Icons.Filled.Delete,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error,
                )
              },
              onClick = {
                menuExpanded = false
                onDelete()
              },
            )
          }
        }
      }

      Column(modifier = Modifier.padding(end = 8.dp)) {
        if (note.title.isNotBlank()) {
          Text(
            text = note.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(4.dp))
        }

        if (note.isChecklist) {
          val emptyItemLabel = stringResource(R.string.checklist_empty_item)
          val visibleItems = checklist.take(4)
          visibleItems.forEach { item ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(vertical = 2.dp),
            ) {
              Icon(
                imageVector =
                  if (item.isDone) LogitIcons.CheckBoxChecked else LogitIcons.CheckBoxUnchecked,
                contentDescription = null,
                tint =
                  if (item.isDone) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = item.text.ifBlank { emptyItemLabel },
                style = MaterialTheme.typography.bodyMedium,
                color =
                  if (item.isDone) MaterialTheme.colorScheme.onSurfaceVariant
                  else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (item.isDone) TextDecoration.LineThrough else null,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          if (checklist.size > 4) {
            Text(
              text = stringResource(R.string.checklist_more_count, checklist.size - 4),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(top = 2.dp),
            )
          }
        } else if (note.content.isNotBlank()) {
          Text(
            text = note.content,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 6,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = timeLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
        )
      }
    }
  }
}

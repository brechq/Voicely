package com.brechq.voicely.ui.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brechq.voicely.core.data.notes.NoteEntity
import com.brechq.voicely.core.design.components.VoicelyCard
import com.brechq.voicely.core.design.icons.VoicelyIcons
import com.brechq.voicely.core.design.theme.VoicelyTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesScreen(
    viewModel: NotesViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val dateFormat = remember { SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoicelyTheme.colors.stoneCanvas)
            .padding(horizontal = VoicelyTheme.spacing.dp16),
    ) {
        Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp16))
        Text(
            text = "Notes",
            style = VoicelyTheme.type.screenTitle,
            color = VoicelyTheme.colors.primaryInkLight,
        )
        Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            placeholder = {
                Text(
                    text = "Search saved notes",
                    style = VoicelyTheme.type.label,
                    color = VoicelyTheme.colors.mutedStoneLight,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = VoicelyIcons.Search,
                    contentDescription = null,
                    tint = VoicelyTheme.colors.mutedStoneLight,
                    modifier = Modifier.size(18.dp),
                )
            },
            trailingIcon = {
                if (state.query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onQueryChange("") }) {
                        Icon(
                            imageVector = VoicelyIcons.Close,
                            contentDescription = "Clear search",
                            tint = VoicelyTheme.colors.mutedStoneLight,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(VoicelyTheme.radius.r12),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = VoicelyTheme.colors.primaryInkLight,
                unfocusedBorderColor = VoicelyTheme.colors.hairlineLight,
                focusedContainerColor = VoicelyTheme.colors.cardSurface,
                unfocusedContainerColor = VoicelyTheme.colors.cardSurface,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

        if (state.notes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                VoicelyCard(
                    contentPadding = PaddingValues(VoicelyTheme.spacing.dp24),
                ) {
                    Text(
                        text = if (state.query.isBlank()) "No saved notes yet" else "No matching notes",
                        style = VoicelyTheme.type.cardHeader,
                        color = VoicelyTheme.colors.primaryInkLight,
                    )
                    Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp8))
                    Text(
                        text = if (state.query.isBlank()) {
                            "Record or import audio on the Record tab, then tap the bookmark button to save a transcript locally."
                        } else {
                            "Try a different search term or clear your filter."
                        },
                        style = VoicelyTheme.type.label,
                        color = VoicelyTheme.colors.mutedStoneLight,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp12),
                contentPadding = PaddingValues(bottom = VoicelyTheme.spacing.dp16),
            ) {
                items(state.notes, key = { it.id }) { note ->
                    NoteItemCard(
                        note = note,
                        timestamp = dateFormat.format(Date(note.createdAtMillis)),
                        onClick = { viewModel.startEditing(note) },
                        onCopy = {
                            clipboardManager.setText(AnnotatedString(note.content))
                            scope.launch { snackbarHostState.showSnackbar("Copied note.") }
                        },
                        onDelete = { viewModel.requestDelete(note) },
                    )
                }
            }
        }
    }

    state.editingNote?.let { note ->
        EditNoteSheet(
            note = note,
            onSave = { title, content -> viewModel.saveEdit(note, title, content) },
            onDismiss = viewModel::dismissEditing,
        )
    }

    state.pendingDeleteNote?.let { note ->
        AlertDialog(
            onDismissRequest = viewModel::dismissDelete,
            containerColor = VoicelyTheme.colors.cardSurface,
            title = {
                Text(
                    text = "Delete note?",
                    style = VoicelyTheme.type.cardHeader,
                    color = VoicelyTheme.colors.primaryInkLight,
                )
            },
            text = {
                Text(
                    text = "“${note.title}” will be removed permanently from this device.",
                    style = VoicelyTheme.type.body,
                    color = VoicelyTheme.colors.mutedStoneLight,
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmDelete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoicelyTheme.colors.signalRed,
                        contentColor = VoicelyTheme.colors.cardSurface,
                    ),
                    shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                ) {
                    Text("Delete", style = VoicelyTheme.type.labelSemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDelete) {
                    Text(
                        text = "Cancel",
                        style = VoicelyTheme.type.label,
                        color = VoicelyTheme.colors.mutedStoneLight,
                    )
                }
            },
        )
    }
}

@Composable
private fun NoteItemCard(
    note: NoteEntity,
    timestamp: String,
    onClick: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
) {
    VoicelyCard(
        onClick = onClick,
        contentPadding = PaddingValues(VoicelyTheme.spacing.dp16),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = note.title,
                style = VoicelyTheme.type.bodySemiBold,
                color = VoicelyTheme.colors.primaryInkLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier
                        .size(40.dp)
                        .semantics { contentDescription = "Copy note ${note.title}" },
                ) {
                    Icon(
                        imageVector = VoicelyIcons.Copy,
                        contentDescription = null,
                        tint = VoicelyTheme.colors.mutedStoneLight,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(40.dp)
                        .semantics { contentDescription = "Delete note ${note.title}" },
                ) {
                    Icon(
                        imageVector = VoicelyIcons.Trash,
                        contentDescription = null,
                        tint = VoicelyTheme.colors.mutedStoneLight,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp4))
        Text(
            text = note.content,
            style = VoicelyTheme.type.body,
            color = VoicelyTheme.colors.mutedStoneLight,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))
        Text(
            text = "$timestamp · ${note.languageCode.uppercase()} · ${note.modelName}",
            style = VoicelyTheme.type.monoCaption,
            color = VoicelyTheme.colors.mutedStoneLight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditNoteSheet(
    note: NoteEntity,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(note.id) { mutableStateOf(note.title) }
    var content by remember(note.id) { mutableStateOf(note.content) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VoicelyTheme.colors.cardSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = VoicelyTheme.spacing.dp16)
                .padding(bottom = VoicelyTheme.spacing.dp24),
            verticalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp12),
        ) {
            Text(
                text = "Edit Note",
                style = VoicelyTheme.type.cardHeader,
                color = VoicelyTheme.colors.primaryInkLight,
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title", style = VoicelyTheme.type.label) },
                singleLine = true,
                shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Transcript", style = VoicelyTheme.type.label) },
                minLines = 5,
                maxLines = 10,
                shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp8),
            ) {
                Surface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                    color = VoicelyTheme.colors.tonalSurface,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Cancel",
                            style = VoicelyTheme.type.labelSemiBold,
                            color = VoicelyTheme.colors.primaryInkLight,
                        )
                    }
                }
                Button(
                    onClick = { onSave(title, content) },
                    enabled = content.isNotBlank(),
                    shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoicelyTheme.colors.obsidian,
                        contentColor = VoicelyTheme.colors.primaryInkDark,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Text("Save", style = VoicelyTheme.type.labelSemiBold)
                }
            }
        }
    }
}

package com.brechq.voicely.ui.record

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brechq.voicely.core.design.components.VoicelyAcousticMark
import com.brechq.voicely.core.design.components.VoicelyCard
import com.brechq.voicely.core.design.components.VoicelyRecordOrb
import com.brechq.voicely.core.design.components.VoicelyWaveform
import com.brechq.voicely.core.design.icons.VoicelyIcons
import com.brechq.voicely.core.design.theme.VoicelyTheme
import com.brechq.voicely.core.models.WhisperLanguages
import com.brechq.voicely.core.whisper.DictationPhase
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordScreen(
    viewModel: RecordViewModel,
    snackbarHostState: SnackbarHostState,
    onOpenModels: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var showLanguageSheet by rememberSaveable { mutableStateOf(false) }
    var permissionDeniedPermanently by rememberSaveable { mutableStateOf(false) }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            permissionDeniedPermanently = false
            viewModel.toggleRecording()
        } else {
            permissionDeniedPermanently = true
        }
    }

    val importAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importAudioUri(uri)
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasMicPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasMicPermission) permissionDeniedPermanently = false
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.onAppBackgrounded()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is RecordEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoicelyTheme.colors.stoneCanvas)
            .padding(horizontal = VoicelyTheme.spacing.dp16),
    ) {
        // Top Brand Bar (matches Screen 01)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            VoicelyAcousticMark(size = 28.dp)
            Text(
                text = "Voicely",
                style = VoicelyTheme.type.cardHeader,
                color = VoicelyTheme.colors.primaryInkLight,
            )
        }

        // Main Transcript Card
        VoicelyCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            cornerRadius = VoicelyTheme.radius.r20,
            contentPadding = PaddingValues(VoicelyTheme.spacing.dp16),
        ) {
            // Card Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    when (state.dictation.phase) {
                        DictationPhase.RECORDING -> {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(VoicelyTheme.colors.signalRed),
                            )
                            Text(
                                text = "REC ${formatTimer(state.elapsedSeconds)}",
                                style = VoicelyTheme.type.monoCaption,
                                color = VoicelyTheme.colors.signalRed,
                            )
                        }
                        DictationPhase.PREPARING_MODEL -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.8.dp,
                                color = VoicelyTheme.colors.mutedStoneLight,
                            )
                            Text(
                                text = "LOADING MODEL",
                                style = VoicelyTheme.type.monoCaption,
                                color = VoicelyTheme.colors.mutedStoneLight,
                            )
                        }
                        DictationPhase.FINALIZING -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.8.dp,
                                color = VoicelyTheme.colors.mutedStoneLight,
                            )
                            Text(
                                text = "FINALIZING",
                                style = VoicelyTheme.type.monoCaption,
                                color = VoicelyTheme.colors.mutedStoneLight,
                            )
                        }
                        DictationPhase.IMPORTING -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.8.dp,
                                color = VoicelyTheme.colors.mutedStoneLight,
                            )
                            Text(
                                text = "TRANSCRIBING",
                                style = VoicelyTheme.type.monoCaption,
                                color = VoicelyTheme.colors.mutedStoneLight,
                            )
                        }
                        DictationPhase.IDLE -> {
                            Text(
                                text = "READY",
                                style = VoicelyTheme.type.monoCaption,
                                color = VoicelyTheme.colors.mutedStoneLight,
                            )
                        }
                    }
                }

                if (state.hasInstalledModel) {
                    Text(
                        text = "${state.languageShortLabel} · On-device",
                        style = VoicelyTheme.type.monoCaption,
                        color = VoicelyTheme.colors.mutedStoneLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Surface(
                        onClick = onOpenModels,
                        shape = RoundedCornerShape(50),
                        color = VoicelyTheme.colors.tonalSurface,
                    ) {
                        Text(
                            text = "Get model",
                            style = VoicelyTheme.type.monoCaption,
                            color = VoicelyTheme.colors.primaryInkLight,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

            // Scrollable Transcript Content + Inline States
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp12),
            ) {
                val abiNotice = state.unsupportedAbiReason
                if (abiNotice != null) {
                    InlineStatusBanner(
                        message = abiNotice,
                        actionLabel = null,
                        onAction = null,
                    )
                }

                val errorText = state.dictation.errorMessage
                if (!errorText.isNullOrBlank()) {
                    InlineStatusBanner(
                        message = errorText,
                        actionLabel = "Dismiss",
                        onAction = { viewModel.dismissError() },
                    )
                }

                if (permissionDeniedPermanently && !hasMicPermission) {
                    InlineStatusBanner(
                        message = "Microphone permission is required for live voice dictation.",
                        actionLabel = "Settings",
                        onAction = {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null),
                            )
                            context.startActivity(intent)
                        },
                    )
                }

                if (state.dictation.committedText.isBlank() && state.dictation.partialText.isBlank()) {
                    Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))
                    Text(
                        text = if (state.hasInstalledModel) {
                            "Tap the red microphone button below to dictate, or import an audio file."
                        } else {
                            "Download a Whisper model in the Models tab to transcribe speech on your phone."
                        },
                        style = VoicelyTheme.type.body,
                        color = VoicelyTheme.colors.mutedStoneLight,
                    )
                } else {
                    if (state.dictation.committedText.isNotBlank()) {
                        Text(
                            text = state.dictation.committedText,
                            style = VoicelyTheme.type.body,
                            color = VoicelyTheme.colors.primaryInkLight,
                        )
                    }
                    if (state.dictation.partialText.isNotBlank()) {
                        Text(
                            text = state.dictation.partialText,
                            style = VoicelyTheme.type.body,
                            color = VoicelyTheme.colors.mutedStoneLight,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

            // Minimal Action Row matching Overview PNG (Copy + Save Note icon + Clear)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = {
                        val text = state.fullTranscriptText
                        if (text.isNotEmpty()) {
                            clipboardManager.setText(AnnotatedString(text))
                        }
                    },
                    enabled = state.hasTranscriptToActOn,
                    shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                    color = VoicelyTheme.colors.tonalSurface,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Copy",
                            style = VoicelyTheme.type.labelSemiBold,
                            color = if (state.hasTranscriptToActOn) {
                                VoicelyTheme.colors.primaryInkLight
                            } else {
                                VoicelyTheme.colors.mutedStoneLight
                            },
                        )
                    }
                }

                // Compact Save Note icon button to preserve strict Screen 01 visual minimalism
                Surface(
                    onClick = { viewModel.saveTranscriptAsNote() },
                    enabled = state.dictation.committedText.isNotBlank(),
                    shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                    color = VoicelyTheme.colors.tonalSurface,
                    modifier = Modifier
                        .size(width = 48.dp, height = 44.dp)
                        .semantics {
                            role = Role.Button
                            contentDescription = "Save Note"
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = VoicelyIcons.BookmarkSave,
                            contentDescription = null,
                            tint = if (state.dictation.committedText.isNotBlank()) {
                                VoicelyTheme.colors.primaryInkLight
                            } else {
                                VoicelyTheme.colors.mutedStoneLight
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Surface(
                    onClick = { viewModel.clearTranscript() },
                    enabled = state.hasTranscriptToActOn,
                    shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                    color = VoicelyTheme.colors.tonalSurface,
                    modifier = Modifier
                        .height(44.dp)
                        .semantics { contentDescription = "Clear transcript" },
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = VoicelyTheme.spacing.dp16),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Clear",
                            style = VoicelyTheme.type.label,
                            color = if (state.hasTranscriptToActOn) {
                                VoicelyTheme.colors.primaryInkLight
                            } else {
                                VoicelyTheme.colors.mutedStoneLight
                            },
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

        // Live 28-bar Waveform Card
        VoicelyCard(
            cornerRadius = VoicelyTheme.radius.r16,
            contentPadding = PaddingValues(horizontal = VoicelyTheme.spacing.dp16, vertical = VoicelyTheme.spacing.dp12),
        ) {
            VoicelyWaveform(
                amplitudes = state.amplitudes,
                isActive = state.dictation.phase == DictationPhase.RECORDING,
                barCount = 28,
                height = 42.dp,
            )
        }

        Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp16))

        // Tactile Recording Dock (Import Audio | 72dp Signal Red Orb | Language)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = VoicelyTheme.spacing.dp16),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = { importAudioLauncher.launch(arrayOf("audio/*")) },
                enabled = !state.dictation.isRecording && !state.dictation.isBusy,
                shape = CircleShape,
                color = VoicelyTheme.colors.cardSurface,
                border = BorderStroke(1.dp, VoicelyTheme.colors.hairlineLight),
                modifier = Modifier
                    .size(52.dp)
                    .semantics {
                        role = Role.Button
                        contentDescription = "Import audio file"
                    },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = VoicelyIcons.ImportAudio,
                        contentDescription = null,
                        tint = VoicelyTheme.colors.primaryInkLight,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            VoicelyRecordOrb(
                isRecording = state.dictation.phase == DictationPhase.RECORDING,
                enabled = !state.dictation.isBusy && state.isRuntimeSupported,
                size = 72.dp,
                onClick = {
                    if (state.dictation.phase == DictationPhase.RECORDING) {
                        viewModel.toggleRecording()
                    } else if (!state.hasInstalledModel) {
                        onOpenModels()
                    } else if (hasMicPermission) {
                        viewModel.toggleRecording()
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
            )

            Surface(
                onClick = { showLanguageSheet = true },
                shape = CircleShape,
                color = VoicelyTheme.colors.cardSurface,
                border = BorderStroke(1.dp, VoicelyTheme.colors.hairlineLight),
                modifier = Modifier
                    .size(52.dp)
                    .semantics {
                        role = Role.Button
                        contentDescription = "Select dictation language, currently ${WhisperLanguages.byCode(state.selectedLanguageCode).displayName}"
                    },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = state.languageShortLabel,
                        style = VoicelyTheme.type.monoCaption,
                        color = VoicelyTheme.colors.primaryInkLight,
                        maxLines = 1,
                    )
                }
            }
        }
    }

    if (showLanguageSheet) {
        QuickLanguageSheet(
            selectedCode = state.selectedLanguageCode,
            onSelect = { code ->
                viewModel.selectLanguage(code)
                showLanguageSheet = false
            },
            onDismiss = { showLanguageSheet = false },
        )
    }
}

@Composable
private fun InlineStatusBanner(
    message: String,
    actionLabel: String?,
    onAction: (() -> Unit)?,
) {
    Surface(
        shape = RoundedCornerShape(VoicelyTheme.radius.r12),
        color = VoicelyTheme.colors.tonalSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = VoicelyTheme.spacing.dp12, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp8),
        ) {
            Icon(
                imageVector = VoicelyIcons.Warning,
                contentDescription = null,
                tint = VoicelyTheme.colors.signalRed,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = message,
                style = VoicelyTheme.type.label,
                color = VoicelyTheme.colors.primaryInkLight,
                modifier = Modifier.weight(1f),
            )
            if (actionLabel != null && onAction != null) {
                TextButton(
                    onClick = onAction,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Text(
                        text = actionLabel,
                        style = VoicelyTheme.type.labelSemiBold,
                        color = VoicelyTheme.colors.primaryInkLight,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickLanguageSheet(
    selectedCode: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(query) { WhisperLanguages.search(query) }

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
        ) {
            Text(
                text = "Spoken Language",
                style = VoicelyTheme.type.cardHeader,
                color = VoicelyTheme.colors.primaryInkLight,
            )
            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        text = "Search ${WhisperLanguages.ALL.size} languages",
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
                singleLine = true,
                shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VoicelyTheme.colors.primaryInkLight,
                    unfocusedBorderColor = VoicelyTheme.colors.hairlineLight,
                    focusedContainerColor = VoicelyTheme.colors.stoneCanvas,
                    unfocusedContainerColor = VoicelyTheme.colors.stoneCanvas,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
            ) {
                if (query.isBlank()) {
                    item(key = "auto") {
                        LanguageRow(
                            label = WhisperLanguages.AUTO.displayName,
                            code = "AUTO",
                            selected = selectedCode == WhisperLanguages.AUTO.code,
                            onClick = { onSelect(WhisperLanguages.AUTO.code) },
                        )
                        HorizontalDivider(color = VoicelyTheme.colors.hairlineLight)
                    }
                }
                items(filtered, key = { it.code }) { option ->
                    LanguageRow(
                        label = option.displayName,
                        code = option.shortLabel,
                        selected = selectedCode == option.code,
                        onClick = { onSelect(option.code) },
                    )
                    HorizontalDivider(color = VoicelyTheme.colors.hairlineLight)
                }
            }
        }
    }
}

@Composable
private fun LanguageRow(
    label: String,
    code: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (selected) VoicelyTheme.colors.tonalSurface else VoicelyTheme.colors.cardSurface,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = VoicelyTheme.spacing.dp12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = if (selected) VoicelyTheme.type.bodySemiBold else VoicelyTheme.type.body,
                color = VoicelyTheme.colors.primaryInkLight,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp8),
            ) {
                Text(
                    text = code,
                    style = VoicelyTheme.type.monoCaption,
                    color = VoicelyTheme.colors.mutedStoneLight,
                )
                if (selected) {
                    Icon(
                        imageVector = VoicelyIcons.Check,
                        contentDescription = "Selected",
                        tint = VoicelyTheme.colors.primaryInkLight,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

private fun formatTimer(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

package com.brechq.voicely.ime

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.brechq.voicely.core.design.components.VoicelyRecordOrb
import com.brechq.voicely.core.design.components.VoicelyWaveform
import com.brechq.voicely.core.design.icons.VoicelyIcons
import com.brechq.voicely.core.design.theme.VoicelyTheme
import com.brechq.voicely.core.models.WhisperLanguages
import com.brechq.voicely.core.whisper.DictationPhase
import com.brechq.voicely.core.whisper.DictationUiSnapshot
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private val PUNCTUATION_STRIP = listOf(",", ".", "?", "!", "'", "\"", "-", ":")
private val NUMERIC_ROW_1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
private val NUMERIC_ROW_2 = listOf("@", "#", "$", "%", "&", "-", "+", "(", ")")
private val NUMERIC_ROW_3 = listOf(",", ".", "?", "!", "'", "\"", ":", ";")

@Composable
fun VoicelyImeKeyboardContent(
    imeState: ImeUiState,
    dictation: DictationUiSnapshot,
    amplitudes: List<Float>,
    elapsedSeconds: Int,
    onToggleMic: () -> Unit,
    onInsertText: (String) -> Unit,
    onDeleteChar: () -> Unit,
    onSpace: () -> Unit,
    onDone: () -> Unit,
    onSwitchKeyboard: () -> Unit,
    onOpenAppModels: () -> Unit,
    onOpenAppRecord: () -> Unit,
) {
    var numericMode by remember { mutableStateOf(false) }
    var showPunctuation by remember { mutableStateOf(false) }

    val localeLabel = WhisperLanguages.byCode(imeState.languageCode).shortLabel
    val isRecording = dictation.phase == DictationPhase.RECORDING
    val canUseMic = !imeState.isSensitiveField &&
        imeState.isRuntimeSupported &&
        imeState.hasMicPermission &&
        imeState.activeModel != null &&
        !dictation.isBusy

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(VoicelyTheme.colors.obsidian)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(thickness = 1.dp, color = VoicelyTheme.colors.hairlineDark)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = VoicelyTheme.spacing.dp12, vertical = VoicelyTheme.spacing.dp12),
        ) {
            // Top Utility Bar (clean model indicator + compact punctuation toggle matching Screen 02 minimalism)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = {
                        if (imeState.activeModel == null) onOpenAppModels()
                    },
                    shape = RoundedCornerShape(VoicelyTheme.radius.r8),
                    color = VoicelyTheme.colors.darkKeySurface,
                    border = BorderStroke(1.dp, VoicelyTheme.colors.hairlineDark),
                ) {
                    Text(
                        text = imeState.activeModel?.name ?: "Select model",
                        style = VoicelyTheme.type.caption,
                        color = VoicelyTheme.colors.primaryInkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }

                if (!numericMode) {
                    Surface(
                        onClick = { showPunctuation = !showPunctuation },
                        shape = RoundedCornerShape(VoicelyTheme.radius.r8),
                        color = if (showPunctuation) {
                            VoicelyTheme.colors.primaryInkDark
                        } else {
                            VoicelyTheme.colors.darkKeySurface
                        },
                        modifier = Modifier.semantics {
                            contentDescription = "Toggle punctuation keys"
                        },
                    ) {
                        Text(
                            text = ".,?!",
                            style = VoicelyTheme.type.monoCaption,
                            color = if (showPunctuation) {
                                VoicelyTheme.colors.obsidian
                            } else {
                                VoicelyTheme.colors.mutedStoneDark
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            if (numericMode) {
                Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))
                NumericKeypad(
                    onInsert = onInsertText,
                    onBackToVoice = { numericMode = false },
                    onSpace = onSpace,
                    onDelete = onDeleteChar,
                    onDone = onDone,
                )
            } else {
                if (showPunctuation) {
                    Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp8))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PUNCTUATION_STRIP.forEach { symbol ->
                            DarkKey(
                                label = symbol,
                                onClick = { onInsertText(symbol) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp16))

                // Center Voice Listening Surface
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val statusLabel = when {
                        imeState.isSensitiveField -> "VOICE PAUSED · PASSWORD FIELD"
                        !imeState.isRuntimeSupported -> "ARM64 DEVICE REQUIRED"
                        !imeState.hasMicPermission -> "TAP TO GRANT MICROPHONE"
                        imeState.activeModel == null -> "TAP TO DOWNLOAD MODEL"
                        dictation.phase == DictationPhase.RECORDING -> "LISTENING · ${formatTimer(elapsedSeconds)}"
                        dictation.phase == DictationPhase.PREPARING_MODEL -> "LOADING MODEL…"
                        dictation.phase == DictationPhase.FINALIZING -> "TRANSCRIBING…"
                        !dictation.errorMessage.isNullOrBlank() -> dictation.errorMessage!!.uppercase()
                        else -> "TAP TO SPEAK"
                    }
                    val statusColor = when {
                        isRecording -> VoicelyTheme.colors.signalRedDarkTint
                        !dictation.errorMessage.isNullOrBlank() -> VoicelyTheme.colors.signalRedDarkTint
                        else -> VoicelyTheme.colors.mutedStoneDark
                    }

                    Text(
                        text = statusLabel,
                        style = VoicelyTheme.type.monoCaption,
                        color = statusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .then(
                                when {
                                    !imeState.hasMicPermission && !imeState.isSensitiveField ->
                                        Modifier.clickable(onClick = onOpenAppRecord)
                                    imeState.activeModel == null && !imeState.isSensitiveField ->
                                        Modifier.clickable(onClick = onOpenAppModels)
                                    else -> Modifier
                                },
                            ),
                    )

                    Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp8))

                    VoicelyWaveform(
                        amplitudes = amplitudes,
                        isActive = isRecording,
                        barCount = 22,
                        height = 36.dp,
                        darkSurface = true,
                        modifier = Modifier.padding(horizontal = VoicelyTheme.spacing.dp24),
                    )

                    Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

                    VoicelyRecordOrb(
                        isRecording = isRecording,
                        enabled = !imeState.isSensitiveField && imeState.isRuntimeSupported && !dictation.isBusy,
                        size = 64.dp,
                        contentDescriptionText = when {
                            isRecording -> "Stop voice dictation"
                            !imeState.hasMicPermission -> "Open Voicely to allow microphone"
                            imeState.activeModel == null -> "Open Voicely to download a model"
                            else -> "Start voice dictation"
                        },
                        onClick = {
                            if (canUseMic || isRecording || !imeState.hasMicPermission || imeState.activeModel == null) {
                                onToggleMic()
                            }
                        },
                    )
                }

                Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp16))

                // Compact Obsidian Control Row (123 | Space | Delete | Done)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp8),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DarkKey(
                        label = "123",
                        onClick = { numericMode = true },
                        modifier = Modifier
                            .width(56.dp)
                            .height(48.dp),
                    )
                    DarkKey(
                        label = "Space",
                        onClick = onSpace,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    )
                    RepeatableDeleteKey(
                        onDelete = onDeleteChar,
                        modifier = Modifier
                            .width(56.dp)
                            .height(48.dp),
                    )
                    Surface(
                        onClick = onDone,
                        shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                        color = VoicelyTheme.colors.primaryInkDark,
                        modifier = Modifier
                            .width(72.dp)
                            .height(48.dp)
                            .semantics {
                                role = Role.Button
                                contentDescription = "Done"
                            },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Done",
                                style = VoicelyTheme.type.labelSemiBold,
                                color = VoicelyTheme.colors.obsidian,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

            // Footer Row: Switch Keyboard | Handle | Locale
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Switch Keyboard",
                    style = VoicelyTheme.type.caption,
                    color = VoicelyTheme.colors.mutedStoneDark,
                    modifier = Modifier
                        .clip(RoundedCornerShape(VoicelyTheme.radius.r8))
                        .clickable(onClick = onSwitchKeyboard)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                )
                Box(
                    modifier = Modifier
                        .width(64.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(VoicelyTheme.colors.hairlineDark),
                )
                Text(
                    text = localeLabel,
                    style = VoicelyTheme.type.monoCaption,
                    color = VoicelyTheme.colors.mutedStoneDark,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun NumericKeypad(
    onInsert: (String) -> Unit,
    onBackToVoice: () -> Unit,
    onSpace: () -> Unit,
    onDelete: () -> Unit,
    onDone: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp8)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            NUMERIC_ROW_1.forEach { key ->
                DarkKey(
                    label = key,
                    onClick = { onInsert(key) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            NUMERIC_ROW_2.forEach { key ->
                DarkKey(
                    label = key,
                    onClick = { onInsert(key) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            NUMERIC_ROW_3.forEach { key ->
                DarkKey(
                    label = key,
                    onClick = { onInsert(key) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp8),
        ) {
            Surface(
                onClick = onBackToVoice,
                shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                color = VoicelyTheme.colors.signalRed,
                modifier = Modifier
                    .width(56.dp)
                    .height(48.dp)
                    .semantics {
                        role = Role.Button
                        contentDescription = "Back to voice keyboard"
                    },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = VoicelyIcons.Mic,
                        contentDescription = null,
                        tint = VoicelyTheme.colors.cardSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            DarkKey(
                label = "Space",
                onClick = onSpace,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
            )
            RepeatableDeleteKey(
                onDelete = onDelete,
                modifier = Modifier
                    .width(56.dp)
                    .height(48.dp),
            )
            Surface(
                onClick = onDone,
                shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                color = VoicelyTheme.colors.primaryInkDark,
                modifier = Modifier
                    .width(72.dp)
                    .height(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Done",
                        style = VoicelyTheme.type.labelSemiBold,
                        color = VoicelyTheme.colors.obsidian,
                    )
                }
            }
        }
    }
}

@Composable
private fun DarkKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(VoicelyTheme.radius.r12),
        color = VoicelyTheme.colors.darkKeySurface,
        modifier = modifier.semantics { role = Role.Button },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = VoicelyTheme.type.label,
                color = VoicelyTheme.colors.primaryInkDark,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RepeatableDeleteKey(
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(VoicelyTheme.radius.r12))
            .background(VoicelyTheme.colors.darkKeySurface)
            .pointerInput(onDelete) {
                detectTapGestures(
                    onPress = {
                        onDelete()
                        val repeatJob = scope.launch {
                            delay(420L)
                            while (true) {
                                onDelete()
                                delay(75L)
                            }
                        }
                        tryAwaitRelease()
                        repeatJob.cancel()
                    },
                )
            }
            .semantics {
                role = Role.Button
                contentDescription = "Delete"
            },
    ) {
        Icon(
            imageVector = VoicelyIcons.Backspace,
            contentDescription = null,
            tint = VoicelyTheme.colors.primaryInkDark,
            modifier = Modifier.size(20.dp),
        )
    }
}

private fun formatTimer(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    return String.format(Locale.US, "%02d:%02d", safe / 60, safe % 60)
}

package com.brechq.voicely.core.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.brechq.voicely.core.design.icons.VoicelyIcons
import com.brechq.voicely.core.design.theme.VoicelyTheme

@Composable
fun VoicelyRecordOrb(
    isRecording: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    enabled: Boolean = true,
    contentDescriptionText: String = if (isRecording) "Stop recording" else "Start recording",
) {
    val containerColor = if (enabled) {
        VoicelyTheme.colors.signalRed
    } else {
        VoicelyTheme.colors.darkKeySurface
    }
    val glyphColor = if (enabled) {
        VoicelyTheme.colors.cardSurface
    } else {
        VoicelyTheme.colors.mutedStoneDark
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = containerColor,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = modifier
            .size(size)
            .semantics {
                role = Role.Button
                contentDescription = contentDescriptionText
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isRecording) {
                Box(
                    modifier = Modifier
                        .size(size * 0.30f)
                        .clip(RoundedCornerShape(VoicelyTheme.radius.r4))
                        .background(glyphColor),
                )
            } else {
                Icon(
                    imageVector = VoicelyIcons.Mic,
                    contentDescription = null,
                    tint = glyphColor,
                    modifier = Modifier.size(size * 0.42f),
                )
            }
        }
    }
}

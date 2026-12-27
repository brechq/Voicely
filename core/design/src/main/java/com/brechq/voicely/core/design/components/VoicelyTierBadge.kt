package com.brechq.voicely.core.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.brechq.voicely.core.design.theme.VoicelyTheme

@Composable
fun VoicelyTierBadge(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (selected) {
        VoicelyTheme.colors.obsidian
    } else {
        VoicelyTheme.colors.tonalSurface
    }
    val textColor = if (selected) {
        VoicelyTheme.colors.primaryInkDark
    } else {
        VoicelyTheme.colors.mutedStoneLight
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(VoicelyTheme.radius.r4))
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = text.uppercase(),
            style = VoicelyTheme.type.monoCaption,
            color = textColor,
        )
    }
}

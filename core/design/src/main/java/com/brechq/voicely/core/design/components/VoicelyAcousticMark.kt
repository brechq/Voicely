package com.brechq.voicely.core.design.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.brechq.voicely.core.design.theme.VoicelyColors

/**
 * Acoustic V monogram drawn precisely from assets/icons/voicely-icon.svg coordinates.
 */
@Composable
fun VoicelyAcousticMark(
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Voicely logo" },
    ) {
        val scale = this.size.width / 512f

        // Obsidian rounded container (cornerRadius 112 / 512)
        drawRoundRect(
            color = VoicelyColors.obsidian,
            topLeft = Offset.Zero,
            size = this.size,
            cornerRadius = CornerRadius(112f * scale, 112f * scale),
        )

        // Subtle inner hardware ring
        drawRoundRect(
            color = VoicelyColors.hairlineDark,
            topLeft = Offset(21f * scale, 21f * scale),
            size = Size(470f * scale, 470f * scale),
            cornerRadius = CornerRadius(96f * scale, 96f * scale),
            style = Stroke(width = 2f * scale),
        )

        fun capsule(x: Float, y: Float, h: Float, color: androidx.compose.ui.graphics.Color) {
            drawRoundRect(
                color = color,
                topLeft = Offset(x * scale, y * scale),
                size = Size(36f * scale, h * scale),
                cornerRadius = CornerRadius(18f * scale, 18f * scale),
            )
        }

        capsule(110f, 136f, 144f, VoicelyColors.primaryInkDark)
        capsule(174f, 172f, 168f, VoicelyColors.primaryInkDark)
        drawCircle(
            color = VoicelyColors.signalRed,
            radius = 14f * scale,
            center = Offset(256f * scale, 166f * scale),
        )
        capsule(238f, 212f, 168f, VoicelyColors.signalRed)
        capsule(302f, 172f, 168f, VoicelyColors.primaryInkDark)
        capsule(366f, 136f, 144f, VoicelyColors.primaryInkDark)
    }
}

package com.brechq.voicely.core.design.components

import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.brechq.voicely.core.design.theme.VoicelyTheme

@Composable
fun VoicelyWaveform(
    amplitudes: List<Float>,
    isActive: Boolean,
    barCount: Int = 28,
    height: Dp = 44.dp,
    darkSurface: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val reducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }

    val normalizedBars = remember(amplitudes, barCount) {
        if (amplitudes.size == barCount) {
            amplitudes
        } else if (amplitudes.size > barCount) {
            amplitudes.takeLast(barCount)
        } else {
            List(barCount - amplitudes.size) { 0f } + amplitudes
        }
    }

    val animatedValues = normalizedBars.mapIndexed { idx, target ->
        val clamped = target.coerceIn(0f, 1f)
        if (reducedMotion) {
            clamped
        } else {
            animateFloatAsState(
                targetValue = clamped,
                animationSpec = tween(durationMillis = if (isActive) 90 else 180),
                label = "wave_bar_$idx",
            ).value
        }
    }

    val activeColor = VoicelyTheme.colors.signalRed
    val inactiveColor: Color = if (darkSurface) {
        VoicelyTheme.colors.idleWaveformBarDark
    } else {
        VoicelyTheme.colors.idleWaveformBar
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics {
                contentDescription = if (isActive) {
                    "Live audio waveform active"
                } else {
                    "Audio waveform idle"
                }
            },
    ) {
        val count = barCount.coerceAtLeast(1)
        val totalWidth = size.width
        val maxHeight = size.height
        val slotWidth = totalWidth / count
        val barWidth = (slotWidth * 0.48f).coerceIn(2.dp.toPx(), 4.5.dp.toPx())
        val minHeight = 4.dp.toPx()

        for (i in 0 until count) {
            val value = animatedValues[i]
            // Gentle visual taper at edges like the design reference
            val centerDistance = kotlin.math.abs((i - (count - 1) / 2f) / ((count - 1) / 2f))
            val envelope = 1f - (centerDistance * 0.3f)
            val barHeight = (minHeight + value * (maxHeight - minHeight) * envelope)
                .coerceIn(minHeight, maxHeight)
            val x = i * slotWidth + (slotWidth - barWidth) / 2f
            val y = (maxHeight - barHeight) / 2f
            val color = if (isActive && value > 0.06f) activeColor else inactiveColor

            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

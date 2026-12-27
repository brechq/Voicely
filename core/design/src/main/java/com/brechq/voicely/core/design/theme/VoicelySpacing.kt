package com.brechq.voicely.core.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class VoicelySpacingTokens(
    val dp4: Dp = 4.dp,
    val dp8: Dp = 8.dp,
    val dp12: Dp = 12.dp,
    val dp16: Dp = 16.dp,
    val dp20: Dp = 20.dp,
    val dp24: Dp = 24.dp,
    val minTouchTarget: Dp = 48.dp,
)

@Immutable
data class VoicelyRadiusTokens(
    val r4: Dp = 4.dp,
    val r8: Dp = 8.dp,
    val r12: Dp = 12.dp,
    val r16: Dp = 16.dp,
    val r20: Dp = 20.dp,
    val r32: Dp = 32.dp,
)

val VoicelySpacing = VoicelySpacingTokens()
val VoicelyRadius = VoicelyRadiusTokens()

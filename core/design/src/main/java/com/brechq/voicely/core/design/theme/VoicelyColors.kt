package com.brechq.voicely.core.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class VoicelyColorTokens(
    val stoneCanvas: Color = Color(0xFFF5F5F4),
    val cardSurface: Color = Color(0xFFFFFFFF),
    val tonalSurface: Color = Color(0xFFEFECE9),
    val obsidian: Color = Color(0xFF141211),
    val darkKeySurface: Color = Color(0xFF292524),
    val primaryInkLight: Color = Color(0xFF0C0A09),
    val mutedStoneLight: Color = Color(0xFF57534E),
    val primaryInkDark: Color = Color(0xFFFAFAF9),
    val mutedStoneDark: Color = Color(0xFFA8A29E),
    val signalRed: Color = Color(0xFFDC2626),
    val signalRedPill: Color = Color(0xFFFEE2E2),
    val signalRedDarkTint: Color = Color(0xFFF87171),
    val hairlineLight: Color = Color(0x1A0C0A09),
    val hairlineDark: Color = Color(0x1AFFFFFF),
    val idleWaveformBar: Color = Color(0xFFD6D3D1),
    val idleWaveformBarDark: Color = Color(0xFF44403C),
)

val VoicelyColors = VoicelyColorTokens()

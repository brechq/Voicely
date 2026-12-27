package com.brechq.voicely.core.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val VoicelyLightColorScheme = lightColorScheme(
    primary = VoicelyColors.obsidian,
    onPrimary = VoicelyColors.primaryInkDark,
    primaryContainer = VoicelyColors.tonalSurface,
    onPrimaryContainer = VoicelyColors.primaryInkLight,
    secondary = VoicelyColors.mutedStoneLight,
    onSecondary = VoicelyColors.cardSurface,
    secondaryContainer = VoicelyColors.tonalSurface,
    onSecondaryContainer = VoicelyColors.primaryInkLight,
    tertiary = VoicelyColors.signalRed,
    onTertiary = VoicelyColors.cardSurface,
    tertiaryContainer = VoicelyColors.signalRedPill,
    onTertiaryContainer = VoicelyColors.signalRed,
    background = VoicelyColors.stoneCanvas,
    onBackground = VoicelyColors.primaryInkLight,
    surface = VoicelyColors.cardSurface,
    onSurface = VoicelyColors.primaryInkLight,
    surfaceVariant = VoicelyColors.tonalSurface,
    onSurfaceVariant = VoicelyColors.mutedStoneLight,
    outline = VoicelyColors.hairlineLight,
    outlineVariant = VoicelyColors.hairlineLight,
    error = VoicelyColors.signalRed,
    onError = VoicelyColors.cardSurface,
)

val LocalVoicelyColors = staticCompositionLocalOf { VoicelyColors }
val LocalVoicelyType = staticCompositionLocalOf { VoicelyType }
val LocalVoicelySpacing = staticCompositionLocalOf { VoicelySpacing }
val LocalVoicelyRadius = staticCompositionLocalOf { VoicelyRadius }

object VoicelyTheme {
    val colors: VoicelyColorTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalVoicelyColors.current

    val type: VoicelyTypographyTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalVoicelyType.current

    val spacing: VoicelySpacingTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalVoicelySpacing.current

    val radius: VoicelyRadiusTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalVoicelyRadius.current
}

@Composable
fun VoicelyTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalVoicelyColors provides VoicelyColors,
        LocalVoicelyType provides VoicelyType,
        LocalVoicelySpacing provides VoicelySpacing,
        LocalVoicelyRadius provides VoicelyRadius,
    ) {
        MaterialTheme(
            colorScheme = VoicelyLightColorScheme,
            typography = VoicelyMaterialTypography,
            content = content,
        )
    }
}

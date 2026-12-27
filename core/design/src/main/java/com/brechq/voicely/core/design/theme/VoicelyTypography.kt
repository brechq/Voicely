package com.brechq.voicely.core.design.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.brechq.voicely.core.design.R

val InterFontFamily = FontFamily(
    Font(resId = R.font.inter_regular, weight = FontWeight.Normal),
    Font(resId = R.font.inter_medium, weight = FontWeight.Medium),
    Font(resId = R.font.inter_semibold, weight = FontWeight.SemiBold),
)

val CascadiaMonoFontFamily = FontFamily(
    Font(resId = R.font.cascadia_mono_regular, weight = FontWeight.Normal),
    Font(resId = R.font.cascadia_mono_semibold, weight = FontWeight.Medium),
    Font(resId = R.font.cascadia_mono_semibold, weight = FontWeight.SemiBold),
)

@Immutable
data class VoicelyTypographyTokens(
    val screenTitle: TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.4).sp,
    ),
    val cardHeader: TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
    ),
    val body: TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    val bodySemiBold: TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    val label: TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    val labelSemiBold: TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    val monoLabel: TextStyle = TextStyle(
        fontFamily = CascadiaMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    val caption: TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
    val monoCaption: TextStyle = TextStyle(
        fontFamily = CascadiaMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp,
    ),
)

val VoicelyType = VoicelyTypographyTokens()

internal val VoicelyMaterialTypography = Typography(
    headlineSmall = VoicelyType.screenTitle,
    titleMedium = VoicelyType.cardHeader,
    bodyLarge = VoicelyType.body,
    bodyMedium = VoicelyType.label,
    labelLarge = VoicelyType.labelSemiBold,
    labelMedium = VoicelyType.caption,
    labelSmall = VoicelyType.monoCaption,
)

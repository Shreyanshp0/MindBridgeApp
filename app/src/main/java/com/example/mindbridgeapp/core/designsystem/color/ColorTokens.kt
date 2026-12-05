package com.example.mindbridgeapp.core.designsystem.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

object ColorTokens {
    // Light Theme Palette
    val PrimaryLight = Color(0xFF8B7CF6)
    val PrimaryDarkLight = Color(0xFF6F61D8)
    val PrimaryLightVariant = Color(0xFFE7E3FF)
    val SecondaryLight = Color(0xFF79C9B5)
    val SecondaryLightVariant = Color(0xFFDDF5EC)
    val BackgroundLight = Color(0xFFEAE8DF)
    val SurfaceLight = Color(0xFFF8F7F2)
    val SurfaceVariantLight = Color(0xFFF0EFE8)
    val TextPrimaryLight = Color(0xFF181B1A)
    val TextSecondaryLight = Color(0xFF626762)
    val BorderLight = Color(0xFFD8D6CC)
    val ErrorLight = Color(0xFFC93B4C)
    val WarningLight = Color(0xFFE9A64B)
    val SuccessLight = Color(0xFF4B9C7B)

    // Dark Theme Palette
    val BackgroundDark = Color(0xFF040606)
    val SurfaceDark = Color(0xFF111512)
    val SurfaceVariantDark = Color(0xFF1B211F)
    val PrimaryDark = Color(0xFFA99EFF)
    val SecondaryDark = Color(0xFF88D9C0)
    val TextPrimaryDark = Color(0xFFEAE8DF)
    val TextSecondaryDark = Color(0xFFC4C2B8)
    val BorderDark = Color(0xFF394943)
    val ErrorDark = Color(0xFFE57373)
    val WarningDark = Color(0xFFF5CD68)
    val SuccessDark = Color(0xFF66BB9A)

    // Stress Level Indicators
    val StressLow = Color(0xFF4B9C7B)
    val StressModerate = Color(0xFFE9B949)
    val StressElevated = Color(0xFFE98B4A)
    val StressHigh = Color(0xFFD95765)

    val StressLowDark = Color(0xFF66BB9A)
    val StressModerateDark = Color(0xFFF5CD68)
    val StressElevatedDark = Color(0xFFF5A368)
    val StressHighDark = Color(0xFFE57373)
}

@Immutable
data class ExtendedColors(
    val stressLow: Color = ColorTokens.StressLow,
    val stressModerate: Color = ColorTokens.StressModerate,
    val stressElevated: Color = ColorTokens.StressElevated,
    val stressHigh: Color = ColorTokens.StressHigh,
    val border: Color = ColorTokens.BorderLight,
    val success: Color = ColorTokens.SuccessLight,
    val warning: Color = ColorTokens.WarningLight,
    val nearBlack: Color = Color(0xFF040606),
    val warmOffWhite: Color = Color(0xFFEAE8DF),
    val deepGreen: Color = Color(0xFF394943),
    val mutedPurple: Color = Color(0xFF7A4377)
)

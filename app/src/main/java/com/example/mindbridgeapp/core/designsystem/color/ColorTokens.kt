package com.example.mindbridgeapp.core.designsystem.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

object ColorTokens {
    // Light Theme Palette
    val BackgroundLight = Color(0xFFF6F7FB)
    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceVariantLight = Color(0xFFF0F1F7)
    val PrimaryLight = Color(0xFF8B7CF6)
    val PrimaryDarkLight = Color(0xFF7C6AE6)
    val PrimaryLightVariant = Color(0xFFECE9FE)
    val SecondaryLight = Color(0xFF4B9C7B)
    val SecondaryLightVariant = Color(0xFFDDF5EC)
    val TextPrimaryLight = Color(0xFF171923)
    val TextSecondaryLight = Color(0xFF646879)
    val BorderLight = Color(0xFFE2E4EC)
    val ErrorLight = Color(0xFFDC2626)
    val WarningLight = Color(0xFFD97706)
    val SuccessLight = Color(0xFF059669)

    // Dark Theme Palette (OLED-friendly layered surface hierarchy)
    val BackgroundDark = Color(0xFF040606)
    val SurfaceDark = Color(0xFF0F1115)
    val SurfaceVariantDark = Color(0xFF181B22)
    val SurfaceElevatedDark = Color(0xFF222630)
    val PrimaryDark = Color(0xFF8B7CF6)
    val SecondaryDark = Color(0xFF66BB9A)
    val TextPrimaryDark = Color(0xFFF5F4F0)
    val TextSecondaryDark = Color(0xFFB7B9C0)
    val BorderDark = Color(0x1AFFFFFF) // ~10% white for crisp dark borders
    val ErrorDark = Color(0xFFEF4444)
    val WarningDark = Color(0xFFF59E0B)
    val SuccessDark = Color(0xFF10B981)

    // Neo-Retro Palette Additions
    val NearBlack = Color(0xFF040606)
    val WarmOffWhite = Color(0xFFEAE8DF)
    val DeepGreen = Color(0xFF394943)
    val MutedPurple = Color(0xFF7A4377)

    // Stress Level Indicators
    val StressLow = Color(0xFF059669)
    val StressModerate = Color(0xFFD97706)
    val StressElevated = Color(0xFFEA580C)
    val StressHigh = Color(0xFFDC2626)

    val StressLowDark = Color(0xFF10B981)
    val StressModerateDark = Color(0xFFF59E0B)
    val StressElevatedDark = Color(0xFFF97316)
    val StressHighDark = Color(0xFFEF4444)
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
    val elevatedSurface: Color = ColorTokens.SurfaceVariantLight,
    val nearBlack: Color = ColorTokens.NearBlack,
    val warmOffWhite: Color = ColorTokens.WarmOffWhite,
    val deepGreen: Color = ColorTokens.DeepGreen,
    val mutedPurple: Color = ColorTokens.MutedPurple
)

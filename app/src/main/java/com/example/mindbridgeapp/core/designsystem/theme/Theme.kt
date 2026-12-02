package com.example.mindbridgeapp.core.designsystem.theme

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.mindbridgeapp.core.designsystem.color.ColorTokens
import com.example.mindbridgeapp.core.designsystem.color.ExtendedColors
import com.example.mindbridgeapp.core.designsystem.shapes.CalmWeekShapesTokens
import com.example.mindbridgeapp.core.designsystem.shapes.LocalCalmWeekShapes
import com.example.mindbridgeapp.core.designsystem.shapes.M3CalmWeekShapes
import com.example.mindbridgeapp.core.designsystem.tokens.CalmWeekSpacing
import com.example.mindbridgeapp.core.designsystem.tokens.LocalCalmWeekSpacing
import com.example.mindbridgeapp.core.designsystem.typography.CalmWeekTypographyScale

val LocalExtendedColors = staticCompositionLocalOf { ExtendedColors() }

val MaterialTheme.spacing: CalmWeekSpacing
    @Composable
    get() = LocalCalmWeekSpacing.current

val MaterialTheme.shapesTokens: CalmWeekShapesTokens
    @Composable
    get() = LocalCalmWeekShapes.current

val LightColorScheme = lightColorScheme(
    primary = ColorTokens.PrimaryLight,
    onPrimary = ColorTokens.SurfaceLight,
    primaryContainer = ColorTokens.PrimaryLightVariant,
    onPrimaryContainer = ColorTokens.PrimaryDarkLight,
    secondary = ColorTokens.SecondaryLight,
    onSecondary = ColorTokens.TextPrimaryLight,
    secondaryContainer = ColorTokens.SecondaryLightVariant,
    onSecondaryContainer = ColorTokens.TextPrimaryLight,
    tertiary = ColorTokens.SecondaryLight,
    onTertiary = ColorTokens.TextPrimaryLight,
    tertiaryContainer = ColorTokens.SecondaryLightVariant,
    onTertiaryContainer = ColorTokens.TextPrimaryLight,
    background = ColorTokens.BackgroundLight,
    onBackground = ColorTokens.TextPrimaryLight,
    surface = ColorTokens.SurfaceLight,
    onSurface = ColorTokens.TextPrimaryLight,
    surfaceVariant = ColorTokens.SurfaceVariantLight,
    onSurfaceVariant = ColorTokens.TextSecondaryLight,
    surfaceTint = ColorTokens.PrimaryLight,
    inverseSurface = ColorTokens.TextPrimaryLight,
    inverseOnSurface = ColorTokens.SurfaceLight,
    inversePrimary = ColorTokens.PrimaryDark,
    outline = ColorTokens.BorderLight,
    outlineVariant = ColorTokens.BorderLight,
    scrim = Color(0xFF000000),
    surfaceContainerLowest = ColorTokens.SurfaceLight,
    surfaceContainerLow = ColorTokens.BackgroundLight,
    surfaceContainer = ColorTokens.SurfaceLight,
    surfaceContainerHigh = ColorTokens.SurfaceVariantLight,
    surfaceContainerHighest = ColorTokens.SurfaceVariantLight,
    error = ColorTokens.ErrorLight,
    onError = ColorTokens.SurfaceLight,
    errorContainer = Color(0xFFFDE8E8),
    onErrorContainer = ColorTokens.ErrorLight
)

val DarkColorScheme = darkColorScheme(
    primary = ColorTokens.PrimaryDark,
    onPrimary = ColorTokens.BackgroundDark,
    primaryContainer = ColorTokens.SurfaceVariantDark,
    onPrimaryContainer = ColorTokens.TextPrimaryDark,
    secondary = ColorTokens.SecondaryDark,
    onSecondary = ColorTokens.BackgroundDark,
    secondaryContainer = ColorTokens.SurfaceVariantDark,
    onSecondaryContainer = ColorTokens.TextPrimaryDark,
    tertiary = ColorTokens.SecondaryDark,
    onTertiary = ColorTokens.BackgroundDark,
    tertiaryContainer = ColorTokens.SurfaceVariantDark,
    onTertiaryContainer = ColorTokens.TextPrimaryDark,
    background = ColorTokens.BackgroundDark,
    onBackground = ColorTokens.TextPrimaryDark,
    surface = ColorTokens.SurfaceDark,
    onSurface = ColorTokens.TextPrimaryDark,
    surfaceVariant = ColorTokens.SurfaceVariantDark,
    onSurfaceVariant = ColorTokens.TextSecondaryDark,
    surfaceTint = ColorTokens.PrimaryDark,
    inverseSurface = ColorTokens.TextPrimaryDark,
    inverseOnSurface = ColorTokens.BackgroundDark,
    inversePrimary = ColorTokens.PrimaryLight,
    outline = ColorTokens.BorderDark,
    outlineVariant = ColorTokens.BorderDark,
    scrim = Color(0xFF000000),
    surfaceContainerLowest = ColorTokens.BackgroundDark,
    surfaceContainerLow = ColorTokens.SurfaceDark,
    surfaceContainer = ColorTokens.SurfaceDark,
    surfaceContainerHigh = ColorTokens.SurfaceVariantDark,
    surfaceContainerHighest = ColorTokens.SurfaceVariantDark,
    error = ColorTokens.ErrorDark,
    onError = ColorTokens.BackgroundDark,
    errorContainer = Color(0xFF410E0B),
    onErrorContainer = ColorTokens.ErrorDark
)

@Composable
fun CalmWeekTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        ExtendedColors(
            stressLow = ColorTokens.StressLowDark,
            stressModerate = ColorTokens.StressModerateDark,
            stressElevated = ColorTokens.StressElevatedDark,
            stressHigh = ColorTokens.StressHighDark,
            border = ColorTokens.BorderDark,
            success = ColorTokens.SuccessDark,
            warning = ColorTokens.WarningDark
        )
    } else {
        ExtendedColors(
            stressLow = ColorTokens.StressLow,
            stressModerate = ColorTokens.StressModerate,
            stressElevated = ColorTokens.StressElevated,
            stressHigh = ColorTokens.StressHigh,
            border = ColorTokens.BorderLight,
            success = ColorTokens.SuccessLight,
            warning = ColorTokens.WarningLight
        )
    }

    val context = LocalContext.current
    DisposableEffect(darkTheme) {
        (context as? ComponentActivity)?.enableEdgeToEdge(
            statusBarStyle = if (darkTheme) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            },
            navigationBarStyle = if (darkTheme) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            }
        )
        onDispose {}
    }

    CompositionLocalProvider(
        LocalCalmWeekSpacing provides CalmWeekSpacing(),
        LocalCalmWeekShapes provides CalmWeekShapesTokens(),
        LocalExtendedColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CalmWeekTypographyScale,
            shapes = M3CalmWeekShapes,
            content = content
        )
    }
}

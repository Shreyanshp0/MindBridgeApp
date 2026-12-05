package com.example.mindbridgeapp.core.designsystem.shapes

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

@Immutable
data class CalmWeekShapesTokens(
    val small: CornerBasedShape = RoundedCornerShape(6.dp),
    val medium: CornerBasedShape = RoundedCornerShape(10.dp),
    val large: CornerBasedShape = RoundedCornerShape(14.dp),
    val extraLarge: CornerBasedShape = RoundedCornerShape(20.dp),
    val bentoCard: CornerBasedShape = RoundedCornerShape(16.dp),
    val pill: CornerBasedShape = RoundedCornerShape(50.dp)
)

val M3CalmWeekShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

val LocalCalmWeekShapes = staticCompositionLocalOf { CalmWeekShapesTokens() }

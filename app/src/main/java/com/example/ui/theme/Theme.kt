package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TamilSoulColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = PureWhite,
    primaryContainer = CrimsonMuted,
    onPrimaryContainer = PureWhite,
    secondary = SignalGreen,
    onSecondary = PitchBlack,
    secondaryContainer = SignalGreenMuted,
    onSecondaryContainer = SignalGreenBright,
    tertiary = MeshBlue,
    onTertiary = PureWhite,
    tertiaryContainer = MeshBlueMuted,
    onTertiaryContainer = PureWhite,
    background = PitchBlack,
    onBackground = PureWhite,
    surface = TacticalSurface,
    onSurface = PureWhite,
    surfaceVariant = TacticalSurfaceElevated,
    onSurfaceVariant = MutedSlate,
    outline = CrimsonPrimary,
    outlineVariant = SubtleStroke,
    error = SosOrange,
    onError = PitchBlack
)

private val TamilSoulShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun TamilSoulTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TamilSoulColorScheme,
        typography = TamilSoulTypography,
        shapes = TamilSoulShapes,
        content = content
    )
}

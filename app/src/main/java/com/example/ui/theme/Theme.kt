package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GrandKruDarkColorScheme = darkColorScheme(
    primary = GrandKruGreen,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepEmeraldContainer,
    onPrimaryContainer = GrandKruGreen,
    secondary = PureWhite,
    onSecondary = ObsidianBlack,
    secondaryContainer = SurfaceHigh,
    onSecondaryContainer = SoftWhite,
    tertiary = AmberPending,
    onTertiary = ObsidianBlack,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberPending,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = RichSurface,
    onSurface = PureWhite,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = MutedSilver,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = RichSurface,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = BorderSubtle,
    outline = BorderSubtle,
    outlineVariant = SurfaceHigh,
    error = ErrorCrimson,
    onError = PureWhite,
    errorContainer = ErrorContainer,
    onErrorContainer = ErrorCrimson
)

val GrandKruShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GrandKruTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GrandKruDarkColorScheme,
        typography = Typography,
        shapes = GrandKruShapes,
        content = content
    )
}

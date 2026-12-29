package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val XrDarkColorScheme = darkColorScheme(
    primary = XrCyan,
    onPrimary = XrOnCyan,
    primaryContainer = XrCyanContainer,
    onPrimaryContainer = XrOnBackground,
    secondary = XrEmerald,
    onSecondary = XrOnEmerald,
    secondaryContainer = XrEmeraldContainer,
    onSecondaryContainer = XrOnBackground,
    tertiary = XrViolet,
    onTertiary = XrOnViolet,
    tertiaryContainer = XrVioletContainer,
    onTertiaryContainer = XrOnBackground,
    background = XrBackground,
    onBackground = XrOnBackground,
    surface = XrSurface,
    onSurface = XrOnBackground,
    surfaceVariant = XrSurfaceElevated,
    onSurfaceVariant = XrOnSurfaceMuted,
    surfaceContainerLowest = XrSurfaceLowest,
    surfaceContainerLow = XrBackground,
    surfaceContainer = XrSurface,
    surfaceContainerHigh = XrSurfaceElevated,
    surfaceContainerHighest = XrSurfaceHighest,
    outline = XrOutline,
    outlineVariant = XrOutlineSubtle,
    error = XrCoral,
    onError = XrOnCoral,
    errorContainer = XrCoralContainer,
    onErrorContainer = XrOnBackground
)

val XrShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun XrMultiAgentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = XrDarkColorScheme,
        typography = XrTypography,
        shapes = XrShapes,
        content = content
    )
}

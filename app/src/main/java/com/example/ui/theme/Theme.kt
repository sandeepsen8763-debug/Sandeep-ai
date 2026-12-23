package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorMixSurfaceHighest = androidx.compose.ui.graphics.Color(0xFF231A3E)

private val SuperAppDarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = ObsidianBlack,
    primaryContainer = RoyalAmethyst,
    onPrimaryContainer = TextPrimary,
    secondary = PlasmaMagenta,
    onSecondary = ObsidianBlack,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = ElectricViolet,
    tertiary = CyberCyan,
    onTertiary = ObsidianBlack,
    tertiaryContainer = CyanContainer,
    onTertiaryContainer = CyberCyan,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = AbyssalBase,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = AbyssalBase,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = ColorMixSurfaceHighest,
    outline = BorderGlass,
    outlineVariant = BorderSubtle,
    error = CrimsonAlert,
    onError = TextPrimary,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonAlert
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun YourBrandTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SuperAppDarkColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}

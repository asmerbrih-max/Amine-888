package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AetherDarkColorScheme = darkColorScheme(
    primary = EmeraldNeon,
    onPrimary = ObsidianVoid,
    primaryContainer = EmeraldDeep,
    onPrimaryContainer = EmeraldNeon,
    secondary = CosmicGold,
    onSecondary = ObsidianVoid,
    secondaryContainer = CosmicGoldDeep,
    onSecondaryContainer = CosmicGold,
    tertiary = CyberCyan,
    onTertiary = ObsidianVoid,
    tertiaryContainer = CyberCyanDeep,
    onTertiaryContainer = CyberCyan,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianBorder,
    outlineVariant = ObsidianElevated,
    error = CrimsonAlert,
    onError = TextPrimary,
    errorContainer = CrimsonDeep,
    onErrorContainer = CrimsonAlert
)

val AetherShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun AetherFarmTheme(
    isArabic: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AetherDarkColorScheme,
        typography = buildAetherTypography(isArabic),
        shapes = AetherShapes,
        content = content
    )
}

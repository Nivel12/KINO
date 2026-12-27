package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KinoDarkColorScheme = darkColorScheme(
    primary = KinoCrimson,
    onPrimary = ChampagneIvory,
    primaryContainer = KinoCrimsonContainer,
    onPrimaryContainer = ChampagneIvory,
    secondary = PrestigeGold,
    onSecondary = ObsidianBackground,
    secondaryContainer = PrestigeGoldContainer,
    onSecondaryContainer = PrestigeGold,
    tertiary = CinemaTeal,
    onTertiary = ObsidianBackground,
    background = ObsidianBackground,
    onBackground = ChampagneIvory,
    surface = CharcoalSurface,
    onSurface = ChampagneIvory,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = SilverMist,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = SlateSurfaceVariant,
    surfaceContainerHigh = ElevatedCardSurface,
    surfaceContainerHighest = HighestOverlaySurface,
    outline = HairlineOutline,
    outlineVariant = SubtleOutlineVariant,
    scrim = ScrimDark,
)

val KinoShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun KinoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KinoDarkColorScheme,
        typography = KinoTypography,
        shapes = KinoShapes,
        content = content,
    )
}

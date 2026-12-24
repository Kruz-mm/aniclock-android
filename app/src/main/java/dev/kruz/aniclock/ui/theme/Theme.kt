package dev.kruz.aniclock.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AniclockColorScheme = darkColorScheme(
    primary = SkyAccent,
    onPrimary = OnSky,
    primaryContainer = AccentWash,
    onPrimaryContainer = Periwinkle,
    secondary = SkyAccent,
    onSecondary = OnSky,
    secondaryContainer = AccentWash,
    onSecondaryContainer = Periwinkle,
    tertiary = Mint,
    onTertiary = OnSky,
    background = Ink,
    onBackground = Periwinkle,
    surface = Ink,
    onSurface = Periwinkle,
    surfaceVariant = SurfaceTile,
    onSurfaceVariant = PeriwinkleMuted,
    surfaceContainerLowest = Ink,
    surfaceContainerLow = InkRaised,
    surfaceContainer = InkElevated,
    surfaceContainerHigh = SurfaceTile,
    surfaceContainerHighest = SurfaceTileStrong,
    outline = HairlineStrong,
    outlineVariant = Hairline,
    error = Coral,
    onError = OnSky,
    scrim = Ink,
)

private val AniclockShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun AniclockTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AniclockColorScheme,
        typography = AniclockTypography,
        shapes = AniclockShapes,
        content = content,
    )
}

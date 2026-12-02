package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StudioLightColorScheme = lightColorScheme(
    primary = HotPink,
    onPrimary = Color.White,
    primaryContainer = BlushPink,
    onPrimaryContainer = DeepMagenta,
    secondary = ChampagneGoldDeep,
    onSecondary = Color.White,
    secondaryContainer = ChampagneGoldLight,
    onSecondaryContainer = Color(0xFF422F05),
    tertiary = DeepMagenta,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFAD8EA),
    onTertiaryContainer = VelvetMagenta,
    background = IvoryCanvas,
    onBackground = DeepPlumInk,
    surface = IvoryCanvas,
    onSurface = DeepPlumInk,
    surfaceVariant = SoftWarmNeutral,
    onSurfaceVariant = MutedMauve,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = BlushMist,
    surfaceContainer = BlushPink,
    surfaceContainerHigh = SoftWarmNeutral,
    outline = RoseBorder,
    outlineVariant = Color(0xFFF0DCE5),
    error = CrimsonError,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFF41000F)
)

private val StudioDarkColorScheme = darkColorScheme(
    primary = GlitterPink,
    onPrimary = VelvetMagenta,
    primaryContainer = DeepMagenta,
    onPrimaryContainer = BlushPink,
    secondary = ChampagneGold,
    onSecondary = Color(0xFF2B1D00),
    secondaryContainer = Color(0xFF4F3B0F),
    onSecondaryContainer = ChampagneGoldLight,
    tertiary = GlitterPinkSoft,
    onTertiary = VelvetMagenta,
    tertiaryContainer = Color(0xFF5D133C),
    onTertiaryContainer = BlushPink,
    background = DarkVelvetCanvas,
    onBackground = DarkIvoryText,
    surface = DarkVelvetSurface,
    onSurface = DarkIvoryText,
    surfaceVariant = DarkVelvetElevated,
    onSurfaceVariant = DarkMauveText,
    surfaceContainerLowest = Color(0xFF12070E),
    surfaceContainerLow = DarkVelvetSurface,
    surfaceContainer = DarkVelvetElevated,
    surfaceContainerHigh = Color(0xFF3E1D30),
    outline = Color(0xFF6B3C55),
    outlineVariant = Color(0xFF4A253A),
    error = Color(0xFFFF899B),
    onError = Color(0xFF5E001A),
    errorContainer = Color(0xFF8C0E2D),
    onErrorContainer = CrimsonContainer
)

val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RedeemedWarriorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) StudioDarkColorScheme else StudioLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = StudioTypography,
        shapes = StudioShapes,
        content = content
    )
}

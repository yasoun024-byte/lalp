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

private val DzittonLightColorScheme = lightColorScheme(
    primary = OlivePrimary,
    onPrimary = Color.White,
    primaryContainer = PaperWarmSurface,
    onPrimaryContainer = OliveDeep,
    secondary = GoldAccent,
    onSecondary = OliveDeep,
    secondaryContainer = GoldSoftContainer,
    onSecondaryContainer = OliveDeep,
    tertiary = OliveMedium,
    onTertiary = Color.White,
    background = PaperBackground,
    onBackground = InkText,
    surface = PaperCard,
    onSurface = InkText,
    surfaceVariant = PaperWarmSurface,
    onSurfaceVariant = OliveMuted,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder,
    error = ErrorRed,
    onError = Color.White,
)

private val DzittonDarkColorScheme = darkColorScheme(
    primary = GoldLight,
    onPrimary = OliveDeep,
    primaryContainer = OlivePrimary,
    onPrimaryContainer = GoldLight,
    secondary = GoldAccent,
    onSecondary = OliveDeep,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = GoldLight,
    tertiary = OliveMedium,
    onTertiary = DarkText,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
)

val DzittonShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun DzittonTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DzittonDarkColorScheme else DzittonLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DzittonTypography,
        shapes = DzittonShapes,
        content = content,
    )
}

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

private val LightManuscriptScheme = lightColorScheme(
    primary = SiennaPrimary,
    onPrimary = Color(0xFFFFFAF4),
    primaryContainer = SiennaContainer,
    onPrimaryContainer = OnSiennaContainer,
    secondary = PeacockTeal,
    onSecondary = Color(0xFFF3FBFA),
    secondaryContainer = PeacockContainer,
    onSecondaryContainer = OnPeacockContainer,
    tertiary = AntiqueGold,
    onTertiary = Color(0xFFFFFCF5),
    tertiaryContainer = AntiqueGoldSoft,
    onTertiaryContainer = OnAntiqueGoldContainer,
    background = ParchmentLight,
    onBackground = DeepEspresso,
    surface = ParchmentLight,
    onSurface = DeepEspresso,
    surfaceVariant = ParchmentSurface,
    onSurfaceVariant = MutedUmber,
    surfaceContainerLowest = ParchmentCard,
    surfaceContainerLow = Color(0xFFF8EFE0),
    surfaceContainer = ParchmentSurface,
    surfaceContainerHigh = ParchmentSurfaceHigh,
    surfaceContainerHighest = Color(0xFFE5D4B2),
    outline = HairlineWarm,
    outlineVariant = Color(0xFFE7DAC2),
    error = Color(0xFFA62B20),
    onError = Color(0xFFFFFFFF)
)

private val DarkManuscriptScheme = darkColorScheme(
    primary = NightPrimary,
    onPrimary = Color(0xFF3E1907),
    primaryContainer = NightPrimaryContainer,
    onPrimaryContainer = Color(0xFFFFDCC4),
    secondary = NightSecondary,
    onSecondary = Color(0xFF062C29),
    secondaryContainer = NightSecondaryContainer,
    onSecondaryContainer = Color(0xFFC5ECE8),
    tertiary = NightGold,
    onTertiary = Color(0xFF382604),
    tertiaryContainer = NightGoldContainer,
    onTertiaryContainer = Color(0xFFFCE2A7),
    background = NightBackground,
    onBackground = NightInk,
    surface = NightBackground,
    onSurface = NightInk,
    surfaceVariant = NightSurface,
    onSurfaceVariant = NightMuted,
    surfaceContainerLowest = Color(0xFF130E0B),
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = Color(0xFF362B21),
    outline = NightOutline,
    outlineVariant = Color(0xFF33281F),
    error = Color(0xFFF28B82),
    onError = Color(0xFF420E0A)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PanchatantraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkManuscriptScheme else LightManuscriptScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

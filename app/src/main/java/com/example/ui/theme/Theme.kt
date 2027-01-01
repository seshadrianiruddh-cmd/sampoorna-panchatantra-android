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

private val KidsLightScheme = lightColorScheme(
    primary = MangoPrimary,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = MangoContainer,
    onPrimaryContainer = OnMangoContainer,
    secondary = ParrotGreen,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = ParrotContainer,
    onSecondaryContainer = OnParrotContainer,
    tertiary = SunshineGold,
    onTertiary = Color(0xFF3E2600),
    tertiaryContainer = SunshineSoft,
    onTertiaryContainer = OnSunshineContainer,
    background = SkyCreamBg,
    onBackground = ChocoInk,
    surface = SkyCreamBg,
    onSurface = ChocoInk,
    surfaceVariant = HoneySurface,
    onSurfaceVariant = CocoaMuted,
    surfaceContainerLowest = PurePaperCard,
    surfaceContainerLow = Color(0xFFFFF5E2),
    surfaceContainer = HoneySurface,
    surfaceContainerHigh = ButterSurfaceHigh,
    surfaceContainerHighest = Color(0xFFFFDFA0),
    outline = WarmBorder,
    outlineVariant = Color(0xFFF5E5CC),
    error = Color(0xFFD63B2F),
    onError = Color(0xFFFFFFFF)
)

private val KidsNightScheme = darkColorScheme(
    primary = NightPrimary,
    onPrimary = Color(0xFF421F06),
    primaryContainer = NightPrimaryContainer,
    onPrimaryContainer = Color(0xFFFFDFC0),
    secondary = NightSecondary,
    onSecondary = Color(0xFF062E1B),
    secondaryContainer = NightSecondaryContainer,
    onSecondaryContainer = Color(0xFFC4F5DD),
    tertiary = NightGold,
    onTertiary = Color(0xFF3D2D00),
    tertiaryContainer = NightGoldContainer,
    onTertiaryContainer = Color(0xFFFFECAA),
    background = NightBackground,
    onBackground = NightInk,
    surface = NightBackground,
    onSurface = NightInk,
    surfaceVariant = NightSurface,
    onSurfaceVariant = NightMuted,
    surfaceContainerLowest = Color(0xFF161322),
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = Color(0xFF3E385B),
    outline = NightOutline,
    outlineVariant = Color(0xFF35304F),
    error = Color(0xFFFF8F85),
    onError = Color(0xFF420D08)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun PanchatantraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KidsNightScheme else KidsLightScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

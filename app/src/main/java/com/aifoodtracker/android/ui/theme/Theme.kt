package com.aifoodtracker.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Yellow,
    onPrimary = Ink,
    primaryContainer = YellowTint,
    onPrimaryContainer = Ink,
    secondary = PureBlack,
    onSecondary = Paper,
    secondaryContainer = CardGrayHigh,
    onSecondaryContainer = Ink,
    tertiary = Maroon,
    onTertiary = Paper,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = CardGray,
    onSurfaceVariant = InkSoft,
    surfaceContainerLowest = Paper,
    surfaceContainerLow = CardGray,
    surfaceContainer = CardGray,
    surfaceContainerHigh = CardGrayHigh,
    surfaceContainerHighest = CardGrayHigh,
    outline = InkSoft,
    outlineVariant = LineLight,
    error = ErrorLight,
    onError = Paper,
)

private val DarkColorScheme = darkColorScheme(
    primary = Yellow,
    onPrimary = Ink,
    primaryContainer = YellowDeep,
    onPrimaryContainer = YellowTint,
    secondary = Paper,
    onSecondary = PureBlack,
    secondaryContainer = NightCardHigh,
    onSecondaryContainer = NightText,
    tertiary = MaroonSoft,
    onTertiary = Ink,
    background = NightBg,
    onBackground = NightText,
    surface = NightBg,
    onSurface = NightText,
    surfaceVariant = NightCard,
    onSurfaceVariant = NightTextSoft,
    surfaceContainerLowest = NightBg,
    surfaceContainerLow = NightCard,
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightCardHigh,
    surfaceContainerHighest = NightCardHigh,
    outline = NightTextSoft,
    outlineVariant = NightLine,
    error = ErrorDark,
    onError = Ink,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun AIFoodTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

private val AcademicLightColorScheme = lightColorScheme(
    primary = InkBlue,
    onPrimary = CreamSurface,
    primaryContainer = InkBlueContainer,
    onPrimaryContainer = OnInkBlueContainer,
    secondary = BrassGold,
    onSecondary = CreamSurface,
    secondaryContainer = BrassGoldContainer,
    onSecondaryContainer = OnBrassGoldContainer,
    tertiary = StatusReadyGreen,
    onTertiary = CreamSurface,
    tertiaryContainer = StatusReadyContainer,
    onTertiaryContainer = Color(0xFF093826),
    background = CreamBackground,
    onBackground = InkTextPrimary,
    surface = CreamSurface,
    onSurface = InkTextPrimary,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = InkTextSecondary,
    outline = CreamOutline,
    outlineVariant = CreamOutlineVariant,
    error = AlertRed,
    onError = CreamSurface,
    errorContainer = AlertRedContainer,
    onErrorContainer = Color(0xFF410E0B)
)

private val AcademicDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkTextPrimary,
    secondary = DarkSecondary,
    onSecondary = Color(0xFF281C02),
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = BrassGoldContainer,
    tertiary = Color(0xFF7FD1AE),
    onTertiary = Color(0xFF053824),
    tertiaryContainer = Color(0xFF154E38),
    onTertiaryContainer = StatusReadyContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF263850),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = AlertRedContainer
)

private val SiAdminShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun SiAdminTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScaleMultiplier: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AcademicDarkColorScheme else AcademicLightColorScheme
    val baseDensity = LocalDensity.current
    val scaledDensity = Density(
        density = baseDensity.density,
        fontScale = baseDensity.fontScale * fontScaleMultiplier.coerceIn(0.9f, 1.3f)
    )

    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SiAdminTypography,
            shapes = SiAdminShapes,
            content = content
        )
    }
}

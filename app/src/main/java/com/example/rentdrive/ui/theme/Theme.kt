package com.example.rentdrive.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = DarkBrandPrimary,
    onPrimary = Color.White,
    primaryContainer = BrandPrimaryDark,
    onPrimaryContainer = BrandSoftBg,
    secondary = AccentLime,
    onSecondary = AccentLimeInk,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = Color(0xFFE5E7EB),
    tertiary = AccentTealBright,
    onTertiary = Color(0xFF110E26),
    background = DarkBackground,
    onBackground = Color(0xFFF9FAFB),
    surface = DarkSurface,
    onSurface = Color(0xFFF9FAFB),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFF9CA3AF),
    outline = Color(0xFF3B3466),
    outlineVariant = Color(0xFF26204D),
    error = Color(0xFFF87171)
)

private val LightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = BrandOnPrimary,
    primaryContainer = BrandSoftBg,
    onPrimaryContainer = BrandOnSoft,
    secondary = BrandDeepIndigo,
    onSecondary = Color.White,
    secondaryContainer = SurfaceMuted,
    onSecondaryContainer = InkPrimary,
    tertiary = BrandPrimaryDark,
    onTertiary = Color.White,
    tertiaryContainer = BrandTintBg,
    onTertiaryContainer = BrandOnSoft,
    background = CanvasBg,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = Color(0xFFD1D5DB),
    outlineVariant = BorderSubtle,
    error = AccentCoral
)

@Composable
fun RentDriveTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme && isSystemInDarkTheme()) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

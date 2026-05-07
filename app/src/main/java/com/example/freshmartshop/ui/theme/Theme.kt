package com.example.freshmartshop.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = FreshGreen,
    onPrimary = Color.White,
    primaryContainer = FreshMint,
    onPrimaryContainer = FreshGreenDark,
    background = FreshCream,
    onBackground = FreshText,
    surface = Color.White,
    onSurface = FreshText,
    onSurfaceVariant = Color(0xFF657268)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF91D7A8),
    onPrimary = Color(0xFF063918),
    primaryContainer = Color(0xFF1C4F31),
    onPrimaryContainer = Color(0xFFCEF3D8),
    background = Color(0xFF121812),
    onBackground = Color(0xFFE8F0E8),
    surface = Color(0xFF1B211B),
    onSurface = Color(0xFFE8F0E8),
    onSurfaceVariant = Color(0xFFB8C7BA)
)

@Composable
fun MobileShopTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}

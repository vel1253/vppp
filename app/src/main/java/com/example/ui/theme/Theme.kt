package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme as TvMaterialTheme
import androidx.tv.material3.darkColorScheme as tvDarkColorScheme

private val NovaTvColorScheme = darkColorScheme(
    primary = TvCyanPrimary,
    onPrimary = Color(0xFF001F26),
    primaryContainer = Color(0xFF004E5B),
    onPrimaryContainer = TvCyanGlow,
    secondary = TvVioletSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2E1C66),
    onSecondaryContainer = Color(0xFFE2D9FF),
    tertiary = TvAmberAccent,
    onTertiary = Color(0xFF261900),
    background = TvBackgroundDark,
    onBackground = TvTextPrimary,
    surface = TvSurfaceDark,
    onSurface = TvTextPrimary,
    surfaceVariant = TvSurfaceElevated,
    onSurfaceVariant = TvTextSecondary,
    outline = TvBorderSubtle
)

@OptIn(ExperimentalTvMaterial3Api::class)
private val NovaTvMaterialColorScheme = tvDarkColorScheme(
    primary = TvCyanPrimary,
    onPrimary = Color(0xFF001F26),
    primaryContainer = Color(0xFF004E5B),
    onPrimaryContainer = TvCyanGlow,
    secondary = TvVioletSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2E1C66),
    onSecondaryContainer = Color(0xFFE2D9FF),
    tertiary = TvAmberAccent,
    onTertiary = Color(0xFF261900),
    background = TvBackgroundDark,
    onBackground = TvTextPrimary,
    surface = TvSurfaceDark,
    onSurface = TvTextPrimary,
    surfaceVariant = TvSurfaceElevated,
    onSurfaceVariant = TvTextSecondary,
    border = TvCyanPrimary
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NovaTvColorScheme,
        typography = Typography
    ) {
        TvMaterialTheme(
            colorScheme = NovaTvMaterialColorScheme,
            content = content
        )
    }
}

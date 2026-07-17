package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SurfBlue,
    secondary = SurfYellow,
    tertiary = SurfPink,
    background = RailDark,
    surface = RailSlate,
    onPrimary = RailDark,
    onSecondary = RailDark,
    onTertiary = RailDark,
    onBackground = SurfYellow,
    onSurface = SurfBlue
)

private val LightColorScheme = lightColorScheme(
    primary = SurfBlue,
    secondary = SurfYellow,
    tertiary = SurfPink,
    background = RailDark,
    surface = RailSlate,
    onPrimary = RailDark,
    onSecondary = RailDark,
    onTertiary = RailDark,
    onBackground = SurfYellow,
    onSurface = SurfBlue
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force gorgeous gamer dark theme
    dynamicColor: Boolean = false, // Disable dynamic colors to keep game branding consistent
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

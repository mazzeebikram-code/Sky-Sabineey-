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

private val DarkColorScheme =
  darkColorScheme(
    primary = LavenderAccent,
    onPrimary = DeepViolet,
    secondary = SteelBlue,
    onSecondary = DarkBg,
    tertiary = CoralRed,
    background = DarkBg,
    surface = DarkSurface,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = SteelBlue,
    outline = DarkBorder
  )

private val LightColorScheme = DarkColorScheme // Force Elegant Dark theme everywhere

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark theme
  dynamicColor: Boolean = false, // Disable dynamic colors to preserve customized branding
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme


  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

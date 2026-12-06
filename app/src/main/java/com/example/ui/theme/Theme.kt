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
    primary = PermageChampagne,
    onPrimary = PermageDarkBg,
    primaryContainer = PermageChampagneDark,
    onPrimaryContainer = PermageText,
    secondary = PermageSage,
    onSecondary = PermageDarkBg,
    background = PermageDarkBg,
    onBackground = PermageText,
    surface = PermageDarkSurface,
    onSurface = PermageText,
    surfaceVariant = PermageDarkCard,
    onSurfaceVariant = PermageSecondaryText
  )

private val LightColorScheme =
  lightColorScheme(
    primary = PermageChampagneDark,
    onPrimary = PermageLightSurface,
    primaryContainer = PermageChampagne,
    onPrimaryContainer = PermageLightText,
    secondary = PermageSage,
    onSecondary = PermageLightSurface,
    background = PermageLightBg,
    onBackground = PermageLightText,
    surface = PermageLightSurface,
    onSurface = PermageLightText,
    surfaceVariant = PermageLightCard,
    onSurfaceVariant = PermageLightSecondaryText
  )

@Composable
fun PermageTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Default to PERMAGE custom aesthetic palette
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  PermageTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}

package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
  primary = PurpleContainer,
  onPrimary = PurpleOnContainer,
  primaryContainer = PurpleContainerDark,
  onPrimaryContainer = PurpleOnContainerDark,
  background = BackgroundDark,
  onBackground = TextLight,
  surface = LightSurfaceDark,
  onSurface = TextLight,
  outline = BorderDark
)

private val LightColorScheme = lightColorScheme(
  primary = PurplePrimary,
  onPrimary = PurpleOnPrimary,
  primaryContainer = PurpleContainer,
  onPrimaryContainer = PurpleOnContainer,
  background = BackgroundLight,
  onBackground = TextDark,
  surface = LightSurface,
  onSurface = TextDark,
  outline = BorderLight
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic color by default to preserve the curated Professional Polish color palette
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}

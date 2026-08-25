package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SleekColorScheme = lightColorScheme(
  primary = BotViolet,
  onPrimary = Color.White,
  primaryContainer = DarkSurfaceVariant,
  onPrimaryContainer = DeepPurple,
  
  secondary = DeepPurple,
  onSecondary = Color.White,
  secondaryContainer = BotVioletGlow,
  onSecondaryContainer = DeepPurple,
  
  tertiary = BullGreen,
  onTertiary = Color.White,
  tertiaryContainer = BullGreenBg,
  onTertiaryContainer = BullGreenText,
  
  background = DarkBackground,
  onBackground = TextPrimary,
  
  surface = DarkSurface,
  onSurface = TextPrimary,
  surfaceVariant = DarkSurfaceElevated,
  onSurfaceVariant = TextSecondary,
  
  outline = DarkBorder,
  outlineVariant = DarkBorderSubtle,
  
  error = BearRed,
  onError = Color.White,
  errorContainer = BearRedBg,
  onErrorContainer = BearRedText
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = SleekColorScheme,
    typography = Typography,
    content = content
  )
}


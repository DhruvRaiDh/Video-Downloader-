package com.example.downloader.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

import androidx.compose.ui.graphics.compositeOver

@Composable
fun DownloaderTheme(
  themeColor: String = "Cyan",
  isDarkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val (primaryColor, primaryContainerColor) = when (themeColor) {
      "Orange" -> androidx.compose.ui.graphics.Color(0xFFFF6D00) to androidx.compose.ui.graphics.Color(0xFF4D2100)
      "Purple" -> androidx.compose.ui.graphics.Color(0xFFD500F9) to androidx.compose.ui.graphics.Color(0xFF40004D)
      "Green" -> androidx.compose.ui.graphics.Color(0xFF00E676) to androidx.compose.ui.graphics.Color(0xFF004D27)
      else -> NeonCyan to NeonCyanContainer
  }

  val tintedBackground = primaryContainerColor.copy(alpha = 0.05f).compositeOver(DarkBackground)
  val tintedSurface = primaryContainerColor.copy(alpha = 0.08f).compositeOver(DarkSurface)
  val tintedSurfaceVariant = primaryContainerColor.copy(alpha = 0.12f).compositeOver(DarkSurfaceVariant)
  val tintedSurfaceContainer = primaryContainerColor.copy(alpha = 0.1f).compositeOver(DarkSurfaceContainer)
  val tintedSurfaceContainerHigh = primaryContainerColor.copy(alpha = 0.15f).compositeOver(DarkSurfaceContainerHigh)

  val darkColors = darkColorScheme(
      primary = primaryColor,
      onPrimary = DarkOnPrimary,
      primaryContainer = primaryContainerColor,
      onPrimaryContainer = DarkOnPrimaryContainer,
      secondary = NeonPurple,
      onSecondary = DarkOnSecondary,
      secondaryContainer = NeonPurpleContainer,
      tertiary = NeonCoral,
      tertiaryContainer = NeonCoralContainer,
      background = tintedBackground,
      onBackground = DarkOnBackground,
      surface = tintedSurface,
      onSurface = DarkOnSurface,
      surfaceVariant = tintedSurfaceVariant,
      onSurfaceVariant = DarkOnSurfaceVariant,
      surfaceContainerLowest = DarkSurfaceContainerLowest,
      surfaceContainerLow = DarkSurfaceContainerLow,
      surfaceContainer = tintedSurfaceContainer,
      surfaceContainerHigh = tintedSurfaceContainerHigh,
      surfaceContainerHighest = DarkSurfaceContainerHighest,
      surfaceBright = DarkSurfaceBright,
      outline = DarkOutline,
      outlineVariant = DarkOutlineVariant,
      error = DarkError,
      onError = DarkOnError,
      errorContainer = DarkErrorContainer,
      inverseSurface = DarkInverseSurface,
      inverseOnSurface = DarkInverseOnSurface,
      inversePrimary = DarkInversePrimary,
  )

  val lightTintedBackground = primaryColor.copy(alpha = 0.05f).compositeOver(LightBackground)
  val lightTintedSurface = primaryColor.copy(alpha = 0.08f).compositeOver(LightSurface)
  val lightTintedSurfaceVariant = primaryColor.copy(alpha = 0.12f).compositeOver(LightSurfaceVariant)
  val lightTintedSurfaceContainer = primaryColor.copy(alpha = 0.1f).compositeOver(LightSurfaceContainer)
  val lightTintedSurfaceContainerHigh = primaryColor.copy(alpha = 0.15f).compositeOver(LightSurfaceContainerHigh)

  val lightColors = lightColorScheme(
      primary = primaryColor,
      onPrimary = LightOnPrimary,
      primaryContainer = primaryContainerColor.copy(alpha = 0.3f), // lighter for light theme
      onPrimaryContainer = LightOnPrimaryContainer,
      secondary = NeonPurple,
      onSecondary = LightOnSecondary,
      secondaryContainer = NeonPurpleContainer.copy(alpha = 0.3f),
      tertiary = NeonCoral,
      tertiaryContainer = NeonCoralContainer.copy(alpha = 0.3f),
      background = lightTintedBackground,
      onBackground = LightOnBackground,
      surface = lightTintedSurface,
      onSurface = LightOnSurface,
      surfaceVariant = lightTintedSurfaceVariant,
      onSurfaceVariant = LightOnSurfaceVariant,
      surfaceContainerLowest = LightSurfaceContainerLowest,
      surfaceContainerLow = LightSurfaceContainerLow,
      surfaceContainer = lightTintedSurfaceContainer,
      surfaceContainerHigh = lightTintedSurfaceContainerHigh,
      surfaceContainerHighest = LightSurfaceContainerHighest,
      surfaceBright = LightSurfaceBright,
      outline = LightOutline,
      outlineVariant = LightOutlineVariant,
      error = LightError,
      onError = LightOnError,
      errorContainer = LightErrorContainer,
      inverseSurface = LightInverseSurface,
      inverseOnSurface = LightInverseOnSurface,
      inversePrimary = LightInversePrimary,
  )

  MaterialTheme(
    colorScheme = if (isDarkTheme) darkColors else lightColors,
    typography = Typography,
    content = content
  )
}

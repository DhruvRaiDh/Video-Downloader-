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

  val colorScheme = darkColorScheme(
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

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}

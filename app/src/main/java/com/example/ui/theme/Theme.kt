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

import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = PrimaryEmerald,
  onPrimary = Color(0xFF021E17),
  primaryContainer = PrimaryEmeraldContainer,
  onPrimaryContainer = OnPrimaryEmeraldContainer,
  secondary = AccentAmber,
  onSecondary = Color(0xFF451A03),
  background = DarkBg,
  surface = SurfaceCard,
  onBackground = TextMain,
  onSurface = TextMain,
  error = AccentRed
)

private val LightColorScheme = darkColorScheme( // Force dark theme vibe for a cohesive premium gaming/utility dashboard look
  primary = PrimaryEmerald,
  onPrimary = Color(0xFF021E17),
  primaryContainer = PrimaryEmeraldContainer,
  onPrimaryContainer = OnPrimaryEmeraldContainer,
  secondary = AccentAmber,
  onSecondary = Color(0xFF451A03),
  background = DarkBg,
  surface = SurfaceCard,
  onBackground = TextMain,
  onSurface = TextMain,
  error = AccentRed
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = true,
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

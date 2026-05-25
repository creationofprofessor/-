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
    primary = CyanNeon,
    secondary = TealNeon,
    tertiary = PurpleCyber,
    background = SpaceBlack,
    surface = DeepSlate,
    onPrimary = SpaceBlack,
    onSecondary = SpaceBlack,
    onBackground = TextLight,
    onSurface = TextLight,
    surfaceVariant = CardSlate,
    onSurfaceVariant = TextMuted,
    outline = GrayBorder
  )

private val LightColorScheme =
  darkColorScheme( // Stand on dark dashboard for professional scheduling SaaS
    primary = CyanNeon,
    secondary = TealNeon,
    tertiary = PurpleCyber,
    background = SpaceBlack,
    surface = DeepSlate,
    onPrimary = SpaceBlack,
    onSecondary = SpaceBlack,
    onBackground = TextLight,
    onSurface = TextLight,
    surfaceVariant = CardSlate,
    onSurfaceVariant = TextMuted,
    outline = GrayBorder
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

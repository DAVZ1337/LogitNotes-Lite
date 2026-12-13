package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.NoteColor
import com.example.data.model.ThemeMode

private val LightColors =
  lightColorScheme(
    primary = SagePrimary,
    onPrimary = Color.White,
    primaryContainer = SageContainer,
    onPrimaryContainer = SageOnContainer,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = ForestInk,
    tertiary = GoldAccent,
    background = CreamBackground,
    onBackground = ForestInk,
    surface = CreamSurface,
    onSurface = ForestInk,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = SageMutedInk,
    outline = HairlineLight,
    outlineVariant = HairlineLight,
    error = DangerRed,
  )

private val DarkColors =
  darkColorScheme(
    primary = MintPrimary,
    onPrimary = Color(0xFF0B2919),
    primaryContainer = MintContainer,
    onPrimaryContainer = MintOnContainer,
    secondary = GoldAccentDark,
    onSecondary = ForestDarkBg,
    secondaryContainer = ForestDarkSurfaceVariant,
    onSecondaryContainer = InkLight,
    tertiary = GoldAccentDark,
    background = ForestDarkBg,
    onBackground = InkLight,
    surface = ForestDarkSurface,
    onSurface = InkLight,
    surfaceVariant = ForestDarkSurfaceVariant,
    onSurfaceVariant = InkLightSecondary,
    outline = HairlineDark,
    outlineVariant = HairlineDark,
    error = DangerRedDark,
  )

private val OledColors =
  darkColorScheme(
    primary = MintPrimary,
    onPrimary = Color(0xFF0B2919),
    primaryContainer = MintContainer,
    onPrimaryContainer = MintOnContainer,
    secondary = GoldAccentDark,
    onSecondary = OledBackground,
    secondaryContainer = OledSurfaceVariant,
    onSecondaryContainer = InkLight,
    tertiary = GoldAccentDark,
    background = OledBackground,
    onBackground = InkLight,
    surface = OledSurface,
    onSurface = InkLight,
    surfaceVariant = OledSurfaceVariant,
    onSurfaceVariant = InkLightSecondary,
    outline = HairlineOled,
    outlineVariant = HairlineOled,
    error = DangerRedDark,
  )

val LogitShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

data class LogitSurfaceTokens(
  val isDark: Boolean,
  val isOled: Boolean,
  val pinAccent: Color,
  val successAccent: Color,
) {
  fun cardColorFor(noteColor: NoteColor): Color =
    when {
      isOled -> noteColor.oledBg
      isDark -> noteColor.darkBg
      else -> noteColor.lightBg
    }
}

val LocalLogitTokens =
  staticCompositionLocalOf {
    LogitSurfaceTokens(
      isDark = false,
      isOled = false,
      pinAccent = GoldAccent,
      successAccent = SuccessGreen,
    )
  }

@Composable
fun LogitNotesTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  val isDark =
    when (themeMode) {
      ThemeMode.SYSTEM -> systemDark
      ThemeMode.LIGHT -> false
      ThemeMode.DARK,
      ThemeMode.OLED -> true
    }
  val isOled = themeMode == ThemeMode.OLED

  val colorScheme =
    when {
      isOled -> OledColors
      isDark -> DarkColors
      else -> LightColors
    }

  val tokens =
    LogitSurfaceTokens(
      isDark = isDark,
      isOled = isOled,
      pinAccent = if (isDark) GoldAccentDark else GoldAccent,
      successAccent = if (isDark) SuccessGreenDark else SuccessGreen,
    )

  CompositionLocalProvider(LocalLogitTokens provides tokens) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = LogitTypography,
      shapes = LogitShapes,
      content = content,
    )
  }
}

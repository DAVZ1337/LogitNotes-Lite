package com.example.data.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class NoteColor(
  val index: Int,
  @param:StringRes val labelRes: Int,
  val lightBg: Color,
  val darkBg: Color,
  val oledBg: Color,
  val accent: Color,
) {
  DEFAULT(
    index = 0,
    labelRes = R.string.color_paper,
    lightBg = Color(0xFFFFFFFF),
    darkBg = Color(0xFF171E1A),
    oledBg = Color(0xFF0B0F0D),
    accent = Color(0xFF356E50),
  ),
  SAGE(
    index = 1,
    labelRes = R.string.color_sage,
    lightBg = Color(0xFFE2F1E7),
    darkBg = Color(0xFF17271E),
    oledBg = Color(0xFF0C1811),
    accent = Color(0xFF2F6B4B),
  ),
  GOLD(
    index = 2,
    labelRes = R.string.color_gold,
    lightBg = Color(0xFFFDF0CE),
    darkBg = Color(0xFF272114),
    oledBg = Color(0xFF17130A),
    accent = Color(0xFFB57814),
  ),
  MOSS(
    index = 3,
    labelRes = R.string.color_moss,
    lightBg = Color(0xFFEBF0DA),
    darkBg = Color(0xFF1E2417),
    oledBg = Color(0xFF11150C),
    accent = Color(0xFF5A7B1B),
  ),
  SKY(
    index = 4,
    labelRes = R.string.color_sky,
    lightBg = Color(0xFFE3EFFA),
    darkBg = Color(0xFF16212C),
    oledBg = Color(0xFF0B131B),
    accent = Color(0xFF245C9B),
  ),
  ROSE(
    index = 5,
    labelRes = R.string.color_clay,
    lightBg = Color(0xFFFAE6E1),
    darkBg = Color(0xFF2A1B18),
    oledBg = Color(0xFF180E0C),
    accent = Color(0xFFB34732),
  );

  companion object {
    fun fromIndex(index: Int): NoteColor = entries.getOrElse(index) { DEFAULT }
  }
}

enum class ThemeMode(val code: Int, @param:StringRes val labelRes: Int) {
  SYSTEM(0, R.string.theme_system),
  LIGHT(1, R.string.theme_light),
  DARK(2, R.string.theme_dark),
  OLED(3, R.string.theme_oled);

  companion object {
    fun fromCode(code: Int): ThemeMode = entries.getOrElse(code) { SYSTEM }
  }
}

data class UserPreferences(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val sortNewestFirst: Boolean = true,
)

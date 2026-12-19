package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.LauncherFont
import java.util.EnumMap

private val fontFamilyLock = Any()
private val lazyFontCache = EnumMap<LauncherFont, FontFamily>(LauncherFont::class.java)

/**
 * Lazy, thread-safe FontFamily lookup so bundling 100 fonts creates zero eager allocation on cold start.
 */
fun LauncherFont.toFontFamily(): FontFamily {
  lazyFontCache[this]?.let { return it }
  val resId = this.fontResId ?: return FontFamily.Default
  return synchronized(fontFamilyLock) {
    lazyFontCache[this] ?: FontFamily(Font(resId, FontWeight.Normal)).also {
      lazyFontCache[this] = it
    }
  }
}

fun Int.toComposeFontWeight(): FontWeight =
  when {
    this <= 250 -> FontWeight.ExtraLight
    this <= 350 -> FontWeight.Light
    this <= 450 -> FontWeight.Normal
    this <= 550 -> FontWeight.Medium
    this <= 650 -> FontWeight.SemiBold
    this <= 750 -> FontWeight.Bold
    this <= 850 -> FontWeight.ExtraBold
    else -> FontWeight.Black
  }

val InterFamily: FontFamily by lazy { FontFamily(Font(R.font.inter, FontWeight.Normal)) }
val DmSansFamily: FontFamily by lazy { FontFamily(Font(R.font.dm_sans, FontWeight.Normal)) }
val PlusJakartaFamily: FontFamily by lazy { FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal)) }
val JetBrainsMonoFamily: FontFamily by lazy { FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal)) }

val RapidsTypography: Typography by lazy {
  Typography(
    displayLarge =
      TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 44.sp,
        lineHeight = 50.sp,
        letterSpacing = (-1.0).sp,
      ),
    headlineMedium =
      TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp,
      ),
    titleLarge =
      TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = DmSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
      ),
  )
}

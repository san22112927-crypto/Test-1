package com.example

import com.example.data.preferences.ThemeJsonCodec
import com.example.model.ClockOrientation
import com.example.model.ClockStyle
import com.example.model.LauncherFont
import com.example.model.LauncherUiSurface
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ThemeJsonCodecTest {

  @Test
  fun builtInThemesFontsClocksAndSurfaces_meetScaleAndAreDistinct() {
    val startNs = System.nanoTime()
    val builtIns = ThemeJsonCodec.builtInThemes()
    val elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0
    assertTrue("Expected at least 130 built-in themes, got ${builtIns.size}", builtIns.size >= 130)
    assertTrue("Expected at least 106 fonts, got ${LauncherFont.entries.size}", LauncherFont.entries.size >= 106)
    assertEquals("Expected 100 distinct visible clock styles", 100, ClockStyle.entries.size - 1)
    assertEquals("Expected 15 ready-made UI surfaces", 15, LauncherUiSurface.entries.size)
    assertTrue("Rapids Signature flagship theme missing", builtIns.any { it.id == "theme_rapids_signature" })
    assertTrue("PS5 Hub showcase theme missing", builtIns.any { it.uiSurface == LauncherUiSurface.PS5_CONSOLE_HUB })
    assertTrue("Xbox Blades showcase theme missing", builtIns.any { it.uiSurface == LauncherUiSurface.XBOX_DYNAMIC_BLADES })
    assertTrue("Pinterest Curated theme collection missing", builtIns.count { it.category == "Pinterest Curated" } >= 8)
    assertTrue("Designer Swiss Railway Grid theme missing", builtIns.any { it.id == "theme_swiss_timetable" })
    assertEquals(builtIns.size, builtIns.map { it.id }.distinct().size)
    assertTrue("Built-in theme lookup took unexpectedly long: ${elapsedMs}ms", elapsedMs < 2_000.0)
  }

  @Test
  fun encodeAndDecode_roundTripsModularThemeWithSurfaceAndOrientation() {
    val first = ThemeJsonCodec.builtInThemes().first()
    val source = first.copy(
      name = "Round Trip Mix",
      category = "Custom Studio",
      uiSurface = LauncherUiSurface.GAMING_STEAM_DECK,
      clock = first.clock.copy(
        style = ClockStyle.RADAR_SONAR_SWEEP,
        orientation = ClockOrientation.TILTED_LEFT,
        font = LauncherFont.JETBRAINS_MONO,
        fontWeight = 700,
        letterSpacingSp = 0.08f,
      ),
      appList = first.appList.copy(
        gridColumns = 3,
        iconCornerRadiusDp = 18f,
        fontWeight = 600,
      ),
      widgetDashboard = first.widgetDashboard.copy(
        columns = 3,
        gridSpacingDp = 16f,
        cardCornerRadiusDp = 28f,
      ),
    )
    val encoded = ThemeJsonCodec.encode(source)
    val decoded = ThemeJsonCodec.decode(encoded)
    assertNotNull(decoded)
    assertEquals("Round Trip Mix", decoded?.name)
    assertEquals("Custom Studio", decoded?.category)
    assertEquals(LauncherUiSurface.GAMING_STEAM_DECK, decoded?.uiSurface)
    assertEquals(ClockStyle.RADAR_SONAR_SWEEP, decoded?.clock?.style)
    assertEquals(ClockOrientation.TILTED_LEFT, decoded?.clock?.orientation)
    assertEquals(LauncherFont.JETBRAINS_MONO, decoded?.clock?.font)
    assertEquals(700, decoded?.clock?.fontWeight)
    assertEquals(0.08f, decoded?.clock?.letterSpacingSp ?: 0f, 0.001f)
    assertEquals(3, decoded?.appList?.gridColumns)
    assertEquals(18f, decoded?.appList?.iconCornerRadiusDp ?: 0f, 0.01f)
    assertEquals(600, decoded?.appList?.fontWeight)
    assertEquals(3, decoded?.widgetDashboard?.columns)
    assertEquals(16f, decoded?.widgetDashboard?.gridSpacingDp ?: 0f, 0.01f)
    assertEquals(28f, decoded?.widgetDashboard?.cardCornerRadiusDp ?: 0f, 0.01f)
  }

  @Test
  fun decodeInvalidJson_returnsNullSafely() {
    assertNull(ThemeJsonCodec.decode("{invalid-json"))
  }
}

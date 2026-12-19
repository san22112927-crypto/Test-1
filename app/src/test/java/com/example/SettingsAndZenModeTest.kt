package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppUsageRuleEntity
import com.example.data.local.RapidsDatabase
import com.example.data.preferences.SettingsRepository
import com.example.data.preferences.ThemeJsonCodec
import com.example.model.InstalledApp
import com.example.model.ThemeModuleType
import com.example.model.ZenModeSettings
import com.example.security.UsageBreakerManager
import com.example.security.ZenModeManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsAndZenModeTest {

  @Test
  fun modularThemeApplication_preservesUnrelatedSettings() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = RapidsDatabase.getInstance(context)
    val repo = SettingsRepository(context, db.themePresetDao())

    repo.updateAppList { it.copy(rowHeightDp = 68f) }
    val depthTheme = ThemeJsonCodec.builtInThemes().first { it.id == "theme_depth_horizon" }
    repo.applyTheme(depthTheme, setOf(ThemeModuleType.CLOCK))

    val current = repo.settingsFlow.first()
    assertEquals(depthTheme.clock.style, current.clock.style)
    assertEquals(
      "App drawer row height must not be reset when applying Clock module",
      68f,
      current.appList.rowHeightDp,
      0.01f,
    )
  }

  @Test
  fun usageBreakerManager_grantTemporaryPassPreservesLimitsAndFlags() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = RapidsDatabase.getInstance(context)
    val dao = db.appUsageRuleDao()
    val pkg = "com.example.social.test"
    dao.upsert(
      AppUsageRuleEntity(
        packageName = pkg,
        dailyLimitMinutes = 45,
        mindfulPauseEnabled = true,
        allowPassUntilMillis = 0L,
      )
    )

    val manager = UsageBreakerManager(context, dao, db.appCustomizationDao())
    val passUntil = System.currentTimeMillis() + 5 * 60_000L
    manager.grantTemporaryPass(pkg, minutes = 5)

    val updated = dao.getByPackage(pkg)
    assertEquals(45, updated?.dailyLimitMinutes)
    assertEquals(true, updated?.mindfulPauseEnabled)
    assertTrue((updated?.allowPassUntilMillis ?: 0L) >= passUntil - 5_000L)
  }

  @Test
  fun zenModeManager_respectsActiveTimerAndExceptions() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val manager = ZenModeManager(context)
    val now = 1_700_000_000_000L

    val restrictedApp = InstalledApp("com.social.app", "Main", "Social", isZenRestricted = true)
    val phoneApp = InstalledApp("com.android.dialer", "Dialer", "Phone", isZenRestricted = true)

    val settings =
      ZenModeSettings(
        active = true,
        endsAtEpochMillis = now + 15 * 60_000L,
        exceptionPackages = setOf("com.android.dialer"),
      )

    assertTrue(manager.isZenCurrentlyEnforced(settings, now))
    assertTrue(manager.isAppRestricted(restrictedApp, settings, now))
    assertFalse(manager.isAppRestricted(phoneApp, settings, now))
    assertFalse(manager.isZenCurrentlyEnforced(settings, now + 20 * 60_000L))
  }

  @Test
  fun floatingButtonCustomImagePath_persistsAndClears() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = RapidsDatabase.getInstance(context)
    val repo = SettingsRepository(context, db.themePresetDao())

    val samplePath = "/data/user/0/com.example/files/floating_btn_test.png"
    repo.updateFloatingButton { it.copy(customImagePath = samplePath) }
    assertEquals(samplePath, repo.settingsFlow.first().floatingButton.customImagePath)

    repo.updateFloatingButton { it.copy(customImagePath = null) }
    assertEquals(null, repo.settingsFlow.first().floatingButton.customImagePath)
  }
}

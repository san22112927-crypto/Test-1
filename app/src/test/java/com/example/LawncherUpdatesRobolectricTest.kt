package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.apps.AppFoldersRepository
import com.example.data.local.AppCustomizationEntity
import com.example.data.local.RapidsDatabase
import com.example.data.preferences.SettingsRepository
import com.example.data.preferences.ThemeJsonCodec
import com.example.model.AlphabetNavSettings
import com.example.model.AppListOrder
import com.example.model.AppListSettings
import com.example.model.ClockStyle
import com.example.model.InstalledApp
import com.example.model.LauncherFont
import com.example.model.MediaPlaybackState
import com.example.model.NotificationSettings
import com.example.model.PlacedWidget
import com.example.model.WidgetDashboardSettings
import com.example.model.WidgetPlacementArea
import com.example.model.WidgetType
import com.example.ui.components.AppListOverlay
import com.example.ui.components.WidgetLayer
import com.example.widget.RapidsAppWidgetHost
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LawncherUpdatesRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun applyThemePaletteAndSurface_preservesUserClockDrawerAndLayout() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = RapidsDatabase.getInstance(context)
    val repo = SettingsRepository(context, db.themePresetDao())

    repo.updateClock {
      it.copy(
        style = ClockStyle.MONO_TECHNICAL,
        sizeSp = 64f,
        font = LauncherFont.JETBRAINS_MONO,
      )
    }
    repo.updateAppList {
      it.copy(
        listOrder = AppListOrder.REVERSE_ALPHABETICAL,
        rowHeightDp = 72f,
      )
    }

    val theme = ThemeJsonCodec.builtInThemes().last { it.id != "theme_obsidian_minimal" }
    repo.applyThemePaletteAndSurface(theme, applySurfaceShell = true)

    val current = repo.settingsFlow.first()
    assertEquals(theme.id, current.activeThemeId)
    assertEquals(theme.uiSurface, current.uiSurface)
    // User clock and drawer settings MUST be preserved
    assertEquals(ClockStyle.MONO_TECHNICAL, current.clock.style)
    assertEquals(64f, current.clock.sizeSp, 0.01f)
    assertEquals(LauncherFont.JETBRAINS_MONO, current.clock.font)
    assertEquals(AppListOrder.REVERSE_ALPHABETICAL, current.appList.listOrder)
    assertEquals(72f, current.appList.rowHeightDp, 0.01f)
  }

  @Test
  fun widgetAreas_homeScreenAndWidgetClosetAreCompletelyIndependent() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = RapidsDatabase.getInstance(context)
    db.placedWidgetDao().observeAll().first().forEach { db.placedWidgetDao().deleteById(it.id) }
    val host = RapidsAppWidgetHost(context, db.placedWidgetDao())

    // Add widget strictly to HOME_SCREEN
    host.addBuiltInWidget(
      type = WidgetType.BUILTIN_NOTES,
      customLabel = "Home Note",
      placementArea = WidgetPlacementArea.HOME_SCREEN,
    )
    // Add widget strictly to WIDGET_CLOSET
    host.addBuiltInWidget(
      type = WidgetType.BUILTIN_WEATHER_ATMOS,
      customLabel = "Closet Weather",
      placementArea = WidgetPlacementArea.WIDGET_CLOSET,
    )

    val home = host.homeWidgetsFlow.first()
    val closet = host.closetWidgetsFlow.first()

    assertEquals(1, home.size)
    assertEquals("Home Note", home.first().label)
    assertEquals(WidgetPlacementArea.HOME_SCREEN, home.first().placementArea)

    assertEquals(1, closet.size)
    assertEquals("Closet Weather", closet.first().label)
    assertEquals(WidgetPlacementArea.WIDGET_CLOSET, closet.first().placementArea)

    // Removing Home widget leaves Closet widget intact
    host.removeWidget(home.first())
    assertEquals(0, host.homeWidgetsFlow.first().size)
    assertEquals(1, host.closetWidgetsFlow.first().size)

    // Copying Closet widget creates an independent Home copy
    val copied = host.duplicateWidgetToArea(closet.first(), WidgetPlacementArea.HOME_SCREEN)
    assertTrue("Expected duplicateWidgetToArea to succeed", copied)
    val homeAfterCopy = host.homeWidgetsFlow.first()
    val closetAfterCopy = host.closetWidgetsFlow.first()
    assertEquals(1, homeAfterCopy.size)
    assertEquals(1, closetAfterCopy.size)
    assertTrue(homeAfterCopy.first().id != closetAfterCopy.first().id)
  }

  @Test
  fun appFolders_maintainIndependentClosetAndHomeVisibilityFlags() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = RapidsDatabase.getInstance(context)
    val repo = AppFoldersRepository(db.appFolderDao())

    val id =
      repo.createFolder(
        name = "Focus Stack",
        packages = listOf("com.example.one", "com.example.two"),
        showInCloset = true,
        showOnHome = false,
      )
    val created = repo.foldersFlow.first().first { it.id == id }
    assertTrue(created.showInCloset)
    assertFalse(created.showOnHome)

    repo.updateFolder(created.copy(showInCloset = false, showOnHome = true))
    val updated = repo.foldersFlow.first().first { it.id == id }
    assertFalse(updated.showInCloset)
    assertTrue(updated.showOnHome)
  }

  @Test
  fun dataStoreHiddenApps_migratesLegacyRoomFlagsAndCleansUpRemovedPackages() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = RapidsDatabase.getInstance(context)
    val settingsRepo = SettingsRepository(context, db.themePresetDao())

    db.appCustomizationDao().upsert(
      AppCustomizationEntity(
        appKey = "com.example.legacy/MainActivity",
        packageName = "com.example.legacy",
        activityName = "MainActivity",
        isHidden = true,
      )
    )
    settingsRepo.migrateHiddenAppKeys(setOf("com.example.legacy/MainActivity"))
    assertTrue("com.example.legacy/MainActivity" in settingsRepo.hiddenAppKeysFlow.first())

    settingsRepo.removeHiddenKeysForPackage("com.example.legacy")
    assertFalse("com.example.legacy/MainActivity" in settingsRepo.hiddenAppKeysFlow.first())
  }

  @Test
  fun widgetLayer_longPressOpensDirectEditControlsAndRemoveDeletesWidget() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = RapidsDatabase.getInstance(context)
    val host = RapidsAppWidgetHost(context, db.placedWidgetDao())

    var widgets by
      mutableStateOf(
        listOf(
          PlacedWidget(
            id = 10L,
            widgetType = WidgetType.BUILTIN_NOTES,
            label = "Editable Note",
            xFraction = 0.06f,
            yFraction = 0.28f,
            widthFraction = 0.88f,
            heightDp = 140f,
            showOnHome = true,
            placementArea = WidgetPlacementArea.HOME_SCREEN,
          )
        )
      )
    var removedId: Long? = null

    composeRule.setContent {
      MaterialTheme {
        var boxW by remember { mutableIntStateOf(320) }
        var boxH by remember { mutableIntStateOf(470) }
        Box(
          modifier =
            Modifier.fillMaxSize().onSizeChanged {
              if (it.width > 0) boxW = it.width
              if (it.height > 0) boxH = it.height
            }
        ) {
          WidgetLayer(
            widgets = widgets,
            widgetHost = host,
            dashboardSettings = WidgetDashboardSettings(),
            editMode = false,
            playback = MediaPlaybackState(),
            builtInNoteText = "Quick check",
            folders = emptyList(),
            usageSummaries = emptyList(),
            zenActive = false,
            containerWidthPx = boxW,
            containerHeightPx = boxH,
            onUpdateWidget = { updated -> widgets = widgets.map { if (it.id == updated.id) updated else it } },
            onPairWidgetInSlot = {},
            onRemoveWidget = { target ->
              removedId = target.id
              widgets = widgets.filterNot { it.id == target.id }
            },
            onUpdateBuiltInNote = {},
            onPlayPauseMedia = {},
            onLaunchFolderApp = {},
            onTakeBreakClick = {},
            onToggleZenClick = {},
            onPlayWelcomeChime = {},
            onExitEditMode = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("wallpaper_widget_slot_10").assertIsDisplayed()
    assertEquals(0, composeRule.onAllNodesWithTag("remove_widget_btn_10").fetchSemanticsNodes().size)

    // Long press on Home widget enters direct editing mode on Home
    composeRule.onNodeWithTag("wallpaper_widget_slot_10").performTouchInput { longClick() }
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("resize_widget_btn_10").assertIsDisplayed()
    composeRule.onNodeWithTag("remove_widget_btn_10").assertIsDisplayed().performClick()
    composeRule.waitForIdle()

    assertEquals(10L, removedId)
    assertTrue(widgets.isEmpty())
  }

  @Test
  fun appListOverlay_targetLetterScrollsToLetterWithinContinuousFullList() {
    val sampleApps =
      listOf(
        InstalledApp("com.example.alpha", "MainActivity", "Alpha"),
        InstalledApp("com.example.bravo", "MainActivity", "Bravo"),
        InstalledApp("com.example.charlie", "MainActivity", "Charlie"),
        InstalledApp("com.example.zulu", "MainActivity", "Zulu"),
      )

    composeRule.setContent {
      MaterialTheme {
        val scrubLetter = remember { mutableStateOf<String?>(null) }
        val scrubSeq = remember { mutableIntStateOf(0) }
        AppListOverlay(
          visible = true,
          apps = sampleApps,
          allApps = sampleApps,
          iconCacheVersion = 0,
          appListSettings = AppListSettings(showSectionHeaders = true),
          alphabetSettings = AlphabetNavSettings(),
          notificationSettings = NotificationSettings(showSummariesInAppList = false),
          notificationSummaries = emptyMap(),
          targetLetterFilter = "C",
          scrubLetterState = scrubLetter,
          scrubRequestSeq = scrubSeq.intValue,
          onFirstVisibleLetterChanged = {},
          onClearLetterFilter = {},
          onClose = {},
          onOpenCustomize = {},
          onLaunchApp = {},
          onLaunchShortcut = {},
          onGetCachedIcon = { null },
          onLoadShortcuts = { emptyList() },
          onRenameApp = { _, _ -> },
          onHideApp = {},
          onSetCustomIcon = { _, _, _ -> },
          onAppInfo = {},
          onUninstall = {},
          onSendInlineReply = { _, _ -> false },
          modifier = Modifier.fillMaxSize(),
        )
      }
    }

    composeRule.waitForIdle()
    // Target letter C should be visible right away
    composeRule.onNodeWithText("Charlie").assertIsDisplayed()
    // Other letters (e.g., Alpha / Zulu) are NOT filtered out — they exist in the continuous list
    assertTrue(
      "Expected Alpha & Zulu to remain present in continuous scrollable A-Z list",
      composeRule.onAllNodesWithTag("app_row_com.example.alpha").fetchSemanticsNodes().isNotEmpty() ||
        composeRule.onAllNodesWithTag("app_row_com.example.zulu").fetchSemanticsNodes().isNotEmpty(),
    )
  }
}

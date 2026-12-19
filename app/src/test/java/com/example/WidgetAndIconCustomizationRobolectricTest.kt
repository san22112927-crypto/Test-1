package com.example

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
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.RapidsDatabase
import com.example.model.AlphabetNavSettings
import com.example.model.AppListOrder
import com.example.model.AppListSettings
import com.example.model.AppRowOrientation
import com.example.model.InstalledApp
import com.example.model.MediaPlaybackState
import com.example.model.NotificationSettings
import com.example.model.PlacedWidget
import com.example.model.WidgetDashboardSettings
import com.example.model.WidgetOrientation
import com.example.model.WidgetShape
import com.example.model.WidgetType
import com.example.ui.components.AppIconCustomizerDialog
import com.example.ui.components.AppListOverlay
import com.example.ui.components.WidgetLayer
import com.example.widget.RapidsAppWidgetHost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WidgetAndIconCustomizationRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun wallpaperWidgetSlot_swipesBetweenPairedWidgetsAndUpdatesShapeOrientation() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val db = RapidsDatabase.getInstance(context)
    val host = RapidsAppWidgetHost(context, db.placedWidgetDao())

    var widgetsState by
      mutableStateOf(
        listOf(
          PlacedWidget(
            id = 1L,
            widgetType = WidgetType.BUILTIN_NOTES,
            label = "Quick Notes",
            xFraction = 0.06f,
            yFraction = 0.30f,
            widthFraction = 0.88f,
            heightDp = 150f,
            stackGroupId = "stack_1",
            stackOrder = 0,
            showOnHome = true,
            widgetShape = WidgetShape.ROUNDED,
            orientation = WidgetOrientation.HORIZONTAL,
          ),
          PlacedWidget(
            id = 2L,
            widgetType = WidgetType.BUILTIN_QUOTES_MANTRA,
            label = "Mantra",
            xFraction = 0.06f,
            yFraction = 0.30f,
            widthFraction = 0.88f,
            heightDp = 150f,
            stackGroupId = "stack_1",
            stackOrder = 1,
            showOnHome = true,
            widgetShape = WidgetShape.ROUNDED,
            orientation = WidgetOrientation.HORIZONTAL,
          ),
        )
      )
    var editMode by mutableStateOf(false)
    var pairClicked = false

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
            widgets = widgetsState,
            widgetHost = host,
            dashboardSettings = WidgetDashboardSettings(),
            editMode = editMode,
            playback = MediaPlaybackState(),
            builtInNoteText = "Focus cleanly",
            folders = emptyList(),
            usageSummaries = emptyList(),
            zenActive = false,
            containerWidthPx = boxW,
            containerHeightPx = boxH,
            onUpdateWidget = { updated ->
              widgetsState = widgetsState.map { if (it.id == updated.id) updated else it }
            },
            onPairWidgetInSlot = { pairClicked = true },
            onRemoveWidget = {},
            onUpdateBuiltInNote = {},
            onPlayPauseMedia = {},
            onLaunchFolderApp = {},
            onTakeBreakClick = {},
            onToggleZenClick = {},
            onPlayWelcomeChime = {},
            onExitEditMode = { editMode = false },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("wallpaper_widget_slot_1").assertIsDisplayed()
    composeRule.onNodeWithTag("wallpaper_widget_stack_pager_1").assertIsDisplayed()
    composeRule.onNodeWithText("QUICK NOTE").assertIsDisplayed()

    // Swipe horizontally on the wallpaper widget slot to reveal the 2nd paired widget in the same slot
    composeRule.onNodeWithTag("wallpaper_widget_stack_pager_1").performTouchInput { swipeLeft() }
    composeRule.mainClock.advanceTimeBy(400L)
    composeRule.waitForIdle()
    composeRule.onNodeWithText("DAILY INTENTION").assertIsDisplayed()

    // Toggle edit mode to verify Shape, Orientation, and Pair buttons work
    editMode = true
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("shape_widget_btn_1").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("orient_widget_btn_1").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("pair_widget_btn_1").assertIsDisplayed().performClick()
    composeRule.waitForIdle()

    assertTrue("Expected Pair Swap button callback to trigger", pairClicked)
    assertEquals(WidgetShape.PILL, widgetsState.first().widgetShape)
    assertEquals(WidgetOrientation.VERTICAL, widgetsState.first().orientation)
  }

  @Test
  fun appList_supportsOrientationReverseOrderAndPerAppIconCustomizer() {
    val alpha = InstalledApp(packageName = "com.example.alpha", activityName = "Main", label = "Alpha")
    val zeta = InstalledApp(packageName = "com.example.zeta", activityName = "Main", label = "Zeta")
    val sampleApps = listOf(alpha, zeta)

    var lastIconUrl = ""
    var lastCustomShape: WidgetShape? = null
    var lastCustomKey: String? = null
    var showCustomizer by mutableStateOf(false)

    composeRule.setContent {
      MaterialTheme {
        val scrubLetter = remember { mutableStateOf<String?>(null) }
        val scrubSeq = remember { mutableIntStateOf(0) }
        Box(modifier = Modifier.fillMaxSize()) {
          AppListOverlay(
            visible = true,
            apps = sampleApps,
            allApps = sampleApps,
            iconCacheVersion = 0,
            appListSettings =
              AppListSettings(
                rowOrientation = AppRowOrientation.ICON_END,
                listOrder = AppListOrder.REVERSE_ALPHABETICAL,
              ),
            alphabetSettings = AlphabetNavSettings(),
            notificationSettings = NotificationSettings(showSummariesInAppList = false),
            notificationSummaries = emptyMap(),
            targetLetterFilter = null,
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
            onSetCustomIcon = { _, key, _ -> lastCustomKey = key },
            onImportIconUrl = { _, url -> lastIconUrl = url },
            onSetCustomIconShape = { _, sh -> lastCustomShape = sh },
            onAppInfo = {},
            onUninstall = {},
            onSendInlineReply = { _, _ -> false },
            modifier = Modifier.fillMaxSize(),
          )

          if (showCustomizer) {
            AppIconCustomizerDialog(
              app = alpha,
              allApps = sampleApps,
              iconCacheVersion = 0,
              onGetCachedIcon = { null },
              onSetCustomIcon = { _, key, _ -> lastCustomKey = key },
              onImportIconUrl = { _, url -> lastIconUrl = url },
              onSetCustomIconShape = { _, sh -> lastCustomShape = sh },
              onDismiss = { showCustomizer = false },
            )
          }
        }
      }
    }

    composeRule.waitForIdle()
    val alphaBounds = composeRule.onNodeWithTag("app_row_com.example.alpha").getUnclippedBoundsInRoot()
    val zetaBounds = composeRule.onNodeWithTag("app_row_com.example.zeta").getUnclippedBoundsInRoot()
    assertTrue(
      "Expected Z->A reverse alphabetical order (Zeta top=${zetaBounds.top} < Alpha top=${alphaBounds.top})",
      zetaBounds.top < alphaBounds.top,
    )

    // Open AppIconCustomizerDialog and verify Shape + Online URL + Symbols tabs
    showCustomizer = true
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("app_icon_customizer_dialog").assertIsDisplayed()
    composeRule.onNodeWithTag("icon_shape_chip_CIRCLE").performScrollTo().performClick()
    assertEquals(WidgetShape.CIRCLE, lastCustomShape)

    composeRule.onNodeWithTag("icon_url_input").performScrollTo().performTextInput("https://example.com/custom.png")
    composeRule.onNodeWithTag("icon_url_apply_btn").performScrollTo().performClick()
    composeRule.waitForIdle()
    assertEquals("https://example.com/custom.png", lastIconUrl)

    // Reopen dialog to test Symbols tab
    showCustomizer = true
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("icon_tab_symbols").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("symbol_pick_symbol:bolt").performScrollTo().performClick()
    assertEquals("symbol:bolt", lastCustomKey)
  }
}

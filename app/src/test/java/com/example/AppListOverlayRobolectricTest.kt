package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.model.AlphabetNavSettings
import com.example.model.AppListSettings
import com.example.model.InstalledApp
import com.example.model.NotificationSettings
import com.example.ui.components.AlphabetIndexBar
import com.example.ui.components.AppListOverlay
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppListOverlayRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun appDrawer_rendersVerticalListNoCloseXAndSafetySettingsUnderSectionS() {
    val sampleApps =
      ('A'..'Z').map { ch ->
        InstalledApp(
          packageName = "com.example.sample.${ch.lowercaseChar()}",
          activityName = "MainActivity",
          label = "${ch}eta App",
        )
      }

    var customizeOpened = false
    var safetyOpened = false

    val scrubLetter = mutableStateOf<String?>(null)
    val scrubSeq = mutableIntStateOf(0)

    composeRule.setContent {
      MaterialTheme {
        Box(modifier = Modifier.fillMaxSize()) {
          AppListOverlay(
            visible = true,
            apps = sampleApps,
            allApps = sampleApps,
            iconCacheVersion = 0,
            appListSettings = AppListSettings(showSectionHeaders = true),
            alphabetSettings = AlphabetNavSettings(),
            notificationSettings = NotificationSettings(showSummariesInAppList = false),
            notificationSummaries = emptyMap(),
            targetLetterFilter = null,
            scrubLetterState = scrubLetter,
            scrubRequestSeq = scrubSeq.intValue,
            onFirstVisibleLetterChanged = {},
            onClearLetterFilter = {},
            onClose = {},
            onOpenSafety = { safetyOpened = true },
            onOpenCustomize = { customizeOpened = true },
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
          AlphabetIndexBar(
            letters = ('A'..'Z').map { it.toString() },
            activeLetter = "A",
            settings = AlphabetNavSettings(),
            onLetterSelected = { letter ->
              scrubLetter.value = letter
              scrubSeq.intValue += 1
            },
            modifier = Modifier.align(Alignment.CenterEnd),
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("app_drawer_list").assertIsDisplayed()
    composeRule.onNodeWithTag("alphabet_index_bar").assertIsDisplayed()
    // Ensure 'X' close button is completely removed
    composeRule.onAllNodesWithTag("close_app_list_button").assertCountEquals(0)

    // Verify vertical single-column list geometry
    val firstBounds = composeRule.onNodeWithTag("app_row_com.example.sample.a").getUnclippedBoundsInRoot()
    val secondBounds = composeRule.onNodeWithTag("app_row_com.example.sample.b").getUnclippedBoundsInRoot()
    assertTrue(
      "Expected vertical list rows (B top ${secondBounds.top} > A top ${firstBounds.top})",
      secondBounds.top > firstBounds.top,
    )

    // Jump to section S and verify Safety & Wellbeing + Settings & Customize sit cleanly under header S
    composeRule.runOnIdle {
      scrubLetter.value = "S"
      scrubSeq.intValue += 1
    }
    composeRule.waitForIdle()

    val sHeaderBounds = composeRule.onNodeWithTag("section_header_S").getUnclippedBoundsInRoot()
    val safetyBounds = composeRule.onNodeWithTag("open_safety_button").getUnclippedBoundsInRoot()
    val customizeBounds = composeRule.onNodeWithTag("open_customize_button").getUnclippedBoundsInRoot()
    assertTrue("Expected Safety & Wellbeing under header S", safetyBounds.top >= sHeaderBounds.bottom)
    assertTrue("Expected Settings & Customize under header S", customizeBounds.top >= safetyBounds.bottom)

    composeRule.onNodeWithText("Safety & Wellbeing").assertIsDisplayed().performClick()
    assertTrue("Expected clicking Safety & Wellbeing to trigger onOpenSafety", safetyOpened)

    composeRule.onNodeWithText("Settings & Customize").assertIsDisplayed()
    composeRule.onNodeWithTag("open_customize_button").performClick()
    assertTrue("Expected clicking Settings & Customize row to trigger onOpenCustomize", customizeOpened)
  }

  @Test
  fun alphabetIndex_omitsMissingLettersLikeZ() {
    val limitedApps =
      listOf("Alpha", "Browser", "Camera").mapIndexed { idx, label ->
        InstalledApp(
          packageName = "com.example.limited.$idx",
          activityName = "MainActivity",
          label = label,
        )
      }

    composeRule.setContent {
      MaterialTheme {
        val dynamicLetters =
          (limitedApps.mapTo(mutableSetOf()) { it.indexLetter } + "S")
            .sorted()
        Box(modifier = Modifier.fillMaxSize()) {
          AlphabetIndexBar(
            letters = dynamicLetters,
            activeLetter = "A",
            settings = AlphabetNavSettings(),
            onLetterSelected = {},
            modifier = Modifier.align(Alignment.CenterEnd),
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("alphabet_index_bar").assertIsDisplayed()
    composeRule.onAllNodes(hasText("Z")).assertCountEquals(0)
    composeRule.onNodeWithText("S").assertIsDisplayed()
  }
}

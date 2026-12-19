package com.example

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun appName_matchesLawncher() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("LAWNCHER", context.getString(R.string.app_name))
  }

  @Test
  fun homeIntentFilter_resolvesMainActivity() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val homeIntent =
      Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_HOME)
        `package` = context.packageName
      }
    val resolved = context.packageManager.resolveActivity(homeIntent, 0)
    assertNotNull(resolved)
    assertEquals(MainActivity::class.java.name, resolved?.activityInfo?.name)
  }

  @Test
  fun homeGesturesDirectPlusHorizontalWidgetsAndCustomizeStudios_cujWorks() {
    // Wait for first-launch Onboarding screen, verify audio toggle & Skip into Home
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodes(hasTestTag("onboarding_screen")).fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("onboarding_screen").assertIsDisplayed()
    composeRule.onNodeWithTag("onboarding_audio_toggle").assertIsDisplayed()
    composeRule.onNodeWithTag("onboarding_skip_btn").assertIsDisplayed().performClick()

    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodes(hasTestTag("alphabet_index_bar")).fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.waitForIdle()

    // Direct-to-home with ALL 26 A-Z letters displayed & Floating +
    composeRule.onNodeWithTag("home_screen").assertIsDisplayed()
    composeRule.onNodeWithTag("alphabet_index_bar").assertIsDisplayed()
    composeRule.onNodeWithTag("floating_shortcut_button").assertIsDisplayed()
    composeRule.onNodeWithText("A").assertIsDisplayed()
    composeRule.onNodeWithText("Z").assertIsDisplayed()

    // Dismiss default home banner if present
    if (composeRule.onAllNodesWithTag("default_home_banner").fetchSemanticsNodes().isNotEmpty()) {
      composeRule.onNodeWithTag("dismiss_default_home_banner").performClick()
      composeRule.waitForIdle()
      composeRule.onAllNodesWithTag("default_home_banner").assertCountEquals(0)
    }

    // Long-pressing home screen must NOT enter Arrange/Customize mode
    composeRule.onNodeWithTag("home_screen").performTouchInput { longClick() }
    composeRule.mainClock.advanceTimeBy(700L)
    composeRule.waitForIdle()
    composeRule.onAllNodesWithTag("home_arrange_bar").assertCountEquals(0)

    // Clicking floating + never opens a Quick Access popup panel
    composeRule.onNodeWithTag("floating_shortcut_button").performClick()
    composeRule.mainClock.advanceTimeBy(300L)
    composeRule.waitForIdle()
    composeRule.onAllNodesWithTag("floating_quick_panel").assertCountEquals(0)
    if (composeRule.onAllNodesWithTag("studio_back_button").fetchSemanticsNodes().isNotEmpty()) {
      composeRule.onNodeWithTag("studio_back_button").performClick()
      composeRule.mainClock.advanceTimeBy(300L)
      composeRule.waitForIdle()
    }

    // Customize button is moved off the main wing into the upper left wing
    composeRule.onAllNodesWithTag("home_customize_button").assertCountEquals(0)

    // Bare swipe right without tapping the left handle must NOT open Left Widgets drawer
    composeRule.onNodeWithTag("home_screen").performTouchInput { swipeRight() }
    composeRule.mainClock.advanceTimeBy(300L)
    composeRule.waitForIdle()
    composeRule.onAllNodesWithTag("folders_drawer_overlay").assertCountEquals(0)

    // Tap the left handle to arm it, verify hint appears, then swipe right to open Left Widgets & App Clusters feed
    composeRule.onNodeWithTag("left_closet_handle").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("left_closet_swipe_hint").assertIsDisplayed()
    composeRule.onNodeWithTag("home_screen").performTouchInput { swipeRight() }
    composeRule.mainClock.advanceTimeBy(300L)
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("folders_drawer_overlay").assertIsDisplayed()

    // Verify Customize button is in the upper left wing and top header buttons do not overlap
    composeRule.onNodeWithTag("left_panel_customize_btn").assertIsDisplayed()
    val customizeBtnBounds = composeRule.onNodeWithTag("left_panel_customize_btn").getUnclippedBoundsInRoot()
    val addBtnBounds = composeRule.onNodeWithTag("left_panel_add_widget_btn").getUnclippedBoundsInRoot()
    val closeBtnBounds = composeRule.onNodeWithTag("close_folders_drawer_btn").getUnclippedBoundsInRoot()
    assertTrue(
      "Expected Customize (${customizeBtnBounds.right}) and Close (${closeBtnBounds.left}) header controls not to overlap",
      customizeBtnBounds.right <= closeBtnBounds.left,
    )
    assertTrue(
      "Expected Add (${addBtnBounds.right}) and Close (${closeBtnBounds.left}) header controls not to overlap",
      addBtnBounds.right <= closeBtnBounds.left,
    )

    // Add a built-in widget into Left Vertical Feed and verify strictly vertical list (never horizontal LazyRow)
    composeRule.onNodeWithTag("left_panel_add_widget_btn").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Built-in").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Digital Clock").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithTag("left_widget_vertical_list").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("left_widget_vertical_list").assertIsDisplayed()
    composeRule.onAllNodesWithTag("left_widget_horizontal_list").assertCountEquals(0)

    // Swiping horizontally left anywhere inside Left Panel returns immediately to Wallpaper Home
    composeRule.onNodeWithTag("folders_drawer_overlay").performTouchInput { swipeLeft() }
    composeRule.mainClock.advanceTimeBy(300L)
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodes(hasTestTag("folders_drawer_overlay")).fetchSemanticsNodes().isEmpty()
    }
    composeRule.waitForIdle()

    // Swiping inward from the right opens clean A-Z App List Overlay (NO 'X' close button, NO search bar, NO "Applications" header)
    composeRule.onNodeWithTag("home_screen").performTouchInput { swipeLeft() }
    composeRule.mainClock.advanceTimeBy(300L)
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodes(hasTestTag("app_list_overlay")).fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("app_list_overlay").assertIsDisplayed()
    composeRule.onAllNodesWithTag("close_app_list_button").assertCountEquals(0)
    composeRule.onAllNodesWithTag("app_search_input").assertCountEquals(0)
    composeRule.onAllNodes(hasText("Applications")).assertCountEquals(0)

    // Open Settings & Customize under the 'S' section block -> launches standalone CustomizeActivity
    composeRule.onNodeWithTag("app_drawer_list")
      .performScrollToNode(hasTestTag("open_customize_button"))
    composeRule.onNodeWithText("Safety & Wellbeing").assertIsDisplayed()
    composeRule.onNodeWithText("Settings & Customize").assertIsDisplayed()
    composeRule.onNodeWithTag("open_customize_button").assertIsDisplayed().performClick()
    composeRule.mainClock.advanceTimeBy(300L)
    composeRule.waitForIdle()

    val launchedCustomizeIntent =
      org.robolectric.Shadows.shadowOf(composeRule.activity).nextStartedActivity
    assertNotNull("Expected clicking Settings & Customize to launch CustomizeActivity", launchedCustomizeIntent)
    assertEquals(CustomizeActivity::class.java.name, launchedCustomizeIntent?.component?.className)
  }

  @Test
  fun manifest_declaresZeroProtectedSpecialPermissionsAndConfiguresCustomizeActivityForRecents() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val pkgInfo = context.packageManager.getPackageInfo(
      context.packageName,
      android.content.pm.PackageManager.GET_PERMISSIONS or android.content.pm.PackageManager.GET_ACTIVITIES,
    )
    val perms = pkgInfo.requestedPermissions?.toSet().orEmpty()
    assertTrue("Unexpected BIND_APPWIDGET permission", "android.permission.BIND_APPWIDGET" !in perms)
    assertTrue("Expected REQUEST_DELETE_PACKAGES normal permission for uninstall flow", "android.permission.REQUEST_DELETE_PACKAGES" in perms)
    assertTrue("Unexpected PACKAGE_USAGE_STATS permission", "android.permission.PACKAGE_USAGE_STATS" !in perms)

    val customizeActivityInfo =
      pkgInfo.activities?.firstOrNull { it.name == CustomizeActivity::class.java.name }
    assertNotNull("CustomizeActivity must be registered in AndroidManifest", customizeActivityInfo)
    assertTrue(
      "CustomizeActivity should use a dedicated taskAffinity so it can appear independently in Recent Apps",
      customizeActivityInfo?.taskAffinity?.endsWith(".customize") == true,
    )
    assertTrue(
      "CustomizeActivity must not be excluded from Recents",
      (customizeActivityInfo?.flags?.and(android.content.pm.ActivityInfo.FLAG_EXCLUDE_FROM_RECENTS) ?: 0) == 0,
    )
  }
}

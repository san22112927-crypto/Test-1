package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CustomizeActivityRobolectricTest {

  @get:Rule val composeRule = createAndroidComposeRule<CustomizeActivity>()

  @Test
  fun customizeActivity_rendersAllStudiosWithLivePreviewsAndBackNavigation() {
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodes(hasTestTag("customize_dashboard_grid")).fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.waitForIdle()

    // Dashboard renders live stage & official links
    composeRule.onNodeWithTag("customize_dashboard_grid").assertIsDisplayed()
    composeRule.onNodeWithTag("customize_live_preview_stage").assertIsDisplayed()

    // 1. UI Surfaces Studio: live preview + Apply / Cancel / Reset controls
    composeRule.onNodeWithTag("customize_dashboard_grid")
      .performScrollToNode(hasTestTag("dashboard_card_UI_SURFACES"))
    composeRule.onNodeWithTag("dashboard_card_UI_SURFACES").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("ui_surface_live_preview").assertIsDisplayed()
    composeRule.onNodeWithTag("ui_surface_apply_btn").assertIsDisplayed()
    composeRule.onNodeWithTag("ui_surface_cancel_btn").assertIsDisplayed()
    composeRule.onNodeWithTag("ui_surface_reset_btn").assertIsDisplayed()
    composeRule.onNodeWithTag("ui_surfaces_grid").assertIsDisplayed()
    composeRule.onNodeWithTag("studio_back_button").performClick()
    composeRule.waitForIdle()

    // 2. Theme Studio: live preview + preserve setup switch + JSON upload
    composeRule.onNodeWithTag("customize_dashboard_grid")
      .performScrollToNode(hasTestTag("dashboard_card_THEME_STUDIO"))
    composeRule.onNodeWithTag("dashboard_card_THEME_STUDIO").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("themes_lazy_list").assertIsDisplayed()
    composeRule.onNodeWithTag("theme_studio_live_preview").assertIsDisplayed()
    composeRule.onNodeWithTag("upload_theme_file_btn").assertIsDisplayed()
    composeRule.onNodeWithTag("studio_back_button").performClick()
    composeRule.waitForIdle()

    // 3. Clock Studio & Typography Studio
    composeRule.onNodeWithTag("customize_dashboard_grid")
      .performScrollToNode(hasTestTag("dashboard_card_CLOCK_STUDIO"))
    composeRule.onNodeWithTag("dashboard_card_CLOCK_STUDIO").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("clock_studio_preview").assertIsDisplayed()
    composeRule.onNodeWithTag("studio_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("customize_dashboard_grid")
      .performScrollToNode(hasTestTag("dashboard_card_TYPOGRAPHY_STUDIO"))
    composeRule.onNodeWithTag("dashboard_card_TYPOGRAPHY_STUDIO").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("typography_specimen_card").assertIsDisplayed()
    composeRule.onNodeWithTag("studio_back_button").performClick()
    composeRule.waitForIdle()

    // 4. Widgets Studio: independent Home & Closet tabs + live preview
    composeRule.onNodeWithTag("customize_dashboard_grid")
      .performScrollToNode(hasTestTag("dashboard_card_WIDGETS"))
    composeRule.onNodeWithTag("dashboard_card_WIDGETS").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("widgets_tab_HOME_SCREEN").assertIsDisplayed()
    composeRule.onNodeWithTag("widgets_tab_WIDGET_CLOSET").assertIsDisplayed()
    composeRule.onNodeWithTag("widgets_area_live_preview").assertIsDisplayed()
    composeRule.onNodeWithTag("widgets_tab_WIDGET_CLOSET").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("widgets_area_live_preview").assertIsDisplayed()
    composeRule.onNodeWithTag("studio_back_button").performClick()
    composeRule.waitForIdle()

    // 5. Widget Grouper (App Folders) Studio: create folder and verify live preview
    composeRule.onNodeWithTag("customize_dashboard_grid")
      .performScrollToNode(hasTestTag("dashboard_card_APP_FOLDERS"))
    composeRule.onNodeWithTag("dashboard_card_APP_FOLDERS").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Create New App Folder").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Create").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodes(hasText("Custom Folder")).fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.waitForIdle()
    val customFolderNodes = composeRule.onAllNodes(hasText("Custom Folder")).fetchSemanticsNodes()
    assertTrue("Expected both card title and live preview to show Custom Folder", customFolderNodes.size >= 2)
    val hasFolderPreview =
      composeRule.onAllNodes(hasTestTag("folder_grouper_preview_1")).fetchSemanticsNodes().isNotEmpty() ||
        composeRule.onAllNodes(hasText("LIVE WIDGET GROUPER PREVIEW")).fetchSemanticsNodes().isNotEmpty()
    assertTrue("Expected Widget Grouper live preview after creating folder", hasFolderPreview)
    composeRule.onNodeWithTag("studio_back_button").performClick()
    composeRule.waitForIdle()

    // 6. Wallpaper Studio, App List, Usage Breaker, and General
    composeRule.onNodeWithTag("customize_dashboard_grid")
      .performScrollToNode(hasTestTag("dashboard_card_WALLPAPER_STUDIO"))
    composeRule.onNodeWithTag("dashboard_card_WALLPAPER_STUDIO").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("System Home").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("Lock Screen").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("Reset Wallpaper").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("studio_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("customize_dashboard_grid")
      .performScrollToNode(hasTestTag("dashboard_card_APP_LIST"))
    composeRule.onNodeWithTag("dashboard_card_APP_LIST").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("app_list_live_preview").assertIsDisplayed()
    composeRule.onNodeWithTag("studio_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("customize_dashboard_grid")
      .performScrollToNode(hasTestTag("dashboard_card_USAGE_BREAKER"))
    composeRule.onNodeWithTag("dashboard_card_USAGE_BREAKER").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("usage_breaker_preview").assertIsDisplayed()
    composeRule.onNodeWithTag("studio_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("customize_dashboard_grid")
      .performScrollToNode(hasTestTag("dashboard_card_GENERAL"))
    composeRule.onNodeWithTag("dashboard_card_GENERAL").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("general_official_website_btn").assertIsDisplayed()
    composeRule.onNodeWithTag("check_updates_btn").assertIsDisplayed()
  }
}

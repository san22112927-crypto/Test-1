package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.ThemePresetDao
import com.example.data.local.ThemePresetEntity
import com.example.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.rapidsDataStore by preferencesDataStore(name = "rapids_launcher_settings")

class SettingsRepository(
  private val context: Context,
  private val themePresetDao: ThemePresetDao,
) {
  private object Keys {
    val ACTIVE_THEME_ID = stringPreferencesKey("active_theme_id")
    val UI_SURFACE = stringPreferencesKey("ui_surface")

    // Clock
    val CLOCK_STYLE = stringPreferencesKey("clock_style")
    val CLOCK_ORIENTATION = stringPreferencesKey("clock_orientation")
    val CLOCK_FONT = stringPreferencesKey("clock_font")
    val CLOCK_SIZE_SP = floatPreferencesKey("clock_size_sp")
    val CLOCK_WEIGHT = intPreferencesKey("clock_weight")
    val CLOCK_LETTER_SPACING = floatPreferencesKey("clock_letter_spacing")
    val CLOCK_ALIGNMENT = stringPreferencesKey("clock_alignment")
    val CLOCK_X = floatPreferencesKey("clock_x")
    val CLOCK_Y = floatPreferencesKey("clock_y")
    val CLOCK_COLOR = longPreferencesKey("clock_color")
    val CLOCK_ACCENT_COLOR = longPreferencesKey("clock_accent_color")
    val CLOCK_ALPHA = floatPreferencesKey("clock_alpha")
    val CLOCK_SHADOW = booleanPreferencesKey("clock_shadow")
    val CLOCK_DEPTH = booleanPreferencesKey("clock_depth")
    val CLOCK_DEPTH_SPLIT = floatPreferencesKey("clock_depth_split")
    val CLOCK_SHOW_DATE = booleanPreferencesKey("clock_show_date")
    val CLOCK_24H = booleanPreferencesKey("clock_24h")
    val CLOCK_SECONDS = booleanPreferencesKey("clock_seconds")

    // App list
    val LIST_ICON_STYLE = stringPreferencesKey("list_icon_style")
    val LIST_ICON_SIZE = floatPreferencesKey("list_icon_size")
    val LIST_ICON_RADIUS = floatPreferencesKey("list_icon_radius")
    val LIST_TEXT_SIZE = floatPreferencesKey("list_text_size")
    val LIST_FONT = stringPreferencesKey("list_font")
    val LIST_FONT_WEIGHT = intPreferencesKey("list_font_weight")
    val LIST_LETTER_SPACING = floatPreferencesKey("list_letter_spacing")
    val LIST_TEXT_ALPHA = floatPreferencesKey("list_text_alpha")
    val LIST_ROW_HEIGHT = floatPreferencesKey("list_row_height")
    val LIST_SPACING = floatPreferencesKey("list_spacing")
    val LIST_GRID_COLUMNS = intPreferencesKey("list_grid_columns")
    val LIST_SECTION_HEADERS = booleanPreferencesKey("list_section_headers")
    val LIST_ALIGNMENT = stringPreferencesKey("list_alignment")
    val LIST_ROW_ORIENTATION = stringPreferencesKey("list_row_orientation")
    val LIST_ORDER = stringPreferencesKey("list_order")
    val LIST_GLOBAL_ICON_PACK = stringPreferencesKey("list_global_icon_pack")
    val LIST_BG_ALPHA = floatPreferencesKey("list_bg_alpha")
    val LIST_BG_COLOR = longPreferencesKey("list_bg_color")
    val LIST_TEXT_COLOR = longPreferencesKey("list_text_color")
    val LIST_ANIMATION = stringPreferencesKey("list_animation")

    // Alphabet Nav
    val ALPHA_ENABLED = booleanPreferencesKey("alpha_enabled")
    val ALPHA_LAYOUT = stringPreferencesKey("alpha_layout")
    val ALPHA_POS = stringPreferencesKey("alpha_pos")
    val ALPHA_SIZE = floatPreferencesKey("alpha_size")
    val ALPHA_FONT_WEIGHT = intPreferencesKey("alpha_font_weight")
    val ALPHA_SPACING = floatPreferencesKey("alpha_spacing")
    val ALPHA_FONT = stringPreferencesKey("alpha_font")
    val ALPHA_COLOR = longPreferencesKey("alpha_color")
    val ALPHA_ACTIVE_COLOR = longPreferencesKey("alpha_active_color")
    val ALPHA_OPACITY = floatPreferencesKey("alpha_opacity")
    val ALPHA_BG_COLOR = longPreferencesKey("alpha_bg_color")
    val ALPHA_BG_ALPHA = floatPreferencesKey("alpha_bg_alpha")
    val ALPHA_SHAPE = stringPreferencesKey("alpha_shape")
    val ALPHA_SHADOW = booleanPreferencesKey("alpha_shadow")
    val ALPHA_DEPTH = floatPreferencesKey("alpha_depth")
    val ALPHA_GLOW = booleanPreferencesKey("alpha_glow")
    val ALPHA_ANIMATE = booleanPreferencesKey("alpha_animate")

    // Floating Button & Quick Access Panel
    val FB_ENABLED = booleanPreferencesKey("fb_enabled")
    val FB_X = floatPreferencesKey("fb_x")
    val FB_Y = floatPreferencesKey("fb_y")
    val FB_SIZE = floatPreferencesKey("fb_size")
    val FB_SHAPE = stringPreferencesKey("fb_shape")
    val FB_COLOR = longPreferencesKey("fb_color")
    val FB_ICON_COLOR = longPreferencesKey("fb_icon_color")
    val FB_ALPHA = floatPreferencesKey("fb_alpha")
    val FB_PANEL_ALPHA = floatPreferencesKey("fb_panel_alpha")
    val FB_SHADOW = booleanPreferencesKey("fb_shadow")
    val FB_EFFECT = stringPreferencesKey("fb_effect")
    val FB_ANIMATE = booleanPreferencesKey("fb_animate")
    val FB_BINDINGS_JSON = stringPreferencesKey("fb_bindings_json")
    val FB_QUICK_SHORTCUTS_JSON = stringPreferencesKey("fb_quick_shortcuts_json")
    val FB_CUSTOM_IMAGE_PATH = stringPreferencesKey("fb_custom_image_path")

    // Wallpaper
    val WALL_SOURCE = stringPreferencesKey("wall_source")
    val WALL_BUNDLED_ID = stringPreferencesKey("wall_bundled_id")
    val WALL_LIVE_PRESET_ID = stringPreferencesKey("wall_live_preset_id")
    val WALL_CUSTOM_URI = stringPreferencesKey("wall_custom_uri")
    val WALL_DIM = floatPreferencesKey("wall_dim")
    val WALL_EFFECT = stringPreferencesKey("wall_effect")
    val WALL_EFFECT_SPEED = floatPreferencesKey("wall_effect_speed")
    val WALL_EFFECT_INTENSITY = floatPreferencesKey("wall_effect_intensity")
    val WALL_EFFECT_VISIBILITY = floatPreferencesKey("wall_effect_visibility")
    val WALL_BATTERY_SAVER = booleanPreferencesKey("wall_battery_saver")

    // Music
    val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
    val MUSIC_ALWAYS_SHOW = booleanPreferencesKey("music_always_show")
    val MUSIC_MODE = stringPreferencesKey("music_mode")
    val MUSIC_X = floatPreferencesKey("music_x")
    val MUSIC_Y = floatPreferencesKey("music_y")
    val MUSIC_WIDTH = floatPreferencesKey("music_width")
    val MUSIC_SHAPE = stringPreferencesKey("music_shape")
    val MUSIC_BG_COLOR = longPreferencesKey("music_bg_color")
    val MUSIC_BG_ALPHA = floatPreferencesKey("music_bg_alpha")
    val MUSIC_ACCENT = longPreferencesKey("music_accent")
    val MUSIC_TEXT_COLOR = longPreferencesKey("music_text_color")
    val MUSIC_FONT = stringPreferencesKey("music_font")
    val MUSIC_EFFECT = stringPreferencesKey("music_effect")

    // Widget Dashboard
    val WD_GRID_MODE = booleanPreferencesKey("wd_grid_mode")
    val WD_COLUMNS = intPreferencesKey("wd_columns")
    val WD_SPACING = floatPreferencesKey("wd_spacing")
    val WD_RADIUS = floatPreferencesKey("wd_radius")
    val WD_ALPHA = floatPreferencesKey("wd_alpha")
    val WD_BORDERS = booleanPreferencesKey("wd_borders")
    val WD_PAGE_INDICATOR = booleanPreferencesKey("wd_page_indicator")

    // Secret gesture
    val SG_ENABLED = booleanPreferencesKey("sg_enabled")
    val SG_AREA_X = floatPreferencesKey("sg_area_x")
    val SG_AREA_Y = floatPreferencesKey("sg_area_y")
    val SG_AREA_W = floatPreferencesKey("sg_area_w")
    val SG_AREA_H = floatPreferencesKey("sg_area_h")
    val SG_TYPE = stringPreferencesKey("sg_type")
    val SG_ACTION = stringPreferencesKey("sg_action")
    val SG_HAPTIC = booleanPreferencesKey("sg_haptic")
    val SG_TRAIL = booleanPreferencesKey("sg_trail")
    val SG_COLLECTION = stringSetPreferencesKey("sg_collection")
    val SG_RECORDED = booleanPreferencesKey("sg_recorded")
    val SG_PIN_SET = booleanPreferencesKey("sg_pin_set")

    // Notifications
    val NOTIF_ENABLED = booleanPreferencesKey("notif_enabled")
    val NOTIF_PRIVACY = stringPreferencesKey("notif_privacy")
    val NOTIF_MORE_ACTION = stringPreferencesKey("notif_more_action")
    val NOTIF_INLINE_REPLY = booleanPreferencesKey("notif_inline_reply")

    // App Lock
    val LOCK_ENABLED = booleanPreferencesKey("lock_enabled")
    val LOCK_TIMEOUT_SEC = intPreferencesKey("lock_timeout_sec")
    val LOCK_CREDENTIAL_FALLBACK = booleanPreferencesKey("lock_credential_fallback")

    // Zen Mode
    val ZEN_ACTIVE = booleanPreferencesKey("zen_active")
    val ZEN_ENDS_AT = longPreferencesKey("zen_ends_at")
    val ZEN_DURATION_MIN = intPreferencesKey("zen_duration_min")
    val ZEN_SCHEDULE = booleanPreferencesKey("zen_schedule")
    val ZEN_START_HOUR = intPreferencesKey("zen_start_hour")
    val ZEN_END_HOUR = intPreferencesKey("zen_end_hour")
    val ZEN_EXCEPTIONS = stringSetPreferencesKey("zen_exceptions")

    // Usage Breaker
    val UB_ENABLED = booleanPreferencesKey("ub_enabled")
    val UB_PAUSE_SEC = intPreferencesKey("ub_pause_sec")
    val UB_BREAK_UNTIL = longPreferencesKey("ub_break_until")
    val UB_GOAL_MIN = intPreferencesKey("ub_goal_min")

    // General
    val GEN_ONBOARDED = booleanPreferencesKey("gen_onboarded")
    val GEN_ONBOARDING_AUDIO = booleanPreferencesKey("gen_onboarding_audio")
    val GEN_HOME_BANNER_DISMISSED = booleanPreferencesKey("gen_home_banner_dismissed")
    val GEN_WALLPAPER_TAP = stringPreferencesKey("gen_wallpaper_tap")
    val GEN_HAPTIC = booleanPreferencesKey("gen_haptic")
    val GEN_HIGH_CONTRAST = booleanPreferencesKey("gen_high_contrast")
    val GEN_WELCOME_SOUND = stringPreferencesKey("gen_welcome_sound")
    val BUILTIN_NOTE_TEXT = stringPreferencesKey("builtin_note_text")

    // Fast hidden-apps storage
    val HIDDEN_APP_KEYS = stringSetPreferencesKey("hidden_app_keys")
    val HIDDEN_MIGRATED = booleanPreferencesKey("hidden_apps_migrated_v1")
  }

  val settingsFlow: Flow<LauncherSettings> =
    context.rapidsDataStore.data.map { prefs -> mapPreferences(prefs) }

  val builtInNoteFlow: Flow<String> =
    context.rapidsDataStore.data.map { prefs ->
      prefs[Keys.BUILTIN_NOTE_TEXT] ?: "Tap to edit your home note..."
    }

  val hiddenAppKeysFlow: Flow<Set<String>> =
    context.rapidsDataStore.data.map { prefs ->
      prefs[Keys.HIDDEN_APP_KEYS] ?: emptySet()
    }

  val isHiddenMigratedFlow: Flow<Boolean> =
    context.rapidsDataStore.data.map { prefs ->
      prefs[Keys.HIDDEN_MIGRATED] ?: false
    }

  suspend fun setAppHidden(appKey: String, hidden: Boolean) {
    context.rapidsDataStore.edit { prefs ->
      val current = prefs[Keys.HIDDEN_APP_KEYS]?.toMutableSet() ?: mutableSetOf()
      if (hidden) current.add(appKey) else current.remove(appKey)
      prefs[Keys.HIDDEN_APP_KEYS] = current
    }
  }

  suspend fun migrateHiddenAppKeys(keys: Set<String>) {
    context.rapidsDataStore.edit { prefs ->
      val existing = prefs[Keys.HIDDEN_APP_KEYS] ?: emptySet()
      prefs[Keys.HIDDEN_APP_KEYS] = existing + keys
      prefs[Keys.HIDDEN_MIGRATED] = true
    }
  }

  suspend fun removeHiddenKeysForPackage(packageName: String) {
    context.rapidsDataStore.edit { prefs ->
      val current = prefs[Keys.HIDDEN_APP_KEYS] ?: return@edit
      val filtered = current.filterNot { it.startsWith("$packageName/") }.toSet()
      if (filtered.size != current.size) {
        prefs[Keys.HIDDEN_APP_KEYS] = filtered
      }
    }
  }

  val themesFlow: Flow<List<ModularTheme>> =
    themePresetDao.observeAll().map { stored ->
      val builtIns = ThemeJsonCodec.builtInThemes()
      val custom = stored.mapNotNull { entity ->
        if (entity.isBuiltIn) null
        else ThemeJsonCodec.decode(entity.serializedJson, entity.id)?.copy(
          id = entity.id,
          name = entity.name,
          description = entity.description,
          isBuiltIn = false,
        )
      }
      builtIns + custom
    }

  suspend fun updateUiSurface(surface: LauncherUiSurface) {
    context.rapidsDataStore.edit { prefs ->
      prefs[Keys.UI_SURFACE] = surface.name
    }
  }

  suspend fun updateClock(transform: (ClockSettings) -> ClockSettings) {
    context.rapidsDataStore.edit { prefs ->
      val updated = transform(mapClock(prefs))
      writeClock(prefs, updated)
    }
  }

  suspend fun updateAppList(transform: (AppListSettings) -> AppListSettings) {
    context.rapidsDataStore.edit { prefs ->
      val updated = transform(mapAppList(prefs))
      writeAppList(prefs, updated)
    }
  }

  suspend fun updateAlphabetNav(transform: (AlphabetNavSettings) -> AlphabetNavSettings) {
    context.rapidsDataStore.edit { prefs ->
      val updated = transform(mapAlphabetNav(prefs))
      writeAlphabetNav(prefs, updated)
    }
  }

  suspend fun updateFloatingButton(transform: (FloatingButtonSettings) -> FloatingButtonSettings) {
    context.rapidsDataStore.edit { prefs ->
      val updated = transform(mapFloatingButton(prefs))
      writeFloatingButton(prefs, updated)
    }
  }

  suspend fun updateWallpaper(transform: (WallpaperSettings) -> WallpaperSettings) {
    context.rapidsDataStore.edit { prefs ->
      val updated = transform(mapWallpaper(prefs))
      writeWallpaper(prefs, updated)
    }
  }

  suspend fun updateMusicPlayer(transform: (MusicPlayerSettings) -> MusicPlayerSettings) {
    context.rapidsDataStore.edit { prefs ->
      val updated = transform(mapMusicPlayer(prefs))
      writeMusicPlayer(prefs, updated)
    }
  }

  suspend fun updateWidgetDashboard(transform: (WidgetDashboardSettings) -> WidgetDashboardSettings) {
    context.rapidsDataStore.edit { prefs ->
      val updated = transform(mapWidgetDashboard(prefs))
      writeWidgetDashboard(prefs, updated)
    }
  }

  suspend fun updateSecretGesture(transform: (SecretGestureSettings) -> SecretGestureSettings) {
    context.rapidsDataStore.edit { prefs ->
      val updated = transform(mapSecretGesture(prefs))
      prefs[Keys.SG_ENABLED] = updated.enabled
      prefs[Keys.SG_AREA_X] = updated.areaX
      prefs[Keys.SG_AREA_Y] = updated.areaY
      prefs[Keys.SG_AREA_W] = updated.areaWidth
      prefs[Keys.SG_AREA_H] = updated.areaHeight
      prefs[Keys.SG_TYPE] = updated.gestureType.name
      prefs[Keys.SG_ACTION] = updated.action.name
      prefs[Keys.SG_HAPTIC] = updated.hapticFeedback
      prefs[Keys.SG_TRAIL] = updated.visualTrailFeedback
      prefs[Keys.SG_COLLECTION] = updated.targetCollectionPackages
      prefs[Keys.SG_RECORDED] = updated.hasRecordedGesture
      prefs[Keys.SG_PIN_SET] = updated.hasRecoveryPin
    }
  }

  suspend fun updateNotifications(transform: (NotificationSettings) -> NotificationSettings) {
    context.rapidsDataStore.edit { prefs ->
      val updated = transform(mapNotifications(prefs))
      prefs[Keys.NOTIF_ENABLED] = updated.showSummariesInAppList
      prefs[Keys.NOTIF_PRIVACY] = updated.defaultPrivacy.name
      prefs[Keys.NOTIF_MORE_ACTION] = updated.moreAction.name
      prefs[Keys.NOTIF_INLINE_REPLY] = updated.inlineReplyEnabled
    }
  }

  suspend fun updateAppLock(transform: (AppLockSettings) -> AppLockSettings) {
    context.rapidsDataStore.edit { prefs ->
      val updated = transform(mapAppLock(prefs))
      prefs[Keys.LOCK_ENABLED] = updated.enabled
      prefs[Keys.LOCK_TIMEOUT_SEC] = updated.graceTimeoutSeconds
      prefs[Keys.LOCK_CREDENTIAL_FALLBACK] = updated.allowDeviceCredentialFallback
    }
  }

  suspend fun updateZenMode(transform: (ZenModeSettings) -> ZenModeSettings) {
    context.rapidsDataStore.edit { prefs ->
      val updated = transform(mapZenMode(prefs))
      prefs[Keys.ZEN_ACTIVE] = updated.active
      prefs[Keys.ZEN_ENDS_AT] = updated.endsAtEpochMillis
      prefs[Keys.ZEN_DURATION_MIN] = updated.defaultDurationMinutes
      prefs[Keys.ZEN_SCHEDULE] = updated.scheduleEnabled
      prefs[Keys.ZEN_START_HOUR] = updated.scheduleStartHour
      prefs[Keys.ZEN_END_HOUR] = updated.scheduleEndHour
      prefs[Keys.ZEN_EXCEPTIONS] = updated.exceptionPackages
    }
  }

  suspend fun updateUsageBreaker(transform: (UsageBreakerSettings) -> UsageBreakerSettings) {
    context.rapidsDataStore.edit { prefs ->
      val updated = transform(mapUsageBreaker(prefs))
      prefs[Keys.UB_ENABLED] = updated.enabled
      prefs[Keys.UB_PAUSE_SEC] = updated.pauseDelaySeconds.coerceIn(2, 20)
      prefs[Keys.UB_BREAK_UNTIL] = updated.globalBreakUntilMillis
      prefs[Keys.UB_GOAL_MIN] = updated.dailyScreenGoalMinutes.coerceIn(15, 720)
    }
  }

  suspend fun updateGeneral(transform: (GeneralSettings) -> GeneralSettings) {
    context.rapidsDataStore.edit { prefs ->
      val updated = transform(mapGeneral(prefs))
      prefs[Keys.GEN_ONBOARDED] = updated.onboardingCompleted
      prefs[Keys.GEN_ONBOARDING_AUDIO] = updated.onboardingAudioEnabled
      prefs[Keys.GEN_HOME_BANNER_DISMISSED] = updated.defaultHomePromptDismissed
      prefs[Keys.GEN_WALLPAPER_TAP] = updated.wallpaperTapAction.name
      prefs[Keys.GEN_HAPTIC] = updated.hapticFeedback
      prefs[Keys.GEN_HIGH_CONTRAST] = updated.highContrastMode
      prefs[Keys.GEN_WELCOME_SOUND] = updated.welcomeSound.name
    }
  }

  suspend fun updateBuiltInNote(text: String) {
    context.rapidsDataStore.edit { prefs -> prefs[Keys.BUILTIN_NOTE_TEXT] = text }
  }

  /**
   * Applies theme palette and optional surface shell WITHOUT wiping user-customized clock style/position/font,
   * drawer layout/order/icons, wallpaper selection, or placed widgets.
   */
  suspend fun applyThemePaletteAndSurface(theme: ModularTheme, applySurfaceShell: Boolean = true) {
    context.rapidsDataStore.edit { prefs ->
      val prevSurface = enumOrDefault(prefs[Keys.UI_SURFACE], LauncherUiSurface.WALLPAPER_MINIMAL)
      prefs[Keys.ACTIVE_THEME_ID] = theme.id
      if (applySurfaceShell) {
        prefs[Keys.UI_SURFACE] = theme.uiSurface.name
      }

      // Apply accent palette non-destructively
      prefs[Keys.CLOCK_ACCENT_COLOR] = theme.accentColorArgb
      prefs[Keys.ALPHA_ACTIVE_COLOR] = theme.accentColorArgb
      prefs[Keys.FB_COLOR] = theme.floatingButton.colorArgb
      prefs[Keys.FB_ICON_COLOR] = theme.floatingButton.iconColorArgb
      prefs[Keys.MUSIC_ACCENT] = theme.musicPlayer.accentColorArgb

      // Keep foreground readability intact if switching between light and dark surface families
      if (applySurfaceShell && prevSurface.isLightSurface != theme.uiSurface.isLightSurface) {
        prefs[Keys.CLOCK_COLOR] = theme.clock.colorArgb
        prefs[Keys.LIST_TEXT_COLOR] = theme.appList.textColorArgb
        prefs[Keys.ALPHA_COLOR] = theme.alphabetNav.colorArgb
        prefs[Keys.LIST_BG_COLOR] = theme.appList.backgroundColorArgb
        prefs[Keys.LIST_BG_ALPHA] = theme.appList.backgroundAlpha
      }
    }
  }

  suspend fun applyTheme(theme: ModularTheme, modules: Set<ThemeModuleType> = ThemeModuleType.entries.toSet()) {
    context.rapidsDataStore.edit { prefs ->
      if (modules.size == ThemeModuleType.entries.size) {
        prefs[Keys.ACTIVE_THEME_ID] = theme.id
      } else {
        prefs[Keys.ACTIVE_THEME_ID] = "custom_mix"
      }
      if (ThemeModuleType.UI_SURFACE in modules) {
        prefs[Keys.UI_SURFACE] = theme.uiSurface.name
      }
      if (ThemeModuleType.CLOCK in modules) {
        val current = mapClock(prefs)
        writeClock(
          prefs,
          theme.clock.copy(
            xFraction = current.xFraction,
            yFraction = current.yFraction,
            use24Hour = current.use24Hour,
          ),
        )
      }
      if (ThemeModuleType.FONT in modules) {
        prefs[Keys.CLOCK_FONT] = theme.clock.font.name
        prefs[Keys.LIST_FONT] = theme.appList.font.name
        prefs[Keys.ALPHA_FONT] = theme.alphabetNav.font.name
        prefs[Keys.MUSIC_FONT] = theme.musicPlayer.font.name
      }
      if (ThemeModuleType.ICONS in modules) {
        val currentList = mapAppList(prefs)
        writeAppList(
          prefs,
          theme.appList.copy(
            gridColumns = 1,
            showSectionHeaders = currentList.showSectionHeaders,
            rowOrientation = currentList.rowOrientation,
            listOrder = currentList.listOrder,
            globalIconPackPackage = currentList.globalIconPackPackage,
          ),
        )
      }
      if (ThemeModuleType.WIDGET_GRID in modules) {
        writeWidgetDashboard(prefs, theme.widgetDashboard)
      }
      if (ThemeModuleType.ALPHABET in modules) {
        writeAlphabetNav(prefs, theme.alphabetNav)
      }
      if (ThemeModuleType.WALLPAPER_EFFECTS in modules) {
        val currentWall = mapWallpaper(prefs)
        writeWallpaper(
          prefs,
          theme.wallpaper.copy(
            customUri = currentWall.customUri,
            batterySaverMode = currentWall.batterySaverMode,
          ),
        )
      }
      if (ThemeModuleType.FLOATING_BUTTON in modules) {
        val currentFb = mapFloatingButton(prefs)
        writeFloatingButton(
          prefs,
          currentFb.copy(
            sizeDp = theme.floatingButton.sizeDp,
            shape = theme.floatingButton.shape,
            colorArgb = theme.floatingButton.colorArgb,
            iconColorArgb = theme.floatingButton.iconColorArgb,
            alpha = theme.floatingButton.alpha,
            shadowEnabled = theme.floatingButton.shadowEnabled,
            effect = theme.floatingButton.effect,
            animateInteractions = theme.floatingButton.animateInteractions,
          ),
        )
      }
      if (ThemeModuleType.MUSIC_PLAYER in modules) {
        val currentMusic = mapMusicPlayer(prefs)
        writeMusicPlayer(
          prefs,
          currentMusic.copy(
            shape = theme.musicPlayer.shape,
            backgroundColorArgb = theme.musicPlayer.backgroundColorArgb,
            backgroundAlpha = theme.musicPlayer.backgroundAlpha,
            accentColorArgb = theme.musicPlayer.accentColorArgb,
            textColorArgb = theme.musicPlayer.textColorArgb,
            font = theme.musicPlayer.font,
            effect = theme.musicPlayer.effect,
          ),
        )
      }
    }
  }

  suspend fun applyComponentMix(mix: Map<ThemeModuleType, ModularTheme>) {
    mix.forEach { (module, theme) ->
      applyTheme(theme, setOf(module))
    }
  }

  suspend fun saveCurrentAsCustomTheme(
    name: String,
    description: String,
    existingId: String? = null,
    currentSettings: LauncherSettings,
  ): ModularTheme {
    val id = existingId ?: "custom_${System.currentTimeMillis()}"
    val theme =
      ModularTheme(
        id = id,
        name = name.trim().ifBlank { "Custom Mix" },
        description = description.trim().ifBlank { "Modular RapidsLauncher theme" },
        isBuiltIn = false,
        accentColorArgb = currentSettings.floatingButton.colorArgb,
        uiSurface = currentSettings.uiSurface,
        clock = currentSettings.clock,
        appList = currentSettings.appList,
        widgetDashboard = currentSettings.widgetDashboard,
        alphabetNav = currentSettings.alphabetNav,
        wallpaper = currentSettings.wallpaper,
        floatingButton = currentSettings.floatingButton,
        musicPlayer = currentSettings.musicPlayer,
      )
    themePresetDao.upsert(
      ThemePresetEntity(
        id = theme.id,
        name = theme.name,
        description = theme.description,
        isBuiltIn = false,
        serializedJson = ThemeJsonCodec.encode(theme),
      )
    )
    return theme
  }

  suspend fun duplicateTheme(source: ModularTheme): ModularTheme {
    val copyId = "custom_${System.currentTimeMillis()}"
    val copy = source.copy(
      id = copyId,
      name = "${source.name} Copy",
      isBuiltIn = false,
    )
    themePresetDao.upsert(
      ThemePresetEntity(
        id = copy.id,
        name = copy.name,
        description = copy.description,
        isBuiltIn = false,
        serializedJson = ThemeJsonCodec.encode(copy),
      )
    )
    return copy
  }

  suspend fun deleteCustomTheme(id: String) {
    themePresetDao.deleteCustomTheme(id)
  }

  suspend fun importThemeJson(json: String): ModularTheme? {
    val decoded = ThemeJsonCodec.decode(json) ?: return null
    val uniqueId = "imported_${System.currentTimeMillis()}"
    val finalTheme = decoded.copy(id = uniqueId, isBuiltIn = false)
    themePresetDao.upsert(
      ThemePresetEntity(
        id = finalTheme.id,
        name = finalTheme.name,
        description = finalTheme.description,
        isBuiltIn = false,
        serializedJson = ThemeJsonCodec.encode(finalTheme),
      )
    )
    return finalTheme
  }

  suspend fun resetVisualSettings() {
    val defaults = LauncherSettings()
    context.rapidsDataStore.edit { prefs ->
      prefs[Keys.ACTIVE_THEME_ID] = defaults.activeThemeId
      prefs[Keys.UI_SURFACE] = defaults.uiSurface.name
      writeClock(prefs, defaults.clock)
      writeAppList(prefs, defaults.appList)
      writeAlphabetNav(prefs, defaults.alphabetNav)
      writeFloatingButton(prefs, defaults.floatingButton)
      writeWallpaper(prefs, defaults.wallpaper)
      writeMusicPlayer(prefs, defaults.musicPlayer)
      writeWidgetDashboard(prefs, defaults.widgetDashboard)
    }
  }

  private fun writeClock(prefs: androidx.datastore.preferences.core.MutablePreferences, c: ClockSettings) {
    prefs[Keys.CLOCK_STYLE] = c.style.name
    prefs[Keys.CLOCK_ORIENTATION] = c.orientation.name
    prefs[Keys.CLOCK_FONT] = c.font.name
    prefs[Keys.CLOCK_SIZE_SP] = c.sizeSp
    prefs[Keys.CLOCK_WEIGHT] = c.fontWeight
    prefs[Keys.CLOCK_LETTER_SPACING] = c.letterSpacingSp
    prefs[Keys.CLOCK_ALIGNMENT] = c.alignment.name
    prefs[Keys.CLOCK_X] = c.xFraction
    prefs[Keys.CLOCK_Y] = c.yFraction
    prefs[Keys.CLOCK_COLOR] = c.colorArgb
    prefs[Keys.CLOCK_ACCENT_COLOR] = c.accentColorArgb
    prefs[Keys.CLOCK_ALPHA] = c.alpha
    prefs[Keys.CLOCK_SHADOW] = c.shadowEnabled
    prefs[Keys.CLOCK_DEPTH] = c.depthLayerEnabled
    prefs[Keys.CLOCK_DEPTH_SPLIT] = c.depthSplitRatio
    prefs[Keys.CLOCK_SHOW_DATE] = c.showDate
    prefs[Keys.CLOCK_24H] = c.use24Hour
    prefs[Keys.CLOCK_SECONDS] = c.animateSeconds
  }

  private fun writeAppList(prefs: androidx.datastore.preferences.core.MutablePreferences, a: AppListSettings) {
    prefs[Keys.LIST_ICON_STYLE] = a.iconStyle.name
    prefs[Keys.LIST_ICON_SIZE] = a.iconSizeDp
    prefs[Keys.LIST_ICON_RADIUS] = a.iconCornerRadiusDp
    prefs[Keys.LIST_TEXT_SIZE] = a.textSizeSp
    prefs[Keys.LIST_FONT] = a.font.name
    prefs[Keys.LIST_FONT_WEIGHT] = a.fontWeight
    prefs[Keys.LIST_LETTER_SPACING] = a.letterSpacingSp
    prefs[Keys.LIST_TEXT_ALPHA] = a.textAlpha
    prefs[Keys.LIST_ROW_HEIGHT] = a.rowHeightDp
    prefs[Keys.LIST_SPACING] = a.spacingDp
    prefs[Keys.LIST_GRID_COLUMNS] = 1
    prefs[Keys.LIST_SECTION_HEADERS] = a.showSectionHeaders
    prefs[Keys.LIST_ALIGNMENT] = a.alignment.name
    prefs[Keys.LIST_ROW_ORIENTATION] = a.rowOrientation.name
    prefs[Keys.LIST_ORDER] = a.listOrder.name
    if (a.globalIconPackPackage.isNullOrBlank()) {
      prefs.remove(Keys.LIST_GLOBAL_ICON_PACK)
    } else {
      prefs[Keys.LIST_GLOBAL_ICON_PACK] = a.globalIconPackPackage
    }
    prefs[Keys.LIST_BG_ALPHA] = a.backgroundAlpha
    prefs[Keys.LIST_BG_COLOR] = a.backgroundColorArgb
    prefs[Keys.LIST_TEXT_COLOR] = a.textColorArgb
    prefs[Keys.LIST_ANIMATION] = a.animation.name
  }

  private fun writeAlphabetNav(prefs: androidx.datastore.preferences.core.MutablePreferences, al: AlphabetNavSettings) {
    prefs[Keys.ALPHA_ENABLED] = al.enabled
    prefs[Keys.ALPHA_LAYOUT] = al.layout.name
    prefs[Keys.ALPHA_POS] = al.position.name
    prefs[Keys.ALPHA_SIZE] = al.letterSizeSp
    prefs[Keys.ALPHA_FONT_WEIGHT] = al.fontWeight
    prefs[Keys.ALPHA_SPACING] = al.spacingDp
    prefs[Keys.ALPHA_FONT] = al.font.name
    prefs[Keys.ALPHA_COLOR] = al.colorArgb
    prefs[Keys.ALPHA_ACTIVE_COLOR] = al.activeColorArgb
    prefs[Keys.ALPHA_OPACITY] = al.opacity
    prefs[Keys.ALPHA_BG_COLOR] = al.backgroundColorArgb
    prefs[Keys.ALPHA_BG_ALPHA] = al.backgroundAlpha
    prefs[Keys.ALPHA_SHAPE] = al.shape.name
    prefs[Keys.ALPHA_SHADOW] = al.shadowEnabled
    prefs[Keys.ALPHA_DEPTH] = al.depthElevationDp
    prefs[Keys.ALPHA_GLOW] = al.glowEnabled
    prefs[Keys.ALPHA_ANIMATE] = al.animateSelection
  }

  private fun writeFloatingButton(prefs: androidx.datastore.preferences.core.MutablePreferences, fb: FloatingButtonSettings) {
    prefs[Keys.FB_ENABLED] = fb.enabled
    prefs[Keys.FB_X] = fb.xFraction
    prefs[Keys.FB_Y] = fb.yFraction
    prefs[Keys.FB_SIZE] = fb.sizeDp
    prefs[Keys.FB_SHAPE] = fb.shape.name
    prefs[Keys.FB_COLOR] = fb.colorArgb
    prefs[Keys.FB_ICON_COLOR] = fb.iconColorArgb
    prefs[Keys.FB_ALPHA] = fb.alpha
    prefs[Keys.FB_PANEL_ALPHA] = fb.panelAlpha
    prefs[Keys.FB_SHADOW] = fb.shadowEnabled
    prefs[Keys.FB_EFFECT] = fb.effect.name
    prefs[Keys.FB_ANIMATE] = fb.animateInteractions
    prefs[Keys.FB_BINDINGS_JSON] = encodeBindings(fb.bindings)
    prefs[Keys.FB_QUICK_SHORTCUTS_JSON] = encodeQuickShortcuts(fb.quickShortcuts)
    if (fb.customImagePath.isNullOrBlank()) {
      prefs.remove(Keys.FB_CUSTOM_IMAGE_PATH)
    } else {
      prefs[Keys.FB_CUSTOM_IMAGE_PATH] = fb.customImagePath
    }
  }

  private fun writeWallpaper(prefs: androidx.datastore.preferences.core.MutablePreferences, w: WallpaperSettings) {
    prefs[Keys.WALL_SOURCE] = w.source.name
    prefs[Keys.WALL_BUNDLED_ID] = w.bundledId
    prefs[Keys.WALL_LIVE_PRESET_ID] = w.livePresetId
    if (w.customUri != null) {
      prefs[Keys.WALL_CUSTOM_URI] = w.customUri
    } else {
      prefs.remove(Keys.WALL_CUSTOM_URI)
    }
    prefs[Keys.WALL_DIM] = w.dimAlpha
    prefs[Keys.WALL_EFFECT] = w.effect.name
    prefs[Keys.WALL_EFFECT_SPEED] = w.effectSpeed
    prefs[Keys.WALL_EFFECT_INTENSITY] = w.effectIntensity
    prefs[Keys.WALL_EFFECT_VISIBILITY] = w.effectVisibility
    prefs[Keys.WALL_BATTERY_SAVER] = w.batterySaverMode
  }

  private fun writeMusicPlayer(prefs: androidx.datastore.preferences.core.MutablePreferences, m: MusicPlayerSettings) {
    prefs[Keys.MUSIC_ENABLED] = m.enabled
    prefs[Keys.MUSIC_ALWAYS_SHOW] = m.alwaysShowWhenIdle
    prefs[Keys.MUSIC_MODE] = m.mode.name
    prefs[Keys.MUSIC_X] = m.xFraction
    prefs[Keys.MUSIC_Y] = m.yFraction
    prefs[Keys.MUSIC_WIDTH] = m.widthFraction
    prefs[Keys.MUSIC_SHAPE] = m.shape.name
    prefs[Keys.MUSIC_BG_COLOR] = m.backgroundColorArgb
    prefs[Keys.MUSIC_BG_ALPHA] = m.backgroundAlpha
    prefs[Keys.MUSIC_ACCENT] = m.accentColorArgb
    prefs[Keys.MUSIC_TEXT_COLOR] = m.textColorArgb
    prefs[Keys.MUSIC_FONT] = m.font.name
    prefs[Keys.MUSIC_EFFECT] = m.effect.name
  }

  private fun writeWidgetDashboard(prefs: androidx.datastore.preferences.core.MutablePreferences, w: WidgetDashboardSettings) {
    prefs[Keys.WD_GRID_MODE] = w.gridMode
    prefs[Keys.WD_COLUMNS] = w.columns.coerceIn(1, 3)
    prefs[Keys.WD_SPACING] = w.gridSpacingDp.coerceIn(4f, 28f)
    prefs[Keys.WD_RADIUS] = w.cardCornerRadiusDp.coerceIn(0f, 36f)
    prefs[Keys.WD_ALPHA] = w.cardAlpha.coerceIn(0.2f, 1f)
    prefs[Keys.WD_BORDERS] = w.showCardBorders
    prefs[Keys.WD_PAGE_INDICATOR] = w.showPageIndicator
  }

  private fun mapPreferences(prefs: Preferences): LauncherSettings =
    LauncherSettings(
      activeThemeId = prefs[Keys.ACTIVE_THEME_ID] ?: "theme_rapids_signature",
      uiSurface = enumOrDefault(prefs[Keys.UI_SURFACE], LauncherUiSurface.WALLPAPER_MINIMAL),
      clock = mapClock(prefs),
      appList = mapAppList(prefs),
      alphabetNav = mapAlphabetNav(prefs),
      floatingButton = mapFloatingButton(prefs),
      wallpaper = mapWallpaper(prefs),
      musicPlayer = mapMusicPlayer(prefs),
      widgetDashboard = mapWidgetDashboard(prefs),
      secretGesture = mapSecretGesture(prefs),
      notifications = mapNotifications(prefs),
      appLock = mapAppLock(prefs),
      zenMode = mapZenMode(prefs),
      usageBreaker = mapUsageBreaker(prefs),
      general = mapGeneral(prefs),
    )

  private fun mapClock(prefs: Preferences): ClockSettings =
    ClockSettings(
      style = enumOrDefault(prefs[Keys.CLOCK_STYLE], ClockStyle.SWISS_SPLIT),
      orientation = enumOrDefault(prefs[Keys.CLOCK_ORIENTATION], ClockOrientation.HORIZONTAL),
      font = enumOrDefault(prefs[Keys.CLOCK_FONT], LauncherFont.INTER),
      sizeSp = prefs[Keys.CLOCK_SIZE_SP] ?: 32f,
      fontWeight = prefs[Keys.CLOCK_WEIGHT] ?: 600,
      letterSpacingSp = prefs[Keys.CLOCK_LETTER_SPACING] ?: 0f,
      alignment = enumOrDefault(prefs[Keys.CLOCK_ALIGNMENT], ListAlignment.START),
      xFraction = prefs[Keys.CLOCK_X] ?: 0.06f,
      yFraction = prefs[Keys.CLOCK_Y] ?: 0.06f,
      colorArgb = prefs[Keys.CLOCK_COLOR] ?: 0xFFF5F5F7,
      accentColorArgb = prefs[Keys.CLOCK_ACCENT_COLOR] ?: 0xFF60A5FA,
      alpha = prefs[Keys.CLOCK_ALPHA] ?: 0.96f,
      shadowEnabled = prefs[Keys.CLOCK_SHADOW] ?: true,
      depthLayerEnabled = prefs[Keys.CLOCK_DEPTH] ?: false,
      depthSplitRatio = prefs[Keys.CLOCK_DEPTH_SPLIT] ?: 0.42f,
      showDate = prefs[Keys.CLOCK_SHOW_DATE] ?: true,
      use24Hour = prefs[Keys.CLOCK_24H] ?: false,
      animateSeconds = prefs[Keys.CLOCK_SECONDS] ?: false,
    )

  private fun mapAppList(prefs: Preferences): AppListSettings =
    AppListSettings(
      iconStyle = enumOrDefault(prefs[Keys.LIST_ICON_STYLE], AppIconStyle.SYSTEM),
      iconSizeDp = prefs[Keys.LIST_ICON_SIZE] ?: 38f,
      iconCornerRadiusDp = prefs[Keys.LIST_ICON_RADIUS] ?: 11f,
      textSizeSp = prefs[Keys.LIST_TEXT_SIZE] ?: 18f,
      font = enumOrDefault(prefs[Keys.LIST_FONT], LauncherFont.INTER),
      fontWeight = prefs[Keys.LIST_FONT_WEIGHT] ?: 500,
      letterSpacingSp = prefs[Keys.LIST_LETTER_SPACING] ?: 0f,
      textAlpha = prefs[Keys.LIST_TEXT_ALPHA] ?: 1f,
      rowHeightDp = prefs[Keys.LIST_ROW_HEIGHT] ?: 54f,
      spacingDp = prefs[Keys.LIST_SPACING] ?: 6f,
      gridColumns = 1,
      showSectionHeaders = prefs[Keys.LIST_SECTION_HEADERS] ?: true,
      alignment = enumOrDefault(prefs[Keys.LIST_ALIGNMENT], ListAlignment.START),
      rowOrientation = enumOrDefault(prefs[Keys.LIST_ROW_ORIENTATION], AppRowOrientation.ICON_START),
      listOrder = enumOrDefault(prefs[Keys.LIST_ORDER], AppListOrder.ALPHABETICAL),
      globalIconPackPackage = prefs[Keys.LIST_GLOBAL_ICON_PACK]?.takeIf { it.isNotBlank() },
      backgroundAlpha = prefs[Keys.LIST_BG_ALPHA] ?: 0.22f,
      backgroundColorArgb = prefs[Keys.LIST_BG_COLOR] ?: 0xFF06070B,
      textColorArgb = prefs[Keys.LIST_TEXT_COLOR] ?: 0xFFFAFAFA,
      animation = enumOrDefault(prefs[Keys.LIST_ANIMATION], ListAnimation.FLUID_FADE),
    )

  private fun mapAlphabetNav(prefs: Preferences): AlphabetNavSettings =
    AlphabetNavSettings(
      enabled = prefs[Keys.ALPHA_ENABLED] ?: true,
      layout = enumOrDefault(prefs[Keys.ALPHA_LAYOUT], AlphabetLayout.STRAIGHT_VERTICAL),
      position = enumOrDefault(prefs[Keys.ALPHA_POS], AlphabetPosition.RIGHT),
      letterSizeSp = prefs[Keys.ALPHA_SIZE] ?: 11.5f,
      fontWeight = prefs[Keys.ALPHA_FONT_WEIGHT] ?: 700,
      spacingDp = prefs[Keys.ALPHA_SPACING] ?: 1.5f,
      font = enumOrDefault(prefs[Keys.ALPHA_FONT], LauncherFont.DM_SANS),
      colorArgb = prefs[Keys.ALPHA_COLOR] ?: 0xFFD4D4D8,
      activeColorArgb = prefs[Keys.ALPHA_ACTIVE_COLOR] ?: 0xFFFFFFFF,
      opacity = prefs[Keys.ALPHA_OPACITY] ?: 0.90f,
      backgroundColorArgb = prefs[Keys.ALPHA_BG_COLOR] ?: 0xFF0B0C0E,
      backgroundAlpha = prefs[Keys.ALPHA_BG_ALPHA] ?: 0.0f,
      shape = enumOrDefault(prefs[Keys.ALPHA_SHAPE], ButtonShape.PILL),
      shadowEnabled = prefs[Keys.ALPHA_SHADOW] ?: false,
      depthElevationDp = prefs[Keys.ALPHA_DEPTH] ?: 0f,
      glowEnabled = prefs[Keys.ALPHA_GLOW] ?: false,
      animateSelection = prefs[Keys.ALPHA_ANIMATE] ?: true,
    )

  private fun mapFloatingButton(prefs: Preferences): FloatingButtonSettings =
    FloatingButtonSettings(
      enabled = prefs[Keys.FB_ENABLED] ?: true,
      xFraction = prefs[Keys.FB_X] ?: 0.94f,
      yFraction = prefs[Keys.FB_Y] ?: 0.94f,
      sizeDp = prefs[Keys.FB_SIZE] ?: 56f,
      shape = enumOrDefault(prefs[Keys.FB_SHAPE], ButtonShape.CIRCLE),
      colorArgb = prefs[Keys.FB_COLOR] ?: 0xFFF4F4F5,
      iconColorArgb = prefs[Keys.FB_ICON_COLOR] ?: 0xFF09090B,
      alpha = prefs[Keys.FB_ALPHA] ?: 0.92f,
      panelAlpha = prefs[Keys.FB_PANEL_ALPHA] ?: 0.92f,
      shadowEnabled = prefs[Keys.FB_SHADOW] ?: true,
      effect = enumOrDefault(prefs[Keys.FB_EFFECT], VisualEffectStyle.FROST),
      animateInteractions = prefs[Keys.FB_ANIMATE] ?: true,
      bindings = decodeBindings(prefs[Keys.FB_BINDINGS_JSON]),
      quickShortcuts = decodeQuickShortcuts(prefs[Keys.FB_QUICK_SHORTCUTS_JSON]),
      customImagePath = prefs[Keys.FB_CUSTOM_IMAGE_PATH],
    )

  private fun mapWidgetDashboard(prefs: Preferences): WidgetDashboardSettings =
    WidgetDashboardSettings(
      gridMode = prefs[Keys.WD_GRID_MODE] ?: true,
      columns = (prefs[Keys.WD_COLUMNS] ?: 2).coerceIn(1, 3),
      gridSpacingDp = prefs[Keys.WD_SPACING] ?: 12f,
      cardCornerRadiusDp = prefs[Keys.WD_RADIUS] ?: 22f,
      cardAlpha = prefs[Keys.WD_ALPHA] ?: 0.84f,
      showCardBorders = prefs[Keys.WD_BORDERS] ?: true,
      showPageIndicator = prefs[Keys.WD_PAGE_INDICATOR] ?: true,
    )

  private fun mapWallpaper(prefs: Preferences): WallpaperSettings =
    WallpaperSettings(
      source = enumOrDefault(prefs[Keys.WALL_SOURCE], WallpaperSource.BUNDLED),
      bundledId = prefs[Keys.WALL_BUNDLED_ID] ?: BundledWallpaper.F1_PADDOCK.id,
      livePresetId = prefs[Keys.WALL_LIVE_PRESET_ID] ?: LiveWallpaperPreset.AURORA_SILK.id,
      customUri = prefs[Keys.WALL_CUSTOM_URI],
      dimAlpha = prefs[Keys.WALL_DIM] ?: 0.0f,
      effect = enumOrDefault(prefs[Keys.WALL_EFFECT], WallpaperEffect.NONE),
      effectSpeed = prefs[Keys.WALL_EFFECT_SPEED] ?: 1.0f,
      effectIntensity = prefs[Keys.WALL_EFFECT_INTENSITY] ?: 0.55f,
      effectVisibility = prefs[Keys.WALL_EFFECT_VISIBILITY] ?: 0.75f,
      batterySaverMode = prefs[Keys.WALL_BATTERY_SAVER] ?: false,
    )

  private fun mapMusicPlayer(prefs: Preferences): MusicPlayerSettings =
    MusicPlayerSettings(
      enabled = prefs[Keys.MUSIC_ENABLED] ?: true,
      alwaysShowWhenIdle = prefs[Keys.MUSIC_ALWAYS_SHOW] ?: false,
      mode = enumOrDefault(prefs[Keys.MUSIC_MODE], MusicPlayerMode.COMPACT),
      xFraction = prefs[Keys.MUSIC_X] ?: 0.5f,
      yFraction = prefs[Keys.MUSIC_Y] ?: 0.72f,
      widthFraction = prefs[Keys.MUSIC_WIDTH] ?: 0.86f,
      shape = enumOrDefault(prefs[Keys.MUSIC_SHAPE], ButtonShape.SQUIRCLE),
      backgroundColorArgb = prefs[Keys.MUSIC_BG_COLOR] ?: 0xFF14161A,
      backgroundAlpha = prefs[Keys.MUSIC_BG_ALPHA] ?: 0.72f,
      accentColorArgb = prefs[Keys.MUSIC_ACCENT] ?: 0xFFF4F4F5,
      textColorArgb = prefs[Keys.MUSIC_TEXT_COLOR] ?: 0xFFF5F5F7,
      font = enumOrDefault(prefs[Keys.MUSIC_FONT], LauncherFont.INTER),
      effect = enumOrDefault(prefs[Keys.MUSIC_EFFECT], VisualEffectStyle.FROST),
    )

  private fun mapSecretGesture(prefs: Preferences): SecretGestureSettings =
    SecretGestureSettings(
      enabled = prefs[Keys.SG_ENABLED] ?: false,
      areaX = prefs[Keys.SG_AREA_X] ?: 0.15f,
      areaY = prefs[Keys.SG_AREA_Y] ?: 0.52f,
      areaWidth = prefs[Keys.SG_AREA_W] ?: 0.70f,
      areaHeight = prefs[Keys.SG_AREA_H] ?: 0.30f,
      gestureType = enumOrDefault(prefs[Keys.SG_TYPE], SecretGestureType.LETTER),
      action = enumOrDefault(prefs[Keys.SG_ACTION], SecretGestureAction.REVEAL_HIDDEN_APPS),
      hapticFeedback = prefs[Keys.SG_HAPTIC] ?: true,
      visualTrailFeedback = prefs[Keys.SG_TRAIL] ?: true,
      targetCollectionPackages = prefs[Keys.SG_COLLECTION] ?: emptySet(),
      hasRecordedGesture = prefs[Keys.SG_RECORDED] ?: false,
      hasRecoveryPin = prefs[Keys.SG_PIN_SET] ?: false,
    )

  private fun mapNotifications(prefs: Preferences): NotificationSettings =
    NotificationSettings(
      showSummariesInAppList = prefs[Keys.NOTIF_ENABLED] ?: true,
      defaultPrivacy = enumOrDefault(prefs[Keys.NOTIF_PRIVACY], NotificationPrivacyDefault.SHOW_PREVIEW),
      moreAction = enumOrDefault(prefs[Keys.NOTIF_MORE_ACTION], NotificationMoreAction.EXPAND_IN_LIST),
      inlineReplyEnabled = prefs[Keys.NOTIF_INLINE_REPLY] ?: true,
    )

  private fun mapAppLock(prefs: Preferences): AppLockSettings =
    AppLockSettings(
      enabled = prefs[Keys.LOCK_ENABLED] ?: false,
      graceTimeoutSeconds = prefs[Keys.LOCK_TIMEOUT_SEC] ?: 30,
      allowDeviceCredentialFallback = prefs[Keys.LOCK_CREDENTIAL_FALLBACK] ?: true,
    )

  private fun mapZenMode(prefs: Preferences): ZenModeSettings =
    ZenModeSettings(
      active = prefs[Keys.ZEN_ACTIVE] ?: false,
      endsAtEpochMillis = prefs[Keys.ZEN_ENDS_AT] ?: 0L,
      defaultDurationMinutes = prefs[Keys.ZEN_DURATION_MIN] ?: 30,
      scheduleEnabled = prefs[Keys.ZEN_SCHEDULE] ?: false,
      scheduleStartHour = prefs[Keys.ZEN_START_HOUR] ?: 22,
      scheduleEndHour = prefs[Keys.ZEN_END_HOUR] ?: 7,
      exceptionPackages = prefs[Keys.ZEN_EXCEPTIONS] ?: emptySet(),
    )

  private fun mapUsageBreaker(prefs: Preferences): UsageBreakerSettings =
    UsageBreakerSettings(
      enabled = prefs[Keys.UB_ENABLED] ?: true,
      pauseDelaySeconds = prefs[Keys.UB_PAUSE_SEC] ?: 5,
      globalBreakUntilMillis = prefs[Keys.UB_BREAK_UNTIL] ?: 0L,
      dailyScreenGoalMinutes = prefs[Keys.UB_GOAL_MIN] ?: 180,
    )

  private fun mapGeneral(prefs: Preferences): GeneralSettings =
    GeneralSettings(
      onboardingCompleted = prefs[Keys.GEN_ONBOARDED] ?: false,
      onboardingAudioEnabled = prefs[Keys.GEN_ONBOARDING_AUDIO] ?: true,
      defaultHomePromptDismissed = prefs[Keys.GEN_HOME_BANNER_DISMISSED] ?: false,
      wallpaperTapAction = enumOrDefault(prefs[Keys.GEN_WALLPAPER_TAP], WallpaperTapAction.NONE),
      hapticFeedback = prefs[Keys.GEN_HAPTIC] ?: true,
      highContrastMode = prefs[Keys.GEN_HIGH_CONTRAST] ?: false,
      welcomeSound = enumOrDefault(prefs[Keys.GEN_WELCOME_SOUND], WelcomeSoundStyle.WARM_CHORD),
    )

  private fun encodeBindings(bindings: Map<FloatingGestureSlot, FloatingGestureBinding>): String {
    val json = JSONObject()
    bindings.forEach { (slot, binding) ->
      json.put(
        slot.name,
        JSONObject().apply {
          put("action", binding.actionType.name)
          put("pkg", binding.targetPackage ?: "")
          put("act", binding.targetActivity ?: "")
          put("label", binding.customLabel ?: "")
        },
      )
    }
    return json.toString()
  }

  private fun decodeBindings(raw: String?): Map<FloatingGestureSlot, FloatingGestureBinding> {
    val defaults = FloatingButtonSettings.defaultFloatingBindings().toMutableMap()
    if (raw.isNullOrBlank()) return defaults
    runCatching {
      val json = JSONObject(raw)
      FloatingGestureSlot.entries.forEach { slot ->
        val obj = json.optJSONObject(slot.name) ?: return@forEach
        val parsedAction = enumOrDefault(obj.optString("action"), FloatingActionType.NONE)
        defaults[slot] =
          FloatingGestureBinding(
            actionType =
              when (obj.optString("action")) {
                "OPEN_SEARCH", "OPEN_QUICK_PANEL" -> FloatingActionType.LAUNCH_APP
                else -> parsedAction
              },
            targetPackage = obj.optString("pkg").takeIf { it.isNotBlank() },
            targetActivity = obj.optString("act").takeIf { it.isNotBlank() },
            customLabel = obj.optString("label").takeIf { it.isNotBlank() },
          )
      }
    }
    return defaults
  }

  private fun encodeQuickShortcuts(items: List<FloatingGestureBinding>): String {
    val arr = org.json.JSONArray()
    items.forEach { b ->
      arr.put(
        JSONObject().apply {
          put("action", b.actionType.name)
          put("pkg", b.targetPackage ?: "")
          put("act", b.targetActivity ?: "")
          put("label", b.customLabel ?: "")
        }
      )
    }
    return arr.toString()
  }

  private fun decodeQuickShortcuts(raw: String?): List<FloatingGestureBinding> {
    if (raw.isNullOrBlank()) return FloatingButtonSettings.defaultQuickShortcuts()
    return runCatching {
      val arr = org.json.JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val parsedAction = enumOrDefault(obj.optString("action"), FloatingActionType.NONE)
          if (parsedAction != FloatingActionType.NONE) {
            add(
              FloatingGestureBinding(
                actionType = parsedAction,
                targetPackage = obj.optString("pkg").takeIf { it.isNotBlank() },
                targetActivity = obj.optString("act").takeIf { it.isNotBlank() },
                customLabel = obj.optString("label").takeIf { it.isNotBlank() },
              )
            )
          }
        }
      }.ifEmpty { FloatingButtonSettings.defaultQuickShortcuts() }
    }.getOrDefault(FloatingButtonSettings.defaultQuickShortcuts())
  }

  private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T {
    if (name.isNullOrBlank()) return default
    return enumValues<T>().firstOrNull { it.name == name } ?: default
  }
}

package com.example.viewmodel

import android.app.Application
import android.app.WallpaperManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.RapidsApplication
import com.example.data.local.SecretGestureEntity
import com.example.gesture.GesturePoint
import com.example.gesture.UnistrokeRecognizer
import com.example.model.*
import com.example.security.BiometricAuthHelper
import com.example.security.UsageBreakerManager
import com.example.util.LauncherLinks
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONObject

sealed interface LauncherRoute {
  data object Home : LauncherRoute
  data object Customize : LauncherRoute
  data class CustomizeSection(val section: CustomizeSectionId) : LauncherRoute
  data class PrivateVault(val title: String, val filterPackages: Set<String>?) : LauncherRoute
}

enum class CustomizeSectionId(val title: String) {
  UI_SURFACES("UI Surfaces (15)"),
  WALLPAPER_STUDIO("Wallpaper Studio"),
  CLOCK_STUDIO("Clock Studio"),
  TYPOGRAPHY_STUDIO("Typography & Fonts"),
  THEME_STUDIO("Themes & Component Mixer"),
  APP_LIST("App List & Any Icon"),
  ALPHABET_NAV("Alphabet Navigation"),
  FLOATING_BUTTON("Floating + Quick Access"),
  APP_FOLDERS("App Folders Studio"),
  WIDGETS("Widgets & Bento Grid"),
  MUSIC_PLAYER("Music Player"),
  USAGE_BREAKER("Usage Breaker"),
  SECRET_GESTURE("Secret Gesture"),
  NOTIFICATIONS("Notifications"),
  APP_LOCK("App Lock"),
  ZEN_MODE("Zen Mode"),
  HIDDEN_APPS("Hidden Apps"),
  GENERAL("General & Audio"),
}

@Immutable
data class UsageGateState(
  val app: InstalledApp,
  val reason: UsageBreakerManager.GateReason,
  val minutesUsedToday: Int,
  val rule: AppUsageRule?,
  val pauseDelaySeconds: Int,
)

@Immutable
data class LauncherUiState(
  val settings: LauncherSettings = LauncherSettings(),
  val visibleApps: List<InstalledApp> = emptyList(),
  val hiddenApps: List<InstalledApp> = emptyList(),
  val allApps: List<InstalledApp> = emptyList(),
  val themes: List<ModularTheme> = emptyList(),
  val placedWidgets: List<PlacedWidget> = emptyList(),
  val homeWidgets: List<PlacedWidget> = emptyList(),
  val closetWidgets: List<PlacedWidget> = emptyList(),
  val folders: List<AppFolder> = emptyList(),
  val usageSummaries: List<AppUsageSummary> = emptyList(),
  val hasUsageStatsAccess: Boolean = false,
  val notificationSummaries: Map<String, AppNotificationSummary> = emptyMap(),
  val playbackState: MediaPlaybackState = MediaPlaybackState(),
  val hasNotificationAccess: Boolean = false,
  val hasMediaSessionPermission: Boolean = false,
  val isDefaultHome: Boolean = false,
  val isAppListOpen: Boolean = false,
  val isFoldersDrawerOpen: Boolean = false,
  val targetAlphabetLetter: String? = null,
  val widgetEditMode: Boolean = false,
  val buttonRepositionMode: Boolean = false,
  val homeArrangeMode: Boolean = false,
  val clockTemporarilyHidden: Boolean = false,
  val iconCacheVersion: Int = 0,
  val builtInNoteText: String = "Tap to edit your home note...",
  val routeStack: List<LauncherRoute> = listOf(LauncherRoute.Home),
  val statusMessage: String? = null,
  val onlineUpdateStatus: String? = null,
  val zenBlockedApp: InstalledApp? = null,
  val usageGate: UsageGateState? = null,
  val settingsLoaded: Boolean = false,
) {
  val currentRoute: LauncherRoute get() = routeStack.lastOrNull() ?: LauncherRoute.Home
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

  private val app = application as RapidsApplication
  val settingsRepo = app.settingsRepository
  val appsRepo = app.installedAppsRepository
  val foldersRepo = app.appFoldersRepository
  val notifRepo = app.notificationSummaryRepository
  val mediaRepo = app.mediaControllerRepository
  val widgetHost = app.widgetHost
  val zenManager = app.zenModeManager
  val usageBreaker = app.usageBreakerManager
  val welcomeAudio = app.welcomeAudioEngine
  private val secretGestureDao = app.database.secretGestureDao()

  private val _isAppListOpen = MutableStateFlow(false)
  private val _isFoldersDrawerOpen = MutableStateFlow(false)
  private val _targetAlphabetLetter = MutableStateFlow<String?>(null)
  private val _widgetEditMode = MutableStateFlow(false)
  private val _buttonRepositionMode = MutableStateFlow(false)
  private val _homeArrangeMode = MutableStateFlow(false)
  private val _clockHidden = MutableStateFlow(false)
  private val _routeStack = MutableStateFlow<List<LauncherRoute>>(listOf(LauncherRoute.Home))
  private val _statusMessage = MutableStateFlow<String?>(null)
  private val _onlineUpdateStatus = MutableStateFlow<String?>(null)
  private val _zenBlockedApp = MutableStateFlow<InstalledApp?>(null)
  private val _usageGate = MutableStateFlow<UsageGateState?>(null)
  private val _usageMinutesMap = MutableStateFlow<Map<String, Int>>(emptyMap())
  private val _hasUsageStatsAccess = MutableStateFlow(usageBreaker.hasUsageStatsPermission())
  private val _isDefaultHome = MutableStateFlow(checkIsDefaultHome())
  private val _hasNotifAccess = MutableStateFlow(notifRepo.isNotificationAccessGranted())

  private val unlockedAppGraceTimestamps = mutableMapOf<String, Long>()
  private var cachedSecretTemplate: List<GesturePoint> = emptyList()
  private var cachedSecretType: SecretGestureType = SecretGestureType.LETTER
  private var cachedRecoveryHash: String? = null
  @Volatile private var cachedFloatingBtnPath: String? = null
  @Volatile private var cachedFloatingBtnBitmap: androidx.compose.ui.graphics.ImageBitmap? = null

  var useExternalCustomizeActivity: Boolean = false
  private val _openCustomizeExternal = MutableSharedFlow<LauncherRoute>(extraBufferCapacity = 4)
  val openCustomizeExternal: SharedFlow<LauncherRoute> = _openCustomizeExternal.asSharedFlow()
  private val _arrangeModeRequested = MutableSharedFlow<Unit>(extraBufferCapacity = 2)
  val arrangeModeRequested: SharedFlow<Unit> = _arrangeModeRequested.asSharedFlow()

  private val coreDataFlow =
    combine(
      settingsRepo.settingsFlow.map { it to true }.onStart { emit(LauncherSettings() to false) }.distinctUntilChanged(),
      appsRepo.appsFlow.distinctUntilChanged(),
      settingsRepo.themesFlow.distinctUntilChanged(),
      widgetHost.placedWidgetsFlow.distinctUntilChanged(),
      notifRepo.summaries,
    ) { (settings, loaded), allApps, themes, widgets, summaries ->
      CoreBundle(settings, loaded, allApps, themes, widgets, summaries)
    }.distinctUntilChanged()

  private val usageSummariesFlow: Flow<List<AppUsageSummary>> =
    combine(appsRepo.appsFlow, usageBreaker.rulesFlow, _usageMinutesMap) { allApps, rules, usageMap ->
      allApps
        .asSequence()
        .filter { !it.isHidden }
        .map { appItem ->
          AppUsageSummary(
            packageName = appItem.packageName,
            minutesUsedToday = usageMap[appItem.packageName] ?: 0,
            rule = rules[appItem.packageName],
          )
        }
        .sortedWith(
          compareByDescending<AppUsageSummary> { it.rule != null }
            .thenByDescending { it.minutesUsedToday }
        )
        .toList()
    }

  private val workspaceDataFlow =
    combine(
      foldersRepo.foldersFlow,
      usageSummariesFlow,
      _hasUsageStatsAccess,
    ) { folders, usageSummaries, hasUsage ->
      WorkspaceBundle(folders, usageSummaries, hasUsage)
    }

  private val uiFlagsFlow =
    combine(
      _isAppListOpen,
      _isFoldersDrawerOpen,
      _targetAlphabetLetter,
    ) { open, foldersOpen, letter ->
      UiFlags(open, foldersOpen, letter)
    }

  private val modeFlagsFlow =
    combine(
      _widgetEditMode,
      _buttonRepositionMode,
      _homeArrangeMode,
      _clockHidden,
      _hasNotifAccess,
    ) { widgetEdit, btnRepo, arrange, clockHidden, notifAccess ->
      ModeFlags(widgetEdit, btnRepo, arrange, clockHidden, notifAccess)
    }

  private val metaFlow =
    combine(
      mediaRepo.playbackState,
      mediaRepo.hasSessionPermission,
      settingsRepo.builtInNoteFlow,
      _routeStack,
      _statusMessage,
    ) { playback, hasMedia, note, routes, status ->
      MetaBundle(playback, hasMedia, note, routes, status)
    }

  private val dialogsAndSystemFlow =
    combine(_zenBlockedApp, _usageGate, _isDefaultHome, appsRepo.iconCacheVersion, _onlineUpdateStatus) {
      zenBlocked, usageGate, isDefault, iconVer, updateStatus ->
      DialogSystemBundle(zenBlocked, usageGate, isDefault, iconVer, updateStatus)
    }

  val uiState: StateFlow<LauncherUiState> =
    combine(
      combine(coreDataFlow, workspaceDataFlow, uiFlagsFlow) { core, workspace, flags ->
        Triple(core, workspace, flags)
      },
      combine(modeFlagsFlow, metaFlow, dialogsAndSystemFlow) { modes, meta, dialogs ->
        Triple(modes, meta, dialogs)
      },
    ) { (core, workspace, flags), (modes, meta, dialogs) ->
      val visible = core.allApps.filter { !it.isHidden }
      val hidden = core.allApps.filter { it.isHidden }
      val homeOnly = core.widgets.filter { it.placementArea == WidgetPlacementArea.HOME_SCREEN }
      val closetOnly = core.widgets.filter { it.placementArea == WidgetPlacementArea.WIDGET_CLOSET }

      LauncherUiState(
        settings = core.settings,
        visibleApps = visible,
        hiddenApps = hidden,
        allApps = core.allApps,
        themes = core.themes,
        placedWidgets = core.widgets,
        homeWidgets = homeOnly,
        closetWidgets = closetOnly,
        folders = workspace.folders,
        usageSummaries = workspace.usageSummaries,
        hasUsageStatsAccess = workspace.hasUsageAccess,
        notificationSummaries = core.summaries,
        playbackState = meta.playback,
        hasNotificationAccess = modes.hasNotifAccess,
        hasMediaSessionPermission = meta.hasMedia,
        isDefaultHome = dialogs.isDefaultHome,
        isAppListOpen = flags.isAppListOpen,
        isFoldersDrawerOpen = flags.isFoldersDrawerOpen,
        targetAlphabetLetter = flags.targetAlphabetLetter,
        widgetEditMode = modes.widgetEditMode,
        buttonRepositionMode = modes.buttonRepositionMode,
        homeArrangeMode = modes.homeArrangeMode,
        clockTemporarilyHidden = modes.clockHidden,
        iconCacheVersion = dialogs.iconCacheVersion,
        builtInNoteText = meta.note,
        routeStack = meta.routes,
        statusMessage = meta.status,
        onlineUpdateStatus = dialogs.onlineUpdateStatus,
        zenBlockedApp = dialogs.zenBlockedApp,
        usageGate = dialogs.usageGate,
        settingsLoaded = core.settingsLoaded,
      )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LauncherUiState())

  private data class CoreBundle(
    val settings: LauncherSettings,
    val settingsLoaded: Boolean,
    val allApps: List<InstalledApp>,
    val themes: List<ModularTheme>,
    val widgets: List<PlacedWidget>,
    val summaries: Map<String, AppNotificationSummary>,
  )

  private data class WorkspaceBundle(
    val folders: List<AppFolder>,
    val usageSummaries: List<AppUsageSummary>,
    val hasUsageAccess: Boolean,
  )

  private data class UiFlags(
    val isAppListOpen: Boolean,
    val isFoldersDrawerOpen: Boolean,
    val targetAlphabetLetter: String?,
  )

  private data class ModeFlags(
    val widgetEditMode: Boolean,
    val buttonRepositionMode: Boolean,
    val homeArrangeMode: Boolean,
    val clockHidden: Boolean,
    val hasNotifAccess: Boolean,
  )

  private data class MetaBundle(
    val playback: MediaPlaybackState,
    val hasMedia: Boolean,
    val note: String,
    val routes: List<LauncherRoute>,
    val status: String?,
  )

  private data class DialogSystemBundle(
    val zenBlockedApp: InstalledApp?,
    val usageGate: UsageGateState?,
    val isDefaultHome: Boolean,
    val iconCacheVersion: Int,
    val onlineUpdateStatus: String?,
  )

  init {
    viewModelScope.launch {
      secretGestureDao.observePrimary().collect { entity ->
        if (entity != null) {
          cachedSecretType = enumValues<SecretGestureType>().firstOrNull { it.name == entity.gestureType }
            ?: SecretGestureType.LETTER
          cachedSecretTemplate = UnistrokeRecognizer.deserializePoints(entity.normalizedPointsJson)
          cachedRecoveryHash = entity.recoveryPinHash
        } else {
          cachedSecretTemplate = emptyList()
          cachedRecoveryHash = null
        }
      }
    }
    viewModelScope.launch {
      appsRepo.appsFlow.first { it.isNotEmpty() }.let { apps ->
        foldersRepo.seedDefaultFoldersIfNeeded(apps)
      }
    }
    viewModelScope.launch {
      widgetHost.seedDefaultLeftPanelWidgetsIfNeeded()
    }
    refreshPermissionsAndSessions()
  }

  fun refreshPermissionsAndSessions() {
    _hasNotifAccess.value = notifRepo.isNotificationAccessGranted()
    _hasUsageStatsAccess.value = usageBreaker.hasUsageStatsPermission()
    _isDefaultHome.value = checkIsDefaultHome()
    mediaRepo.refreshSessions()
    viewModelScope.launch {
      _usageMinutesMap.value = usageBreaker.queryTodayUsageMinutes()
    }
  }

  fun playWelcomeChimeIfEnabled(forcePreview: Boolean = false) {
    val style = uiState.value.settings.general.welcomeSound
    if (forcePreview) {
      welcomeAudio.playChime(if (style == WelcomeSoundStyle.OFF) WelcomeSoundStyle.WARM_CHORD else style)
    } else {
      welcomeAudio.playSessionWelcomeIfEligible(style)
    }
  }

  fun onHomePressed() {
    _routeStack.value = listOf(LauncherRoute.Home)
    _isAppListOpen.value = false
    _isFoldersDrawerOpen.value = false
    _targetAlphabetLetter.value = null
    _homeArrangeMode.value = false
    _widgetEditMode.value = false
    _buttonRepositionMode.value = false
    _zenBlockedApp.value = null
    _usageGate.value = null
  }

  fun onBackPressed(): Boolean {
    if (_usageGate.value != null) {
      _usageGate.value = null
      return true
    }
    if (_zenBlockedApp.value != null) {
      _zenBlockedApp.value = null
      return true
    }
    if (_homeArrangeMode.value || _widgetEditMode.value || _buttonRepositionMode.value) {
      _homeArrangeMode.value = false
      _widgetEditMode.value = false
      _buttonRepositionMode.value = false
      return true
    }
    val stack = _routeStack.value
    if (stack.size > 1) {
      _routeStack.value = stack.dropLast(1)
      return true
    }
    if (_isFoldersDrawerOpen.value) {
      closeFoldersDrawer()
      return true
    }
    if (_isAppListOpen.value) {
      closeAppList()
      return true
    }
    return false
  }

  fun seedInitialRoute(route: LauncherRoute) {
    _routeStack.value = listOf(route)
  }

  fun navigateTo(route: LauncherRoute) {
    if (useExternalCustomizeActivity && route != LauncherRoute.Home) {
      _openCustomizeExternal.tryEmit(route)
      return
    }
    _routeStack.value = _routeStack.value + route
  }

  fun navigateBack() {
    val stack = _routeStack.value
    if (stack.size > 1) _routeStack.value = stack.dropLast(1)
  }

  fun openAppList(initialLetter: String? = null) {
    _homeArrangeMode.value = false
    _widgetEditMode.value = false
    _buttonRepositionMode.value = false
    _isFoldersDrawerOpen.value = false
    _targetAlphabetLetter.value = initialLetter
    _isAppListOpen.value = true
  }

  fun openAppListAtLetter(letter: String) {
    openAppList(initialLetter = letter)
  }

  fun setTargetAlphabetLetter(letter: String?) {
    _targetAlphabetLetter.value = letter
  }

  fun closeAppList() {
    _isAppListOpen.value = false
    _targetAlphabetLetter.value = null
  }

  fun openFoldersDrawer() {
    _homeArrangeMode.value = false
    _widgetEditMode.value = false
    _buttonRepositionMode.value = false
    _isAppListOpen.value = false
    _isFoldersDrawerOpen.value = true
  }

  fun closeFoldersDrawer() {
    _isFoldersDrawerOpen.value = false
  }

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  fun showStatus(message: String) {
    _statusMessage.value = message
  }

  fun setWidgetEditMode(enabled: Boolean) {
    _widgetEditMode.value = enabled
  }

  fun setButtonRepositionMode(enabled: Boolean) {
    _buttonRepositionMode.value = enabled
  }

  fun setHomeArrangeMode(enabled: Boolean) {
    _homeArrangeMode.value = enabled
    _widgetEditMode.value = enabled
    _buttonRepositionMode.value = enabled
    if (enabled) {
      if (!useExternalCustomizeActivity) {
        _arrangeModeRequested.tryEmit(Unit)
      }
      if (useExternalCustomizeActivity) {
        _routeStack.value = listOf(LauncherRoute.Home)
      }
      _isAppListOpen.value = false
      _isFoldersDrawerOpen.value = false
    }
  }

  fun dismissDefaultHomePrompt() {
    viewModelScope.launch {
      settingsRepo.updateGeneral { it.copy(defaultHomePromptDismissed = true) }
    }
  }

  fun completeOnboarding() {
    welcomeAudio.stopOnboardingAmbient()
    viewModelScope.launch {
      settingsRepo.updateGeneral { it.copy(onboardingCompleted = true) }
    }
  }

  fun relaunchOnboarding() {
    viewModelScope.launch {
      _routeStack.value = listOf(LauncherRoute.Home)
      _isAppListOpen.value = false
      _isFoldersDrawerOpen.value = false
      settingsRepo.updateGeneral { it.copy(onboardingCompleted = false) }
    }
  }

  fun setOnboardingAudioEnabled(enabled: Boolean) {
    if (!enabled) welcomeAudio.stopOnboardingAmbient()
    viewModelScope.launch {
      settingsRepo.updateGeneral { it.copy(onboardingAudioEnabled = enabled) }
    }
  }

  fun setUiSurface(surface: LauncherUiSurface) {
    viewModelScope.launch {
      settingsRepo.updateUiSurface(surface)
      _statusMessage.value = "Switched UI Surface to ${surface.displayName}"
    }
  }

  fun shuffleModularVibe() {
    val pool = uiState.value.themes
    if (pool.isEmpty()) return
    viewModelScope.launch {
      val surfaceTheme = pool.random()
      val clockTheme = pool.random()
      val fontTheme = pool.random()
      val alphaTheme = pool.random()
      val buttonTheme = pool.random()
      settingsRepo.applyTheme(surfaceTheme, setOf(ThemeModuleType.UI_SURFACE))
      settingsRepo.applyTheme(clockTheme, setOf(ThemeModuleType.CLOCK, ThemeModuleType.WALLPAPER_EFFECTS))
      settingsRepo.applyTheme(fontTheme, setOf(ThemeModuleType.FONT, ThemeModuleType.ICONS))
      settingsRepo.applyTheme(alphaTheme, setOf(ThemeModuleType.ALPHABET, ThemeModuleType.WIDGET_GRID))
      settingsRepo.applyTheme(buttonTheme, setOf(ThemeModuleType.FLOATING_BUTTON, ThemeModuleType.MUSIC_PLAYER))
      _statusMessage.value = "Remixed ${clockTheme.name} + ${alphaTheme.name}"
    }
  }

  fun getCachedAppIcon(installedApp: InstalledApp) =
    appsRepo.getCachedIcon(installedApp, uiState.value.settings.appList.globalIconPackPackage)

  fun getCachedFloatingButtonImage(path: String?): androidx.compose.ui.graphics.ImageBitmap? {
    if (path.isNullOrBlank()) return null
    if (path == cachedFloatingBtnPath) return cachedFloatingBtnBitmap
    val bmp =
      runCatching {
        val file = File(path)
        if (!file.exists()) return@runCatching null
        BitmapFactory.decodeFile(path)?.asImageBitmap()
      }.getOrNull()
    cachedFloatingBtnPath = path
    cachedFloatingBtnBitmap = bmp
    return bmp
  }

  suspend fun loadShortcutsForApp(packageName: String) = appsRepo.loadShortcutsForApp(packageName)

  fun dismissZenBlock() {
    _zenBlockedApp.value = null
  }

  fun dismissUsageGate() {
    _usageGate.value = null
  }

  fun proceedAfterUsageBreaker(installedApp: InstalledApp, grantPassMinutes: Int, activity: FragmentActivity?) {
    _usageGate.value = null
    if (grantPassMinutes > 0) {
      viewModelScope.launch {
        usageBreaker.grantTemporaryPass(installedApp.packageName, grantPassMinutes)
      }
    }
    launchAfterLockCheck(installedApp, activity)
  }

  fun launchAppWithChecks(installedApp: InstalledApp, activity: FragmentActivity?) {
    val state = uiState.value
    val settings = state.settings
    if (zenManager.isAppRestricted(installedApp, settings.zenMode)) {
      _zenBlockedApp.value = installedApp
      return
    }
    val summary = state.usageSummaries.firstOrNull { it.packageName == installedApp.packageName }
    val gateReason =
      usageBreaker.evaluateGate(
        packageName = installedApp.packageName,
        settings = settings.usageBreaker,
        rule = summary?.rule,
        usedMinutesToday = summary?.minutesUsedToday ?: 0,
      )
    if (gateReason != UsageBreakerManager.GateReason.NONE) {
      _usageGate.value =
        UsageGateState(
          app = installedApp,
          reason = gateReason,
          minutesUsedToday = summary?.minutesUsedToday ?: 0,
          rule = summary?.rule,
          pauseDelaySeconds = settings.usageBreaker.pauseDelaySeconds,
        )
      return
    }
    launchAfterLockCheck(installedApp, activity)
  }

  private fun launchAfterLockCheck(installedApp: InstalledApp, activity: FragmentActivity?) {
    val settings = uiState.value.settings
    if (settings.appLock.enabled && installedApp.isLocked) {
      val now = System.currentTimeMillis()
      val graceMs = settings.appLock.graceTimeoutSeconds * 1000L
      val lastUnlock = unlockedAppGraceTimestamps[installedApp.key] ?: 0L
      if (now - lastUnlock > graceMs && activity != null) {
        BiometricAuthHelper.authenticate(
          activity = activity,
          title = "Unlock ${installedApp.displayName}",
          subtitle = "Verify identity to open protected app",
          allowDeviceCredential = settings.appLock.allowDeviceCredentialFallback,
          onSuccess = {
            unlockedAppGraceTimestamps[installedApp.key] = System.currentTimeMillis()
            launchDirect(installedApp)
          },
          onFailure = { reason -> _statusMessage.value = reason },
        )
        return
      }
    }
    launchDirect(installedApp)
  }

  private fun launchDirect(installedApp: InstalledApp) {
    val ok = appsRepo.launchApp(installedApp.packageName, installedApp.activityName)
    if (ok) {
      usageBreaker.recordAppLaunch(installedApp.packageName)
      viewModelScope.launch {
        _usageMinutesMap.value = usageBreaker.queryTodayUsageMinutes()
      }
      closeAppList()
      closeFoldersDrawer()
    } else {
      _statusMessage.value = "Unable to launch ${installedApp.displayName}"
    }
  }

  fun launchShortcut(shortcut: AppShortcutInfo) {
    val ok = appsRepo.launchShortcut(shortcut)
    if (ok) closeAppList() else _statusMessage.value = "Shortcut unavailable"
  }

  fun onWallpaperTapped() {
    when (uiState.value.settings.general.wallpaperTapAction) {
      WallpaperTapAction.NONE -> Unit
      WallpaperTapAction.OPEN_APP_LIST -> openAppList()
      WallpaperTapAction.TOGGLE_CLOCK -> _clockHidden.value = !_clockHidden.value
      WallpaperTapAction.OPEN_CUSTOMIZE -> navigateTo(LauncherRoute.Customize)
    }
  }

  fun handleFloatingGesture(slot: FloatingGestureSlot, activity: FragmentActivity?) {
    val rawBinding = uiState.value.settings.floatingButton.bindings[slot] ?: FloatingGestureBinding()
    val effectiveBinding =
      if (
        (slot == FloatingGestureSlot.SINGLE_TAP && rawBinding.actionType == FloatingActionType.NONE) ||
          rawBinding.actionType == FloatingActionType.OPEN_QUICK_PANEL
      ) {
        rawBinding.copy(actionType = FloatingActionType.LAUNCH_APP)
      } else {
        rawBinding
      }
    executeFloatingBinding(effectiveBinding, slot.displayName, activity)
  }

  private fun executeFloatingBinding(
    binding: FloatingGestureBinding,
    slotLabel: String,
    activity: FragmentActivity?,
  ) {
    when (binding.actionType) {
      FloatingActionType.NONE -> Unit
      FloatingActionType.OPEN_QUICK_PANEL,
      FloatingActionType.LAUNCH_APP -> {
        val pkg = binding.targetPackage
        val act = binding.targetActivity
        val found =
          if (!pkg.isNullOrBlank()) {
            uiState.value.allApps.firstOrNull { it.packageName == pkg && (act == null || it.activityName == act) }
          } else {
            uiState.value.visibleApps.firstOrNull { it.packageName != app.packageName }
              ?: uiState.value.allApps.firstOrNull { it.packageName != app.packageName }
          }
        if (found != null) {
          launchAppWithChecks(found, activity)
        } else {
          _statusMessage.value = "Assign your desired app to $slotLabel in Quick Launch settings."
          navigateTo(LauncherRoute.CustomizeSection(CustomizeSectionId.FLOATING_BUTTON))
        }
      }
      FloatingActionType.OPEN_APP_LIST -> openAppList()
      FloatingActionType.OPEN_WIDGET_FOLDERS -> openFoldersDrawer()
      FloatingActionType.OPEN_CUSTOMIZE -> navigateTo(LauncherRoute.Customize)
      FloatingActionType.OPEN_USAGE_BREAKER -> navigateTo(LauncherRoute.CustomizeSection(CustomizeSectionId.USAGE_BREAKER))
      FloatingActionType.TOGGLE_MUSIC -> mediaRepo.togglePlayPause()
      FloatingActionType.OPEN_SYSTEM_SETTINGS -> openAndroidSettings(Settings.ACTION_SETTINGS)
      FloatingActionType.OPEN_WIFI_SETTINGS -> openAndroidSettings(Settings.ACTION_WIFI_SETTINGS)
      FloatingActionType.REVEAL_HIDDEN_APPS -> navigateTo(LauncherRoute.PrivateVault("Hidden Apps", null))
      FloatingActionType.TOGGLE_ZEN_MODE -> toggleZenModeQuick()
      FloatingActionType.PLAY_WELCOME_CHIME -> playWelcomeChimeIfEnabled(forcePreview = true)
    }
  }

  fun toggleZenModeQuick() {
    viewModelScope.launch {
      settingsRepo.updateZenMode { current ->
        if (current.active) {
          current.copy(active = false, endsAtEpochMillis = 0L)
        } else {
          val durationMs = current.defaultDurationMinutes.coerceAtLeast(1) * 60_000L
          current.copy(active = true, endsAtEpochMillis = System.currentTimeMillis() + durationMs)
        }
      }
    }
  }

  fun startGlobalUsageBreak(minutes: Int) {
    viewModelScope.launch {
      val until = System.currentTimeMillis() + minutes * 60_000L
      settingsRepo.updateUsageBreaker { it.copy(globalBreakUntilMillis = until) }
      _statusMessage.value = "Mindful break active for $minutes min."
    }
  }

  fun clearGlobalUsageBreak() {
    viewModelScope.launch {
      settingsRepo.updateUsageBreaker { it.copy(globalBreakUntilMillis = 0L) }
    }
  }

  fun setUsageRule(packageName: String, dailyLimitMinutes: Int, mindfulPause: Boolean) {
    viewModelScope.launch {
      usageBreaker.setRule(packageName, dailyLimitMinutes, mindfulPause)
    }
  }

  fun removeUsageRule(packageName: String) {
    viewModelScope.launch {
      usageBreaker.removeRule(packageName)
    }
  }

  fun createFolder(name: String, packages: List<String>) {
    viewModelScope.launch {
      foldersRepo.createFolder(name, packages)
      _statusMessage.value = "Folder created."
    }
  }

  fun updateFolder(folder: AppFolder) {
    viewModelScope.launch { foldersRepo.updateFolder(folder) }
  }

  fun deleteFolder(folderId: Long) {
    viewModelScope.launch { foldersRepo.deleteFolder(folderId) }
  }

  fun pinFolderAsHomeWidget(folder: AppFolder) {
    viewModelScope.launch {
      widgetHost.addBuiltInWidget(
        type = WidgetType.BUILTIN_APP_FOLDER,
        linkedFolderId = folder.id,
        customLabel = folder.name,
        showOnHome = true,
        placementArea = WidgetPlacementArea.HOME_SCREEN,
      )
      _statusMessage.value = "${folder.name} added to Main Screen widgets."
    }
  }

  fun evaluateSecretGesture(points: List<GesturePoint>, isTwoFingerTap: Boolean): Boolean {
    val cfg = uiState.value.settings.secretGesture
    if (!cfg.enabled) return false
    val matched =
      when {
        cfg.gestureType == SecretGestureType.TWO_FINGER_TAP && isTwoFingerTap -> true
        cfg.gestureType != SecretGestureType.TWO_FINGER_TAP && cachedSecretTemplate.isNotEmpty() -> {
          UnistrokeRecognizer.matchScore(points, cachedSecretTemplate) >= 0.72f
        }
        else -> false
      }
    if (matched) {
      triggerSecretGestureAction()
    }
    return matched
  }

  fun verifySecretRecoveryPin(pin: String): Boolean {
    val hash = cachedRecoveryHash ?: return false
    val ok = UnistrokeRecognizer.hashPin(pin.trim()) == hash
    if (ok) triggerSecretGestureAction()
    return ok
  }

  private fun triggerSecretGestureAction() {
    val cfg = uiState.value.settings.secretGesture
    when (cfg.action) {
      SecretGestureAction.REVEAL_HIDDEN_APPS ->
        navigateTo(LauncherRoute.PrivateVault("Hidden Apps", null))
      SecretGestureAction.OPEN_COLLECTION ->
        navigateTo(
          LauncherRoute.PrivateVault(
            "Private Collection",
            cfg.targetCollectionPackages.takeIf { it.isNotEmpty() },
          )
        )
      SecretGestureAction.OPEN_PRIVATE_SECTION ->
        navigateTo(LauncherRoute.CustomizeSection(CustomizeSectionId.HIDDEN_APPS))
    }
  }

  fun saveSecretGestureTemplate(
    type: SecretGestureType,
    rawPoints: List<GesturePoint>,
    recoveryPin: String?,
  ) {
    viewModelScope.launch {
      val normalized =
        if (type == SecretGestureType.TWO_FINGER_TAP) emptyList()
        else UnistrokeRecognizer.normalize(rawPoints)
      val pinHash = recoveryPin?.trim()?.takeIf { it.length >= 4 }?.let { UnistrokeRecognizer.hashPin(it) }
        ?: cachedRecoveryHash
      secretGestureDao.upsert(
        SecretGestureEntity(
          id = "primary",
          gestureType = type.name,
          normalizedPointsJson = UnistrokeRecognizer.serializePoints(normalized),
          recoveryPinHash = pinHash,
        )
      )
      settingsRepo.updateSecretGesture {
        it.copy(
          gestureType = type,
          hasRecordedGesture = type == SecretGestureType.TWO_FINGER_TAP || normalized.isNotEmpty(),
          hasRecoveryPin = pinHash != null,
        )
      }
      _statusMessage.value = "Secret gesture saved."
    }
  }

  fun saveCustomWallpaperFromUri(uri: Uri) {
    viewModelScope.launch(Dispatchers.IO) {
      val savedPath =
        runCatching {
          app.filesDir
            .listFiles { f -> f.name.startsWith("custom_wallpaper") && f.name.endsWith(".jpg") }
            ?.forEach { it.delete() }
          val dest = File(app.filesDir, "custom_wallpaper_${System.currentTimeMillis()}.jpg")
          app.contentResolver.openInputStream(uri)?.use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
          }
          dest.absolutePath
        }.getOrNull()

      if (savedPath != null) {
        com.example.ui.components.WallpaperBitmapCache.clearCustomEntries()
        settingsRepo.updateWallpaper {
          it.copy(source = WallpaperSource.CUSTOM_IMAGE, customUri = savedPath)
        }
      } else {
        _statusMessage.value = "Could not import selected image."
      }
    }
  }

  /**
   * Applies static bundled, custom photo, or a rendered gradient snapshot of the live preset
   * to the Android Home Screen, Lock Screen, or both via WallpaperManager.
   */
  fun applyWallpaperToSystemScreens(targetFlags: Int) {
    viewModelScope.launch(Dispatchers.IO) {
      val w = uiState.value.settings.wallpaper
      if (w.source == WallpaperSource.SYSTEM_LIVE) {
        _statusMessage.value = "Wallpaper source is already reading your system wallpaper."
        return@launch
      }
      val wm = WallpaperManager.getInstance(app)
      val bitmap: Bitmap? =
        when (w.source) {
          WallpaperSource.BUNDLED -> {
            val scene = BundledWallpaper.entries.firstOrNull { it.id == w.bundledId } ?: BundledWallpaper.F1_PADDOCK
            BitmapFactory.decodeResource(app.resources, scene.drawableResId)
          }
          WallpaperSource.CUSTOM_IMAGE -> {
            val path = w.customUri
            if (!path.isNullOrBlank() && File(path).exists()) {
              BitmapFactory.decodeFile(path)
            } else {
              null
            }
          }
          WallpaperSource.LIVE_CANVAS -> {
            val preset = LiveWallpaperPreset.entries.firstOrNull { it.id == w.livePresetId } ?: LiveWallpaperPreset.AURORA_SILK
            renderLivePresetStaticBitmap(preset)
          }
          WallpaperSource.SYSTEM_LIVE -> null
        }
      if (bitmap == null) {
        _statusMessage.value = "Could not load selected wallpaper image."
        return@launch
      }
      val applied =
        runCatching {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            wm.setBitmap(bitmap, null, true, targetFlags)
          } else {
            wm.setBitmap(bitmap)
          }
          true
        }.getOrDefault(false)
      bitmap.recycle()
      val targetName =
        when (targetFlags) {
          WallpaperManager.FLAG_LOCK -> "Lock Screen"
          WallpaperManager.FLAG_SYSTEM -> "System Home"
          else -> "System Home & Lock Screen"
        }
      _statusMessage.value =
        if (applied) {
          if (w.source == WallpaperSource.LIVE_CANVAS) {
            "Applied static color snapshot to $targetName (animated scenes run inside LAWNCHER Home)."
          } else {
            "Wallpaper applied to $targetName."
          }
        } else {
          "Android blocked setting wallpaper on $targetName. Check system permissions."
        }
    }
  }

  private fun renderLivePresetStaticBitmap(preset: LiveWallpaperPreset): Bitmap {
    val width = 1080
    val height = 2400
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val paint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          android.graphics.LinearGradient(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            intArrayOf(preset.primaryArgb.toInt(), preset.secondaryArgb.toInt(), preset.accentArgb.toInt()),
            floatArrayOf(0f, 0.65f, 1f),
            android.graphics.Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    return bmp
  }

  fun saveCustomAppIconFromUri(installedApp: InstalledApp, uri: Uri) {
    saveCroppedCustomAppIcon(installedApp, uri, offsetXFraction = 0f, offsetYFraction = 0f, zoomScale = 1f)
  }

  fun saveCroppedCustomAppIcon(
    installedApp: InstalledApp,
    uri: Uri,
    offsetXFraction: Float,
    offsetYFraction: Float,
    zoomScale: Float,
  ) {
    viewModelScope.launch(Dispatchers.IO) {
      val savedPath =
        runCatching {
          val decoded = decodeOrientedBitmapFromUri(uri, maxDim = 1024) ?: return@runCatching null
          val outSize = 256
          val target = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
          val canvas = Canvas(target)
          val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

          val srcW = decoded.width.toFloat()
          val srcH = decoded.height.toFloat()
          // Fit shortest side to cover the square crop viewport, then scale by user zoomScale
          val baseScale = maxOf(outSize / srcW, outSize / srcH) * zoomScale.coerceIn(1f, 4f)
          val drawnW = srcW * baseScale
          val drawnH = srcH * baseScale

          val maxShiftX = ((drawnW - outSize) / 2f).coerceAtLeast(0f)
          val maxShiftY = ((drawnH - outSize) / 2f).coerceAtLeast(0f)
          val left = (outSize - drawnW) / 2f + (offsetXFraction.coerceIn(-1f, 1f) * maxShiftX)
          val top = (outSize - drawnH) / 2f + (offsetYFraction.coerceIn(-1f, 1f) * maxShiftY)

          val dstRect = android.graphics.RectF(left, top, left + drawnW, top + drawnH)
          canvas.drawBitmap(decoded, null, dstRect, paint)
          decoded.recycle()

          val safeName = installedApp.packageName.replace('.', '_')
          app.filesDir
            .listFiles { f -> f.name.startsWith("icon_${safeName}") && f.name.endsWith(".png") }
            ?.forEach { it.delete() }
          val dest = File(app.filesDir, "icon_${safeName}_${System.currentTimeMillis()}.png")
          dest.outputStream().use { out ->
            target.compress(Bitmap.CompressFormat.PNG, 95, out)
          }
          target.recycle()
          dest.absolutePath
        }.getOrNull()
      if (savedPath != null) {
        appsRepo.setCustomIcon(installedApp, null, savedPath)
        _statusMessage.value = "Updated custom icon for ${installedApp.displayName}."
      } else {
        _statusMessage.value = "Could not process selected icon image."
      }
    }
  }

  fun saveCroppedFloatingButtonImage(
    uri: Uri,
    offsetXFraction: Float,
    offsetYFraction: Float,
    zoomScale: Float,
  ) {
    viewModelScope.launch(Dispatchers.IO) {
      val savedPath =
        runCatching {
          val decoded = decodeOrientedBitmapFromUri(uri, maxDim = 1024) ?: return@runCatching null
          val outSize = 256
          val target = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
          val canvas = Canvas(target)
          val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

          val srcW = decoded.width.toFloat()
          val srcH = decoded.height.toFloat()
          val baseScale = maxOf(outSize / srcW, outSize / srcH) * zoomScale.coerceIn(1f, 4f)
          val drawnW = srcW * baseScale
          val drawnH = srcH * baseScale

          val maxShiftX = ((drawnW - outSize) / 2f).coerceAtLeast(0f)
          val maxShiftY = ((drawnH - outSize) / 2f).coerceAtLeast(0f)
          val left = (outSize - drawnW) / 2f + (offsetXFraction.coerceIn(-1f, 1f) * maxShiftX)
          val top = (outSize - drawnH) / 2f + (offsetYFraction.coerceIn(-1f, 1f) * maxShiftY)

          val dstRect = android.graphics.RectF(left, top, left + drawnW, top + drawnH)
          canvas.drawBitmap(decoded, null, dstRect, paint)
          decoded.recycle()

          app.filesDir
            .listFiles { f -> f.name.startsWith("floating_btn_") && f.name.endsWith(".png") }
            ?.forEach { it.delete() }
          val dest = File(app.filesDir, "floating_btn_${System.currentTimeMillis()}.png")
          dest.outputStream().use { out ->
            target.compress(Bitmap.CompressFormat.PNG, 95, out)
          }
          cachedFloatingBtnPath = dest.absolutePath
          cachedFloatingBtnBitmap = target.asImageBitmap()
          dest.absolutePath
        }.getOrNull()
      if (savedPath != null) {
        settingsRepo.updateFloatingButton { it.copy(customImagePath = savedPath) }
        _statusMessage.value = "Updated Quick Access button image."
      } else {
        _statusMessage.value = "Could not process selected image (JPG, PNG, or WebP)."
      }
    }
  }

  fun clearFloatingButtonCustomImage() {
    viewModelScope.launch(Dispatchers.IO) {
      app.filesDir
        .listFiles { f -> f.name.startsWith("floating_btn_") && f.name.endsWith(".png") }
        ?.forEach { it.delete() }
      cachedFloatingBtnPath = null
      cachedFloatingBtnBitmap = null
      settingsRepo.updateFloatingButton { it.copy(customImagePath = null) }
      _statusMessage.value = "Reset Quick Access button to default icon."
    }
  }

  private fun decodeOrientedBitmapFromUri(uri: Uri, maxDim: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    app.contentResolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, bounds)
    }
    val rawW = bounds.outWidth
    val rawH = bounds.outHeight
    if (rawW <= 0 || rawH <= 0) return null

    var sample = 1
    while ((rawW / sample) > maxDim * 2 || (rawH / sample) > maxDim * 2) {
      sample *= 2
    }
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    val bmp =
      app.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, opts)
      } ?: return null

    val rotationDegrees =
      runCatching {
        app.contentResolver.openInputStream(uri)?.use { stream ->
          val exif = ExifInterface(stream)
          when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
          }
        } ?: 0f
      }.getOrDefault(0f)

    if (rotationDegrees == 0f) return bmp
    val matrix = Matrix().apply { postRotate(rotationDegrees) }
    val rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
    if (rotated != bmp) bmp.recycle()
    return rotated
  }

  fun saveCustomAppIconFromUrl(installedApp: InstalledApp, rawUrl: String) {
    val cleaned = rawUrl.trim()
    if (!cleaned.startsWith("https://", ignoreCase = true) && !cleaned.startsWith("http://", ignoreCase = true)) {
      _statusMessage.value = "Enter a valid http/https image URL."
      return
    }
    viewModelScope.launch(Dispatchers.IO) {
      val savedPath =
        runCatching {
          val conn = java.net.URL(cleaned).openConnection() as java.net.HttpURLConnection
          conn.connectTimeout = 8_000
          conn.readTimeout = 8_000
          conn.instanceFollowRedirects = true
          conn.setRequestProperty("User-Agent", "LAWNCHER/1.0")
          conn.inputStream.use { stream ->
            val bytes = stream.readBytes()
            if (bytes.isEmpty() || bytes.size > 4 * 1024 * 1024) return@runCatching null
            val decoded = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@runCatching null
            val maxDim = 192
            val scale = minOf(maxDim.toFloat() / decoded.width, maxDim.toFloat() / decoded.height, 1f)
            val scaled =
              if (scale < 1f) {
                android.graphics.Bitmap.createScaledBitmap(
                  decoded,
                  (decoded.width * scale).toInt().coerceAtLeast(1),
                  (decoded.height * scale).toInt().coerceAtLeast(1),
                  true,
                )
              } else {
                decoded
              }
            val safeName = installedApp.packageName.replace('.', '_')
            app.filesDir
              .listFiles { f -> f.name.startsWith("icon_${safeName}") && f.name.endsWith(".png") }
              ?.forEach { it.delete() }
            val dest = File(app.filesDir, "icon_${safeName}_${System.currentTimeMillis()}.png")
            dest.outputStream().use { out ->
              scaled.compress(android.graphics.Bitmap.CompressFormat.PNG, 95, out)
            }
            if (scaled != decoded) scaled.recycle()
            decoded.recycle()
            dest.absolutePath
          }
        }.getOrNull()

      if (savedPath != null) {
        appsRepo.setCustomIcon(installedApp, null, savedPath)
        _statusMessage.value = "Updated icon for ${installedApp.displayName}."
      } else {
        _statusMessage.value = "Could not download valid PNG/JPG/WebP icon from URL."
      }
    }
  }

  fun importThemeFromDocumentUri(uri: Uri) {
    viewModelScope.launch(Dispatchers.IO) {
      val raw =
        runCatching {
          app.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }.getOrNull()
      if (raw.isNullOrBlank()) {
        _statusMessage.value = "Could not read selected theme file."
        return@launch
      }
      val imported = settingsRepo.importThemeJson(raw)
      if (imported != null) {
        settingsRepo.applyTheme(imported)
        _statusMessage.value = "Uploaded & applied ${imported.name}."
      } else {
        _statusMessage.value = "Selected file is not valid LAWNCHER theme JSON."
      }
    }
  }

  fun importThemeFromUrl(rawUrl: String) {
    val cleaned = rawUrl.trim()
    if (!cleaned.startsWith("https://", ignoreCase = true) && !cleaned.startsWith("http://", ignoreCase = true)) {
      _statusMessage.value = "Enter a valid http/https theme JSON URL."
      return
    }
    viewModelScope.launch(Dispatchers.IO) {
      val jsonText =
        runCatching {
          val conn = URL(cleaned).openConnection() as HttpURLConnection
          conn.connectTimeout = 8_000
          conn.readTimeout = 8_000
          conn.instanceFollowRedirects = true
          conn.setRequestProperty("User-Agent", "LAWNCHER/1.0")
          conn.inputStream.bufferedReader().use { it.readText() }
        }.getOrNull()
      if (jsonText.isNullOrBlank()) {
        _statusMessage.value = "Could not download theme JSON from URL."
        return@launch
      }
      val imported = settingsRepo.importThemeJson(jsonText)
      if (imported != null) {
        settingsRepo.applyTheme(imported)
        _statusMessage.value = "Fetched & applied ${imported.name}."
      } else {
        _statusMessage.value = "Downloaded content is not valid LAWNCHER theme JSON."
      }
    }
  }

  fun checkOnlineUpdates() {
    _onlineUpdateStatus.value = "Checking GitHub releases..."
    viewModelScope.launch(Dispatchers.IO) {
      val result =
        runCatching {
          val conn = URL(LauncherLinks.GITHUB_RELEASES_API_URL).openConnection() as HttpURLConnection
          conn.connectTimeout = 8_000
          conn.readTimeout = 8_000
          conn.setRequestProperty("Accept", "application/vnd.github+json")
          conn.setRequestProperty("User-Agent", "LAWNCHER/1.0")
          val code = conn.responseCode
          if (code in 200..299) {
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name").ifBlank { json.optString("name", "latest") }
            "Latest release on GitHub: $tag"
          } else {
            val repoConn = URL("https://api.github.com/repos/san22112927-crypto/Lawn").openConnection() as HttpURLConnection
            repoConn.connectTimeout = 8_000
            repoConn.readTimeout = 8_000
            repoConn.setRequestProperty("Accept", "application/vnd.github+json")
            repoConn.setRequestProperty("User-Agent", "LAWNCHER/1.0")
            if (repoConn.responseCode in 200..299) {
              val repoJson = JSONObject(repoConn.inputStream.bufferedReader().use { it.readText() })
              val branch = repoJson.optString("default_branch", "main")
              "Connected to san22112927-crypto/Lawn ($branch)"
            } else {
              "GitHub returned HTTP $code"
            }
          }
        }.getOrElse { err ->
          "Offline or unreachable: ${err.message ?: "network error"}"
        }
      _onlineUpdateStatus.value = result
      _statusMessage.value = result
    }
  }

  fun setCustomAppIconShape(installedApp: InstalledApp, shape: WidgetShape?) {
    viewModelScope.launch {
      appsRepo.setCustomIconShape(installedApp, shape)
    }
  }

  fun addBuiltInWidget(
    type: WidgetType,
    stackGroupId: String? = null,
    page: Int = 0,
    showOnHome: Boolean = true,
    placementArea: WidgetPlacementArea =
      if (showOnHome) WidgetPlacementArea.HOME_SCREEN else WidgetPlacementArea.WIDGET_CLOSET,
  ) {
    viewModelScope.launch {
      val targetArea = placementArea
      var targetGroup = stackGroupId
      if (targetArea == WidgetPlacementArea.HOME_SCREEN && targetGroup == null) {
        val currentHome = uiState.value.homeWidgets
        if (currentHome.isNotEmpty()) {
          val existingGroup = currentHome.firstNotNullOfOrNull { it.stackGroupId } ?: "home_slot_1"
          currentHome.filter { it.stackGroupId.isNullOrBlank() }.forEachIndexed { idx, w ->
            widgetHost.updateWidgetLayout(w.copy(stackGroupId = existingGroup, stackOrder = idx))
          }
          targetGroup = existingGroup
        }
      }
      widgetHost.addBuiltInWidget(
        type = type,
        stackGroupId = targetGroup,
        page = page,
        showOnHome = targetArea == WidgetPlacementArea.HOME_SCREEN,
        placementArea = targetArea,
      )
      _statusMessage.value =
        when {
          targetGroup != null && targetArea == WidgetPlacementArea.HOME_SCREEN ->
            "${type.displayName} added to swipable main-screen widget."
          targetGroup != null -> "${type.displayName} added to Widget Closet stack."
          targetArea == WidgetPlacementArea.HOME_SCREEN ->
            "${type.displayName} placed on Main Screen (independent of Widget Closet)."
          else -> "${type.displayName} added to Widget Closet (independent of Main Screen)."
        }
    }
  }

  fun copyWidgetToArea(widget: PlacedWidget, targetArea: WidgetPlacementArea) {
    viewModelScope.launch {
      val ok = widgetHost.duplicateWidgetToArea(widget, targetArea)
      _statusMessage.value =
        if (ok) {
          "Copied ${widget.label} to ${targetArea.displayName}."
        } else {
          "Could not copy system widget automatically — add it directly inside ${targetArea.displayName}."
        }
    }
  }

  fun swapLeftWidgetOrder(a: PlacedWidget, b: PlacedWidget) {
    viewModelScope.launch { widgetHost.swapWidgetOrder(a, b) }
  }

  fun stackWidgetWithTarget(source: PlacedWidget, target: PlacedWidget) {
    viewModelScope.launch {
      widgetHost.stackWidgetWithTarget(source, target)
      _statusMessage.value = "Widgets stacked — swipe widget horizontally to switch."
    }
  }

  fun unstackWidget(widget: PlacedWidget) {
    viewModelScope.launch {
      widgetHost.unstackWidget(widget)
      _statusMessage.value = "Widget unstacked."
    }
  }

  fun pairBuiltInWidgetWithSlot(target: PlacedWidget, type: WidgetType) {
    viewModelScope.launch {
      val groupId = target.stackGroupId ?: "stack_${target.id}"
      if (target.stackGroupId == null) {
        widgetHost.updateWidgetLayout(target.copy(stackGroupId = groupId, stackOrder = 0))
      }
      widgetHost.addBuiltInWidget(
        type = type,
        stackGroupId = groupId,
        page = target.page,
        showOnHome = target.placementArea == WidgetPlacementArea.HOME_SCREEN,
        placementArea = target.placementArea,
      )
      _statusMessage.value = "${type.displayName} paired — swipe widget left or right to switch."
    }
  }

  fun saveBoundAndroidWidget(
    appWidgetId: Int,
    info: AppWidgetProviderInfo,
    stackGroupId: String? = null,
    page: Int = 0,
    showOnHome: Boolean = false,
    placementArea: WidgetPlacementArea =
      if (showOnHome) WidgetPlacementArea.HOME_SCREEN else WidgetPlacementArea.WIDGET_CLOSET,
  ) {
    viewModelScope.launch {
      val targetArea = placementArea
      var targetGroup = stackGroupId
      if (targetArea == WidgetPlacementArea.HOME_SCREEN && targetGroup == null) {
        val currentHome = uiState.value.homeWidgets
        if (currentHome.isNotEmpty()) {
          val existingGroup = currentHome.firstNotNullOfOrNull { it.stackGroupId } ?: "home_slot_1"
          currentHome.filter { it.stackGroupId.isNullOrBlank() }.forEachIndexed { idx, w ->
            widgetHost.updateWidgetLayout(w.copy(stackGroupId = existingGroup, stackOrder = idx))
          }
          targetGroup = existingGroup
        }
      }
      widgetHost.saveAndroidWidget(
        appWidgetId = appWidgetId,
        info = info,
        stackGroupId = targetGroup,
        page = page,
        showOnHome = targetArea == WidgetPlacementArea.HOME_SCREEN,
        placementArea = targetArea,
      )
      _statusMessage.value =
        when {
          targetGroup != null && targetArea == WidgetPlacementArea.HOME_SCREEN ->
            "Widget paired into swipable main-screen slot."
          targetGroup != null -> "Widget paired into Widget Closet slot."
          targetArea == WidgetPlacementArea.HOME_SCREEN -> "Widget added to Main Screen."
          else -> "Widget added to Widget Closet."
        }
    }
  }

  fun updatePlacedWidget(widget: PlacedWidget) {
    viewModelScope.launch {
      widgetHost.updateWidgetLayout(widget)
    }
  }

  fun removePlacedWidget(widget: PlacedWidget) {
    viewModelScope.launch { widgetHost.removeWidget(widget) }
  }

  fun openNotificationAccessSettings() {
    openAndroidSettings(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
  }

  fun openDefaultHomeSettings() {
    openAndroidSettings(Settings.ACTION_HOME_SETTINGS)
  }

  fun openAndroidSettings(action: String) {
    runCatching {
      val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      app.startActivity(intent)
    }.onFailure {
      _statusMessage.value = "Unable to open system settings screen."
    }
  }

  private fun checkIsDefaultHome(): Boolean {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolved = app.packageManager.resolveActivity(intent, 0)
    return resolved?.activityInfo?.packageName == app.packageName
  }
}

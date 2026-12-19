package com.example.ui.screens.customize

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Launch
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.R
import com.example.gesture.GesturePoint
import com.example.model.*
import com.example.security.BiometricAuthHelper
import com.example.util.LauncherLinks
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun SecretGestureSettingsScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val cfg = state.settings.secretGesture

  var recordedPoints by remember { mutableStateOf<List<GesturePoint>>(emptyList()) }
  var recoveryPin by remember { mutableStateOf("") }
  var testFeedback by remember { mutableStateOf<String?>(null) }

  StudioScaffold(title = "Secret Gesture", onBack = onBack) {
    StudioCard(
      title = "Privacy & Convenience Notice",
      subtitle = "Secret gestures conceal private shortcuts and hidden collections inside LAWNCHER. They do not hide installed apps from Android System Settings.",
    ) {
      LabeledSwitchRow(
        label = "Enable Secret Gesture Zone",
        checked = cfg.enabled,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateSecretGesture { it.copy(enabled = v) } }
        },
      )
      ChipSelectorRow(
        label = "Gesture Type",
        options = SecretGestureType.entries,
        selected = cfg.gestureType,
        labelProvider = { it.displayName },
        onSelect = { t ->
          scope.launch { viewModel.settingsRepo.updateSecretGesture { it.copy(gestureType = t) } }
        },
      )
      ChipSelectorRow(
        label = "Action on Match",
        options = SecretGestureAction.entries,
        selected = cfg.action,
        labelProvider = { it.displayName },
        onSelect = { a ->
          scope.launch { viewModel.settingsRepo.updateSecretGesture { it.copy(action = a) } }
        },
      )
      LabeledSwitchRow(
        label = "Haptic Feedback",
        checked = cfg.hapticFeedback,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateSecretGesture { it.copy(hapticFeedback = v) } }
        },
      )
      LabeledSwitchRow(
        label = "Subtle Stroke Trail",
        checked = cfg.visualTrailFeedback,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateSecretGesture { it.copy(visualTrailFeedback = v) } }
        },
      )
    }

    StudioCard(title = "Wallpaper Activation Area", subtitle = "Choose exact wallpaper zone where your gesture is recognized") {
      // Live Phone Frame Preview showing active secret gesture rectangle
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0B1220))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .testTag("secret_gesture_zone_preview"),
      ) {
        Canvas(modifier = Modifier.matchParentSize()) {
          val left = size.width * cfg.areaX.coerceIn(0f, 0.9f)
          val top = size.height * cfg.areaY.coerceIn(0f, 0.9f)
          val w = (size.width * cfg.areaWidth.coerceIn(0.1f, 1f)).coerceAtMost(size.width - left)
          val h = (size.height * cfg.areaHeight.coerceIn(0.1f, 1f)).coerceAtMost(size.height - top)
          drawRect(
            color = Color(0x3338BDF8),
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(w, h),
          )
          drawRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(w, h),
            style = Stroke(width = 3f),
          )
        }
        Text(
          text = if (cfg.enabled) "Active Zone (${(cfg.areaWidth * 100).roundToInt()}% × ${(cfg.areaHeight * 100).roundToInt()}%)" else "Gesture Disabled",
          color = Color.White.copy(alpha = 0.78f),
          style = MaterialTheme.typography.labelSmall,
          modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
        )
      }

      LabeledSliderRow(
        label = "Area Left",
        value = cfg.areaX * 100f,
        valueRange = 0f..70f,
        valueDisplay = "${(cfg.areaX * 100).roundToInt()}%",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateSecretGesture { it.copy(areaX = v / 100f) } }
        },
      )
      LabeledSliderRow(
        label = "Area Top",
        value = cfg.areaY * 100f,
        valueRange = 8f..75f,
        valueDisplay = "${(cfg.areaY * 100).roundToInt()}%",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateSecretGesture { it.copy(areaY = v / 100f) } }
        },
      )
      LabeledSliderRow(
        label = "Area Width",
        value = cfg.areaWidth * 100f,
        valueRange = 25f..100f,
        valueDisplay = "${(cfg.areaWidth * 100).roundToInt()}%",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateSecretGesture { it.copy(areaWidth = v / 100f) } }
        },
      )
      LabeledSliderRow(
        label = "Area Height",
        value = cfg.areaHeight * 100f,
        valueRange = 15f..70f,
        valueDisplay = "${(cfg.areaHeight * 100).roundToInt()}%",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateSecretGesture { it.copy(areaHeight = v / 100f) } }
        },
      )
    }

    if (cfg.gestureType != SecretGestureType.TWO_FINGER_TAP) {
      StudioCard(
        title = "Record Secret Gesture",
        subtitle = "Draw your letter, symbol, or movement pattern smoothly below, then save.",
      ) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(190.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(Color(0xFF0B1220))
              .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
              .pointerInput(Unit) {
                awaitEachGesture {
                  val down = awaitFirstDown()
                  val pts = mutableListOf(GesturePoint(down.position.x, down.position.y))
                  recordedPoints = pts
                  while (true) {
                    val ev = awaitPointerEvent()
                    val c = ev.changes.firstOrNull() ?: break
                    if (!c.pressed) {
                      c.consume()
                      break
                    }
                    pts.add(GesturePoint(c.position.x, c.position.y))
                    recordedPoints = pts.toList()
                    c.consume()
                  }
                }
              },
        ) {
          Canvas(modifier = Modifier.matchParentSize()) {
            if (recordedPoints.size >= 2) {
              val path = Path().apply {
                moveTo(recordedPoints.first().x, recordedPoints.first().y)
                recordedPoints.drop(1).forEach { lineTo(it.x, it.y) }
              }
              drawPath(
                path = path,
                color = Color(0xFF38BDF8),
                style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round),
              )
            }
          }
          if (recordedPoints.isEmpty()) {
            Text(
              "Draw here with one finger",
              color = Color(0xFF94A3B8),
              modifier = Modifier.align(Alignment.Center),
            )
          }
        }

        OutlinedTextField(
          value = recoveryPin,
          onValueChange = { recoveryPin = it },
          label = { Text("Recovery PIN (4+ digits, optional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          Button(
            onClick = {
              viewModel.saveSecretGestureTemplate(
                type = cfg.gestureType,
                rawPoints = recordedPoints,
                recoveryPin = recoveryPin.takeIf { it.length >= 4 },
              )
              testFeedback = "Saved! Test it on the Home screen."
            },
            enabled = recordedPoints.size >= 4,
            modifier = Modifier.weight(1f),
          ) {
            Text("Save Gesture")
          }
          OutlinedButton(
            onClick = { recordedPoints = emptyList() },
            modifier = Modifier.weight(1f),
          ) {
            Text("Clear")
          }
        }
        if (testFeedback != null) {
          Text(testFeedback!!, color = MaterialTheme.colorScheme.secondary)
        }
      }
    } else {
      StudioCard(title = "Two-Finger Tap Setup") {
        OutlinedTextField(
          value = recoveryPin,
          onValueChange = { recoveryPin = it },
          label = { Text("Recovery PIN (4+ digits, optional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Button(
          onClick = {
            viewModel.saveSecretGestureTemplate(
              type = SecretGestureType.TWO_FINGER_TAP,
              rawPoints = emptyList(),
              recoveryPin = recoveryPin.takeIf { it.length >= 4 },
            )
          },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Activate Two-Finger Tap Gesture")
        }
      }
    }

    if (cfg.action == SecretGestureAction.OPEN_COLLECTION) {
      StudioCard(title = "Private Collection Apps") {
        state.allApps.take(40).forEach { appItem ->
          val inCol = appItem.packageName in cfg.targetCollectionPackages
          LabeledSwitchRow(
            label = appItem.displayName,
            checked = inCol,
            onCheckedChange = { checked ->
              scope.launch {
                viewModel.settingsRepo.updateSecretGesture { current ->
                  val updated =
                    if (checked) current.targetCollectionPackages + appItem.packageName
                    else current.targetCollectionPackages - appItem.packageName
                  current.copy(targetCollectionPackages = updated)
                }
              }
            },
          )
        }
      }
    }
  }
}

@Composable
fun AppLockSettingsScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val activity = context as? FragmentActivity
  val scope = rememberCoroutineScope()
  val cfg = state.settings.appLock
  val bioAvailable =
    remember(activity, cfg.allowDeviceCredentialFallback) {
      activity != null && BiometricAuthHelper.isAuthenticationAvailable(activity, cfg.allowDeviceCredentialFallback)
    }

  StudioScaffold(title = "App Lock", onBack = onBack) {
    // Live App Lock Row & Biometric Prompt Preview
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      modifier = Modifier.fillMaxWidth().testTag("app_lock_preview"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          Icons.Rounded.Lock,
          contentDescription = null,
          tint = if (cfg.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (cfg.enabled) "Protected App Row Preview" else "App Lock Disabled",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = "Grace period: ${if (cfg.graceTimeoutSeconds == 0) "Always ask" else "${cfg.graceTimeoutSeconds}s"} • Fallback: ${if (cfg.allowDeviceCredentialFallback) "PIN/Device Lock" else "Biometric only"}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    StudioCard(
      title = "Launcher App Lock",
      subtitle = "Requires biometric or device-credential authentication before LAWNCHER opens protected apps. Note: Android does not let a standard launcher intercept launches from System Settings or Recents.",
    ) {
      Text(
        text = if (bioAvailable) "Biometric / Device Credential ready" else "No biometric or screen lock enrolled on device",
        color = if (bioAvailable) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
        fontWeight = FontWeight.Medium,
      )
      LabeledSwitchRow(
        label = "Enable App Lock",
        checked = cfg.enabled,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAppLock { it.copy(enabled = v) } }
        },
      )
      LabeledSwitchRow(
        label = "Allow PIN / Pattern / Password Fallback",
        checked = cfg.allowDeviceCredentialFallback,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAppLock { it.copy(allowDeviceCredentialFallback = v) } }
        },
      )
      LabeledSliderRow(
        label = "Re-lock Grace Period",
        value = cfg.graceTimeoutSeconds.toFloat(),
        valueRange = 0f..180f,
        valueDisplay = if (cfg.graceTimeoutSeconds == 0) "Always ask" else "${cfg.graceTimeoutSeconds}s",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAppLock { it.copy(graceTimeoutSeconds = v.roundToInt()) } }
        },
      )
    }

    StudioCard(title = "Protected Applications") {
      state.allApps.forEach { appItem ->
        LabeledSwitchRow(
          label = appItem.displayName,
          checked = appItem.isLocked,
          onCheckedChange = { locked ->
            scope.launch { viewModel.appsRepo.setLocked(appItem, locked) }
          },
        )
      }
    }
  }
}

@Composable
fun ZenModeSettingsScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val cfg = state.settings.zenMode
  val isEnforced = viewModel.zenManager.isZenCurrentlyEnforced(cfg)

  StudioScaffold(title = "Zen Mode", onBack = onBack) {
    // Live Zen Pill & Dimmed App Preview
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      modifier = Modifier.fillMaxWidth().testTag("zen_mode_preview"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (isEnforced) "Home Zen Pill Active Preview" else "Zen Focus Preview",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = "Duration: ${cfg.defaultDurationMinutes}m • Restricted apps show calm block notice",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        AssistChip(onClick = {}, label = { Text("Zen • ${cfg.defaultDurationMinutes}m") })
      }
    }

    StudioCard(
      title = "Focus Session",
      subtitle = "Within LAWNCHER, selected apps are cleanly paused during your Zen focus timers or daily quiet hours—all managed locally without extra permissions.",
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = if (isEnforced) "Zen Mode Active" else "Zen Mode Inactive",
            fontWeight = FontWeight.Bold,
            color = if (isEnforced) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
          )
          val rem = viewModel.zenManager.remainingMinutes(cfg)
          if (rem > 0) Text("$rem minute(s) remaining", style = MaterialTheme.typography.bodySmall)
        }
        Button(onClick = { viewModel.toggleZenModeQuick() }) {
          Text(if (cfg.active) "End Session" else "Start ${cfg.defaultDurationMinutes}m")
        }
      }

      LabeledSliderRow(
        label = "Session Duration",
        value = cfg.defaultDurationMinutes.toFloat(),
        valueRange = 10f..180f,
        valueDisplay = "${cfg.defaultDurationMinutes} min",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateZenMode { it.copy(defaultDurationMinutes = v.roundToInt()) } }
        },
      )

      LabeledSwitchRow(
        label = "Daily Quiet Schedule",
        description = "${cfg.scheduleStartHour}:00 to ${cfg.scheduleEndHour}:00",
        checked = cfg.scheduleEnabled,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateZenMode { it.copy(scheduleEnabled = v) } }
        },
      )

      if (cfg.scheduleEnabled) {
        LabeledSliderRow(
          label = "Schedule Start Hour",
          value = cfg.scheduleStartHour.toFloat(),
          valueRange = 0f..23f,
          valueDisplay = "${cfg.scheduleStartHour}:00",
          onValueChange = { v ->
            scope.launch { viewModel.settingsRepo.updateZenMode { it.copy(scheduleStartHour = v.roundToInt()) } }
          },
        )
        LabeledSliderRow(
          label = "Schedule End Hour",
          value = cfg.scheduleEndHour.toFloat(),
          valueRange = 0f..23f,
          valueDisplay = "${cfg.scheduleEndHour}:00",
          onValueChange = { v ->
            scope.launch { viewModel.settingsRepo.updateZenMode { it.copy(scheduleEndHour = v.roundToInt()) } }
          },
        )
      }
    }

    StudioCard(title = "Apps Paused in Zen Mode") {
      state.allApps.forEach { appItem ->
        LabeledSwitchRow(
          label = appItem.displayName,
          description = if (appItem.packageName in cfg.exceptionPackages) "In exceptions list" else null,
          checked = appItem.isZenRestricted,
          onCheckedChange = { restricted ->
            scope.launch { viewModel.appsRepo.setZenRestricted(appItem, restricted) }
          },
        )
      }
    }
  }
}

@Composable
fun HiddenAppsScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val scope = rememberCoroutineScope()

  StudioScaffold(title = "Hidden Apps (${state.hiddenApps.size})", onBack = onBack, scrollable = false) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surfaceContainer,
      modifier = Modifier.fillMaxWidth().testTag("hidden_apps_summary_preview"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("App Drawer Visibility Preview", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
          Text(
            text = "${state.visibleApps.size} visible in A–Z list • ${state.hiddenApps.size} hidden",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      }
    }

    if (state.hiddenApps.isEmpty()) {
      StudioCard(
        title = "No Hidden Applications",
        subtitle = "Long-press any app in the application list to hide it from the main list.",
      ) {}
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("hidden_apps_lazy_list"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
      ) {
        items(state.hiddenApps, key = { it.key }) { appItem ->
          val iconBmp = remember(appItem.key, state.iconCacheVersion) { viewModel.getCachedAppIcon(appItem) }
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (iconBmp != null) {
                Image(bitmap = iconBmp, contentDescription = null, modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)))
              } else {
                Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(28.dp))
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(appItem.displayName, fontWeight = FontWeight.Medium)
                Text(
                  appItem.packageName,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              TextButton(
                onClick = {
                  scope.launch { viewModel.appsRepo.setHidden(appItem, false) }
                }
              ) {
                Text("Unhide")
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun GeneralSettingsScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val gen = state.settings.general

  StudioScaffold(title = "General Settings", onBack = onBack) {
    StudioCard(
      title = "LAWNCHER Official Website & Online",
      subtitle = "Connect to the official LAWNCHER web hub, inspect source releases on GitHub, or sync online themes & icons.",
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Image(
          painter = painterResource(R.drawable.lawncher_logo),
          contentDescription = "LAWNCHER logo",
          contentScale = ContentScale.Crop,
          modifier = Modifier.size(48.dp).clip(CircleShape),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text("LAWNCHER", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text(
            "Open-source Android launcher • Compose + Material 3",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Button(
          onClick = { LauncherLinks.openExternalUrl(context, LauncherLinks.OFFICIAL_WEBSITE_URL) },
          modifier = Modifier.weight(1f).testTag("general_official_website_btn"),
        ) {
          Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Official Website")
        }
        OutlinedButton(
          onClick = { LauncherLinks.openExternalUrl(context, LauncherLinks.GITHUB_REPO_URL) },
          modifier = Modifier.weight(1f).testTag("general_github_repo_btn"),
        ) {
          Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("GitHub")
        }
      }

      OutlinedButton(
        onClick = { viewModel.checkOnlineUpdates() },
        modifier = Modifier.fillMaxWidth().testTag("check_updates_btn"),
      ) {
        Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Check Online Updates")
      }
      state.onlineUpdateStatus?.let { status ->
        Text(
          text = status,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }

    StudioCard(title = "Default Home Launcher") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (state.isDefaultHome) "LAWNCHER is Default Home" else "Not set as Default Home",
          fontWeight = FontWeight.Medium,
          color = if (state.isDefaultHome) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
        )
        FilledTonalButton(onClick = { viewModel.openDefaultHomeSettings() }) {
          Text("Change")
        }
      }
    }

    StudioCard(title = "Interactions & Accessibility") {
      ChipSelectorRow(
        label = "Empty Wallpaper Tap Action",
        options = WallpaperTapAction.entries,
        selected = gen.wallpaperTapAction,
        labelProvider = { it.displayName },
        onSelect = { action ->
          scope.launch { viewModel.settingsRepo.updateGeneral { it.copy(wallpaperTapAction = action) } }
        },
      )
      ChipSelectorRow(
        label = "Welcome Chime on Launch",
        options = WelcomeSoundStyle.entries,
        selected = gen.welcomeSound,
        labelProvider = { it.displayName },
        onSelect = { style ->
          scope.launch {
            viewModel.settingsRepo.updateGeneral { it.copy(welcomeSound = style) }
            if (style != WelcomeSoundStyle.OFF) {
              viewModel.playWelcomeChimeIfEnabled(forcePreview = true)
            }
          }
        },
      )
      OutlinedButton(
        onClick = { viewModel.playWelcomeChimeIfEnabled(forcePreview = true) },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.Rounded.GraphicEq, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Preview Warm Welcome Chime")
      }
      LabeledSwitchRow(
        label = "Haptic Feedback",
        checked = gen.hapticFeedback,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateGeneral { it.copy(hapticFeedback = v) } }
        },
      )
      LabeledSwitchRow(
        label = "High Contrast UI Accents",
        checked = gen.highContrastMode,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateGeneral { it.copy(highContrastMode = v) } }
        },
      )
    }

    StudioCard(title = "Maintenance & Privacy") {
      LabeledSwitchRow(
        label = "Onboarding Ambient Soundtrack",
        description = "Plays soft procedural audio only during the welcome tour",
        checked = gen.onboardingAudioEnabled,
        onCheckedChange = { enabled ->
          viewModel.setOnboardingAudioEnabled(enabled)
        },
      )
      OutlinedButton(
        onClick = { viewModel.relaunchOnboarding() },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.Rounded.PlayCircleOutline, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Replay Welcome Tour")
      }
      Text(
        "LAWNCHER stores your preferences, custom icons, themes, and gesture templates locally on your device. Internet access is only used when you fetch theme JSONs, download icon images, open links, or check GitHub releases.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        "Android OS Scope: Static wallpapers and gradients can sync directly to System Home & Lock Screen from Wallpaper Studio, while the Android System Recent Apps switcher background is controlled strictly by the OS / SystemUI.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      OutlinedButton(
        onClick = {
          scope.launch {
            viewModel.settingsRepo.resetVisualSettings()
            viewModel.showStatus("Visual settings reset to Glacial Minimal defaults.")
          }
        },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("Reset Visual Customization")
      }
    }
  }
}

@Composable
fun PrivateVaultScreen(
  title: String,
  filterPackages: Set<String>?,
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val activity = context as? FragmentActivity
  val itemsToShow =
    remember(state.allApps, filterPackages) {
      if (filterPackages != null) {
        state.allApps.filter { it.packageName in filterPackages }
      } else {
        state.hiddenApps
      }
    }

  StudioScaffold(title = title, onBack = onBack, scrollable = false) {
    if (itemsToShow.isEmpty()) {
      StudioCard(
        title = "Nothing in $title",
        subtitle = "Hide apps from the main list or add apps to your private collection in Secret Gesture settings.",
      ) {}
    } else {
      LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(itemsToShow, key = { it.key }) { appItem ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { viewModel.launchAppWithChecks(appItem, activity) },
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(appItem.displayName, fontWeight = FontWeight.Medium)
              Icon(Icons.AutoMirrored.Rounded.Launch, contentDescription = "Open ${appItem.displayName}")
            }
          }
        }
      }
    }
  }
}

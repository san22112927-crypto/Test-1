package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.apps.IconPackHelper
import com.example.model.*
import com.example.ui.theme.toComposeFontWeight
import com.example.ui.theme.toFontFamily
import java.io.File
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext

private sealed interface DrawerListEntry {
  val key: String
  val letter: String

  data class SectionHeader(val sectionLetter: String) : DrawerListEntry {
    override val key: String = "hdr_$sectionLetter"
    override val letter: String = sectionLetter
  }

  data class AppEntry(val app: InstalledApp, val appPos: Int) : DrawerListEntry {
    override val key: String = "app_${app.key}"
    override val letter: String = app.indexLetter
  }

  data object SafetyEntry : DrawerListEntry {
    override val key: String = "launcher_safety_app_row"
    override val letter: String = "S"
  }

  data object CustomizeEntry : DrawerListEntry {
    override val key: String = "launcher_customize_app_row"
    override val letter: String = "S"
  }
}

@Composable
fun AppListOverlay(
  visible: Boolean,
  apps: List<InstalledApp>,
  allApps: List<InstalledApp>,
  iconCacheVersion: Int,
  appListSettings: AppListSettings,
  alphabetSettings: AlphabetNavSettings,
  notificationSettings: NotificationSettings,
  notificationSummaries: Map<String, AppNotificationSummary>,
  targetLetterFilter: String?,
  scrubLetterState: State<String?>,
  scrubRequestSeq: Int,
  onFirstVisibleLetterChanged: (String?) -> Unit,
  onClearLetterFilter: () -> Unit,
  onClose: () -> Unit,
  onOpenCustomize: () -> Unit,
  onOpenSafety: () -> Unit = onOpenCustomize,
  onLaunchApp: (InstalledApp) -> Unit,
  onLaunchShortcut: (AppShortcutInfo) -> Unit,
  onGetCachedIcon: (InstalledApp) -> ImageBitmap?,
  onLoadShortcuts: suspend (String) -> List<AppShortcutInfo>,
  onRenameApp: (InstalledApp, String?) -> Unit,
  onHideApp: (InstalledApp) -> Unit,
  onSetCustomIcon: (InstalledApp, String?, android.net.Uri?) -> Unit,
  onSaveCroppedIcon: ((InstalledApp, android.net.Uri, Float, Float, Float) -> Unit)? = null,
  onImportIconUrl: (InstalledApp, String) -> Unit = { _, _ -> },
  onSetCustomIconShape: (InstalledApp, WidgetShape?) -> Unit = { _, _ -> },
  onAppInfo: (InstalledApp) -> Unit,
  onUninstall: (InstalledApp) -> Unit,
  onSendInlineReply: (String, String) -> Boolean,
  modifier: Modifier = Modifier,
) {
  val enterAnim =
    when (appListSettings.animation) {
      ListAnimation.FLUID_FADE -> fadeIn(tween(110))
      ListAnimation.SLIDE_FROM_EDGE -> slideInHorizontally(tween(130)) { it / 4 } + fadeIn(tween(110))
      ListAnimation.SCALE_POP -> scaleIn(tween(120), initialScale = 0.97f) + fadeIn(tween(100))
      ListAnimation.NONE -> fadeIn(tween(0))
    }
  val exitAnim =
    when (appListSettings.animation) {
      ListAnimation.SLIDE_FROM_EDGE -> slideOutHorizontally(tween(110)) { it / 4 } + fadeOut(tween(100))
      else -> fadeOut(tween(100))
    }

  AnimatedVisibility(visible = visible, enter = enterAnim, exit = exitAnim, modifier = modifier) {
    val appsByPkg = remember(allApps) { allApps.associateBy { it.packageName } }
    // Always keep the full A-Z list continuous so opening or tapping a letter jumps cleanly without hiding other apps.
    val orderedApps =
      remember(apps, appListSettings.listOrder) {
        if (appListSettings.listOrder == AppListOrder.REVERSE_ALPHABETICAL) {
          apps.sortedByDescending { it.displayName.lowercase() }
        } else {
          apps
        }
      }

    val drawerEntries =
      remember(orderedApps, appListSettings.showSectionHeaders, appListSettings.listOrder) {
        val groups = orderedApps.groupBy { it.indexLetter }
        val orderedLetters =
          buildList {
            val baseOrder =
              if (appListSettings.listOrder == AppListOrder.REVERSE_ALPHABETICAL) {
                listOf("#") + ('Z' downTo 'A').map { it.toString() }
              } else {
                ('A'..'Z').map { it.toString() } + listOf("#")
              }
            baseOrder.forEach { l ->
              if (groups.containsKey(l) || l == "S") {
                add(l)
              }
            }
          }
        var appPosCounter = 0
        buildList {
          orderedLetters.forEach { letter ->
            if (appListSettings.showSectionHeaders) {
              add(DrawerListEntry.SectionHeader(letter))
            }
            val appsInLetter = groups[letter].orEmpty()
            if (letter == "S") {
              // Place Safety & Settings neatly inside the 'S' alphabet block
              val allInS =
                appsInLetter.sortedWith(
                  if (appListSettings.listOrder == AppListOrder.REVERSE_ALPHABETICAL) {
                    compareByDescending { it.displayName.lowercase() }
                  } else {
                    compareBy { it.displayName.lowercase() }
                  }
                )
              var insertedSafety = false
              var insertedSettings = false
              allInS.forEach { appItem ->
                val lower = appItem.displayName.lowercase()
                if (!insertedSafety && lower > "safety") {
                  add(DrawerListEntry.SafetyEntry)
                  insertedSafety = true
                }
                if (!insertedSettings && lower > "settings") {
                  add(DrawerListEntry.CustomizeEntry)
                  insertedSettings = true
                }
                add(DrawerListEntry.AppEntry(appItem, appPosCounter++))
              }
              if (!insertedSafety) add(DrawerListEntry.SafetyEntry)
              if (!insertedSettings) add(DrawerListEntry.CustomizeEntry)
            } else {
              appsInLetter.forEach { appItem ->
                add(DrawerListEntry.AppEntry(appItem, appPosCounter++))
              }
            }
          }
        }
      }

    val letterFirstIndex =
      remember(drawerEntries) {
        buildMap {
          drawerEntries.forEachIndexed { idx, entry ->
            putIfAbsent(entry.letter, idx)
          }
        }
      }

    fun resolveNearestIndex(targetLetter: String): Int {
      letterFirstIndex[targetLetter]?.let { return it }
      val fallback =
        if (appListSettings.listOrder == AppListOrder.REVERSE_ALPHABETICAL) {
          drawerEntries.indexOfFirst { it.letter <= targetLetter }
        } else {
          drawerEntries.indexOfFirst { it.letter >= targetLetter }
        }
      return if (fallback >= 0) fallback else drawerEntries.lastIndex
    }

    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val currentOnFirstVisibleLetterChanged by rememberUpdatedState(onFirstVisibleLetterChanged)
    val currentOnClose by rememberUpdatedState(onClose)

    LaunchedEffect(visible, targetLetterFilter, drawerEntries.isEmpty()) {
      if (visible && !targetLetterFilter.isNullOrBlank() && drawerEntries.isNotEmpty()) {
        val targetIdx = resolveNearestIndex(targetLetterFilter)
        if (targetIdx >= 0) {
          listState.scrollToItem(targetIdx)
        }
      }
    }
    LaunchedEffect(visible, scrubRequestSeq, drawerEntries.isEmpty()) {
      val requestedLetter = scrubLetterState.value
      if (visible && requestedLetter != null && drawerEntries.isNotEmpty()) {
        val targetIdx = resolveNearestIndex(requestedLetter)
        if (targetIdx >= 0) {
          listState.scrollToItem(targetIdx)
        }
      }
    }
    LaunchedEffect(visible, drawerEntries) {
      if (visible && drawerEntries.isNotEmpty()) {
        snapshotFlow { scrubLetterState.value }
          .distinctUntilChanged()
          .collect { letter ->
            if (letter != null) {
              val targetIdx = resolveNearestIndex(letter)
              if (targetIdx >= 0) {
                listState.scrollToItem(targetIdx)
              }
            }
          }
      }
    }

    val scrubCenterIndexState =
      remember(drawerEntries, letterFirstIndex) {
        derivedStateOf {
          val letter = scrubLetterState.value ?: return@derivedStateOf -1
          resolveNearestIndex(letter)
        }
      }

    LaunchedEffect(visible, drawerEntries) {
      if (visible) {
        snapshotFlow { drawerEntries.getOrNull(listState.firstVisibleItemIndex)?.letter }
          .distinctUntilChanged()
          .collect { letter ->
            currentOnFirstVisibleLetterChanged(letter)
          }
      }
    }

    var activeActionApp by remember { mutableStateOf<InstalledApp?>(null) }
    var loadedShortcuts by remember { mutableStateOf<List<AppShortcutInfo>>(emptyList()) }
    var renameTargetApp by remember { mutableStateOf<InstalledApp?>(null) }
    var iconPickerAppKey by remember { mutableStateOf<String?>(null) }
    var expandedNotifApps by remember { mutableStateOf<Set<String>>(emptySet()) }
    var sheetNotifSummary by remember { mutableStateOf<Pair<InstalledApp, AppNotificationSummary>?>(null) }

    LaunchedEffect(activeActionApp?.packageName) {
      val pkg = activeActionApp?.packageName
      loadedShortcuts = if (pkg != null) onLoadShortcuts(pkg) else emptyList()
    }

    val baseBgColor = appListSettings.backgroundColorArgb.toComposeColor()
    val bgAlpha = appListSettings.backgroundAlpha.coerceIn(0f, 0.95f)
    val scrimBrush =
      remember(baseBgColor, bgAlpha) {
        if (bgAlpha <= 0.01f) {
          null
        } else {
          Brush.verticalGradient(
            listOf(
              baseBgColor.copy(alpha = (bgAlpha * 0.78f).coerceIn(0f, 0.95f)),
              baseBgColor.copy(alpha = bgAlpha),
              baseBgColor.copy(alpha = (bgAlpha + 0.06f).coerceAtMost(0.95f)),
            )
          )
        }
      }
    val textColor = appListSettings.textColorArgb.toComposeColor().copy(alpha = appListSettings.textAlpha.coerceIn(0.2f, 1f))
    val fontFamily = appListSettings.font.toFontFamily()
    val accentColor = alphabetSettings.activeColorArgb.toComposeColor()
    val waveOffsetPx =
      with(density) { 22.dp.toPx() } *
        (if (alphabetSettings.position == AlphabetPosition.RIGHT) -1f else 1f)
    val crispTextShadow =
      remember(bgAlpha) {
        if (bgAlpha < 0.45f) {
          Shadow(color = Color.Black.copy(alpha = 0.78f), offset = Offset(0f, 1.5f), blurRadius = 8f)
        } else {
          null
        }
      }

    val closeDragPx = with(density) { 48.dp.toPx() }
    val closeFlingPx = with(density) { 420.dp.toPx() }
    Box(
      modifier =
        Modifier.fillMaxSize()
          .then(if (scrimBrush != null) Modifier.background(scrimBrush) else Modifier)
          .pointerInput(closeDragPx, closeFlingPx) {
            val velocityTracker = VelocityTracker()
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              velocityTracker.resetTracking()
              velocityTracker.addPosition(down.uptimeMillis, down.position)
              var totalDx = 0f
              var totalDy = 0f
              while (true) {
                val event = awaitPointerEvent(PointerEventPass.Final)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                velocityTracker.addPosition(change.uptimeMillis, change.position)
                if (!change.pressed) {
                  val vx = velocityTracker.calculateVelocity().x
                  if (abs(totalDx) > 18f && abs(totalDx) > abs(totalDy) * 1.2f && abs(vx) >= closeFlingPx) {
                    currentOnClose()
                  }
                  break
                }
                totalDx += change.position.x - change.previousPosition.x
                totalDy += change.position.y - change.previousPosition.y
                if (abs(totalDx) > closeDragPx && abs(totalDx) > abs(totalDy) * 1.35f) {
                  change.consume()
                  currentOnClose()
                  break
                }
              }
            }
          }
          .systemBarsPadding()
          .testTag("app_list_overlay")
    ) {
      val horizontalPaddingStart =
        if (alphabetSettings.enabled && alphabetSettings.position == AlphabetPosition.LEFT) 58.dp else 18.dp
      val horizontalPaddingEnd =
        if (alphabetSettings.enabled && alphabetSettings.position == AlphabetPosition.RIGHT) 58.dp else 18.dp

      LazyColumn(
        state = listState,
        reverseLayout = appListSettings.listOrder == AppListOrder.BOTTOM_UP,
        modifier = Modifier.fillMaxSize().testTag("app_drawer_list"),
        contentPadding = PaddingValues(start = horizontalPaddingStart, end = horizontalPaddingEnd, top = 10.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(appListSettings.spacingDp.dp),
      ) {
        if (orderedApps.isEmpty()) {
          item(key = "empty_notice_banner") {
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(Icons.Rounded.Apps, contentDescription = null, tint = textColor.copy(alpha = 0.7f), modifier = Modifier.size(38.dp))
              Spacer(Modifier.height(8.dp))
              Text(
                text = stringResource(R.string.app_list_empty_title),
                style = TextStyle(fontFamily = fontFamily, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = textColor, shadow = crispTextShadow),
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.app_list_empty_subtitle),
                style = TextStyle(fontFamily = fontFamily, fontSize = 12.sp, color = textColor.copy(alpha = 0.78f), shadow = crispTextShadow, textAlign = TextAlign.Center),
              )
            }
          }
        }

        itemsIndexed(
          items = drawerEntries,
          key = { _, entry -> entry.key },
        ) { entryIdx, entry ->
          when (entry) {
            is DrawerListEntry.SectionHeader -> {
              AlphabetSectionBlockHeader(
                letter = entry.sectionLetter,
                settings = appListSettings,
                accentColor = accentColor,
                textShadow = crispTextShadow,
              )
            }
            is DrawerListEntry.SafetyEntry -> {
              LauncherSystemAppRow(
                label = "Safety & Wellbeing",
                icon = Icons.Rounded.Shield,
                iconKey = "doodle:bolt",
                settings = appListSettings,
                accentColor = accentColor,
                textShadow = crispTextShadow,
                testTagName = "open_safety_button",
                onClick = onOpenSafety,
              )
            }
            is DrawerListEntry.CustomizeEntry -> {
              LauncherSystemAppRow(
                label = "Settings & Customize",
                icon = Icons.Rounded.Tune,
                iconKey = "doodle:palette",
                settings = appListSettings,
                accentColor = accentColor,
                textShadow = crispTextShadow,
                testTagName = "open_customize_button",
                onClick = onOpenCustomize,
              )
            }
            is DrawerListEntry.AppEntry -> {
              val appItem = entry.app
              val summary =
                if (notificationSettings.showSummariesInAppList) notificationSummaries[appItem.packageName]
                else null
              val hidePreview =
                appItem.hideNotificationPreview
                  ?: (notificationSettings.defaultPrivacy != NotificationPrivacyDefault.SHOW_PREVIEW)

              val clonedTarget =
                if (appItem.customIconKey?.startsWith("clone:") == true) {
                  val clonePkg = appItem.customIconKey.removePrefix("clone:")
                  appsByPkg[clonePkg]
                } else null
              val cachedIcon =
                remember(appItem.key, appItem.customIconKey, appItem.customIconUri, clonedTarget?.key, iconCacheVersion) {
                  if (clonedTarget != null) onGetCachedIcon(clonedTarget)
                  else onGetCachedIcon(appItem)
                }

              AppRowItem(
                app = appItem,
                rowIndex = entryIdx,
                cachedIcon = cachedIcon,
                iconCacheVersion = iconCacheVersion,
                sectionHeaderLetter = null,
                settings = appListSettings,
                accentColor = accentColor,
                textShadow = crispTextShadow,
                scrubCenterIndexState = scrubCenterIndexState,
                waveMaxTranslationPx = waveOffsetPx,
                summary = summary,
                hideNotificationPreview = hidePreview,
                isExpandedNotification = appItem.packageName in expandedNotifApps,
                onClick = { onLaunchApp(appItem) },
                onLongClick = { activeActionApp = appItem },
                onMoreNotification = {
                  when (notificationSettings.moreAction) {
                    NotificationMoreAction.EXPAND_IN_LIST -> {
                      expandedNotifApps =
                        if (appItem.packageName in expandedNotifApps) expandedNotifApps - appItem.packageName
                        else expandedNotifApps + appItem.packageName
                    }
                    NotificationMoreAction.OPEN_INLINE_SHEET -> {
                      if (summary != null) sheetNotifSummary = appItem to summary
                    }
                    NotificationMoreAction.OPEN_APP -> onLaunchApp(appItem)
                  }
                },
              )
            }
          }
        }
      }
    }

    // Long-press app action dialog
    activeActionApp?.let { target ->
      AlertDialog(
        onDismissRequest = { activeActionApp = null },
        title = { Text(target.displayName) },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (loadedShortcuts.isNotEmpty()) {
              Text("App Shortcuts", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
              loadedShortcuts.forEach { sc ->
                TextButton(
                  onClick = { activeActionApp = null; onLaunchShortcut(sc) },
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text(sc.shortLabel, modifier = Modifier.weight(1f))
                }
              }
              HorizontalDivider()
            }

            ActionMenuRow(Icons.Rounded.Edit, "Rename Display Name") {
              activeActionApp = null
              renameTargetApp = target
            }
            ActionMenuRow(Icons.Rounded.Brush, "Modify Icon / Packs / URL") {
              activeActionApp = null
              iconPickerAppKey = target.key
            }
            ActionMenuRow(Icons.Rounded.VisibilityOff, "Hide Application") {
              activeActionApp = null
              onHideApp(target)
            }
            ActionMenuRow(Icons.Rounded.Info, "App Info") {
              activeActionApp = null
              onAppInfo(target)
            }
            if (!target.isSystemApp) {
              ActionMenuRow(Icons.Rounded.DeleteOutline, "Uninstall") {
                activeActionApp = null
                onUninstall(target)
              }
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { activeActionApp = null }) { Text("Close") }
        },
      )
    }

    renameTargetApp?.let { target ->
      var newName by remember(target.key) { mutableStateOf(target.displayName) }
      AlertDialog(
        onDismissRequest = { renameTargetApp = null },
        title = { Text("Rename ${target.label}") },
        text = {
          OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Displayed Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        },
        confirmButton = {
          TextButton(onClick = { onRenameApp(target, newName); renameTargetApp = null }) { Text("Save") }
        },
        dismissButton = {
          Row {
            TextButton(onClick = { onRenameApp(target, null); renameTargetApp = null }) { Text("Reset") }
            TextButton(onClick = { renameTargetApp = null }) { Text("Cancel") }
          }
        },
      )
    }

    // Per-App Icon Modification Dialog (Online URL / Play Store Packs / Symbols / Doodles / Clone / Shape)
    val iconPickerTarget =
      remember(iconPickerAppKey, allApps, apps) {
        iconPickerAppKey?.let { key ->
          allApps.firstOrNull { it.key == key } ?: apps.firstOrNull { it.key == key }
        }
      }
    iconPickerTarget?.let { target ->
      AppIconCustomizerDialog(
        app = target,
        allApps = allApps,
        iconCacheVersion = iconCacheVersion,
        onGetCachedIcon = onGetCachedIcon,
        onSetCustomIcon = onSetCustomIcon,
        onSaveCroppedIcon = onSaveCroppedIcon,
        onImportIconUrl = onImportIconUrl,
        onSetCustomIconShape = onSetCustomIconShape,
        onDismiss = { iconPickerAppKey = null },
      )
    }

    sheetNotifSummary?.let { (targetApp, summary) ->
      var replyText by remember { mutableStateOf("") }
      AlertDialog(
        onDismissRequest = { sheetNotifSummary = null },
        title = { Text("${targetApp.displayName} • ${summary.senderOrTitle}") },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(summary.previewText.ifBlank { "${summary.messageCount} unread message(s)" })
            Text(
              "${summary.messageCount} message(s) • ${summary.conversationCount} conversation(s)",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (notificationSettings.inlineReplyEnabled && summary.hasReplyAction) {
              OutlinedTextField(value = replyText, onValueChange = { replyText = it }, label = { Text("Quick reply") }, modifier = Modifier.fillMaxWidth())
            }
          }
        },
        confirmButton = {
          Row {
            if (notificationSettings.inlineReplyEnabled && summary.hasReplyAction) {
              TextButton(onClick = { if (onSendInlineReply(targetApp.packageName, replyText)) sheetNotifSummary = null }) {
                Text("Send Reply")
              }
            }
            TextButton(onClick = { sheetNotifSummary = null; onLaunchApp(targetApp) }) { Text("Open App") }
          }
        },
        dismissButton = { TextButton(onClick = { sheetNotifSummary = null }) { Text("Close") } },
      )
    }
  }
}

@Composable
private fun AlphabetSectionBlockHeader(
  letter: String,
  settings: AppListSettings,
  accentColor: Color,
  textShadow: Shadow?,
) {
  val fontFamily = settings.font.toFontFamily()
  val horizontalArrangement =
    when (settings.alignment) {
      ListAlignment.START -> Arrangement.Start
      ListAlignment.CENTER -> Arrangement.Center
      ListAlignment.END -> Arrangement.End
    }
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = horizontalArrangement,
    modifier =
      Modifier.fillMaxWidth()
        .padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 2.dp)
        .testTag("section_header_$letter"),
  ) {
    Text(
      text = letter,
      style =
        TextStyle(
          fontFamily = fontFamily,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.6.sp,
          color = accentColor,
          shadow = textShadow,
        ),
      modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
    )
  }
}

@Composable
private fun LauncherSystemAppRow(
  label: String,
  icon: ImageVector,
  iconKey: String,
  settings: AppListSettings,
  accentColor: Color,
  textShadow: Shadow?,
  testTagName: String,
  onClick: () -> Unit,
) {
  val fontFamily = settings.font.toFontFamily()
  val textColor = settings.textColorArgb.toComposeColor().copy(alpha = settings.textAlpha.coerceIn(0.2f, 1f))
  val customWeight = settings.fontWeight.toComposeFontWeight()
  val iconSize = settings.iconSizeDp.coerceIn(22f, 58f).dp
  val iconShape =
    if (settings.iconStyle == AppIconStyle.MINIMAL_CIRCLE) CircleShape
    else RoundedCornerShape(settings.iconCornerRadiusDp.coerceIn(0f, 28f).dp)
  val horizontalAlign =
    when (settings.alignment) {
      ListAlignment.START -> Alignment.Start
      ListAlignment.CENTER -> Alignment.CenterHorizontally
      ListAlignment.END -> Alignment.End
    }

  val iconBadge: @Composable () -> Unit = {
    if (settings.iconStyle == AppIconStyle.DOODLED || settings.iconStyle == AppIconStyle.OUTLINE_MONO || settings.iconStyle == AppIconStyle.PIXEL_MONO) {
      Box(
        modifier = Modifier.size(iconSize).clip(iconShape).background(textColor.copy(alpha = 0.12f)).border(1.dp, textColor.copy(alpha = 0.22f), iconShape),
        contentAlignment = Alignment.Center,
      ) {
        DoodledGlyphCanvas(
          iconKey = iconKey,
          tint = textColor,
          iconStyle = settings.iconStyle,
          modifier = Modifier.size((settings.iconSizeDp * 0.72f).coerceIn(16f, 46f).dp),
        )
      }
    } else {
      Box(
        modifier =
          Modifier.size(iconSize)
            .clip(iconShape)
            .background(accentColor.copy(alpha = 0.20f))
            .border(1.dp, accentColor.copy(alpha = 0.45f), iconShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = textColor,
          modifier = Modifier.size((settings.iconSizeDp * 0.56f).coerceIn(14f, 30f).dp),
        )
      }
    }
  }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .defaultMinSize(minHeight = settings.rowHeightDp.coerceIn(48f, 96f).dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 8.dp, vertical = 5.dp)
        .testTag(testTagName),
    horizontalAlignment = horizontalAlign,
    verticalArrangement = Arrangement.Center,
  ) {
    if (settings.rowOrientation == AppRowOrientation.ICON_TOP && settings.iconStyle != AppIconStyle.TEXT_ONLY) {
      Column(horizontalAlignment = horizontalAlign, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        iconBadge()
        Text(
          text = label,
          style =
            TextStyle(
              fontFamily = fontFamily,
              fontSize = settings.textSizeSp.sp,
              fontWeight = customWeight,
              letterSpacing = settings.letterSpacingSp.coerceIn(-2f, 6f).sp,
              color = textColor,
              shadow = textShadow,
            ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    } else {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
          when (settings.alignment) {
            ListAlignment.START -> Arrangement.Start
            ListAlignment.CENTER -> Arrangement.Center
            ListAlignment.END -> Arrangement.End
          },
      ) {
        if (settings.rowOrientation == AppRowOrientation.ICON_START && settings.iconStyle != AppIconStyle.TEXT_ONLY) {
          iconBadge()
          Spacer(Modifier.width(14.dp))
        }

        Text(
          text = label,
          style =
            TextStyle(
              fontFamily = fontFamily,
              fontSize = settings.textSizeSp.sp,
              fontWeight = customWeight,
              letterSpacing = settings.letterSpacingSp.coerceIn(-2f, 6f).sp,
              color = textColor,
              shadow = textShadow,
            ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        if (settings.rowOrientation == AppRowOrientation.ICON_END && settings.iconStyle != AppIconStyle.TEXT_ONLY) {
          Spacer(Modifier.width(14.dp))
          iconBadge()
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppRowItem(
  app: InstalledApp,
  rowIndex: Int,
  cachedIcon: ImageBitmap?,
  iconCacheVersion: Int,
  sectionHeaderLetter: String?,
  settings: AppListSettings,
  accentColor: Color,
  textShadow: Shadow?,
  scrubCenterIndexState: State<Int>,
  waveMaxTranslationPx: Float,
  summary: AppNotificationSummary?,
  hideNotificationPreview: Boolean,
  isExpandedNotification: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onMoreNotification: () -> Unit,
) {
  val fontFamily = settings.font.toFontFamily()
  val textColor = settings.textColorArgb.toComposeColor().copy(alpha = settings.textAlpha.coerceIn(0.2f, 1f))
  val customWeight = settings.fontWeight.toComposeFontWeight()

  val horizontalAlign =
    when (settings.alignment) {
      ListAlignment.START -> Alignment.Start
      ListAlignment.CENTER -> Alignment.CenterHorizontally
      ListAlignment.END -> Alignment.End
    }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .graphicsLayer {
          val centerIdx = scrubCenterIndexState.value
          if (centerIdx >= 0) {
            val dist = abs(rowIndex - centerIdx).toFloat() / 2.6f
            val wave = exp(-(dist * dist).toDouble()).toFloat()
            translationX = wave * waveMaxTranslationPx
            val sc = 1f + wave * 0.055f
            scaleX = sc
            scaleY = sc
          } else {
            translationX = 0f
            scaleX = 1f
            scaleY = 1f
          }
        }
        .defaultMinSize(minHeight = settings.rowHeightDp.coerceIn(48f, 96f).dp)
        .clip(RoundedCornerShape(14.dp))
        .combinedClickable(onClick = onClick, onLongClick = onLongClick)
        .padding(horizontal = 8.dp, vertical = 5.dp)
        .testTag("app_row_${app.packageName}"),
    horizontalAlignment = horizontalAlign,
  ) {
    if (sectionHeaderLetter != null) {
      Text(
        text = sectionHeaderLetter,
        style =
          TextStyle(
            fontFamily = fontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp,
            color = accentColor.copy(alpha = 0.90f),
            shadow = textShadow,
          ),
        modifier = Modifier.padding(bottom = 2.dp),
      )
    }

    if (settings.rowOrientation == AppRowOrientation.ICON_TOP && settings.iconStyle != AppIconStyle.TEXT_ONLY) {
      Column(
        horizontalAlignment = horizontalAlign,
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        AppListIcon(
          app = app,
          iconBitmap = cachedIcon,
          iconCacheVersion = iconCacheVersion,
          iconStyle = settings.iconStyle,
          sizeDp = settings.iconSizeDp,
          cornerRadiusDp = settings.iconCornerRadiusDp,
          tintColor = textColor,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = app.displayName,
            style =
              TextStyle(
                fontFamily = fontFamily,
                fontSize = settings.textSizeSp.sp,
                fontWeight = customWeight,
                letterSpacing = settings.letterSpacingSp.coerceIn(-2f, 6f).sp,
                color = textColor,
                shadow = textShadow,
              ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (app.isLocked) {
            Icon(Icons.Rounded.Lock, contentDescription = "Protected app", tint = textColor.copy(alpha = 0.72f), modifier = Modifier.size(14.dp))
          }
        }
      }
    } else {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
          when (settings.alignment) {
            ListAlignment.START -> Arrangement.Start
            ListAlignment.CENTER -> Arrangement.Center
            ListAlignment.END -> Arrangement.End
          },
      ) {
        if (settings.rowOrientation == AppRowOrientation.ICON_START && settings.iconStyle != AppIconStyle.TEXT_ONLY) {
          AppListIcon(
            app = app,
            iconBitmap = cachedIcon,
            iconCacheVersion = iconCacheVersion,
            iconStyle = settings.iconStyle,
            sizeDp = settings.iconSizeDp,
            cornerRadiusDp = settings.iconCornerRadiusDp,
            tintColor = textColor,
          )
          Spacer(Modifier.width(14.dp))
        }

        Text(
          text = app.displayName,
          style =
            TextStyle(
              fontFamily = fontFamily,
              fontSize = settings.textSizeSp.sp,
              fontWeight = customWeight,
              letterSpacing = settings.letterSpacingSp.coerceIn(-2f, 6f).sp,
              color = textColor,
              shadow = textShadow,
            ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        if (app.isLocked) {
          Spacer(Modifier.width(6.dp))
          Icon(Icons.Rounded.Lock, contentDescription = "Protected app", tint = textColor.copy(alpha = 0.72f), modifier = Modifier.size(14.dp))
        }

        if (settings.rowOrientation == AppRowOrientation.ICON_END && settings.iconStyle != AppIconStyle.TEXT_ONLY) {
          Spacer(Modifier.width(14.dp))
          AppListIcon(
            app = app,
            iconBitmap = cachedIcon,
            iconCacheVersion = iconCacheVersion,
            iconStyle = settings.iconStyle,
            sizeDp = settings.iconSizeDp,
            cornerRadiusDp = settings.iconCornerRadiusDp,
            tintColor = textColor,
          )
        }
      }
    }

    if (summary != null) {
      Spacer(Modifier.height(4.dp))
      Column(
        modifier =
          Modifier.padding(
            start =
              if (settings.iconStyle != AppIconStyle.TEXT_ONLY && settings.alignment == ListAlignment.START) {
                (settings.iconSizeDp + 14f).dp
              } else {
                0.dp
              }
          )
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
      ) {
        val countBadge =
          if (summary.conversationCount > 1) "${summary.messageCount} msgs • ${summary.conversationCount} chats"
          else "${summary.messageCount} unread"

        if (hideNotificationPreview) {
          Text(countBadge, fontFamily = fontFamily, fontSize = 12.sp, color = textColor.copy(alpha = 0.85f))
        } else {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = summary.senderOrTitle,
              fontFamily = fontFamily,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = textColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Text(countBadge, fontFamily = fontFamily, fontSize = 11.sp, color = accentColor)
          }
          if (summary.previewText.isNotBlank()) {
            val isLong = summary.previewText.length > 68 || summary.previewText.contains('\n')
            Text(
              text = summary.previewText,
              fontFamily = fontFamily,
              fontSize = 12.sp,
              color = textColor.copy(alpha = 0.85f),
              maxLines = if (isExpandedNotification) 8 else 2,
              overflow = TextOverflow.Ellipsis,
            )
            if (isLong) {
              TextButton(
                onClick = onMoreNotification,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.height(28.dp),
              ) {
                Text(if (isExpandedNotification) "Less" else "More", fontSize = 11.sp, color = accentColor)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AppListIcon(
  app: InstalledApp,
  iconBitmap: ImageBitmap?,
  iconCacheVersion: Int,
  iconStyle: AppIconStyle,
  sizeDp: Float,
  cornerRadiusDp: Float,
  tintColor: Color,
) {
  val context = LocalContext.current
  val size = sizeDp.coerceIn(24f, 64f).dp
  val iconShape =
    when {
      app.customIconShape != null -> resolveWidgetShape(app.customIconShape, cornerRadiusDp)
      iconStyle == AppIconStyle.MINIMAL_CIRCLE -> CircleShape
      else -> RoundedCornerShape(cornerRadiusDp.coerceIn(0f, 30f).dp)
    }
  val monochromeFilter =
    if (iconStyle == AppIconStyle.MONOCHROME_TINT) {
      ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    } else {
      null
    }

  val modifier =
    if (iconStyle == AppIconStyle.MINIMAL_CIRCLE || app.customIconShape == WidgetShape.CIRCLE) {
      Modifier.size(size).clip(iconShape).border(1.dp, tintColor.copy(alpha = 0.34f), iconShape)
    } else {
      Modifier.size(size).clip(iconShape)
    }

  when {
    app.customIconUri != null -> {
      val imageModel =
        remember(app.key, app.customIconUri, iconCacheVersion) {
          val data: Any = if (app.customIconUri.startsWith("/")) File(app.customIconUri) else app.customIconUri
          ImageRequest.Builder(context)
            .data(data)
            .memoryCacheKey("custom_icon_${app.key}_${app.customIconUri}_$iconCacheVersion")
            .crossfade(true)
            .build()
        }
      AsyncImage(
        model = imageModel,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier,
        colorFilter = monochromeFilter,
      )
    }
    (app.customIconKey?.startsWith("clone:") == true || app.customIconKey?.startsWith("pack:") == true) && iconBitmap != null -> {
      Image(
        bitmap = iconBitmap,
        contentDescription = null,
        filterQuality = FilterQuality.High,
        modifier = modifier,
        colorFilter = monochromeFilter,
      )
    }
    app.customIconKey?.startsWith("doodle:") == true -> {
      Box(
        modifier = modifier.background(tintColor.copy(alpha = 0.14f)).border(1.dp, tintColor.copy(alpha = 0.25f), iconShape),
        contentAlignment = Alignment.Center,
      ) {
        DoodledGlyphCanvas(
          iconKey = app.customIconKey,
          tint = tintColor,
          iconStyle = AppIconStyle.DOODLED,
          modifier = Modifier.size((sizeDp * 0.72f).dp),
        )
      }
    }
    app.customIconKey != null && !app.customIconKey.startsWith("clone:") && !app.customIconKey.startsWith("pack:") -> {
      Box(modifier = modifier.background(tintColor.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
        Icon(presetSymbolIcon(app.customIconKey), contentDescription = null, tint = tintColor, modifier = Modifier.size((sizeDp * 0.56f).dp))
      }
    }
    iconStyle == AppIconStyle.DOODLED || iconStyle == AppIconStyle.OUTLINE_MONO || iconStyle == AppIconStyle.PIXEL_MONO -> {
      Box(
        modifier = modifier.background(tintColor.copy(alpha = 0.12f)).border(1.dp, tintColor.copy(alpha = 0.22f), iconShape),
        contentAlignment = Alignment.Center,
      ) {
        DoodledGlyphCanvas(
          iconKey = defaultDoodleKeyForApp(app),
          tint = tintColor,
          iconStyle = iconStyle,
          modifier = Modifier.size((sizeDp * 0.72f).dp),
        )
      }
    }
    iconBitmap != null -> {
      Image(
        bitmap = iconBitmap,
        contentDescription = null,
        filterQuality = FilterQuality.High,
        modifier = modifier,
        colorFilter = monochromeFilter,
      )
    }
    else -> {
      Box(modifier = modifier.background(tintColor.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
        Text(app.indexLetter, color = tintColor, fontSize = (sizeDp * 0.42f).sp, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun AppIconCustomizerDialog(
  app: InstalledApp,
  allApps: List<InstalledApp>,
  iconCacheVersion: Int,
  onGetCachedIcon: (InstalledApp) -> ImageBitmap?,
  onSetCustomIcon: (InstalledApp, String?, android.net.Uri?) -> Unit,
  onSaveCroppedIcon: ((InstalledApp, android.net.Uri, Float, Float, Float) -> Unit)? = null,
  onImportIconUrl: (InstalledApp, String) -> Unit,
  onSetCustomIconShape: (InstalledApp, WidgetShape?) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val pm = context.packageManager
  val installedPacks = remember { IconPackHelper.getInstalledIconPacks(pm) }
  var selectedPackPkg by remember { mutableStateOf(installedPacks.firstOrNull()?.packageName) }
  val packEntries =
    remember(selectedPackPkg) {
      selectedPackPkg?.let { IconPackHelper.listPackIcons(pm, it, limit = 160) }.orEmpty()
    }
  var pickerTab by remember { mutableIntStateOf(0) }
  var iconUrlInput by remember(app.key) { mutableStateOf("") }
  var pendingCropUri by remember { mutableStateOf<android.net.Uri?>(null) }

  val customPhotoLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        if (onSaveCroppedIcon != null) {
          pendingCropUri = uri
        } else {
          onSetCustomIcon(app, null, uri)
          onDismiss()
        }
      }
    }

  val previewBitmap = remember(app.key, app.customIconKey, app.customIconUri, iconCacheVersion) {
    onGetCachedIcon(app)
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    modifier = Modifier.testTag("app_icon_customizer_dialog"),
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        AppListIcon(
          app = app,
          iconBitmap = previewBitmap,
          iconCacheVersion = iconCacheVersion,
          iconStyle = AppIconStyle.SYSTEM,
          sizeDp = 42f,
          cornerRadiusDp = 12f,
          tintColor = MaterialTheme.colorScheme.onSurface,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(app.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text(
            "Shape, Online Icon & Pack Customizer",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Per-App Icon Shape Strip
        Text(
          "Icon Shape Override",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          item {
            FilterChip(
              selected = app.customIconShape == null,
              onClick = { onSetCustomIconShape(app, null) },
              label = { Text("Default", fontSize = 11.sp) },
            )
          }
          items(WidgetShape.entries) { sh ->
            FilterChip(
              selected = app.customIconShape == sh,
              onClick = { onSetCustomIconShape(app, sh) },
              label = { Text(sh.displayName, fontSize = 11.sp) },
              modifier = Modifier.testTag("icon_shape_chip_${sh.name}"),
            )
          }
        }

        // Source Tabs
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          item {
            FilterChip(
              selected = pickerTab == 0,
              onClick = { pickerTab = 0 },
              label = { Text("Online URL") },
              modifier = Modifier.testTag("icon_tab_online"),
            )
          }
          item {
            FilterChip(
              selected = pickerTab == 1,
              onClick = { pickerTab = 1 },
              label = { Text("Icon Packs") },
              modifier = Modifier.testTag("icon_tab_packs"),
            )
          }
          item {
            FilterChip(
              selected = pickerTab == 2,
              onClick = { pickerTab = 2 },
              label = { Text("Symbols") },
              modifier = Modifier.testTag("icon_tab_symbols"),
            )
          }
          item {
            FilterChip(
              selected = pickerTab == 3,
              onClick = { pickerTab = 3 },
              label = { Text("Doodles") },
              modifier = Modifier.testTag("icon_tab_doodles"),
            )
          }
          item {
            FilterChip(
              selected = pickerTab == 4,
              onClick = { pickerTab = 4 },
              label = { Text("Clone / Photos") },
              modifier = Modifier.testTag("icon_tab_clone"),
            )
          }
        }

        when (pickerTab) {
          0 -> {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.heightIn(min = 210.dp)) {
              Text(
                "Paste any PNG, JPG, or WebP icon URL from the web, or download full Android icon packs from Google Play.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              OutlinedTextField(
                value = iconUrlInput,
                onValueChange = { iconUrlInput = it },
                label = { Text("Icon Image URL (https://...)") },
                placeholder = { Text("https://example.com/icon.png") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("icon_url_input"),
              )
              Button(
                enabled = iconUrlInput.trim().startsWith("http", ignoreCase = true),
                onClick = {
                  onImportIconUrl(app, iconUrlInput)
                  onDismiss()
                },
                modifier = Modifier.fillMaxWidth().testTag("icon_url_apply_btn"),
              ) {
                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Download & Apply Icon")
              }
              OutlinedButton(
                onClick = { IconPackHelper.openPlayStoreIconPackSearch(context) },
                modifier = Modifier.fillMaxWidth(),
              ) {
                Icon(Icons.Rounded.Shop, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Browse Play Store Icon Packs")
              }
            }
          }
          1 -> {
            if (installedPacks.isEmpty()) {
              Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().height(230.dp),
              ) {
                Text(
                  "No third-party Android icon packs detected on this device yet.",
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  "Install any standard launcher icon pack (ADW / Nova / Lawnchair compatible) from Google Play, then pick individual icons here or set a global pack.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FilledTonalButton(
                  onClick = { IconPackHelper.openPlayStoreIconPackSearch(context) },
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Icon(Icons.Rounded.Shop, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text("Get Icon Packs on Play Store")
                }
              }
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  items(installedPacks, key = { it.packageName }) { pack ->
                    FilterChip(
                      selected = selectedPackPkg == pack.packageName,
                      onClick = { selectedPackPkg = pack.packageName },
                      label = { Text(pack.label, maxLines = 1) },
                    )
                  }
                }
                val activePack = selectedPackPkg
                if (packEntries.isEmpty() || activePack == null) {
                  Text(
                    "No indexed icons found inside selected pack.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.height(190.dp),
                  )
                } else {
                  LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(210.dp),
                  ) {
                    items(packEntries, key = { "${activePack}_${it.drawableName}" }) { entry ->
                      val bmp = remember(activePack, entry.drawableName) {
                        IconPackHelper.loadIconPackBitmap(pm, activePack, entry.drawableName, maxPx = 72)
                      }
                      Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier =
                          Modifier.clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                              onSetCustomIcon(app, "pack:$activePack/${entry.drawableName}", null)
                              onDismiss()
                            }
                            .padding(6.dp),
                      ) {
                        if (bmp != null) {
                          Image(bitmap = bmp, contentDescription = entry.displayLabel, modifier = Modifier.size(28.dp))
                        } else {
                          Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(24.dp))
                        }
                        Text(entry.displayLabel, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      }
                    }
                  }
                }
              }
            }
          }
          2 -> {
            LazyVerticalGrid(
              columns = GridCells.Fixed(4),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.height(240.dp),
            ) {
              items(CURATED_SYMBOL_KEYS, key = { it.first }) { (key, label) ->
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier =
                    Modifier.clip(RoundedCornerShape(10.dp))
                      .background(MaterialTheme.colorScheme.surfaceVariant)
                      .clickable {
                        onSetCustomIcon(app, key, null)
                        onDismiss()
                      }
                      .padding(6.dp)
                      .testTag("symbol_pick_$key"),
                ) {
                  Icon(
                    imageVector = presetSymbolIcon(key),
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(26.dp),
                  )
                  Spacer(Modifier.height(2.dp))
                  Text(label, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
              }
            }
          }
          3 -> {
            LazyVerticalGrid(
              columns = GridCells.Fixed(4),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.height(240.dp),
            ) {
              items(DOODLED_ICON_KEYS, key = { it.first }) { (key, label) ->
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier =
                    Modifier.clip(RoundedCornerShape(10.dp))
                      .background(MaterialTheme.colorScheme.surfaceVariant)
                      .clickable {
                        onSetCustomIcon(app, key, null)
                        onDismiss()
                      }
                      .padding(6.dp),
                ) {
                  DoodledGlyphCanvas(
                    iconKey = key,
                    tint = MaterialTheme.colorScheme.onSurface,
                    iconStyle = AppIconStyle.DOODLED,
                    modifier = Modifier.size(30.dp),
                  )
                  Text(label, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
              }
            }
          }
          else -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              FilledTonalButton(
                onClick = {
                  customPhotoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.fillMaxWidth(),
              ) {
                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Pick Custom Image from Photos")
              }
              LazyColumn(modifier = Modifier.height(190.dp)) {
                items(allApps, key = { it.key }) { donor ->
                  val donorBmp = remember(donor.key, donor.customIconKey, iconCacheVersion) { onGetCachedIcon(donor) }
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier =
                      Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                          onSetCustomIcon(app, "clone:${donor.packageName}", null)
                          onDismiss()
                        }
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                  ) {
                    if (donorBmp != null) {
                      Image(bitmap = donorBmp, contentDescription = null, modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)))
                    }
                    Text(donor.label, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text("Clone", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                  }
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = {
          onSetCustomIcon(app, null, null)
          onSetCustomIconShape(app, null)
          onDismiss()
        }
      ) {
        Text("Restore Original")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Close") }
    },
  )

  val cropUri = pendingCropUri
  if (cropUri != null && onSaveCroppedIcon != null) {
    ImageCropDialog(
      title = "Crop & Frame Icon",
      subtitle = "Drag to position • Slider to zoom inside icon shape",
      imageUri = cropUri,
      targetShape = resolveWidgetShape(app.customIconShape ?: WidgetShape.ROUNDED, 18f),
      onApply = { offX, offY, zoom ->
        onSaveCroppedIcon(app, cropUri, offX, offY, zoom)
        pendingCropUri = null
        onDismiss()
      },
      onCancel = { pendingCropUri = null },
    )
  }
}

@Composable
private fun ActionMenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
  TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
    Spacer(Modifier.width(10.dp))
    Text(label, modifier = Modifier.weight(1f), textAlign = TextAlign.Start)
  }
}

val CURATED_SYMBOL_KEYS: List<Pair<String, String>> = listOf(
  "symbol:star" to "Star",
  "symbol:bolt" to "Bolt",
  "symbol:terminal" to "Code",
  "symbol:camera" to "Camera",
  "symbol:music" to "Music",
  "symbol:book" to "Notes",
  "symbol:chat" to "Chat",
  "symbol:mail" to "Mail",
  "symbol:phone" to "Call",
  "symbol:wallet" to "Wallet",
  "symbol:cart" to "Shop",
  "symbol:map" to "Maps",
  "symbol:video" to "Video",
  "symbol:fitness" to "Health",
  "symbol:shield" to "Shield",
  "symbol:cloud" to "Cloud",
  "symbol:calendar" to "Date",
  "symbol:weather" to "Weather",
  "symbol:globe" to "Web",
  "symbol:heart" to "Heart",
  "symbol:work" to "Work",
  "symbol:audio" to "Audio",
  "symbol:folder" to "Files",
  "symbol:games" to "Games",
)

fun presetSymbolIcon(key: String): ImageVector =
  when (key.removePrefix("symbol:")) {
    "star" -> Icons.Rounded.Star
    "bolt" -> Icons.Rounded.Bolt
    "terminal" -> Icons.Rounded.Terminal
    "camera" -> Icons.Rounded.PhotoCamera
    "music" -> Icons.Rounded.MusicNote
    "book" -> Icons.AutoMirrored.Rounded.MenuBook
    "chat" -> Icons.Rounded.ChatBubble
    "mail" -> Icons.Rounded.Email
    "phone" -> Icons.Rounded.Call
    "wallet" -> Icons.Rounded.AccountBalanceWallet
    "cart" -> Icons.Rounded.ShoppingCart
    "map" -> Icons.Rounded.Map
    "video" -> Icons.Rounded.PlayArrow
    "fitness" -> Icons.Rounded.FitnessCenter
    "shield" -> Icons.Rounded.Shield
    "cloud" -> Icons.Rounded.Cloud
    "calendar" -> Icons.Rounded.CalendarToday
    "weather" -> Icons.Rounded.WbSunny
    "globe" -> Icons.Rounded.Language
    "heart" -> Icons.Rounded.Favorite
    "work" -> Icons.Rounded.Work
    "audio" -> Icons.Rounded.Headphones
    "folder" -> Icons.Rounded.Folder
    "games" -> Icons.Rounded.SportsEsports
    else -> Icons.Rounded.Apps
  }

package com.example.ui.components

import android.app.Activity
import android.appwidget.AppWidgetProviderInfo
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.*
import com.example.ui.theme.toFontFamily
import com.example.widget.RapidsAppWidgetHost
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun LeftFoldersDrawer(
  visible: Boolean,
  placedWidgets: List<PlacedWidget>,
  widgetHost: RapidsAppWidgetHost,
  dashboardSettings: WidgetDashboardSettings,
  playback: MediaPlaybackState,
  builtInNoteText: String,
  folders: List<AppFolder>,
  usageSummaries: List<AppUsageSummary>,
  zenActive: Boolean,
  allApps: List<InstalledApp>,
  iconStyle: AppIconStyle,
  font: LauncherFont,
  accentColorArgb: Long,
  iconCacheVersion: Int,
  onGetCachedIcon: (InstalledApp) -> ImageBitmap?,
  onLaunchApp: (InstalledApp) -> Unit,
  onAddBuiltInWidget: (WidgetType, Boolean) -> Unit,
  onSaveBoundAndroidWidget: (Int, AppWidgetProviderInfo, Boolean) -> Unit,
  onUpdateWidget: (PlacedWidget) -> Unit,
  onSwapWidgetOrder: (PlacedWidget, PlacedWidget) -> Unit,
  onCopyWidgetToHome: (PlacedWidget) -> Unit = {},
  onRemoveWidget: (PlacedWidget) -> Unit,
  onUpdateBuiltInNote: (String) -> Unit,
  onPlayPauseMedia: () -> Unit,
  onTakeBreakClick: () -> Unit,
  onToggleZenClick: () -> Unit,
  onPlayWelcomeChime: () -> Unit,
  onCreateQuickFolder: (String) -> Unit,
  onOpenFoldersStudio: () -> Unit,
  onOpenWidgetsStudio: () -> Unit,
  onOpenCustomize: () -> Unit = onOpenWidgetsStudio,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = visible,
    enter = slideInHorizontally(tween(160)) { -it } + fadeIn(tween(130)),
    exit = slideOutHorizontally(tween(130)) { -it } + fadeOut(tween(100)),
    modifier = modifier,
  ) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val appsByPkg = remember(allApps) { allApps.associateBy { it.packageName } }
    val fontFamily = font.toFontFamily()
    val accentColor = accentColorArgb.toComposeColor()
    val currentOnClose by rememberUpdatedState(onClose)

    var rearrangeMode by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var addDialogTab by remember { mutableIntStateOf(0) } // 0 = Android Widgets, 1 = App Cluster, 2 = Built-in
    var addToWallpaper by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }

    var cachedProviders by remember { mutableStateOf<List<AppWidgetProviderInfo>?>(null) }
    val providers by
      produceState<List<AppWidgetProviderInfo>>(initialValue = cachedProviders.orEmpty(), showAddDialog) {
        if (showAddDialog && cachedProviders == null) {
          val loaded = withContext(Dispatchers.IO) { widgetHost.getInstalledProviders() }
          cachedProviders = loaded
          value = loaded
        } else {
          value = cachedProviders.orEmpty()
        }
      }
    var pendingWidgetId by remember { mutableIntStateOf(-1) }
    var pendingProvider by remember { mutableStateOf<AppWidgetProviderInfo?>(null) }

    val configLauncher =
      rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val info = pendingProvider
        val id = pendingWidgetId
        pendingProvider = null
        pendingWidgetId = -1
        if (result.resultCode == Activity.RESULT_OK && info != null && id >= 0) {
          onSaveBoundAndroidWidget(id, info, addToWallpaper)
        } else if (id >= 0) {
          widgetHost.deleteAllocatedWidgetId(id)
        }
      }

    val bindLauncher =
      rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val info = pendingProvider
        val id = pendingWidgetId
        if (result.resultCode == Activity.RESULT_OK && info != null && id >= 0) {
          val cfgIntent = widgetHost.createConfigureIntentIfNeeded(info, id)
          if (cfgIntent != null) {
            configLauncher.launch(cfgIntent)
          } else {
            pendingProvider = null
            pendingWidgetId = -1
            onSaveBoundAndroidWidget(id, info, addToWallpaper)
          }
        } else {
          if (id >= 0) widgetHost.deleteAllocatedWidgetId(id)
          pendingProvider = null
          pendingWidgetId = -1
        }
      }

    val orderedWidgets =
      remember(placedWidgets) {
        placedWidgets
          .filter { it.placementArea == WidgetPlacementArea.WIDGET_CLOSET }
          .sortedWith(compareBy<PlacedWidget> { it.leftOrder }.thenBy { it.id })
      }
    val visibleClosetFolders = remember(folders) { folders.filter { it.showInCloset } }
    val hasFeedItems = orderedWidgets.isNotEmpty() || visibleClosetFolders.isNotEmpty()

    // Strict Vertical-Only Feed: velocity-aware horizontal swipe left anywhere closes straight back to Wallpaper
    val closeDragPx = with(density) { 48.dp.toPx() }
    val closeFlingPx = with(density) { 420.dp.toPx() }
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              listOf(Color(0xEE07090F), Color(0xE00B1019), Color(0xD206080D))
            )
          )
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
                  if (totalDx < -18f && abs(totalDx) > abs(totalDy) * 1.2f && vx <= -closeFlingPx) {
                    currentOnClose()
                  }
                  break
                }
                totalDx += change.position.x - change.previousPosition.x
                totalDy += change.position.y - change.previousPosition.y
                if (totalDx < -closeDragPx && abs(totalDx) > abs(totalDy) * 1.35f) {
                  change.consume()
                  currentOnClose()
                  break
                }
              }
            }
          }
          .systemBarsPadding()
          .testTag("folders_drawer_overlay")
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Upper header row with title, Customize entry, and Close button
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 18.dp, end = 12.dp, top = 10.dp, bottom = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Widgets & Apps",
              fontFamily = fontFamily,
              color = Color.White,
              fontSize = 20.sp,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text =
                if (rearrangeMode) "Tap arrows to reorder or adjust widget shape"
                else "Swipe left anytime to return to wallpaper",
              color = Color(0xFF9CA3AF),
              fontSize = 11.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          IconButton(
            onClick = onOpenCustomize,
            modifier =
              Modifier.size(48.dp)
                .testTag("left_panel_customize_btn"),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.size(40.dp)
                  .clip(CircleShape)
                  .background(accentColor.copy(alpha = 0.22f))
                  .border(1.dp, accentColor.copy(alpha = 0.50f), CircleShape),
            ) {
              Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = "Open LAWNCHER Customize",
                tint = Color.White,
                modifier = Modifier.size(19.dp),
              )
            }
          }

          IconButton(
            onClick = onClose,
            modifier =
              Modifier.size(48.dp)
                .testTag("close_folders_drawer_btn"),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.size(40.dp)
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.10f)),
            ) {
              Icon(
                Icons.Rounded.Close,
                contentDescription = "Close widgets panel",
                tint = Color.White,
                modifier = Modifier.size(19.dp),
              )
            }
          }
        }

        // Action strip right below title for Add & Edit controls with generous touch targets
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            onClick = {
              addDialogTab = 0
              showAddDialog = true
            },
            shape = CircleShape,
            color = accentColor.copy(alpha = 0.20f),
            modifier =
              Modifier.heightIn(min = 48.dp)
                .border(1.dp, accentColor.copy(alpha = 0.48f), CircleShape)
                .testTag("left_panel_add_widget_btn"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
              Icon(Icons.Rounded.Add, contentDescription = "Add widget or cluster", tint = Color.White, modifier = Modifier.size(18.dp))
              Text("Add", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
          }

          if (hasFeedItems) {
            Surface(
              onClick = { rearrangeMode = !rearrangeMode },
              shape = CircleShape,
              color = if (rearrangeMode) accentColor else Color.White.copy(alpha = 0.10f),
              modifier =
                Modifier.heightIn(min = 48.dp)
                  .testTag("left_panel_rearrange_btn"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              ) {
                Icon(
                  imageVector = if (rearrangeMode) Icons.Rounded.Check else Icons.Rounded.SwapVert,
                  contentDescription = if (rearrangeMode) "Done editing widgets" else "Reorder widgets",
                  tint = if (rearrangeMode) Color(0xFF07090D) else Color.White,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = if (rearrangeMode) "Done" else "Reorder",
                  color = if (rearrangeMode) Color(0xFF07090D) else Color.White,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Medium,
                )
              }
            }
          }
        }

        if (!hasFeedItems) {
          Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center,
          ) {
            Surface(
              shape = RoundedCornerShape(28.dp),
              color = Color.Transparent,
              modifier =
                Modifier.fillMaxWidth()
                  .padding(horizontal = 24.dp)
                  .widthIn(max = 400.dp)
                  .clip(RoundedCornerShape(28.dp))
                  .background(
                    Brush.verticalGradient(
                      listOf(Color(0xFF151B29).copy(alpha = 0.88f), Color(0xFF0C1019).copy(alpha = 0.94f))
                    )
                  )
                  .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(28.dp))
                  .testTag("left_panel_empty_state"),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(60.dp)
                      .clip(RoundedCornerShape(20.dp))
                      .background(accentColor.copy(alpha = 0.18f))
                      .border(1.dp, accentColor.copy(alpha = 0.42f), RoundedCornerShape(20.dp)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(Icons.Rounded.Widgets, contentDescription = null, tint = accentColor, modifier = Modifier.size(28.dp))
                }
                Text(
                  text = "App Clusters & Widgets",
                  fontFamily = fontFamily,
                  color = Color.White,
                  fontSize = 18.sp,
                  fontWeight = FontWeight.SemiBold,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = "Place Android AppWidgets or App Clusters in a clean vertical feed. Swipe left anytime to return to your wallpaper.",
                  color = Color(0xFF9CA3AF),
                  fontSize = 13.sp,
                  textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Button(
                  onClick = {
                    addDialogTab = 0
                    showAddDialog = true
                  },
                  shape = CircleShape,
                  contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp),
                  modifier = Modifier.testTag("left_panel_empty_add_btn"),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text("Add Widget or Cluster")
                }
              }
            }
          }
        } else {
          LazyColumn(
            modifier =
              Modifier.weight(1f)
                .fillMaxWidth()
                .testTag("left_widget_vertical_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(dashboardSettings.gridSpacingDp.coerceIn(6f, 22f).dp),
          ) {
            // 1. App Cluster Widgets (accessible app clusters right in the left closet)
            items(visibleClosetFolders, key = { f -> "f_${f.id}" }, contentType = { "folder" }) { folder ->
              val resolvedApps =
                remember(folder.packages, allApps) {
                  folder.packages.mapNotNull { pkg -> appsByPkg[pkg] }
                }
              val folderBg =
                folder.bgColorArgb.toComposeColor().copy(
                  alpha = (folder.bgAlpha * dashboardSettings.cardAlpha).coerceIn(0.32f, 0.94f)
                )
              val folderAccent = folder.accentColorArgb.toComposeColor()
              val cardShape = RoundedCornerShape(folder.cornerRadiusDp.coerceIn(12f, 32f).dp)
              val cols = folder.columns.coerceIn(2, 4)

              Surface(
                shape = cardShape,
                color = folderBg,
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(cardShape)
                    .border(1.dp, folderAccent.copy(alpha = 0.28f), cardShape)
                    .testTag("folder_card_${folder.id}"),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      modifier = Modifier.weight(1f).clickable(onClick = onOpenFoldersStudio),
                    ) {
                      Icon(
                        Icons.Rounded.GridView,
                        contentDescription = null,
                        tint = folderAccent,
                        modifier = Modifier.size(17.dp),
                      )
                      Text(
                        text = folder.name,
                        fontFamily = fontFamily,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Surface(shape = CircleShape, color = folderAccent.copy(alpha = 0.16f)) {
                        Text(
                          text = "${resolvedApps.size} apps",
                          color = folderAccent,
                          fontSize = 11.sp,
                          fontWeight = FontWeight.Medium,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                      }
                      IconButton(
                        onClick = onOpenFoldersStudio,
                        modifier = Modifier.size(30.dp),
                      ) {
                        Icon(
                          Icons.Rounded.Edit,
                          contentDescription = "Edit ${folder.name} cluster",
                          tint = Color.White.copy(alpha = 0.7f),
                          modifier = Modifier.size(15.dp),
                        )
                      }
                    }
                  }

                  if (resolvedApps.isEmpty()) {
                    Box(
                      modifier =
                        Modifier.fillMaxWidth()
                          .clip(RoundedCornerShape(12.dp))
                          .clickable(onClick = onOpenFoldersStudio)
                          .padding(vertical = 16.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = "Empty app cluster — tap to choose apps",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                      )
                    }
                  } else {
                    val chunked = resolvedApps.chunked(cols)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                      chunked.forEach { appRow ->
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                          appRow.forEach { item ->
                            Column(
                              horizontalAlignment = Alignment.CenterHorizontally,
                              modifier =
                                Modifier.weight(1f)
                                  .clip(RoundedCornerShape(12.dp))
                                  .clickable { onLaunchApp(item) }
                                  .padding(vertical = 6.dp, horizontal = 2.dp)
                                  .testTag("folder_app_${item.packageName}"),
                            ) {
                              val bmp = remember(item.key, iconCacheVersion) { onGetCachedIcon(item) }
                              val clonedTarget =
                                if (item.customIconKey?.startsWith("clone:") == true) {
                                  appsByPkg[item.customIconKey.removePrefix("clone:")]
                                } else null
                              val clonedBmp =
                                remember(clonedTarget?.key, iconCacheVersion) {
                                  clonedTarget?.let { onGetCachedIcon(it) }
                                }
                              FolderAppIconBadge(
                                app = item,
                                iconBitmap = clonedBmp ?: bmp,
                                iconStyle = iconStyle,
                                sizeDp = folder.iconSizeDp.coerceIn(30f, 44f),
                                tint = folderAccent,
                              )
                              if (folder.showLabels) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                  text = item.displayName,
                                  color = Color.White.copy(alpha = 0.90f),
                                  fontSize = 11.sp,
                                  maxLines = 1,
                                  overflow = TextOverflow.Ellipsis,
                                  textAlign = TextAlign.Center,
                                )
                              }
                            }
                          }
                          repeat(cols - appRow.size) {
                            Spacer(Modifier.weight(1f))
                          }
                        }
                      }
                    }
                  }
                }
              }
            }

            // 2. Placed Android AppWidgets & Custom Widgets in Infinite Vertical Column
            itemsIndexed(orderedWidgets, key = { _, w -> "w_${w.id}" }, contentType = { _, _ -> "widget" }) { index, widget ->
              val contentHeight = widget.heightDp.coerceIn(116f, 320f)
              val cardShape = deckCardShape(widget.widgetShape, widget.cornerRadiusDp)
              val cardAlpha = (widget.alpha * dashboardSettings.cardAlpha).coerceIn(0.30f, 0.96f)
              val widthModifier =
                when (widget.orientation) {
                  WidgetOrientation.HORIZONTAL -> Modifier.fillMaxWidth()
                  WidgetOrientation.SQUARE -> Modifier.widthIn(max = 260.dp).fillMaxWidth(0.76f)
                  WidgetOrientation.VERTICAL -> Modifier.widthIn(max = 220.dp).fillMaxWidth(0.64f)
                }

              Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                  shape = cardShape,
                  color = Color.Transparent,
                  modifier =
                    widthModifier
                      .clip(cardShape)
                      .background(
                        Brush.verticalGradient(
                          listOf(
                            Color(0xFF161C2B).copy(alpha = cardAlpha),
                            Color(0xFF0C1018).copy(alpha = (cardAlpha + 0.08f).coerceAtMost(0.98f)),
                          )
                        )
                      )
                      .then(
                        if (rearrangeMode) {
                          Modifier.border(1.5.dp, accentColor.copy(alpha = 0.9f), cardShape)
                        } else if (dashboardSettings.showCardBorders) {
                          Modifier.border(1.dp, Color.White.copy(alpha = 0.14f), cardShape)
                        } else {
                          Modifier
                        }
                      )
                      .testTag("left_widget_tile_${widget.id}"),
                ) {
                  Column(modifier = Modifier.fillMaxWidth()) {
                    // Clean slim top micro-bar — zero overlap with widget body
                    Row(
                      modifier =
                        Modifier.fillMaxWidth()
                          .height(38.dp)
                          .background(Color.White.copy(alpha = 0.04f))
                          .padding(horizontal = 12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text(
                        text = widget.label.ifBlank { widget.widgetType.displayName },
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                      )
                      Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        IconButton(
                          onClick = { onCopyWidgetToHome(widget) },
                          modifier = Modifier.size(30.dp).testTag("copy_to_home_widget_${widget.id}"),
                        ) {
                          Icon(
                            Icons.Rounded.AddToHomeScreen,
                            contentDescription = "Copy independent widget to Main Screen",
                            tint = Color.White.copy(alpha = 0.68f),
                            modifier = Modifier.size(15.dp),
                          )
                        }
                        IconButton(
                          onClick = { onRemoveWidget(widget) },
                          modifier = Modifier.size(30.dp).testTag("remove_left_widget_${widget.id}"),
                        ) {
                          Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Remove ${widget.label}",
                            tint = Color(0xFFFCA5A5),
                            modifier = Modifier.size(16.dp),
                          )
                        }
                      }
                    }

                    Box(
                      modifier = Modifier.fillMaxWidth().height(contentHeight.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      RenderSingleWidgetContent(
                        widget = widget,
                        widgetHost = widgetHost,
                        widthDp = 320f,
                        heightDp = contentHeight,
                        playback = playback,
                        builtInNoteText = builtInNoteText,
                        folders = folders,
                        usageSummaries = usageSummaries,
                        zenActive = zenActive,
                        onUpdateBuiltInNote = onUpdateBuiltInNote,
                        onPlayPauseMedia = onPlayPauseMedia,
                        onLaunchFolderApp = { pkg -> appsByPkg[pkg]?.let(onLaunchApp) },
                        onTakeBreakClick = onTakeBreakClick,
                        onToggleZenClick = onToggleZenClick,
                        onPlayWelcomeChime = onPlayWelcomeChime,
                      )
                    }

                    if (rearrangeMode) {
                      Row(
                        modifier =
                          Modifier.fillMaxWidth()
                            .height(42.dp)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                      ) {
                        IconButton(
                          enabled = index > 0,
                          onClick = {
                            if (index > 0) onSwapWidgetOrder(widget, orderedWidgets[index - 1])
                          },
                          modifier = Modifier.size(32.dp),
                        ) {
                          Icon(
                            Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Move widget up",
                            tint = if (index > 0) Color.White else Color.White.copy(alpha = 0.25f),
                            modifier = Modifier.size(18.dp),
                          )
                        }
                        TextButton(
                          onClick = {
                            val shapes = WidgetShape.entries
                            val next = shapes[(shapes.indexOf(widget.widgetShape) + 1) % shapes.size]
                            onUpdateWidget(widget.copy(widgetShape = next))
                          },
                          contentPadding = PaddingValues(horizontal = 6.dp),
                          modifier = Modifier.height(30.dp),
                        ) {
                          Text(widget.widgetShape.displayName.take(7), fontSize = 10.sp, color = accentColor)
                        }
                        TextButton(
                          onClick = {
                            val orients = WidgetOrientation.entries
                            val next = orients[(orients.indexOf(widget.orientation) + 1) % orients.size]
                            val nextH =
                              when (next) {
                                WidgetOrientation.HORIZONTAL -> 144f
                                WidgetOrientation.SQUARE -> 196f
                                WidgetOrientation.VERTICAL -> 244f
                              }
                            onUpdateWidget(widget.copy(orientation = next, heightDp = nextH))
                          },
                          contentPadding = PaddingValues(horizontal = 6.dp),
                          modifier = Modifier.height(30.dp),
                        ) {
                          Text(widget.orientation.displayName.take(1), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        IconButton(
                          enabled = index in 0 until (orderedWidgets.size - 1),
                          onClick = {
                            if (index in 0 until (orderedWidgets.size - 1)) onSwapWidgetOrder(widget, orderedWidgets[index + 1])
                          },
                          modifier = Modifier.size(32.dp),
                        ) {
                          Icon(
                            Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Move widget down",
                            tint = if (index in 0 until (orderedWidgets.size - 1)) Color.White else Color.White.copy(alpha = 0.25f),
                            modifier = Modifier.size(18.dp),
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Bottom balanced Studio action pills
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 18.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilledTonalButton(
            onClick = onOpenWidgetsStudio,
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier.height(38.dp),
          ) {
            Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Widget Studio", fontSize = 12.sp)
          }
          Spacer(Modifier.width(10.dp))
          FilledTonalButton(
            onClick = onOpenFoldersStudio,
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier.height(38.dp),
          ) {
            Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("App Clusters", fontSize = 12.sp)
          }
        }
      }
    }

    if (showAddDialog) {
      AlertDialog(
        onDismissRequest = { showAddDialog = false },
        title = { Text("Add Widget or App Cluster") },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
              FilterChip(
                selected = addDialogTab == 0,
                onClick = { addDialogTab = 0 },
                label = { Text("AppWidgets", fontSize = 11.sp) },
                shape = CircleShape,
              )
              FilterChip(
                selected = addDialogTab == 1,
                onClick = { addDialogTab = 1 },
                label = { Text("Cluster", fontSize = 11.sp) },
                shape = CircleShape,
              )
              FilterChip(
                selected = addDialogTab == 2,
                onClick = { addDialogTab = 2 },
                label = { Text("Built-in", fontSize = 11.sp) },
                shape = CircleShape,
              )
            }

            if (addDialogTab != 1) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text("Destination:", style = MaterialTheme.typography.labelMedium)
                FilterChip(
                  selected = !addToWallpaper,
                  onClick = { addToWallpaper = false },
                  label = { Text("Widget Closet", fontSize = 11.sp) },
                  shape = CircleShape,
                )
                FilterChip(
                  selected = addToWallpaper,
                  onClick = { addToWallpaper = true },
                  label = { Text("Main Screen Only", fontSize = 11.sp) },
                  shape = CircleShape,
                )
              }
            }

            when (addDialogTab) {
              0 -> {
                if (providers.isEmpty()) {
                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                      "No external Android AppWidget providers available on this device.",
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = { addDialogTab = 2 }) {
                      Text("Browse Built-in Widgets →")
                    }
                  }
                } else {
                  LazyColumn(modifier = Modifier.height(280.dp)) {
                    items(providers, key = { it.provider.flattenToString() }) { info ->
                      val label = info.loadLabel(context.packageManager).ifBlank { info.provider.shortClassName }
                      TextButton(
                        onClick = {
                          showAddDialog = false
                          val allocatedId = widgetHost.allocateWidgetId()
                          if (widgetHost.tryBindWidget(allocatedId, info)) {
                            val cfgIntent = widgetHost.createConfigureIntentIfNeeded(info, allocatedId)
                            if (cfgIntent != null) {
                              pendingWidgetId = allocatedId
                              pendingProvider = info
                              configLauncher.launch(cfgIntent)
                            } else {
                              onSaveBoundAndroidWidget(allocatedId, info, addToWallpaper)
                            }
                          } else {
                            pendingWidgetId = allocatedId
                            pendingProvider = info
                            bindLauncher.launch(widgetHost.createBindIntent(allocatedId, info))
                          }
                        },
                        modifier = Modifier.fillMaxWidth(),
                      ) {
                        Column(modifier = Modifier.weight(1f)) {
                          Text(label, fontWeight = FontWeight.Medium)
                          Text(
                            info.provider.packageName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                        }
                      }
                    }
                  }
                }
              }
              1 -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = { Text("Cluster Name (e.g. Daily, Music, Work)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                  )
                  Button(
                    onClick = {
                      onCreateQuickFolder(newFolderName.ifBlank { "App Cluster" })
                      newFolderName = ""
                      showAddDialog = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text("Create App Cluster Widget")
                  }
                }
              }
              else -> {
                LazyColumn(modifier = Modifier.height(280.dp)) {
                  items(
                    WidgetType.entries.filter { it != WidgetType.ANDROID_APP_WIDGET },
                    key = { it.name },
                  ) { type ->
                    Row(
                      modifier =
                        Modifier.fillMaxWidth()
                          .clip(RoundedCornerShape(12.dp))
                          .clickable {
                            onAddBuiltInWidget(type, addToWallpaper)
                            showAddDialog = false
                          }
                          .padding(vertical = 10.dp, horizontal = 8.dp),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(type.displayName, fontWeight = FontWeight.Medium)
                      Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Add ${type.displayName}")
                    }
                  }
                }
              }
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { showAddDialog = false }) { Text("Close") }
        },
      )
    }
  }
}

private fun deckCardShape(shape: WidgetShape, radiusDp: Float): Shape =
  when (shape) {
    WidgetShape.ROUNDED -> RoundedCornerShape(radiusDp.coerceIn(10f, 34f).dp)
    WidgetShape.PILL -> RoundedCornerShape(32.dp)
    WidgetShape.SQUIRCLE -> RoundedCornerShape(26.dp)
    WidgetShape.CUT_CORNER -> CutCornerShape(radiusDp.coerceIn(8f, 22f).dp)
    WidgetShape.CIRCLE -> RoundedCornerShape(50)
    WidgetShape.SQUARE -> RoundedCornerShape(4.dp)
  }

@Composable
private fun FolderAppIconBadge(
  app: InstalledApp,
  iconBitmap: ImageBitmap?,
  iconStyle: AppIconStyle,
  sizeDp: Float,
  tint: Color,
) {
  val size = sizeDp.coerceIn(26f, 52f).dp
  when {
    app.customIconUri != null -> {
      AsyncImage(
        model = app.customIconUri,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(size).clip(RoundedCornerShape(10.dp)),
      )
    }
    app.customIconKey?.startsWith("doodle:") == true -> {
      DoodledGlyphCanvas(
        iconKey = app.customIconKey,
        tint = Color.White,
        iconStyle = AppIconStyle.DOODLED,
        modifier = Modifier.size(size).padding(2.dp),
      )
    }
    iconStyle == AppIconStyle.DOODLED || iconStyle == AppIconStyle.OUTLINE_MONO || iconStyle == AppIconStyle.PIXEL_MONO -> {
      DoodledGlyphCanvas(
        iconKey = app.customIconKey ?: defaultDoodleKeyForApp(app),
        tint = Color.White,
        iconStyle = iconStyle,
        modifier = Modifier.size(size).padding(2.dp),
      )
    }
    iconBitmap != null -> {
      Image(
        bitmap = iconBitmap,
        contentDescription = null,
        filterQuality = FilterQuality.High,
        modifier = Modifier.size(size).clip(RoundedCornerShape(10.dp)),
      )
    }
    else -> {
      Box(
        modifier = Modifier.size(size).clip(CircleShape).background(tint.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center,
      ) {
        Text(app.indexLetter, color = Color.White, fontWeight = FontWeight.Bold)
      }
    }
  }
}

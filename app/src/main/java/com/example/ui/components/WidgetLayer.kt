package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import android.provider.CalendarContract
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.*
import com.example.widget.RapidsAppWidgetHost
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

internal fun resolveWidgetShape(shape: WidgetShape, radiusDp: Float): Shape =
  when (shape) {
    WidgetShape.ROUNDED -> RoundedCornerShape(radiusDp.coerceIn(0f, 36f).dp)
    WidgetShape.PILL -> RoundedCornerShape(50)
    WidgetShape.SQUIRCLE -> RoundedCornerShape(28.dp)
    WidgetShape.CUT_CORNER -> CutCornerShape(radiusDp.coerceIn(8f, 32f).dp)
    WidgetShape.CIRCLE -> CircleShape
    WidgetShape.SQUARE -> RoundedCornerShape(2.dp)
  }

internal fun nextOrientationPreset(widget: PlacedWidget): PlacedWidget {
  val entries = WidgetOrientation.entries
  val next = entries[(widget.orientation.ordinal + 1) % entries.size]
  return when (next) {
    WidgetOrientation.HORIZONTAL -> widget.copy(orientation = next, widthFraction = 0.86f, heightDp = 128f)
    WidgetOrientation.VERTICAL -> widget.copy(orientation = next, widthFraction = 0.44f, heightDp = 228f)
    WidgetOrientation.SQUARE -> widget.copy(orientation = next, widthFraction = 0.46f, heightDp = 172f)
  }
}

@Composable
fun WidgetLayer(
  widgets: List<PlacedWidget>,
  widgetHost: RapidsAppWidgetHost,
  dashboardSettings: WidgetDashboardSettings,
  editMode: Boolean,
  playback: MediaPlaybackState,
  builtInNoteText: String,
  folders: List<AppFolder>,
  usageSummaries: List<AppUsageSummary>,
  zenActive: Boolean,
  containerWidthPx: Int,
  containerHeightPx: Int,
  onUpdateWidget: (PlacedWidget) -> Unit,
  onPairWidgetInSlot: (PlacedWidget) -> Unit,
  onRemoveWidget: (PlacedWidget) -> Unit,
  onUpdateBuiltInNote: (String) -> Unit,
  onPlayPauseMedia: () -> Unit,
  onLaunchFolderApp: (String) -> Unit,
  onTakeBreakClick: () -> Unit,
  onToggleZenClick: () -> Unit,
  onPlayWelcomeChime: () -> Unit,
  onExitEditMode: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (widgets.isEmpty() || containerWidthPx <= 0 || containerHeightPx <= 0) return

  val density = LocalDensity.current
  val containerDpW = with(density) { containerWidthPx.toDp().value }
  var activeEditWidgetId by remember { mutableStateOf<Long?>(null) }

  LaunchedEffect(widgets) {
    if (activeEditWidgetId != null && widgets.none { it.id == activeEditWidgetId }) {
      activeEditWidgetId = null
    }
  }

  val widgetSlots =
    remember(widgets) {
      val byGroup = LinkedHashMap<String, MutableList<PlacedWidget>>()
      widgets.forEach { w ->
        val groupKey = w.stackGroupId?.takeIf { it.isNotBlank() } ?: "single_${w.id}"
        byGroup.getOrPut(groupKey) { mutableListOf() }.add(w)
      }
      byGroup.values.map { list -> list.sortedBy { it.stackOrder } }
    }

  Box(modifier = modifier.fillMaxSize().testTag("widget_layer")) {
    widgetSlots.forEach { stackMembers ->
      val lead = stackMembers.first()
      val isSlotEditing = editMode || activeEditWidgetId == lead.id
      key(lead.id, stackMembers.size) {
        var liveXFrac by remember(lead.id, lead.xFraction) { mutableFloatStateOf(lead.xFraction) }
        var liveYFrac by remember(lead.id, lead.yFraction) { mutableFloatStateOf(lead.yFraction) }
        var liveWFrac by remember(lead.id, lead.widthFraction) { mutableFloatStateOf(lead.widthFraction) }
        var liveHDp by remember(lead.id, lead.heightDp) { mutableFloatStateOf(lead.heightDp) }

        val widthFraction = liveWFrac.coerceIn(0.28f, 0.96f)
        val widthDp = widthFraction * containerDpW
        val heightDp =
          if (lead.widgetShape == WidgetShape.CIRCLE) minOf(widthDp, liveHDp.coerceIn(84f, 340f))
          else liveHDp.coerceIn(68f, 400f)
        val effectiveWidthDp =
          if (lead.widgetShape == WidgetShape.CIRCLE) heightDp
          else widthDp

        val maxXFrac = (1f - (effectiveWidthDp / containerDpW).coerceIn(0.15f, 0.96f)).coerceAtLeast(0.02f)
        val xPx = (liveXFrac.coerceIn(0f, maxXFrac) * containerWidthPx).roundToInt()
        val yPx = (liveYFrac.coerceIn(0.06f, 0.82f) * containerHeightPx).roundToInt()
        val shape = resolveWidgetShape(lead.widgetShape, lead.cornerRadiusDp)

        Box(
          modifier =
            Modifier.offset { IntOffset(xPx, yPx) }
              .width(effectiveWidthDp.dp)
              .height(heightDp.dp)
              .clip(shape)
              .then(
                if (lead.showCardBackground) {
                  Modifier.background(Color(0xFF0A0C12).copy(alpha = lead.alpha.coerceIn(0.2f, 1f)))
                    .then(
                      if (dashboardSettings.showCardBorders) Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), shape)
                      else Modifier
                    )
                } else {
                  Modifier
                }
              )
              .pointerInput(lead.id, isSlotEditing) {
                if (!isSlotEditing) {
                  awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val longPressTimeout = viewConfiguration.longPressTimeoutMillis
                    val slop = viewConfiguration.touchSlop
                    val startPos = down.position
                    val timedOut =
                      withTimeoutOrNull(longPressTimeout) {
                        while (true) {
                          val event = awaitPointerEvent(PointerEventPass.Initial)
                          val ch = event.changes.firstOrNull { it.id == down.id } ?: break
                          if (!ch.pressed) return@withTimeoutOrNull false
                          if ((ch.position - startPos).getDistance() > slop) return@withTimeoutOrNull false
                        }
                        false
                      }
                    if (timedOut == null) {
                      activeEditWidgetId = lead.id
                      while (true) {
                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                        ev.changes.forEach { it.consume() }
                        if (ev.changes.none { it.pressed }) break
                      }
                    }
                  }
                }
              }
              .then(
                if (isSlotEditing) {
                  Modifier.border(1.75.dp, Color.White.copy(alpha = 0.90f), shape)
                    .pointerInput(lead.id, containerWidthPx, containerHeightPx, stackMembers.size) {
                      detectDragGestures(
                        onDrag = { change, dragAmount ->
                          change.consume()
                          liveXFrac = (liveXFrac + dragAmount.x / containerWidthPx.toFloat()).coerceIn(0f, maxXFrac)
                          liveYFrac = (liveYFrac + dragAmount.y / containerHeightPx.toFloat()).coerceIn(0.06f, 0.82f)
                        },
                        onDragEnd = {
                          stackMembers.forEach { member ->
                            onUpdateWidget(member.copy(xFraction = liveXFrac, yFraction = liveYFrac))
                          }
                        },
                        onDragCancel = {
                          liveXFrac = lead.xFraction
                          liveYFrac = lead.yFraction
                        },
                      )
                    }
                } else {
                  Modifier
                }
              )
              .testTag("wallpaper_widget_slot_${lead.id}"),
        ) {
          WidgetStackPagerOrSingle(
            slotId = lead.id,
            stackMembers = stackMembers,
            widgetHost = widgetHost,
            widthDp = effectiveWidthDp,
            heightDp = heightDp,
            playback = playback,
            builtInNoteText = builtInNoteText,
            folders = folders,
            usageSummaries = usageSummaries,
            zenActive = zenActive,
            onUpdateBuiltInNote = onUpdateBuiltInNote,
            onPlayPauseMedia = onPlayPauseMedia,
            onLaunchFolderApp = onLaunchFolderApp,
            onTakeBreakClick = onTakeBreakClick,
            onToggleZenClick = onToggleZenClick,
            onPlayWelcomeChime = onPlayWelcomeChime,
          )

          if (isSlotEditing) {
            // Top-right remove/unpin button (with 48dp accessible hit area)
            Box(
              modifier = Modifier.align(Alignment.TopEnd).size(48.dp),
              contentAlignment = Alignment.Center,
            ) {
              IconButton(
                onClick = {
                  if (activeEditWidgetId == lead.id) activeEditWidgetId = null
                  onRemoveWidget(lead)
                },
                modifier =
                  Modifier.size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE11D48))
                    .testTag("remove_widget_btn_${lead.id}"),
              ) {
                Icon(Icons.Rounded.Close, contentDescription = "Remove widget", tint = Color.White, modifier = Modifier.size(16.dp))
              }
            }

            // Bottom floating customization strip: Swap +, Shape, Orientation
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              modifier =
                Modifier.align(Alignment.BottomCenter)
                  .padding(start = 6.dp, end = 48.dp, bottom = 5.dp)
                  .clip(CircleShape)
                  .background(Color(0xDE07090D))
                  .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                  .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
              IconButton(
                onClick = { onPairWidgetInSlot(lead) },
                modifier = Modifier.size(32.dp).testTag("pair_widget_btn_${lead.id}"),
              ) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = "Pair swappable widget", tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
              }
              IconButton(
                onClick = {
                  val shapes = WidgetShape.entries
                  val nextShape = shapes[(lead.widgetShape.ordinal + 1) % shapes.size]
                  stackMembers.forEach { member -> onUpdateWidget(member.copy(widgetShape = nextShape)) }
                },
                modifier = Modifier.size(32.dp).testTag("shape_widget_btn_${lead.id}"),
              ) {
                Icon(Icons.Rounded.Interests, contentDescription = "Cycle widget shape", tint = Color.White, modifier = Modifier.size(15.dp))
              }
              IconButton(
                onClick = {
                  val updatedLead = nextOrientationPreset(lead)
                  liveWFrac = updatedLead.widthFraction
                  liveHDp = updatedLead.heightDp
                  stackMembers.forEach { member ->
                    onUpdateWidget(
                      member.copy(
                        orientation = updatedLead.orientation,
                        widthFraction = updatedLead.widthFraction,
                        heightDp = updatedLead.heightDp,
                      )
                    )
                  }
                },
                modifier = Modifier.size(32.dp).testTag("orient_widget_btn_${lead.id}"),
              ) {
                Icon(Icons.Rounded.ScreenRotation, contentDescription = "Cycle widget orientation", tint = Color(0xFF60A5FA), modifier = Modifier.size(15.dp))
              }
            }

            // Bottom-right Resize handle with full 48dp touch area
            Box(
              modifier =
                Modifier.align(Alignment.BottomEnd)
                  .size(48.dp)
                  .pointerInput(lead.id, containerWidthPx) {
                    detectDragGestures(
                      onDrag = { change, dragAmount ->
                        change.consume()
                        liveWFrac = (liveWFrac + dragAmount.x / containerWidthPx.toFloat()).coerceIn(0.28f, 0.96f)
                        liveHDp = (liveHDp + dragAmount.y / density.density).coerceIn(68f, 400f)
                      },
                      onDragEnd = {
                        stackMembers.forEach { member ->
                          onUpdateWidget(member.copy(widthFraction = liveWFrac, heightDp = liveHDp))
                        }
                      },
                      onDragCancel = {
                        liveWFrac = lead.widthFraction
                        liveHDp = lead.heightDp
                      },
                    )
                  }
                  .testTag("resize_widget_btn_${lead.id}"),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.OpenInFull, contentDescription = "Resize widget", tint = Color(0xFF060709), modifier = Modifier.size(15.dp))
              }
            }
          }
        }
      }
    }

    if (editMode || activeEditWidgetId != null) {
      FilledTonalButton(
        onClick = {
          activeEditWidgetId = null
          onExitEditMode()
        },
        modifier =
          Modifier.align(Alignment.TopCenter)
            .statusBarsPadding()
            .padding(top = 12.dp)
            .testTag("done_editing_widget_btn"),
      ) {
        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Done Editing Widgets")
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun WidgetStackPagerOrSingle(
  slotId: Long,
  stackMembers: List<PlacedWidget>,
  widgetHost: RapidsAppWidgetHost,
  widthDp: Float,
  heightDp: Float,
  playback: MediaPlaybackState,
  builtInNoteText: String,
  folders: List<AppFolder>,
  usageSummaries: List<AppUsageSummary>,
  zenActive: Boolean,
  onUpdateBuiltInNote: (String) -> Unit,
  onPlayPauseMedia: () -> Unit,
  onLaunchFolderApp: (String) -> Unit,
  onTakeBreakClick: () -> Unit,
  onToggleZenClick: () -> Unit,
  onPlayWelcomeChime: () -> Unit,
) {
  if (stackMembers.size == 1) {
    RenderSingleWidgetContent(
      widget = stackMembers.first(),
      widgetHost = widgetHost,
      widthDp = widthDp,
      heightDp = heightDp,
      playback = playback,
      builtInNoteText = builtInNoteText,
      folders = folders,
      usageSummaries = usageSummaries,
      zenActive = zenActive,
      onUpdateBuiltInNote = onUpdateBuiltInNote,
      onPlayPauseMedia = onPlayPauseMedia,
      onLaunchFolderApp = onLaunchFolderApp,
      onTakeBreakClick = onTakeBreakClick,
      onToggleZenClick = onToggleZenClick,
      onPlayWelcomeChime = onPlayWelcomeChime,
    )
  } else {
    val pagerState = rememberPagerState(pageCount = { stackMembers.size })
    val scope = rememberCoroutineScope()
    Box(modifier = Modifier.fillMaxSize()) {
      HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize().testTag("wallpaper_widget_stack_pager_$slotId"),
      ) { pageIdx ->
        RenderSingleWidgetContent(
          widget = stackMembers[pageIdx],
          widgetHost = widgetHost,
          widthDp = widthDp,
          heightDp = heightDp,
          playback = playback,
          builtInNoteText = builtInNoteText,
          folders = folders,
          usageSummaries = usageSummaries,
          zenActive = zenActive,
          onUpdateBuiltInNote = onUpdateBuiltInNote,
          onPlayPauseMedia = onPlayPauseMedia,
          onLaunchFolderApp = onLaunchFolderApp,
          onTakeBreakClick = onTakeBreakClick,
          onToggleZenClick = onToggleZenClick,
          onPlayWelcomeChime = onPlayWelcomeChime,
        )
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .padding(bottom = 5.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.48f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .testTag("wallpaper_widget_stack_dots_$slotId"),
      ) {
        repeat(stackMembers.size) { dotIdx ->
          val active = pagerState.currentPage == dotIdx
          Box(
            modifier =
              Modifier.clip(CircleShape)
                .clickable { scope.launch { pagerState.animateScrollToPage(dotIdx) } }
                .size(width = if (active) 12.dp else 6.dp, height = 6.dp)
                .background(if (active) Color.White else Color.White.copy(alpha = 0.42f))
          )
        }
      }
    }
  }
}

@Composable
internal fun RenderSingleWidgetContent(
  widget: PlacedWidget,
  widgetHost: RapidsAppWidgetHost,
  widthDp: Float,
  heightDp: Float,
  playback: MediaPlaybackState,
  builtInNoteText: String,
  folders: List<AppFolder>,
  usageSummaries: List<AppUsageSummary>,
  zenActive: Boolean,
  onUpdateBuiltInNote: (String) -> Unit,
  onPlayPauseMedia: () -> Unit,
  onLaunchFolderApp: (String) -> Unit,
  onTakeBreakClick: () -> Unit,
  onToggleZenClick: () -> Unit,
  onPlayWelcomeChime: () -> Unit,
) {
  val isVertical = widget.orientation == WidgetOrientation.VERTICAL || heightDp > widthDp * 1.15f
  when (widget.widgetType) {
    WidgetType.ANDROID_APP_WIDGET ->
      AndroidWidgetHostSlot(
        widget = widget,
        widgetHost = widgetHost,
        widthDp = widthDp,
        heightDp = heightDp,
        modifier = Modifier.fillMaxSize(),
      )
    WidgetType.BUILTIN_CLOCK -> BuiltInClockWidget(isVertical = isVertical)
    WidgetType.BUILTIN_MUSIC -> BuiltInMusicWidget(playback = playback, isVertical = isVertical, onPlayPause = onPlayPauseMedia)
    WidgetType.BUILTIN_CALENDAR -> BuiltInCalendarWidget(isVertical = isVertical)
    WidgetType.BUILTIN_NOTES -> BuiltInNotesWidget(noteText = builtInNoteText, onUpdateNote = onUpdateBuiltInNote)
    WidgetType.BUILTIN_SYSTEM_INFO -> BuiltInSystemInfoWidget(isVertical = isVertical)
    WidgetType.BUILTIN_WEATHER_ATMOS -> BuiltInDaylightAtmosWidget(isVertical = isVertical)
    WidgetType.BUILTIN_USAGE_BREAKER -> BuiltInUsageBreakerWidget(usageSummaries = usageSummaries, isVertical = isVertical, onTakeBreakClick = onTakeBreakClick)
    WidgetType.BUILTIN_STEP_TIMER -> BuiltInFocusTimerWidget(isVertical = isVertical)
    WidgetType.BUILTIN_QUICK_TOGGLES -> BuiltInQuickTogglesWidget(zenActive = zenActive, isVertical = isVertical, onToggleZenClick = onToggleZenClick, onPlayWelcomeChime = onPlayWelcomeChime)
    WidgetType.BUILTIN_QUOTES_MANTRA -> BuiltInMantraWidget()
    WidgetType.BUILTIN_APP_FOLDER -> {
      val folder = folders.firstOrNull { it.id == widget.linkedFolderId } ?: folders.firstOrNull()
      BuiltInAppFolderWidget(folder = folder, onLaunchPackage = onLaunchFolderApp)
    }
  }
}

@Composable
private fun AndroidWidgetHostSlot(
  widget: PlacedWidget,
  widgetHost: RapidsAppWidgetHost,
  widthDp: Float,
  heightDp: Float,
  modifier: Modifier = Modifier,
) {
  val hostView =
    remember(widget.appWidgetId) {
      if (widget.appWidgetId >= 0) widgetHost.createHostView(widget.appWidgetId) else null
    }

  if (hostView != null) {
    LaunchedEffect(hostView, widthDp, heightDp) {
      widgetHost.updateWidgetSize(hostView, widthDp, heightDp)
    }
    AndroidView(factory = { hostView }, modifier = modifier)
  } else {
    Box(modifier = modifier.padding(12.dp), contentAlignment = Alignment.Center) {
      Text(
        text = "${widget.label.ifBlank { "System Widget" }} unavailable on this host",
        color = Color(0xFFB4B4BC),
        fontSize = 12.sp,
      )
    }
  }
}

@Composable
private fun BuiltInClockWidget(isVertical: Boolean) {
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(Unit) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      val wait = (60_000L - (nowMillis % 60_000L)).coerceIn(1_000L, 60_000L)
      delay(wait)
    }
  }
  val locale = Locale.getDefault()
  val dateObj = remember(nowMillis) { Date(nowMillis) }
  val timeStr = remember(nowMillis / 60_000L, locale) { SimpleDateFormat("hh:mm a", locale).format(dateObj) }
  val hourStr = remember(nowMillis / 60_000L, locale) { SimpleDateFormat("hh", locale).format(dateObj) }
  val minStr = remember(nowMillis / 60_000L, locale) { SimpleDateFormat("mm", locale).format(dateObj) }
  val dayStr = remember(nowMillis / 60_000L, locale) { SimpleDateFormat("EEE • MMM d", locale).format(dateObj) }

  if (isVertical) {
    Column(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(hourStr, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp)
      Text(minStr, color = Color(0xFF60A5FA), fontSize = 36.sp, fontWeight = FontWeight.Light, lineHeight = 36.sp)
      Spacer(Modifier.height(6.dp))
      Text(dayStr, color = Color(0xFFA1A1AA), fontSize = 11.sp, textAlign = TextAlign.Center)
    }
  } else {
    Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.Center) {
      Text(timeStr, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
      Text(dayStr, color = Color(0xFFA1A1AA), fontSize = 12.sp)
    }
  }
}

@Composable
private fun BuiltInMusicWidget(playback: MediaPlaybackState, isVertical: Boolean, onPlayPause: () -> Unit) {
  if (isVertical) {
    Column(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(22.dp))
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = if (playback.isActive) playback.title.ifBlank { "Now Playing" } else "No active media",
          color = Color.White,
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          maxLines = 2,
          textAlign = TextAlign.Center,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (playback.isActive) playback.artist.ifBlank { playback.outputDeviceName } else playback.outputDeviceName,
          color = Color(0xFFA1A1AA),
          fontSize = 11.sp,
          maxLines = 1,
        )
      }
      IconButton(onClick = onPlayPause) {
        Icon(
          imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
          contentDescription = "Play or pause",
          tint = Color.White,
        )
      }
    }
  } else {
    Row(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = if (playback.isActive) playback.title.ifBlank { "Now Playing" } else "No active media",
          color = Color.White,
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (playback.isActive) playback.artist.ifBlank { playback.outputDeviceName } else playback.outputDeviceName,
          color = Color(0xFFA1A1AA),
          fontSize = 12.sp,
          maxLines = 1,
        )
      }
      IconButton(onClick = onPlayPause) {
        Icon(
          imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
          contentDescription = "Play or pause",
          tint = Color.White,
        )
      }
    }
  }
}

@Composable
private fun BuiltInCalendarWidget(isVertical: Boolean) {
  val context = LocalContext.current
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(Unit) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      val wait = (60_000L - (nowMillis % 60_000L)).coerceIn(5_000L, 60_000L)
      delay(wait)
    }
  }
  val locale = Locale.getDefault()
  val nowDate = remember(nowMillis / 60_000L) { Date(nowMillis) }
  val dayNum = remember(nowDate, locale) { SimpleDateFormat("d", locale).format(nowDate) }
  val monthYear = remember(nowDate, locale) { SimpleDateFormat("MMMM yyyy", locale).format(nowDate) }
  val weekday = remember(nowDate, locale) { SimpleDateFormat("EEEE", locale).format(nowDate) }

  val clickMod = Modifier.clickable {
    runCatching {
      val intent = Intent(Intent.ACTION_VIEW).setData(CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build())
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(intent)
    }
  }

  if (isVertical) {
    Column(
      modifier = Modifier.fillMaxSize().then(clickMod).padding(14.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(dayNum, color = Color(0xFF60A5FA), fontSize = 38.sp, fontWeight = FontWeight.Bold)
      Text(weekday, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
      Text(monthYear, color = Color(0xFFA1A1AA), fontSize = 11.sp, textAlign = TextAlign.Center)
    }
  } else {
    Row(
      modifier = Modifier.fillMaxSize().then(clickMod).padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(dayNum, color = Color(0xFF60A5FA), fontSize = 34.sp, fontWeight = FontWeight.Bold)
      Spacer(Modifier.width(14.dp))
      Column {
        Text(weekday, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Text(monthYear, color = Color(0xFFA1A1AA), fontSize = 12.sp)
      }
    }
  }
}

@Composable
private fun BuiltInNotesWidget(noteText: String, onUpdateNote: (String) -> Unit) {
  var editing by remember { mutableStateOf(false) }
  var draft by remember(noteText) { mutableStateOf(noteText) }

  Column(
    modifier = Modifier.fillMaxSize().clickable { editing = true }.padding(14.dp),
    verticalArrangement = Arrangement.Center,
  ) {
    Text("QUICK NOTE", color = Color(0xFF60A5FA), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(4.dp))
    Text(noteText, color = Color.White, fontSize = 13.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
  }

  if (editing) {
    AlertDialog(
      onDismissRequest = { editing = false },
      title = { Text("Edit Home Note") },
      text = { OutlinedTextField(value = draft, onValueChange = { draft = it }, singleLine = false, maxLines = 4, modifier = Modifier.fillMaxWidth()) },
      confirmButton = {
        TextButton(onClick = { onUpdateNote(draft.ifBlank { "Tap to edit your home note..." }); editing = false }) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { editing = false }) { Text("Cancel") } },
    )
  }
}

@Composable
private fun BuiltInSystemInfoWidget(isVertical: Boolean) {
  val context = LocalContext.current
  var refreshTick by remember { mutableIntStateOf(0) }
  LaunchedEffect(Unit) {
    while (true) {
      delay(15_000L)
      refreshTick++
    }
  }

  val stats =
    remember(refreshTick) {
      val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
      val battery = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it >= 0 } ?: 100
      val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
      val mi = ActivityManager.MemoryInfo()
      am?.getMemoryInfo(mi)
      val freeRamGb = (mi.availMem / (1024.0 * 1024.0 * 1024.0))
      val stat = StatFs(Environment.getDataDirectory().path)
      val freeDiskGb = (stat.availableBytes / (1024.0 * 1024.0 * 1024.0))
      Triple(battery, freeRamGb, freeDiskGb)
    }

  if (isVertical) {
    Column(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalArrangement = Arrangement.SpaceEvenly,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      MetricBlock("Battery", "${stats.first}%")
      MetricBlock("Free RAM", String.format(Locale.US, "%.1f GB", stats.second))
      MetricBlock("Storage", String.format(Locale.US, "%.1f GB", stats.third))
    }
  } else {
    Row(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      MetricBlock("Battery", "${stats.first}%")
      MetricBlock("Free RAM", String.format(Locale.US, "%.1f GB", stats.second))
      MetricBlock("Storage", String.format(Locale.US, "%.1f GB", stats.third))
    }
  }
}

@Composable
private fun BuiltInDaylightAtmosWidget(isVertical: Boolean) {
  var hour by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
  LaunchedEffect(Unit) {
    while (true) {
      hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
      delay(60_000L)
    }
  }
  val (phase, subtitle, accent) =
    when (hour) {
      in 5..8 -> Triple("Dawn Clarity", "Quiet morning focus window", Color(0xFFFBBF24))
      in 9..16 -> Triple("Daylight Peak", "High-contrast active workspace", Color(0xFF60A5FA))
      in 17..20 -> Triple("Golden Dusk", "Transition to low-distraction evening", Color(0xFFFB923C))
      else -> Triple("Deep Nocturne", "Calm OLED midnight hours", Color(0xFFA78BFA))
    }

  if (isVertical) {
    Column(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = if (hour in 6..18) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(30.dp),
      )
      Spacer(Modifier.height(8.dp))
      Text(phase, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
      Text(subtitle, color = Color(0xFFA1A1AA), fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 2)
    }
  } else {
    Row(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(phase, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = Color(0xFFA1A1AA), fontSize = 12.sp)
      }
      Icon(
        imageVector = if (hour in 6..18) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(30.dp),
      )
    }
  }
}

@Composable
private fun BuiltInUsageBreakerWidget(
  usageSummaries: List<AppUsageSummary>,
  isVertical: Boolean,
  onTakeBreakClick: () -> Unit,
) {
  val totalMin = remember(usageSummaries) { usageSummaries.sumOf { it.minutesUsedToday } }
  val protectedCount = remember(usageSummaries) { usageSummaries.count { it.rule != null } }

  if (isVertical) {
    Column(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text("USAGE BREAKER", color = Color(0xFF34D399), fontSize = 10.sp, fontWeight = FontWeight.Bold)
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("${totalMin}m", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("$protectedCount guarded", color = Color(0xFFA1A1AA), fontSize = 11.sp)
      }
      FilledTonalButton(onClick = onTakeBreakClick, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
        Text("15m Break", fontSize = 11.sp)
      }
    }
  } else {
    Row(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("USAGE BREAKER", color = Color(0xFF34D399), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text("${totalMin}m screen time", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text("$protectedCount guarded apps today", color = Color(0xFFA1A1AA), fontSize = 12.sp)
      }
      FilledTonalButton(onClick = onTakeBreakClick, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
        Text("15m Break", fontSize = 12.sp)
      }
    }
  }
}

@Composable
private fun BuiltInFocusTimerWidget(isVertical: Boolean) {
  var secondsLeft by remember { mutableIntStateOf(25 * 60) }
  var running by remember { mutableStateOf(false) }

  LaunchedEffect(running) {
    while (running && secondsLeft > 0) {
      delay(1_000L)
      secondsLeft--
    }
    if (secondsLeft == 0) running = false
  }

  val mins = secondsLeft / 60
  val secs = secondsLeft % 60
  val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)

  if (isVertical) {
    Column(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text("DEEP FOCUS", color = Color(0xFFF59E0B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
      Text(formatted, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        IconButton(onClick = { running = !running }) {
          Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Toggle timer", tint = Color.White)
        }
        IconButton(onClick = { running = false; secondsLeft = 25 * 60 }) {
          Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer", tint = Color(0xFFA1A1AA))
        }
      }
    }
  } else {
    Row(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text("DEEP FOCUS", color = Color(0xFFF59E0B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(formatted, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
      }
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        IconButton(onClick = { running = !running }) {
          Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Toggle timer", tint = Color.White)
        }
        IconButton(onClick = { running = false; secondsLeft = 25 * 60 }) {
          Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer", tint = Color(0xFFA1A1AA))
        }
      }
    }
  }
}

@Composable
private fun BuiltInQuickTogglesWidget(
  zenActive: Boolean,
  isVertical: Boolean,
  onToggleZenClick: () -> Unit,
  onPlayWelcomeChime: () -> Unit,
) {
  val context = LocalContext.current
  if (isVertical) {
    Column(
      modifier = Modifier.fillMaxSize().padding(10.dp),
      verticalArrangement = Arrangement.SpaceEvenly,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
        QuickToggleChip(Icons.Rounded.Wifi, "Wi-Fi") {
          runCatching { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
        QuickToggleChip(Icons.Rounded.Bluetooth, "BT") {
          runCatching { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
      }
      Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
        QuickToggleChip(
          icon = Icons.Rounded.HourglassTop,
          label = if (zenActive) "Zen On" else "Zen",
          highlighted = zenActive,
          onClick = onToggleZenClick,
        )
        QuickToggleChip(Icons.Rounded.GraphicEq, "Chime", onClick = onPlayWelcomeChime)
      }
    }
  } else {
    Row(
      modifier = Modifier.fillMaxSize().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
      QuickToggleChip(Icons.Rounded.Wifi, "Wi-Fi") {
        runCatching { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
      }
      QuickToggleChip(Icons.Rounded.Bluetooth, "Bluetooth") {
        runCatching { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
      }
      QuickToggleChip(
        icon = Icons.Rounded.HourglassTop,
        label = if (zenActive) "Zen On" else "Zen Off",
        highlighted = zenActive,
        onClick = onToggleZenClick,
      )
      QuickToggleChip(Icons.Rounded.GraphicEq, "Chime", onClick = onPlayWelcomeChime)
    }
  }
}

@Composable
private fun QuickToggleChip(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  highlighted: Boolean = false,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier =
      Modifier.clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 8.dp, vertical = 6.dp),
  ) {
    Icon(icon, contentDescription = label, tint = if (highlighted) Color(0xFF34D399) else Color.White, modifier = Modifier.size(22.dp))
    Spacer(Modifier.height(4.dp))
    Text(label, color = Color(0xFFD4D4D8), fontSize = 11.sp)
  }
}

@Composable
private fun BuiltInMantraWidget() {
  val mantras = remember {
    listOf(
      "Quiet the noise. Keep what moves you forward.",
      "Do one meaningful thing cleanly before checking feeds.",
      "Your attention is your most valuable asset.",
      "Simplicity is the fastest way to clarity.",
    )
  }
  var idx by remember { mutableIntStateOf(0) }
  Column(
    modifier = Modifier.fillMaxSize().clickable { idx = (idx + 1) % mantras.size }.padding(14.dp),
    verticalArrangement = Arrangement.Center,
  ) {
    Text("DAILY INTENTION", color = Color(0xFFC084FC), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(4.dp))
    Text(mantras[idx], color = Color.White, fontSize = 13.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
  }
}

@Composable
private fun BuiltInAppFolderWidget(folder: AppFolder?, onLaunchPackage: (String) -> Unit) {
  if (folder == null) {
    Box(modifier = Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
      Text("Assign a folder in Customize -> App Folders", color = Color(0xFFA1A1AA), fontSize = 12.sp)
    }
    return
  }
  Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
      Text(folder.name, color = folder.accentColorArgb.toComposeColor(), fontSize = 13.sp, fontWeight = FontWeight.Bold)
      Text("${folder.packages.size} apps", color = Color(0xFFA1A1AA), fontSize = 11.sp)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      folder.packages.take(4).forEach { pkg ->
        Box(
          modifier =
            Modifier.weight(1f)
              .clip(RoundedCornerShape(10.dp))
              .background(Color.White.copy(alpha = 0.08f))
              .clickable { onLaunchPackage(pkg) }
              .padding(vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = pkg.substringAfterLast('.').take(6).replaceFirstChar { it.uppercase() },
            color = Color.White,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun MetricBlock(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    Text(label, color = Color(0xFFA1A1AA), fontSize = 11.sp)
  }
}

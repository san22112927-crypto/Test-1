package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ButtonShape
import com.example.model.FloatingActionType
import com.example.model.FloatingButtonSettings
import com.example.model.FloatingGestureBinding
import com.example.model.FloatingGestureSlot
import com.example.model.InstalledApp
import com.example.model.VisualEffectStyle
import com.example.model.toComposeColor
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FloatingShortcutButton(
  settings: FloatingButtonSettings,
  containerWidthPx: Int,
  containerHeightPx: Int,
  repositionMode: Boolean,
  onRepositionFinished: (Float, Float) -> Unit,
  onGestureTriggered: (FloatingGestureSlot) -> Unit,
  modifier: Modifier = Modifier,
  singleTapIconBitmap: ImageBitmap? = null,
  customImageBitmap: ImageBitmap? = null,
) {
  if (!settings.enabled || containerWidthPx <= 0 || containerHeightPx <= 0) return

  val density = LocalDensity.current
  val layoutDirection = LocalLayoutDirection.current
  val haptics = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()

  val sizeDp = settings.sizeDp.coerceIn(48f, 88f).dp
  val sizePx = with(density) { sizeDp.toPx() }
  val swipeThresholdPx = with(density) { 26.dp.toPx() }

  val safeInsets = WindowInsets.safeDrawing.asPaddingValues()
  val edgeMarginPx = with(density) { 18.dp.toPx() }
  val minSafeX = with(density) { safeInsets.calculateLeftPadding(layoutDirection).toPx() } + edgeMarginPx
  val maxSafeX =
    (containerWidthPx - with(density) { safeInsets.calculateRightPadding(layoutDirection).toPx() } - edgeMarginPx - sizePx)
      .coerceAtLeast(minSafeX)
  val minSafeY = with(density) { safeInsets.calculateTopPadding().toPx() } + edgeMarginPx
  val maxSafeY =
    (containerHeightPx - with(density) { safeInsets.calculateBottomPadding().toPx() } - (edgeMarginPx + with(density) { 4.dp.toPx() }) - sizePx)
      .coerceAtLeast(minSafeY)
  val rangeX = (maxSafeX - minSafeX).coerceAtLeast(1f)
  val rangeY = (maxSafeY - minSafeY).coerceAtLeast(1f)

  var isPressed by remember { mutableStateOf(false) }
  var dragOffsetX by remember { mutableFloatStateOf(0f) }
  var dragOffsetY by remember { mutableFloatStateOf(0f) }
  var activeSlideSlot by remember { mutableStateOf<FloatingGestureSlot?>(null) }

  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && settings.animateInteractions) 0.91f else 1f,
      animationSpec = spring(stiffness = 620f, dampingRatio = 0.85f),
      label = "fb_scale",
    )

  val buttonShape: Shape =
    when (settings.shape) {
      ButtonShape.CIRCLE -> CircleShape
      ButtonShape.SQUIRCLE -> RoundedCornerShape(18.dp)
      ButtonShape.PILL -> RoundedCornerShape(50)
      ButtonShape.DIAMOND -> RoundedCornerShape(12.dp)
    }

  val baseColor = settings.colorArgb.toComposeColor().copy(alpha = settings.alpha.coerceIn(0.25f, 1f))
  val iconColor = settings.iconColorArgb.toComposeColor()

  val baseX = minSafeX + (settings.xFraction.coerceIn(0f, 1f) * rangeX) + dragOffsetX
  val baseY = minSafeY + (settings.yFraction.coerceIn(0f, 1f) * rangeY) + dragOffsetY

  var tapCount by remember { mutableIntStateOf(0) }
  var tapDispatchJob by remember { mutableStateOf<Job?>(null) }

  val currentSettings by rememberUpdatedState(settings)
  val currentReposition by rememberUpdatedState(repositionMode)

  val clampedX = baseX.coerceIn(minSafeX, maxSafeX).roundToInt()
  val clampedY = baseY.coerceIn(minSafeY, maxSafeY).roundToInt()

  Box(modifier = modifier.fillMaxSize()) {
    // Sleek directional slide indicator HUD when sliding Up / Down / Left / Right
    AnimatedVisibility(
      visible = activeSlideSlot != null && !repositionMode,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier =
        Modifier.offset {
          val hudX = (clampedX - with(density) { 80.dp.toPx() }).coerceIn(16f, (containerWidthPx - 220).coerceAtLeast(16).toFloat()).roundToInt()
          val hudY = (clampedY - with(density) { 46.dp.toPx() }).coerceAtLeast(24f).roundToInt()
          IntOffset(hudX, hudY)
        },
    ) {
      val slot = activeSlideSlot
      val binding = slot?.let { settings.bindings[it] } ?: FloatingGestureBinding()
      val arrow =
        when (slot) {
          FloatingGestureSlot.SWIPE_UP -> "↑"
          FloatingGestureSlot.SWIPE_DOWN -> "↓"
          FloatingGestureSlot.SWIPE_LEFT -> "←"
          FloatingGestureSlot.SWIPE_RIGHT -> "→"
          else -> "•"
        }
      val actionText =
        if (binding.actionType == FloatingActionType.LAUNCH_APP && !binding.customLabel.isNullOrBlank()) {
          binding.customLabel
        } else {
          binding.actionType.displayName
        }

      Box(
        modifier =
          Modifier.clip(CircleShape)
            .background(Color(0xEB0B0C0E))
            .border(1.dp, Color.White.copy(alpha = 0.20f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp)
      ) {
        Text(
          text = "$arrow $actionText",
          color = Color(0xFFFAFAFA),
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Box(
      modifier =
        Modifier.offset { IntOffset(clampedX, clampedY) }
          .size(sizeDp)
          .scale(scale)
          .rotate(if (settings.shape == ButtonShape.DIAMOND) 45f else 0f)
          .then(
            if (settings.shadowEnabled) {
              Modifier.shadow(
                elevation = if (settings.effect == VisualEffectStyle.GLOW) 14.dp else 6.dp,
                shape = buttonShape,
                ambientColor = baseColor,
                spotColor = baseColor,
              )
            } else {
              Modifier
            }
          )
          .clip(buttonShape)
          .background(baseColor)
          .then(
            when (settings.effect) {
              VisualEffectStyle.RING -> Modifier.border(1.5.dp, Color.White.copy(alpha = 0.65f), buttonShape)
              VisualEffectStyle.GLOW -> Modifier.border(1.5.dp, Color.White.copy(alpha = 0.35f), buttonShape)
              VisualEffectStyle.FROST -> Modifier.border(1.dp, Color.White.copy(alpha = 0.24f), buttonShape)
              VisualEffectStyle.NONE -> Modifier
            }
          )
          .pointerInput(containerWidthPx, containerHeightPx) {
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              down.consume()
              isPressed = true

              var totalDx = 0f
              var totalDy = 0f
              var movedPastSwipe = false
              var longPressFired = false

              val longPressJob =
                if (!currentReposition) {
                  scope.launch {
                    delay(420L)
                    if (isPressed && !movedPastSwipe) {
                      longPressFired = true
                      tapDispatchJob?.cancel()
                      tapCount = 0
                      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                      onGestureTriggered(FloatingGestureSlot.LONG_PRESS)
                    }
                  }
                } else {
                  null
                }

              while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull() ?: break
                if (!change.pressed) {
                  change.consume()
                  break
                }
                val dx = change.position.x - change.previousPosition.x
                val dy = change.position.y - change.previousPosition.y
                totalDx += dx
                totalDy += dy

                if (currentReposition) {
                  dragOffsetX += dx
                  dragOffsetY += dy
                  movedPastSwipe = true
                } else if (hypot(totalDx, totalDy) > swipeThresholdPx) {
                  movedPastSwipe = true
                  longPressJob?.cancel()
                  val directionSlot =
                    if (abs(totalDx) > abs(totalDy)) {
                      if (totalDx > 0) FloatingGestureSlot.SWIPE_RIGHT else FloatingGestureSlot.SWIPE_LEFT
                    } else {
                      if (totalDy > 0) FloatingGestureSlot.SWIPE_DOWN else FloatingGestureSlot.SWIPE_UP
                    }
                  if (activeSlideSlot != directionSlot) {
                    activeSlideSlot = directionSlot
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  }
                } else {
                  activeSlideSlot = null
                }
                change.consume()
              }

              isPressed = false
              activeSlideSlot = null
              longPressJob?.cancel()

              if (currentReposition) {
                val droppedX = (minSafeX + currentSettings.xFraction.coerceIn(0f, 1f) * rangeX + dragOffsetX).coerceIn(minSafeX, maxSafeX)
                val droppedY = (minSafeY + currentSettings.yFraction.coerceIn(0f, 1f) * rangeY + dragOffsetY).coerceIn(minSafeY, maxSafeY)
                val newX = ((droppedX - minSafeX) / rangeX).coerceIn(0f, 1f)
                val newY = ((droppedY - minSafeY) / rangeY).coerceIn(0f, 1f)
                dragOffsetX = 0f
                dragOffsetY = 0f
                onRepositionFinished(newX, newY)
              } else if (!longPressFired) {
                if (movedPastSwipe) {
                  tapDispatchJob?.cancel()
                  tapCount = 0
                  val slot =
                    if (abs(totalDx) > abs(totalDy)) {
                      if (totalDx > 0) FloatingGestureSlot.SWIPE_RIGHT else FloatingGestureSlot.SWIPE_LEFT
                    } else {
                      if (totalDy > 0) FloatingGestureSlot.SWIPE_DOWN else FloatingGestureSlot.SWIPE_UP
                    }
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onGestureTriggered(slot)
                } else {
                  val hasDouble =
                    (currentSettings.bindings[FloatingGestureSlot.DOUBLE_TAP]?.actionType ?: FloatingActionType.NONE) !=
                      FloatingActionType.NONE
                  val hasTriple =
                    (currentSettings.bindings[FloatingGestureSlot.TRIPLE_TAP]?.actionType ?: FloatingActionType.NONE) !=
                      FloatingActionType.NONE

                  if (!hasDouble && !hasTriple) {
                    tapDispatchJob?.cancel()
                    tapCount = 0
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onGestureTriggered(FloatingGestureSlot.SINGLE_TAP)
                  } else {
                    tapCount++
                    tapDispatchJob?.cancel()
                    if (tapCount >= 3 || (!hasTriple && tapCount >= 2)) {
                      val slot =
                        if (tapCount >= 3 && hasTriple) FloatingGestureSlot.TRIPLE_TAP
                        else FloatingGestureSlot.DOUBLE_TAP
                      tapCount = 0
                      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                      onGestureTriggered(slot)
                    } else {
                      tapDispatchJob =
                        scope.launch {
                          delay(if (hasTriple) 190L else 150L)
                          val count = tapCount
                          tapCount = 0
                          val slot =
                            when (count) {
                              1 -> FloatingGestureSlot.SINGLE_TAP
                              2 -> FloatingGestureSlot.DOUBLE_TAP
                              else -> FloatingGestureSlot.TRIPLE_TAP
                            }
                          onGestureTriggered(slot)
                        }
                    }
                  }
                }
              }
            }
          }
          .semantics {
            onClick(label = "Run shortcut action") {
              if (!currentReposition) {
                onGestureTriggered(FloatingGestureSlot.SINGLE_TAP)
                true
              } else {
                false
              }
            }
          }
          .testTag("floating_shortcut_button"),
      contentAlignment = Alignment.Center,
    ) {
      val singleBinding = settings.bindings[FloatingGestureSlot.SINGLE_TAP]
      if (!repositionMode && customImageBitmap != null) {
        Image(
          bitmap = customImageBitmap,
          contentDescription = stringResource(R.string.home_floating_button_cd),
          contentScale = ContentScale.Crop,
          filterQuality = FilterQuality.High,
          modifier =
            Modifier.fillMaxSize()
              .clip(buttonShape)
              .rotate(if (settings.shape == ButtonShape.DIAMOND) -45f else 0f)
              .testTag("floating_button_custom_image"),
        )
      } else if (!repositionMode && singleBinding?.actionType == FloatingActionType.LAUNCH_APP && singleTapIconBitmap != null) {
        Image(
          bitmap = singleTapIconBitmap,
          contentDescription = stringResource(R.string.home_floating_button_cd),
          filterQuality = FilterQuality.High,
          modifier =
            Modifier.size((settings.sizeDp * 0.56f).dp)
              .clip(CircleShape)
              .rotate(if (settings.shape == ButtonShape.DIAMOND) -45f else 0f),
        )
      } else {
        val singleAction = singleBinding?.actionType ?: FloatingActionType.LAUNCH_APP
        val iconAngle = if (settings.shape == ButtonShape.DIAMOND) -45f else 0f
        Icon(
          imageVector =
            when {
              repositionMode -> Icons.Rounded.DragIndicator
              singleAction == FloatingActionType.LAUNCH_APP -> Icons.Rounded.Add
              else -> iconForFloatingAction(singleAction)
            },
          contentDescription = stringResource(R.string.home_floating_button_cd),
          tint = iconColor,
          modifier =
            Modifier.size((settings.sizeDp * 0.44f).dp)
              .rotate(iconAngle),
        )
      }
    }
  }
}

fun iconForFloatingAction(action: FloatingActionType): ImageVector =
  when (action) {
    FloatingActionType.OPEN_QUICK_PANEL -> Icons.Rounded.Add
    FloatingActionType.OPEN_APP_LIST -> Icons.Rounded.Apps
    FloatingActionType.OPEN_WIDGET_FOLDERS -> Icons.Rounded.FolderOpen
    FloatingActionType.OPEN_CUSTOMIZE -> Icons.Rounded.Tune
    FloatingActionType.OPEN_USAGE_BREAKER -> Icons.Rounded.Shield
    FloatingActionType.TOGGLE_MUSIC -> Icons.Rounded.MusicNote
    FloatingActionType.LAUNCH_APP -> Icons.Rounded.Bolt
    FloatingActionType.OPEN_SYSTEM_SETTINGS -> Icons.Rounded.Settings
    FloatingActionType.OPEN_WIFI_SETTINGS -> Icons.Rounded.Wifi
    FloatingActionType.REVEAL_HIDDEN_APPS -> Icons.Rounded.VisibilityOff
    FloatingActionType.TOGGLE_ZEN_MODE -> Icons.Rounded.HourglassTop
    FloatingActionType.PLAY_WELCOME_CHIME -> Icons.Rounded.GraphicEq
    FloatingActionType.NONE -> Icons.Rounded.RadioButtonUnchecked
  }

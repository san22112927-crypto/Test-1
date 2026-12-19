package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.gesture.GesturePoint
import com.example.model.SecretGestureSettings
import com.example.model.SecretGestureType
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SecretGestureOverlay(
  settings: SecretGestureSettings,
  containerWidthPx: Int,
  containerHeightPx: Int,
  onEvaluateGesture: (points: List<GesturePoint>, isTwoFingerTap: Boolean) -> Boolean,
  onPlainTapOutsideMatch: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (!settings.enabled || containerWidthPx <= 0 || containerHeightPx <= 0) return

  val density = LocalDensity.current
  val haptics = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()

  val zoneX = (settings.areaX.coerceIn(0f, 0.8f) * containerWidthPx).roundToInt()
  val zoneY = (settings.areaY.coerceIn(0.05f, 0.85f) * containerHeightPx).roundToInt()
  val zoneW = (settings.areaWidth.coerceIn(0.2f, 1f) * containerWidthPx).roundToInt()
  val zoneH = (settings.areaHeight.coerceIn(0.15f, 0.8f) * containerHeightPx).roundToInt()

  var activeStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
  var matchFlashColor by remember { mutableStateOf<Color?>(null) }

  Box(
    modifier =
      modifier
        .offset { IntOffset(zoneX, zoneY) }
        .size(
          width = with(density) { zoneW.toDp() },
          height = with(density) { zoneH.toDp() },
        )
        .pointerInput(settings) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val points = mutableListOf(down.position)
            var maxPointers = 1
            var maxMove = 0f
            activeStroke = if (settings.visualTrailFeedback) listOf(down.position) else emptyList()

            while (true) {
              val event = awaitPointerEvent()
              val pressed = event.changes.filter { it.pressed }
              if (pressed.size > maxPointers) {
                maxPointers = pressed.size
              }
              if (pressed.isEmpty()) {
                event.changes.forEach { it.consume() }
                break
              }
              val primary = pressed.first()
              val d = hypot(primary.position.x - down.position.x, primary.position.y - down.position.y)
              if (d > maxMove) {
                maxMove = d
              }
              if (primary.position != points.last()) {
                points.add(primary.position)
                if (settings.visualTrailFeedback) {
                  activeStroke = points.toList()
                }
              }
              pressed.forEach { it.consume() }
            }

            if (settings.gestureType == SecretGestureType.TWO_FINGER_TAP && maxPointers >= 2 && maxMove < 36f) {
              val matched = onEvaluateGesture(emptyList(), true)
              if (matched && settings.hapticFeedback) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              }
            } else if (maxMove > 36f && points.size >= 4) {
              val gesturePoints = points.map { GesturePoint(it.x, it.y) }
              val matched = onEvaluateGesture(gesturePoints, false)
              if (matched) {
                if (settings.hapticFeedback) {
                  haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                if (settings.visualTrailFeedback) {
                  matchFlashColor = Color(0xFF38BDF8)
                }
              }
            } else if (maxMove < 16f && maxPointers == 1) {
              onPlainTapOutsideMatch()
            }

            scope.launch {
              delay(180L)
              activeStroke = emptyList()
              matchFlashColor = null
            }
          }
        }
  ) {
    if (settings.visualTrailFeedback && activeStroke.size >= 2) {
      Canvas(modifier = Modifier.matchParentSize()) {
        val path = Path().apply {
          moveTo(activeStroke.first().x, activeStroke.first().y)
          for (i in 1 until activeStroke.size) {
            lineTo(activeStroke[i].x, activeStroke[i].y)
          }
        }
        drawPath(
          path = path,
          color = matchFlashColor ?: Color(0xFF38BDF8).copy(alpha = 0.55f),
          style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
      }
    }
  }
}

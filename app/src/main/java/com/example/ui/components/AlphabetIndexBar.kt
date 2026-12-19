package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AlphabetLayout
import com.example.model.AlphabetNavSettings
import com.example.model.AlphabetPosition
import com.example.model.ButtonShape
import com.example.model.toComposeColor
import com.example.ui.theme.toComposeFontWeight
import com.example.ui.theme.toFontFamily
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

val FULL_ALPHABET_LETTERS: List<String> = ('A'..'Z').map { it.toString() }

@Composable
fun AlphabetIndexBar(
  letters: List<String>,
  activeLetter: String?,
  settings: AlphabetNavSettings,
  onLetterSelected: (String) -> Unit,
  modifier: Modifier = Modifier,
  onScrubStateChanged: (letter: String?, normalizedY: Float?) -> Unit = { _, _ -> },
) {
  if (!settings.enabled || letters.isEmpty()) return

  val haptics = LocalHapticFeedback.current
  val density = LocalDensity.current
  val isDraggingState = remember { mutableStateOf(false) }
  val hoveredIndexState = remember { mutableIntStateOf(-1) }
  val hoveredFractionState = remember { mutableFloatStateOf(-1f) }
  var barHeightPx by remember { mutableIntStateOf(1) }

  val containerShape =
    when (settings.shape) {
      ButtonShape.CIRCLE -> RoundedCornerShape(50)
      ButtonShape.PILL -> RoundedCornerShape(999.dp)
      ButtonShape.SQUIRCLE -> RoundedCornerShape(16.dp)
      ButtonShape.DIAMOND -> RoundedCornerShape(8.dp)
    }

  val fontFamily = settings.font.toFontFamily()
  val activeColor = settings.activeColorArgb.toComposeColor()
  val idleColor = settings.colorArgb.toComposeColor().copy(alpha = settings.opacity)
  val bgColor =
    if (settings.backgroundAlpha > 0.01f) {
      settings.backgroundColorArgb.toComposeColor().copy(alpha = settings.backgroundAlpha)
    } else {
      Color.Transparent
    }

  val isRight = settings.position == AlphabetPosition.RIGHT
  val wavePushPx = with(density) { 16.dp.toPx() } * (if (isRight) -1f else 1f)
  val letterShadow =
    remember(settings.shadowEnabled, settings.backgroundAlpha) {
      if (settings.shadowEnabled || settings.backgroundAlpha < 0.2f) {
        Shadow(color = Color.Black.copy(alpha = 0.65f), offset = Offset(0f, 1f), blurRadius = 5f)
      } else {
        null
      }
    }

  BoxWithConstraints(
    modifier = modifier.testTag("alphabet_index_bar"),
    contentAlignment = if (isRight) Alignment.CenterEnd else Alignment.CenterStart,
  ) {
    val availableHeightDp = maxHeight.value
    val count = letters.size.coerceAtLeast(1)
    val perItemEst = (settings.letterSizeSp * 1.55f).coerceAtLeast(15f) + settings.spacingDp
    val neededHeightDp = count * perItemEst + 16f
    val isConstrained = availableHeightDp.isFinite() && availableHeightDp > 80f && neededHeightDp > availableHeightDp
    val slotDp = if (isConstrained) ((availableHeightDp - 14f) / count).coerceAtLeast(8f) else perItemEst
    val effectiveSpacingDp = if (isConstrained) 0f else settings.spacingDp
    val effectiveLetterSp =
      if (isConstrained) (slotDp * 0.66f).coerceIn(7.5f, settings.letterSizeSp)
      else settings.letterSizeSp

    // Minimal crisp letter preview bubble while scrubbing
    val hoveredIdx = hoveredIndexState.intValue
    AnimatedVisibility(
      visible = isDraggingState.value && hoveredIdx in letters.indices,
      enter = fadeIn(tween(80)),
      exit = fadeOut(tween(120)),
      modifier =
        Modifier.align(if (isRight) Alignment.CenterStart else Alignment.CenterEnd)
          .padding(horizontal = 58.dp),
    ) {
      val previewLetter = letters.getOrNull(hoveredIdx) ?: ""
      Box(
        modifier =
          Modifier.size(52.dp)
            .clip(CircleShape)
            .background(Color(0xE60B0C0E))
            .border(1.dp, activeColor.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = previewLetter,
          fontFamily = fontFamily,
          fontSize = 22.sp,
          fontWeight = FontWeight.Bold,
          color = activeColor,
        )
      }
    }

    val barModifier =
      Modifier.widthIn(min = 34.dp, max = 52.dp)
        .then(if (isConstrained) Modifier.heightIn(max = availableHeightDp.dp) else Modifier)
        .onSizeChanged { barHeightPx = it.height.coerceAtLeast(1) }
        .clip(containerShape)
        .background(bgColor)
        .then(
          if (settings.glowEnabled) {
            Modifier.border(1.dp, activeColor.copy(alpha = 0.30f), containerShape)
          } else {
            Modifier
          }
        )
        .padding(vertical = 6.dp, horizontal = 4.dp)
        .pointerInput(letters) {
          val touchSlop = viewConfiguration.touchSlop
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            fun selectAtY(y: Float) {
              val fraction = (y / barHeightPx.toFloat()).coerceIn(0f, 0.9999f)
              hoveredFractionState.floatValue = fraction
              val idx = (fraction * letters.size).toInt().coerceIn(0, letters.lastIndex)
              val letter = letters[idx]
              if (idx != hoveredIndexState.intValue) {
                hoveredIndexState.intValue = idx
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onLetterSelected(letter)
              }
              onScrubStateChanged(letter, fraction)
            }

            var decidedVerticalScrub = false
            var yieldedHorizontalSwipe = false
            while (true) {
              val event = awaitPointerEvent()
              val change = event.changes.firstOrNull { it.id == down.id } ?: break
              if (!change.pressed) {
                if (!decidedVerticalScrub && !yieldedHorizontalSwipe) {
                  // Clean single tap on a letter
                  change.consume()
                  isDraggingState.value = true
                  selectAtY(down.position.y)
                }
                break
              }

              val totalDx = kotlin.math.abs(change.position.x - down.position.x)
              val totalDy = kotlin.math.abs(change.position.y - down.position.y)

              if (!decidedVerticalScrub) {
                if (totalDx > touchSlop && totalDx > totalDy * 1.1f) {
                  // Horizontal swipe across edge -> yield immediately so HomeScreen/AppDrawer handles it
                  yieldedHorizontalSwipe = true
                  break
                } else if (totalDy > touchSlop) {
                  decidedVerticalScrub = true
                  isDraggingState.value = true
                  change.consume()
                  selectAtY(change.position.y)
                }
              } else {
                change.consume()
                selectAtY(change.position.y)
              }
            }

            isDraggingState.value = false
            hoveredIndexState.intValue = -1
            hoveredFractionState.floatValue = -1f
            onScrubStateChanged(null, null)
          }
        }
        .semantics { contentDescription = "Alphabetical index navigation" }

    Column(
      modifier = barModifier,
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(effectiveSpacingDp.dp),
    ) {
      val denom = letters.lastIndex.coerceAtLeast(1).toFloat()
      letters.forEachIndexed { index, letter ->
        val itemFraction = if (letters.size > 1) index.toFloat() / denom else 0.5f
        val curveOffsetDp =
          when (settings.layout) {
            AlphabetLayout.STRAIGHT_VERTICAL -> 0f
            AlphabetLayout.CIRCULAR -> {
              val arc = sin(itemFraction * PI).toFloat() * 14f
              if (isRight) -arc else arc
            }
            AlphabetLayout.OVAL -> {
              val arc = sin(itemFraction * PI).toFloat() * 8f
              if (isRight) -arc else arc
            }
          }

        val isIdleActive = !isDraggingState.value && letter == activeLetter
        val isHoveredActive = isDraggingState.value && index == hoveredIndexState.intValue
        val isActive = isHoveredActive || isIdleActive

        Box(
          modifier =
            Modifier.then(if (isConstrained) Modifier.weight(1f) else Modifier.sizeIn(minWidth = 22.dp, minHeight = 11.dp))
              .widthIn(min = 22.dp)
              .offset { IntOffset(curveOffsetDp.dp.roundToPx(), 0) }
              .graphicsLayer {
                // Zero-recomposition wave animation driven directly in graphicsLayer
                val hf = hoveredFractionState.floatValue
                if (isDraggingState.value && hf >= 0f && settings.animateSelection) {
                  val dist = (itemFraction - hf) * 6.5f
                  val wave = exp(-(dist * dist).toDouble()).toFloat()
                  translationX = wave * wavePushPx
                  val sc = 1f + wave * 0.34f
                  scaleX = sc
                  scaleY = sc
                } else {
                  translationX = 0f
                  scaleX = 1f
                  scaleY = 1f
                }
              },
          contentAlignment = Alignment.Center,
        ) {
          val baseWeight = settings.fontWeight.toComposeFontWeight()
          Text(
            text = letter,
            style =
              TextStyle(
                fontFamily = fontFamily,
                fontSize = effectiveLetterSp.sp,
                lineHeight = effectiveLetterSp.sp,
                fontWeight = if (isActive) FontWeight.Bold else baseWeight,
                color = if (isActive) activeColor else idleColor,
                shadow = letterShadow,
              ),
          )
        }
      }
    }
  }
}

package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.AppIconStyle
import com.example.model.InstalledApp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

val DOODLED_ICON_KEYS: List<Pair<String, String>> = listOf(
  "doodle:cat" to "Sketch Cat",
  "doodle:ghost" to "Ghost",
  "doodle:coffee" to "Coffee",
  "doodle:camera" to "Camera",
  "doodle:terminal" to "Code",
  "doodle:rocket" to "Rocket",
  "doodle:heart" to "Heart",
  "doodle:planet" to "Planet",
  "doodle:leaf" to "Leaf",
  "doodle:headphones" to "Audio",
  "doodle:lightning" to "Bolt",
  "doodle:cloud" to "Cloud",
  "doodle:crown" to "Crown",
  "doodle:compass" to "Compass",
  "doodle:book" to "Book",
  "doodle:flame" to "Flame",
  "doodle:gamepad" to "Gamepad",
  "doodle:diamond" to "Gem",
  "doodle:owl" to "Owl",
  "doodle:wave" to "Wave",
  "doodle:spiral" to "Spiral",
  "doodle:eye" to "Eye",
  "doodle:mountain" to "Peak",
  "doodle:vinyl" to "Vinyl",
  "doodle:sun" to "Sun",
  "doodle:moon" to "Moon",
  "doodle:envelope" to "Mail",
  "doodle:key" to "Key",
  "doodle:umbrella" to "Umbrella",
  "doodle:plane" to "Paper Plane",
  "doodle:clock" to "Clock",
  "doodle:star" to "Star",
  "doodle:palette" to "Palette",
  "doodle:shield" to "Shield",
  "doodle:sword" to "Blade",
  "doodle:flower" to "Bloom",
)

fun defaultDoodleKeyForApp(app: InstalledApp): String {
  val text = "${app.label.lowercase()} ${app.packageName.lowercase()}"
  return when {
    "git" in text || "code" in text || "term" in text || "dev" in text -> "doodle:terminal"
    "insta" in text || "cam" in text || "photo" in text -> "doodle:camera"
    "music" in text || "spot" in text || "sound" in text -> "doodle:vinyl"
    "pod" in text || "head" in text || "audio" in text -> "doodle:headphones"
    "game" in text || "play" in text || "chess" in text -> "doodle:gamepad"
    "mail" in text || "gmail" in text || "outlook" in text -> "doodle:envelope"
    "chat" in text || "msg" in text || "whats" in text || "tele" in text -> "doodle:plane"
    "chrome" in text || "browser" in text || "web" in text || "earth" in text -> "doodle:planet"
    "map" in text || "nav" in text -> "doodle:compass"
    "book" in text || "read" in text || "note" in text || "docs" in text -> "doodle:book"
    "clock" in text || "alarm" in text || "timer" in text -> "doodle:clock"
    "weather" in text || "sun" in text -> "doodle:sun"
    "cal" in text -> "doodle:star"
    "art" in text || "draw" in text || "paint" in text -> "doodle:palette"
    "sec" in text || "vault" in text || "auth" in text -> "doodle:shield"
    "youtube" in text || "video" in text -> "doodle:rocket"
    else -> {
      val idx = abs(app.packageName.hashCode()) % DOODLED_ICON_KEYS.size
      DOODLED_ICON_KEYS[idx].first
    }
  }
}

@Composable
fun DoodledGlyphCanvas(
  iconKey: String,
  tint: Color,
  iconStyle: AppIconStyle,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val strokeWidth =
      when (iconStyle) {
        AppIconStyle.OUTLINE_MONO -> (size.minDimension * 0.068f).coerceAtLeast(1.8f)
        AppIconStyle.PIXEL_MONO -> (size.minDimension * 0.095f).coerceAtLeast(2.2f)
        else -> (size.minDimension * 0.082f).coerceAtLeast(2f)
      }
    val cap = if (iconStyle == AppIconStyle.PIXEL_MONO) StrokeCap.Square else StrokeCap.Round
    val join = if (iconStyle == AppIconStyle.PIXEL_MONO) StrokeJoin.Miter else StrokeJoin.Round
    val stroke = Stroke(width = strokeWidth, cap = cap, join = join)
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = size.minDimension * 0.34f

    val cleanKey = iconKey.removePrefix("doodle:")
    when (cleanKey) {
      "cat" -> {
        val p = Path().apply {
          moveTo(w * 0.24f, h * 0.42f)
          lineTo(w * 0.26f, h * 0.20f)
          lineTo(w * 0.40f, h * 0.32f)
          lineTo(w * 0.60f, h * 0.32f)
          lineTo(w * 0.74f, h * 0.20f)
          lineTo(w * 0.76f, h * 0.42f)
          quadraticTo(w * 0.80f, h * 0.76f, cx, h * 0.78f)
          quadraticTo(w * 0.20f, h * 0.76f, w * 0.24f, h * 0.42f)
        }
        drawPath(p, tint, style = stroke)
        drawCircle(tint, w * 0.038f, Offset(w * 0.40f, h * 0.50f))
        drawCircle(tint, w * 0.038f, Offset(w * 0.60f, h * 0.50f))
        drawLine(tint, Offset(w * 0.14f, h * 0.54f), Offset(w * 0.28f, h * 0.56f), strokeWidth * 0.8f, cap)
        drawLine(tint, Offset(w * 0.72f, h * 0.56f), Offset(w * 0.86f, h * 0.54f), strokeWidth * 0.8f, cap)
      }
      "ghost" -> {
        val p = Path().apply {
          moveTo(w * 0.25f, h * 0.78f)
          lineTo(w * 0.25f, h * 0.42f)
          cubicTo(w * 0.25f, h * 0.16f, w * 0.75f, h * 0.16f, w * 0.75f, h * 0.42f)
          lineTo(w * 0.75f, h * 0.78f)
          lineTo(w * 0.63f, h * 0.68f)
          lineTo(w * 0.50f, h * 0.78f)
          lineTo(w * 0.37f, h * 0.68f)
          close()
        }
        drawPath(p, tint, style = stroke)
        drawCircle(tint, w * 0.045f, Offset(w * 0.42f, h * 0.45f))
        drawCircle(tint, w * 0.045f, Offset(w * 0.58f, h * 0.45f))
      }
      "coffee" -> {
        drawRoundRect(tint, Offset(w * 0.22f, h * 0.40f), Size(w * 0.48f, h * 0.36f), CornerRadius(w * 0.10f), style = stroke)
        drawArc(tint, -90f, 180f, false, Offset(w * 0.64f, h * 0.44f), Size(w * 0.18f, h * 0.22f), style = stroke)
        drawLine(tint, Offset(w * 0.36f, h * 0.22f), Offset(w * 0.38f, h * 0.31f), strokeWidth * 0.8f, cap)
        drawLine(tint, Offset(w * 0.50f, h * 0.19f), Offset(w * 0.52f, h * 0.29f), strokeWidth * 0.8f, cap)
      }
      "camera" -> {
        drawRoundRect(tint, Offset(w * 0.16f, h * 0.30f), Size(w * 0.68f, h * 0.46f), CornerRadius(w * 0.11f), style = stroke)
        drawCircle(tint, w * 0.14f, Offset(cx, h * 0.53f), style = stroke)
        drawLine(tint, Offset(w * 0.34f, h * 0.23f), Offset(w * 0.66f, h * 0.23f), strokeWidth, cap)
      }
      "terminal" -> {
        drawRoundRect(tint, Offset(w * 0.16f, h * 0.22f), Size(w * 0.68f, h * 0.56f), CornerRadius(w * 0.10f), style = stroke)
        val chevron = Path().apply {
          moveTo(w * 0.30f, h * 0.42f)
          lineTo(w * 0.44f, h * 0.52f)
          lineTo(w * 0.30f, h * 0.62f)
        }
        drawPath(chevron, tint, style = stroke)
        drawLine(tint, Offset(w * 0.50f, h * 0.62f), Offset(w * 0.68f, h * 0.62f), strokeWidth, cap)
      }
      "rocket" -> {
        val body = Path().apply {
          moveTo(cx, h * 0.16f)
          quadraticTo(w * 0.72f, h * 0.36f, w * 0.60f, h * 0.68f)
          lineTo(w * 0.40f, h * 0.68f)
          quadraticTo(w * 0.28f, h * 0.36f, cx, h * 0.16f)
        }
        drawPath(body, tint, style = stroke)
        drawCircle(tint, w * 0.06f, Offset(cx, h * 0.44f), style = stroke)
        drawLine(tint, Offset(w * 0.44f, h * 0.76f), Offset(w * 0.40f, h * 0.86f), strokeWidth, cap)
        drawLine(tint, Offset(w * 0.56f, h * 0.76f), Offset(w * 0.60f, h * 0.86f), strokeWidth, cap)
      }
      "heart" -> {
        val p = Path().apply {
          moveTo(cx, h * 0.76f)
          cubicTo(w * 0.12f, h * 0.54f, w * 0.18f, h * 0.20f, cx, h * 0.36f)
          cubicTo(w * 0.82f, h * 0.20f, w * 0.88f, h * 0.54f, cx, h * 0.76f)
        }
        drawPath(p, tint, style = stroke)
      }
      "planet" -> {
        drawCircle(tint, r * 0.76f, Offset(cx, cy), style = stroke)
        drawArc(tint, -22f, 224f, false, Offset(w * 0.12f, h * 0.40f), Size(w * 0.76f, h * 0.22f), style = stroke)
      }
      "leaf" -> {
        val p = Path().apply {
          moveTo(w * 0.24f, h * 0.74f)
          quadraticTo(w * 0.22f, h * 0.24f, w * 0.76f, h * 0.24f)
          quadraticTo(w * 0.74f, h * 0.74f, w * 0.24f, h * 0.74f)
        }
        drawPath(p, tint, style = stroke)
        drawLine(tint, Offset(w * 0.24f, h * 0.74f), Offset(w * 0.58f, h * 0.42f), strokeWidth * 0.8f, cap)
      }
      "headphones" -> {
        drawArc(tint, 180f, 180f, false, Offset(w * 0.22f, h * 0.24f), Size(w * 0.56f, h * 0.52f), style = stroke)
        drawRoundRect(tint, Offset(w * 0.18f, h * 0.50f), Size(w * 0.15f, h * 0.26f), CornerRadius(w * 0.06f), style = stroke)
        drawRoundRect(tint, Offset(w * 0.67f, h * 0.50f), Size(w * 0.15f, h * 0.26f), CornerRadius(w * 0.06f), style = stroke)
      }
      "lightning" -> {
        val p = Path().apply {
          moveTo(w * 0.56f, h * 0.16f)
          lineTo(w * 0.26f, h * 0.52f)
          lineTo(w * 0.50f, h * 0.52f)
          lineTo(w * 0.42f, h * 0.84f)
          lineTo(w * 0.74f, h * 0.46f)
          lineTo(w * 0.50f, h * 0.46f)
          close()
        }
        drawPath(p, tint, style = stroke)
      }
      "cloud" -> {
        val p = Path().apply {
          moveTo(w * 0.28f, h * 0.68f)
          cubicTo(w * 0.14f, h * 0.68f, w * 0.14f, h * 0.44f, w * 0.30f, h * 0.44f)
          cubicTo(w * 0.34f, h * 0.24f, w * 0.66f, h * 0.24f, w * 0.68f, h * 0.44f)
          cubicTo(w * 0.84f, h * 0.44f, w * 0.84f, h * 0.68f, w * 0.70f, h * 0.68f)
          close()
        }
        drawPath(p, tint, style = stroke)
      }
      "crown" -> {
        val p = Path().apply {
          moveTo(w * 0.18f, h * 0.70f)
          lineTo(w * 0.22f, h * 0.34f)
          lineTo(w * 0.38f, h * 0.52f)
          lineTo(cx, h * 0.26f)
          lineTo(w * 0.62f, h * 0.52f)
          lineTo(w * 0.78f, h * 0.34f)
          lineTo(w * 0.82f, h * 0.70f)
          close()
        }
        drawPath(p, tint, style = stroke)
      }
      "compass" -> {
        drawCircle(tint, r, Offset(cx, cy), style = stroke)
        val needle = Path().apply {
          moveTo(w * 0.64f, h * 0.36f)
          lineTo(w * 0.54f, h * 0.54f)
          lineTo(w * 0.36f, h * 0.64f)
          lineTo(w * 0.46f, h * 0.46f)
          close()
        }
        drawPath(needle, tint, style = stroke)
      }
      "book" -> {
        val p = Path().apply {
          moveTo(cx, h * 0.30f)
          quadraticTo(w * 0.32f, h * 0.22f, w * 0.18f, h * 0.30f)
          lineTo(w * 0.18f, h * 0.74f)
          quadraticTo(w * 0.32f, h * 0.66f, cx, h * 0.74f)
          quadraticTo(w * 0.68f, h * 0.66f, w * 0.82f, h * 0.74f)
          lineTo(w * 0.82f, h * 0.30f)
          quadraticTo(w * 0.68f, h * 0.22f, cx, h * 0.30f)
          lineTo(cx, h * 0.74f)
        }
        drawPath(p, tint, style = stroke)
      }
      "flame" -> {
        val p = Path().apply {
          moveTo(cx, h * 0.18f)
          cubicTo(w * 0.74f, h * 0.38f, w * 0.78f, h * 0.78f, cx, h * 0.80f)
          cubicTo(w * 0.22f, h * 0.78f, w * 0.26f, h * 0.42f, cx, h * 0.18f)
        }
        drawPath(p, tint, style = stroke)
      }
      "gamepad" -> {
        drawRoundRect(tint, Offset(w * 0.14f, h * 0.34f), Size(w * 0.72f, h * 0.36f), CornerRadius(w * 0.18f), style = stroke)
        drawLine(tint, Offset(w * 0.30f, h * 0.52f), Offset(w * 0.42f, h * 0.52f), strokeWidth, cap)
        drawLine(tint, Offset(w * 0.36f, h * 0.46f), Offset(w * 0.36f, h * 0.58f), strokeWidth, cap)
        drawCircle(tint, w * 0.04f, Offset(w * 0.62f, h * 0.48f))
        drawCircle(tint, w * 0.04f, Offset(w * 0.70f, h * 0.56f))
      }
      "diamond" -> {
        val p = Path().apply {
          moveTo(w * 0.30f, h * 0.26f)
          lineTo(w * 0.70f, h * 0.26f)
          lineTo(w * 0.84f, h * 0.44f)
          lineTo(cx, h * 0.78f)
          lineTo(w * 0.16f, h * 0.44f)
          close()
        }
        drawPath(p, tint, style = stroke)
        drawLine(tint, Offset(w * 0.16f, h * 0.44f), Offset(w * 0.84f, h * 0.44f), strokeWidth * 0.8f, cap)
      }
      "owl" -> {
        drawRoundRect(tint, Offset(w * 0.24f, h * 0.24f), Size(w * 0.52f, h * 0.54f), CornerRadius(w * 0.22f), style = stroke)
        drawCircle(tint, w * 0.09f, Offset(w * 0.39f, h * 0.44f), style = stroke)
        drawCircle(tint, w * 0.09f, Offset(w * 0.61f, h * 0.44f), style = stroke)
        drawLine(tint, Offset(w * 0.48f, h * 0.54f), Offset(cx, h * 0.60f), strokeWidth, cap)
      }
      "wave" -> {
        val p1 = Path().apply {
          moveTo(w * 0.16f, h * 0.44f)
          cubicTo(w * 0.34f, h * 0.28f, w * 0.54f, h * 0.60f, w * 0.84f, h * 0.42f)
        }
        val p2 = Path().apply {
          moveTo(w * 0.16f, h * 0.62f)
          cubicTo(w * 0.34f, h * 0.46f, w * 0.54f, h * 0.78f, w * 0.84f, h * 0.60f)
        }
        drawPath(p1, tint, style = stroke)
        drawPath(p2, tint, style = stroke)
      }
      "spiral" -> {
        val p = Path()
        for (i in 0..40) {
          val t = i / 40f
          val angle = t * 4.5f * PI.toFloat()
          val rad = t * r * 1.05f
          val x = cx + cos(angle) * rad
          val y = cy + sin(angle) * rad
          if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        drawPath(p, tint, style = stroke)
      }
      "eye" -> {
        val p = Path().apply {
          moveTo(w * 0.14f, cy)
          quadraticTo(cx, h * 0.22f, w * 0.86f, cy)
          quadraticTo(cx, h * 0.78f, w * 0.14f, cy)
        }
        drawPath(p, tint, style = stroke)
        drawCircle(tint, w * 0.11f, Offset(cx, cy), style = stroke)
        drawCircle(tint, w * 0.04f, Offset(cx, cy))
      }
      "mountain" -> {
        val p = Path().apply {
          moveTo(w * 0.14f, h * 0.74f)
          lineTo(w * 0.40f, h * 0.32f)
          lineTo(w * 0.56f, h * 0.56f)
          lineTo(w * 0.68f, h * 0.40f)
          lineTo(w * 0.86f, h * 0.74f)
          close()
        }
        drawPath(p, tint, style = stroke)
      }
      "vinyl" -> {
        drawCircle(tint, r, Offset(cx, cy), style = stroke)
        drawCircle(tint, r * 0.38f, Offset(cx, cy), style = stroke)
        drawCircle(tint, w * 0.035f, Offset(cx, cy))
      }
      "sun" -> {
        drawCircle(tint, r * 0.52f, Offset(cx, cy), style = stroke)
        drawRadialTicks(tint, cx, cy, r * 0.75f, r * 1.02f, 8, strokeWidth, cap)
      }
      "moon" -> {
        drawArc(tint, 40f, 240f, false, Offset(w * 0.24f, h * 0.24f), Size(w * 0.52f, h * 0.52f), style = stroke)
        drawArc(tint, 90f, 160f, false, Offset(w * 0.38f, h * 0.26f), Size(w * 0.36f, h * 0.46f), style = stroke)
      }
      "envelope" -> {
        drawRoundRect(tint, Offset(w * 0.16f, h * 0.28f), Size(w * 0.68f, h * 0.44f), CornerRadius(w * 0.08f), style = stroke)
        val flap = Path().apply {
          moveTo(w * 0.18f, h * 0.30f)
          lineTo(cx, h * 0.54f)
          lineTo(w * 0.82f, h * 0.30f)
        }
        drawPath(flap, tint, style = stroke)
      }
      "key" -> {
        drawCircle(tint, w * 0.14f, Offset(w * 0.34f, cy), style = stroke)
        drawLine(tint, Offset(w * 0.48f, cy), Offset(w * 0.82f, cy), strokeWidth, cap)
        drawLine(tint, Offset(w * 0.70f, cy), Offset(w * 0.70f, h * 0.64f), strokeWidth, cap)
        drawLine(tint, Offset(w * 0.82f, cy), Offset(w * 0.82f, h * 0.62f), strokeWidth, cap)
      }
      "umbrella" -> {
        drawArc(tint, 180f, 180f, true, Offset(w * 0.18f, h * 0.24f), Size(w * 0.64f, h * 0.46f), style = stroke)
        drawLine(tint, Offset(cx, h * 0.47f), Offset(cx, h * 0.76f), strokeWidth, cap)
        drawArc(tint, 0f, 180f, false, Offset(cx, h * 0.70f), Size(w * 0.14f, h * 0.12f), style = stroke)
      }
      "plane" -> {
        val p = Path().apply {
          moveTo(w * 0.18f, h * 0.48f)
          lineTo(w * 0.82f, h * 0.22f)
          lineTo(w * 0.64f, h * 0.78f)
          lineTo(w * 0.46f, h * 0.56f)
          close()
        }
        drawPath(p, tint, style = stroke)
      }
      "clock" -> {
        drawCircle(tint, r, Offset(cx, cy), style = stroke)
        drawLine(tint, Offset(cx, cy), Offset(cx, h * 0.32f), strokeWidth, cap)
        drawLine(tint, Offset(cx, cy), Offset(w * 0.66f, cy), strokeWidth, cap)
      }
      "star" -> {
        val p = Path()
        for (i in 0 until 10) {
          val rad = if (i % 2 == 0) r * 1.05f else r * 0.45f
          val angle = (i * 36f - 90f) * PI.toFloat() / 180f
          val x = cx + cos(angle) * rad
          val y = cy + sin(angle) * rad
          if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        drawPath(p, tint, style = stroke)
      }
      "palette" -> {
        drawCircle(tint, r, Offset(cx, cy), style = stroke)
        drawCircle(tint, w * 0.045f, Offset(w * 0.40f, h * 0.40f))
        drawCircle(tint, w * 0.045f, Offset(w * 0.58f, h * 0.38f))
        drawCircle(tint, w * 0.045f, Offset(w * 0.42f, h * 0.60f))
      }
      "shield" -> {
        val p = Path().apply {
          moveTo(cx, h * 0.18f)
          lineTo(w * 0.78f, h * 0.30f)
          quadraticTo(w * 0.78f, h * 0.66f, cx, h * 0.82f)
          quadraticTo(w * 0.22f, h * 0.66f, w * 0.22f, h * 0.30f)
          close()
        }
        drawPath(p, tint, style = stroke)
      }
      "sword" -> {
        drawLine(tint, Offset(w * 0.24f, h * 0.76f), Offset(w * 0.78f, h * 0.22f), strokeWidth, cap)
        drawLine(tint, Offset(w * 0.30f, h * 0.52f), Offset(w * 0.48f, h * 0.70f), strokeWidth, cap)
      }
      "flower" -> {
        drawRadialTicks(tint, cx, cy, r * 0.35f, r * 0.96f, 6, strokeWidth * 1.15f, cap)
        drawCircle(tint, r * 0.28f, Offset(cx, cy), style = stroke)
      }
      else -> {
        drawCircle(tint, r * 0.85f, Offset(cx, cy), style = stroke)
        drawCircle(tint, w * 0.05f, Offset(cx, cy))
      }
    }
  }
}

private fun DrawScope.drawRadialTicks(
  tint: Color,
  cx: Float,
  cy: Float,
  innerR: Float,
  outerR: Float,
  count: Int,
  strokeWidth: Float,
  cap: StrokeCap,
) {
  for (i in 0 until count) {
    val angle = (i * (360f / count)) * PI.toFloat() / 180f
    drawLine(
      color = tint,
      start = Offset(cx + cos(angle) * innerR, cy + sin(angle) * innerR),
      end = Offset(cx + cos(angle) * outerR, cy + sin(angle) * outerR),
      strokeWidth = strokeWidth,
      cap = cap,
    )
  }
}

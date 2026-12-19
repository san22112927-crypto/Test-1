package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnalogFamilyClock(data: ClockRenderData) {
  val dialSize = (data.settings.sizeSp * 3.15f).coerceIn(88f, 178f)
  val base = data.baseColor
  val accent = data.accentColor
  val hr = data.calHourMod12
  val hr24 = data.calHour24
  val min = data.calMinute
  val sec = data.nowSecond

  Box(modifier = Modifier.size(dialSize.dp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val radius = size.minDimension / 2f
      val center = Offset(size.width / 2f, size.height / 2f)
      val hAng = (((hr + min / 60f) / 12f) * 360f - 90f) * PI.toFloat() / 180f
      val mAng = (((min + sec / 60f) / 60f) * 360f - 90f) * PI.toFloat() / 180f
      val sAng = ((sec / 60f) * 360f - 90f) * PI.toFloat() / 180f

      when (data.settings.style) {
        ClockStyle.ANALOG_MINIMAL -> {
          drawCircle(base.copy(alpha = 0.48f), radius - 1.5.dp.toPx(), center, style = Stroke(1.5.dp.toPx()))
          drawTickRing(center, radius - 5.dp.toPx(), 12, 7.dp.toPx(), 4.dp.toPx(), base, 2.dp.toPx(), 1.dp.toPx(), true)
          drawStandardHands(center, radius, hAng, mAng, sAng, base, accent, data.settings.animateSeconds)
        }

        ClockStyle.ANALOG_SWISS_RAILWAY -> {
          drawCircle(Color.White.copy(alpha = 0.14f), radius, center)
          drawCircle(base.copy(alpha = 0.78f), radius - 2.dp.toPx(), center, style = Stroke(2.2.dp.toPx()))
          drawTickRing(center, radius - 5.dp.toPx(), 60, 8.dp.toPx(), 3.5.dp.toPx(), base, 2.4.dp.toPx(), 1.dp.toPx())
          drawStandardHands(center, radius, hAng, mAng, sAng, base, Color(0xFFEF4444), true, lollipop = true)
        }

        ClockStyle.ANALOG_BAUHAUS -> {
          drawCircle(Color(0x36080A0F), radius, center)
          drawCircle(base.copy(alpha = 0.75f), radius - 2.dp.toPx(), center, style = Stroke(2.dp.toPx()))
          // Bauhaus primary colored quarter accents
          val quarterColors = listOf(Color(0xFFEF4444), Color(0xFFFACC15), Color(0xFF3B82F6), base)
          for (q in 0..3) {
            val a = (q * 90f - 90f) * PI.toFloat() / 180f
            drawCircle(quarterColors[q], 3.5.dp.toPx(), Offset(center.x + cos(a) * (radius - 10.dp.toPx()), center.y + sin(a) * (radius - 10.dp.toPx())))
          }
          drawLine(Color(0xFF3B82F6), center, Offset(center.x + cos(hAng) * radius * 0.46f, center.y + sin(hAng) * radius * 0.46f), 4.dp.toPx(), StrokeCap.Butt)
          drawLine(Color(0xFFFACC15), center, Offset(center.x + cos(mAng) * radius * 0.72f, center.y + sin(mAng) * radius * 0.72f), 2.8.dp.toPx(), StrokeCap.Butt)
          drawLine(Color(0xFFEF4444), center, Offset(center.x + cos(sAng) * radius * 0.82f, center.y + sin(sAng) * radius * 0.82f), 1.4.dp.toPx())
          drawCircle(base, 3.dp.toPx(), center)
        }

        ClockStyle.ANALOG_CHRONOGRAPH -> {
          drawCircle(Color(0x5506080D), radius, center)
          drawCircle(accent.copy(alpha = 0.65f), radius - 2.dp.toPx(), center, style = Stroke(2.dp.toPx()))
          drawTickRing(center, radius - 4.dp.toPx(), 60, 6.dp.toPx(), 2.5.dp.toPx(), base, 1.8.dp.toPx(), 0.9.dp.toPx())
          // 3 Sub-dials (12h top, seconds left, 24h bottom)
          val subR = radius * 0.22f
          val subs = listOf(
            Offset(center.x, center.y - radius * 0.42f) to (hr / 12f),
            Offset(center.x - radius * 0.42f, center.y) to (sec / 60f),
            Offset(center.x, center.y + radius * 0.42f) to (hr24 / 24f),
          )
          subs.forEach { (sc, frac) ->
            drawCircle(base.copy(alpha = 0.28f), subR, sc, style = Stroke(1.dp.toPx()))
            val sa = (frac * 360f - 90f) * PI.toFloat() / 180f
            drawLine(accent, sc, Offset(sc.x + cos(sa) * subR * 0.8f, sc.y + sin(sa) * subR * 0.8f), 1.4.dp.toPx(), StrokeCap.Round)
          }
          drawStandardHands(center, radius, hAng, mAng, sAng, base, accent, true)
        }

        ClockStyle.ANALOG_DIVE_BEZEL -> {
          drawCircle(Color(0x66060A10), radius, center)
          drawCircle(base.copy(alpha = 0.3f), radius - 6.dp.toPx(), center, style = Stroke(9.dp.toPx()))
          drawArc(accent.copy(alpha = 0.85f), -90f, 120f, false, Offset(6.dp.toPx(), 6.dp.toPx()), Size(size.width - 12.dp.toPx(), size.height - 12.dp.toPx()), style = Stroke(6.dp.toPx()))
          drawTickRing(center, radius - 13.dp.toPx(), 12, 7.dp.toPx(), 3.dp.toPx(), base, 3.dp.toPx(), 1.dp.toPx(), true)
          drawStandardHands(center, radius * 0.84f, hAng, mAng, sAng, base, accent, data.settings.animateSeconds)
        }

        ClockStyle.ANALOG_PILOT_AVIATOR -> {
          drawCircle(Color(0x66070B11), radius, center)
          drawCircle(base.copy(alpha = 0.7f), radius - 2.dp.toPx(), center, style = Stroke(1.5.dp.toPx()))
          drawTickRing(center, radius - 5.dp.toPx(), 60, 8.dp.toPx(), 3.dp.toPx(), base, 2.dp.toPx(), 0.9.dp.toPx())
          // 12 o'clock aviator triangle marker
          drawCircle(accent, 4.dp.toPx(), Offset(center.x, center.y - radius + 9.dp.toPx()))
          drawLine(base, center, Offset(center.x + cos(hAng) * radius * 0.52f, center.y + sin(hAng) * radius * 0.52f), 4.5.dp.toPx(), StrokeCap.Round)
          drawLine(accent, center, Offset(center.x + cos(mAng) * radius * 0.78f, center.y + sin(mAng) * radius * 0.78f), 2.5.dp.toPx(), StrokeCap.Round)
          drawCircle(accent, 3.dp.toPx(), center)
        }

        ClockStyle.ANALOG_ROMAN_CLASSIC -> {
          drawCircle(Color(0x400E0C0A), radius, center)
          drawCircle(base.copy(alpha = 0.6f), radius - 2.dp.toPx(), center, style = Stroke(1.5.dp.toPx()))
          drawCircle(accent.copy(alpha = 0.35f), radius - 7.dp.toPx(), center, style = Stroke(0.8.dp.toPx()))
          drawTickRing(center, radius - 9.dp.toPx(), 12, 6.dp.toPx(), 3.dp.toPx(), base, 2.dp.toPx(), 1.dp.toPx(), true)
          drawStandardHands(center, radius * 0.88f, hAng, mAng, sAng, base, accent, data.settings.animateSeconds)
        }

        ClockStyle.ANALOG_SUNBURST -> {
          drawCircle(
            Brush.radialGradient(listOf(accent.copy(alpha = 0.28f), Color(0x4408080A)), center, radius),
            radius,
            center,
          )
          drawCircle(accent.copy(alpha = 0.82f), radius - 2.dp.toPx(), center, style = Stroke(2.dp.toPx()))
          for (i in 0 until 24) {
            val a = (i * 15f - 90f) * PI.toFloat() / 180f
            drawLine(accent.copy(alpha = 0.20f), center, Offset(center.x + cos(a) * (radius - 6.dp.toPx()), center.y + sin(a) * (radius - 6.dp.toPx())), 0.9.dp.toPx())
          }
          drawStandardHands(center, radius * 0.9f, hAng, mAng, sAng, base, accent, true)
        }

        ClockStyle.ANALOG_POLAR_RING -> {
          drawCircle(Color(0x3D080C14), radius, center)
          drawCircle(base.copy(alpha = 0.25f), radius - 4.dp.toPx(), center, style = Stroke(4.dp.toPx()))
          // 24h polar sweep
          drawArc(
            color = accent,
            startAngle = -90f,
            sweepAngle = ((hr24 + min / 60f) / 24f) * 360f,
            useCenter = false,
            topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
            size = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()),
            style = Stroke(4.dp.toPx(), cap = StrokeCap.Round),
          )
          drawTickRing(center, radius - 11.dp.toPx(), 24, 5.dp.toPx(), 2.5.dp.toPx(), base, 1.6.dp.toPx(), 0.8.dp.toPx())
          drawStandardHands(center, radius * 0.8f, hAng, mAng, sAng, base, accent, data.settings.animateSeconds)
        }

        ClockStyle.ANALOG_DUAL_TIME -> {
          drawCircle(Color(0x48090C12), radius, center)
          drawCircle(base.copy(alpha = 0.55f), radius - 2.dp.toPx(), center, style = Stroke(1.6.dp.toPx()))
          drawTickRing(center, radius - 5.dp.toPx(), 12, 6.dp.toPx(), 3.dp.toPx(), base, 2.dp.toPx(), 1.dp.toPx(), true)
          // Extra GMT hollow/accent hand offset +5h
          val gmtAng = ((((hr24 + 5) % 24) / 24f) * 360f - 90f) * PI.toFloat() / 180f
          drawLine(accent.copy(alpha = 0.72f), center, Offset(center.x + cos(gmtAng) * radius * 0.70f, center.y + sin(gmtAng) * radius * 0.70f), 1.8.dp.toPx(), StrokeCap.Round)
          drawCircle(accent, 3.dp.toPx(), Offset(center.x + cos(gmtAng) * radius * 0.64f, center.y + sin(gmtAng) * radius * 0.64f))
          drawStandardHands(center, radius, hAng, mAng, sAng, base, accent, data.settings.animateSeconds)
        }

        ClockStyle.ANALOG_SKELETON_GEAR -> {
          drawCircle(base.copy(alpha = 0.55f), radius - 2.dp.toPx(), center, style = Stroke(1.8.dp.toPx()))
          drawCircle(accent.copy(alpha = 0.38f), radius * 0.62f, center, style = Stroke(1.4.dp.toPx()))
          drawCircle(base.copy(alpha = 0.30f), radius * 0.34f, center, style = Stroke(1.2.dp.toPx()))
          // Skeleton bridges
          for (b in 0..2) {
            val a = (b * 120f - 90f) * PI.toFloat() / 180f
            drawLine(base.copy(alpha = 0.3f), center, Offset(center.x + cos(a) * (radius - 4.dp.toPx()), center.y + sin(a) * (radius - 4.dp.toPx())), 2.5.dp.toPx())
          }
          drawStandardHands(center, radius * 0.9f, hAng, mAng, sAng, base, accent, true)
        }

        ClockStyle.ANALOG_SQUARE_TANK -> {
          val cr = CornerRadius(18.dp.toPx(), 18.dp.toPx())
          drawRoundRect(Color(0x45090B10), Offset.Zero, size, cr)
          drawRoundRect(base.copy(alpha = 0.75f), Offset(2.dp.toPx(), 2.dp.toPx()), Size(size.width - 4.dp.toPx(), size.height - 4.dp.toPx()), cr, style = Stroke(2.dp.toPx()))
          drawRoundRect(accent.copy(alpha = 0.4f), Offset(9.dp.toPx(), 9.dp.toPx()), Size(size.width - 18.dp.toPx(), size.height - 18.dp.toPx()), CornerRadius(12.dp.toPx(), 12.dp.toPx()), style = Stroke(1.dp.toPx()))
          drawStandardHands(center, radius * 0.85f, hAng, mAng, sAng, base, accent, data.settings.animateSeconds)
        }

        ClockStyle.ANALOG_SECTOR_DIAL -> {
          drawCircle(Color(0x450B0E14), radius, center)
          drawCircle(base.copy(alpha = 0.65f), radius - 2.dp.toPx(), center, style = Stroke(1.5.dp.toPx()))
          drawCircle(accent.copy(alpha = 0.45f), radius * 0.60f, center, style = Stroke(1.2.dp.toPx()))
          // Crosshair sector axes
          drawLine(base.copy(alpha = 0.25f), Offset(center.x - radius + 6.dp.toPx(), center.y), Offset(center.x + radius - 6.dp.toPx(), center.y), 1.dp.toPx())
          drawLine(base.copy(alpha = 0.25f), Offset(center.x, center.y - radius + 6.dp.toPx()), Offset(center.x, center.y + radius - 6.dp.toPx()), 1.dp.toPx())
          drawStandardHands(center, radius * 0.9f, hAng, mAng, sAng, base, accent, data.settings.animateSeconds)
        }

        ClockStyle.ANALOG_DAYLIGHT_DISK -> {
          drawCircle(Color(0x4807090F), radius, center)
          // Day/night half disk inside
          drawArc(accent.copy(alpha = 0.26f), 180f, 180f, true, Offset(6.dp.toPx(), 6.dp.toPx()), Size(size.width - 12.dp.toPx(), size.height - 12.dp.toPx()))
          drawCircle(base.copy(alpha = 0.6f), radius - 2.dp.toPx(), center, style = Stroke(1.5.dp.toPx()))
          drawStandardHands(center, radius * 0.88f, hAng, mAng, sAng, base, accent, data.settings.animateSeconds)
        }

        ClockStyle.ANALOG_DOT_INDEX -> {
          drawCircle(Color(0x36080A0F), radius, center)
          for (i in 0 until 12) {
            val a = (i * 30f - 90f) * PI.toFloat() / 180f
            val dotR = if (i % 3 == 0) 2.8.dp.toPx() else 1.4.dp.toPx()
            drawCircle(if (i == 0) accent else base.copy(alpha = 0.8f), dotR, Offset(center.x + cos(a) * (radius - 7.dp.toPx()), center.y + sin(a) * (radius - 7.dp.toPx())))
          }
          drawStandardHands(center, radius * 0.84f, hAng, mAng, sAng, base, accent, true)
        }

        ClockStyle.ANALOG_NO_HANDS_ORBIT -> {
          drawCircle(base.copy(alpha = 0.16f), radius - 4.dp.toPx(), center, style = Stroke(1.4.dp.toPx()))
          drawCircle(base.copy(alpha = 0.20f), radius * 0.64f, center, style = Stroke(1.4.dp.toPx()))
          // Orbiting hour dot (inner) & minute dot (outer)
          drawCircle(base, 6.dp.toPx(), Offset(center.x + cos(hAng) * radius * 0.64f, center.y + sin(hAng) * radius * 0.64f))
          drawCircle(accent, 4.5.dp.toPx(), Offset(center.x + cos(mAng) * (radius - 4.dp.toPx()), center.y + sin(mAng) * (radius - 4.dp.toPx())))
          if (data.settings.animateSeconds) {
            drawCircle(base.copy(alpha = 0.7f), 2.2.dp.toPx(), Offset(center.x + cos(sAng) * radius * 0.35f, center.y + sin(sAng) * radius * 0.35f))
          }
        }

        else -> Unit
      }
    }

    if (data.settings.style == ClockStyle.ANALOG_ROMAN_CLASSIC) {
      Text(
        text = "XII",
        style = TextStyle(fontFamily = data.fontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent),
        modifier = Modifier.align(Alignment.TopCenter),
      )
    } else if (data.settings.style == ClockStyle.ANALOG_NO_HANDS_ORBIT) {
      Text(
        text = "${data.paddedHourStr}:${data.minStr}",
        style = TextStyle(fontFamily = data.fontFamily, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = base.copy(alpha = 0.72f)),
      )
    }
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTickRing(
  center: Offset,
  outerR: Float,
  count: Int,
  majorLen: Float,
  minorLen: Float,
  color: Color,
  majorW: Float,
  minorW: Float,
  allMajor: Boolean = false,
) {
  for (i in 0 until count) {
    val isMajor = allMajor || (i % 5 == 0)
    val a = (i * (360f / count) - 90f) * PI.toFloat() / 180f
    val innerR = outerR - (if (isMajor) majorLen else minorLen)
    drawLine(
      color = color.copy(alpha = if (isMajor) 0.92f else 0.44f),
      start = Offset(center.x + cos(a) * innerR, center.y + sin(a) * innerR),
      end = Offset(center.x + cos(a) * outerR, center.y + sin(a) * outerR),
      strokeWidth = if (isMajor) majorW else minorW,
      cap = StrokeCap.Round,
    )
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStandardHands(
  center: Offset,
  radius: Float,
  hAng: Float,
  mAng: Float,
  sAng: Float,
  dialColor: Color,
  accentColor: Color,
  showSeconds: Boolean,
  lollipop: Boolean = false,
) {
  drawLine(dialColor, center, Offset(center.x + cos(hAng) * radius * 0.50f, center.y + sin(hAng) * radius * 0.50f), 3.4.dp.toPx(), StrokeCap.Round)
  drawLine(dialColor, center, Offset(center.x + cos(mAng) * radius * 0.74f, center.y + sin(mAng) * radius * 0.74f), 2.3.dp.toPx(), StrokeCap.Round)
  if (showSeconds) {
    drawLine(accentColor, center, Offset(center.x + cos(sAng) * radius * 0.80f, center.y + sin(sAng) * radius * 0.80f), 1.4.dp.toPx(), StrokeCap.Round)
    if (lollipop) {
      drawCircle(accentColor, 3.5.dp.toPx(), Offset(center.x + cos(sAng) * radius * 0.65f, center.y + sin(sAng) * radius * 0.65f))
    }
  }
  drawCircle(dialColor, 3.dp.toPx(), center)
}

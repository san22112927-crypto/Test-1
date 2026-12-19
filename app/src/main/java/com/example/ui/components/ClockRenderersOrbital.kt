package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
fun OrbitalFamilyClock(data: ClockRenderData) {
  val base = data.baseColor
  val accent = data.accentColor
  val ringSize = (data.settings.sizeSp * 2.95f).coerceIn(92f, 174f)
  val hr = data.calHourMod12
  val hr24 = data.calHour24
  val min = data.calMinute
  val sec = data.nowSecond
  val dayProgress = ((hr24 * 60 + min) / 1440f).coerceIn(0f, 1f)

  when (data.settings.style) {
    ClockStyle.ORBIT_RING -> {
      Box(modifier = Modifier.size(ringSize.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val sw = 3.dp.toPx()
          drawCircle(base.copy(alpha = 0.16f), style = Stroke(sw))
          drawArc(accent.copy(alpha = 0.92f), -90f, ((min + sec / 60f) / 60f) * 360f, false, style = Stroke(sw, cap = StrokeCap.Round))
          val inset = 9.dp.toPx()
          drawArc(base.copy(alpha = 0.55f), -90f, ((hr + min / 60f) / 12f) * 360f, false, Offset(inset, inset), Size(size.width - inset * 2, size.height - inset * 2), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
        }
        Text(
          text = "${data.hourStr}:${data.minStr}",
          style = TextStyle(fontFamily = data.fontFamily, fontSize = (data.settings.sizeSp * 0.68f).coerceIn(16f, 32f).sp, fontWeight = data.customWeight, fontFeatureSettings = "tnum", color = base),
        )
      }
    }

    ClockStyle.CHRONO_KINETIC -> {
      Box(modifier = Modifier.size(ringSize.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val r = size.minDimension / 2f
          val c = Offset(size.width / 2f, size.height / 2f)
          for (i in 0 until 60) {
            val isMajor = i % 5 == 0
            val active = i <= sec
            val a = (i * 6f - 90f) * PI.toFloat() / 180f
            val oR = r - 2.dp.toPx()
            val iR = oR - (if (isMajor) 7.dp.toPx() else 3.5.dp.toPx())
            drawLine(if (active) accent else base.copy(alpha = 0.22f), Offset(c.x + cos(a) * iR, c.y + sin(a) * iR), Offset(c.x + cos(a) * oR, c.y + sin(a) * oR), if (isMajor) 2.dp.toPx() else 1.2.dp.toPx(), StrokeCap.Round)
          }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = (data.settings.sizeSp * 0.64f).coerceIn(15f, 30f).sp, fontWeight = data.customWeight, fontFeatureSettings = "tnum", color = base))
          Text(":${data.secStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum", color = accent))
        }
      }
    }

    ClockStyle.SOLAR_ZENITH_ARC -> {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.width((ringSize * 1.45f).dp).height((ringSize * 0.68f).dp)) {
          drawArc(base.copy(alpha = 0.24f), 180f, 180f, false, Offset(8.dp.toPx(), 8.dp.toPx()), Size(size.width - 16.dp.toPx(), size.height * 2 - 16.dp.toPx()), style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
          val sunArcAngle = 180f + (dayProgress * 180f)
          drawArc(accent, 180f, dayProgress * 180f, false, Offset(8.dp.toPx(), 8.dp.toPx()), Size(size.width - 16.dp.toPx(), size.height * 2 - 16.dp.toPx()), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
          val rad = sunArcAngle * PI.toFloat() / 180f
          val rx = (size.width - 16.dp.toPx()) / 2f
          val cx = size.width / 2f
          val cy = size.height
          drawCircle(accent, 6.dp.toPx(), Offset(cx + cos(rad) * rx, cy + sin(rad) * (size.height - 8.dp.toPx())))
        }
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 46f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
      }
    }

    ClockStyle.LUNAR_PHASE_DIAL -> {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Canvas(modifier = Modifier.size((ringSize * 0.56f).dp)) {
          val r = size.minDimension / 2f
          val c = Offset(size.width / 2f, size.height / 2f)
          drawCircle(base.copy(alpha = 0.85f), r - 2.dp.toPx(), c)
          drawCircle(Color(0xEE080B12), r * 0.85f, Offset(c.x + r * 0.36f, c.y - r * 0.14f))
          drawCircle(accent.copy(alpha = 0.5f), r - 1.dp.toPx(), c, style = Stroke(1.2.dp.toPx()))
        }
        Column {
          Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 52f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
          Text("LUNAR ${((dayProgress * 100).toInt())}%", style = TextStyle(fontFamily = data.fontFamily, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold, color = accent))
        }
      }
    }

    ClockStyle.DAY_PROGRESS_BAR -> {
      val pct = (dayProgress * 100f).toInt()
      Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.widthIn(min = 170.dp, max = 260.dp)) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
          Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 50f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
          Text("$pct% DAY", style = TextStyle(fontFamily = data.fontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accent))
        }
        Canvas(modifier = Modifier.fillMaxWidth().height(8.dp)) {
          drawRoundRect(base.copy(alpha = 0.18f), cornerRadius = CornerRadius(12f, 12f))
          drawRoundRect(accent, size = Size(size.width * dayProgress, size.height), cornerRadius = CornerRadius(12f, 12f))
        }
      }
    }

    ClockStyle.POMODORO_RING_60 -> {
      Box(modifier = Modifier.size(ringSize.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val stroke = 10.dp.toPx()
          drawCircle(base.copy(alpha = 0.14f), style = Stroke(stroke))
          drawArc(accent, -90f, (min / 60f) * 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = base))
          Text("${60 - min}m left in hr", style = TextStyle(fontFamily = data.fontFamily, fontSize = 9.sp, color = accent))
        }
      }
    }

    ClockStyle.CONCENTRIC_HALO -> {
      Box(modifier = Modifier.size(ringSize.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val rings = listOf(
            0.0f to (sec / 60f) to accent,
            10.dp.toPx() to (min / 60f) to base,
            20.dp.toPx() to ((hr % 12) / 12f) to accent.copy(alpha = 0.65f),
          )
          rings.forEach { (pair, col) ->
            val (ins, frac) = pair
            val s = Size(size.width - ins * 2, size.height - ins * 2)
            drawArc(base.copy(alpha = 0.12f), 0f, 360f, false, Offset(ins, ins), s, style = Stroke(4.dp.toPx()))
            drawArc(col, -90f, (frac * 360f).coerceAtLeast(8f), false, Offset(ins, ins), s, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
          }
        }
        Text("${data.hourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = base))
      }
    }

    ClockStyle.SPIRAL_HELIX_DIAL -> {
      Box(modifier = Modifier.size(ringSize.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val c = Offset(size.width / 2f, size.height / 2f)
          val maxR = size.minDimension / 2f - 4.dp.toPx()
          val path = Path()
          val steps = 140
          for (i in 0..steps) {
            val t = i / steps.toFloat()
            val ang = t * 6.5f * PI.toFloat() - (PI.toFloat() / 2f)
            val r = maxR * (0.18f + 0.82f * t)
            val pt = Offset(c.x + cos(ang) * r, c.y + sin(ang) * r)
            if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
          }
          drawPath(path, base.copy(alpha = 0.35f), style = Stroke(1.6.dp.toPx()))
          val mAng = (min / 60f) * 6.5f * PI.toFloat() - (PI.toFloat() / 2f)
          val mr = maxR * (0.18f + 0.82f * (min / 60f))
          drawCircle(accent, 5.dp.toPx(), Offset(c.x + cos(mAng) * mr, c.y + sin(mAng) * mr))
        }
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = base, shadow = data.shadow))
      }
    }

    ClockStyle.HOURGLASS_SAND_BAR -> {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Canvas(modifier = Modifier.width(24.dp).height(52.dp)) {
          drawRoundRect(base.copy(alpha = 0.25f), cornerRadius = CornerRadius(8f, 8f), style = Stroke(1.5.dp.toPx()))
          val fillH = size.height * (sec / 60f)
          drawRoundRect(accent, topLeft = Offset(2.dp.toPx(), size.height - fillH), size = Size(size.width - 4.dp.toPx(), fillH), cornerRadius = CornerRadius(6f, 6f))
        }
        Column {
          Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 52f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
          Text("${60 - sec}s TO NEXT MIN", style = TextStyle(fontFamily = data.fontFamily, fontSize = 9.sp, letterSpacing = 1.2.sp, color = accent))
        }
      }
    }

    ClockStyle.PENDULUM_SWING -> {
      val swingDeg = (sin(sec * PI / 2.0).toFloat()) * 24f
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 48f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
        Canvas(modifier = Modifier.width(96.dp).height(46.dp)) {
          val pivot = Offset(size.width / 2f, 0f)
          val ang = (90f + swingDeg) * PI.toFloat() / 180f
          val bob = Offset(pivot.x + cos(ang) * 34.dp.toPx(), pivot.y + sin(ang) * 34.dp.toPx())
          drawLine(base.copy(alpha = 0.65f), pivot, bob, 1.8.dp.toPx())
          drawCircle(accent, 6.dp.toPx(), bob)
        }
      }
    }

    ClockStyle.CONSTELLATION_NODES -> {
      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Canvas(modifier = Modifier.width(150.dp).height(44.dp)) {
          val pts = listOf(
            Offset(size.width * 0.10f, size.height * 0.72f),
            Offset(size.width * 0.30f, size.height * 0.25f),
            Offset(size.width * 0.52f, size.height * 0.56f),
            Offset(size.width * 0.74f, size.height * 0.18f),
            Offset(size.width * 0.92f, size.height * 0.62f),
          )
          for (i in 0 until pts.lastIndex) {
            drawLine(base.copy(alpha = 0.35f), pts[i], pts[i + 1], 1.2.dp.toPx())
          }
          pts.forEachIndexed { idx, p ->
            val active = (hr % pts.size) == idx
            drawCircle(if (active) accent else base, if (active) 4.5.dp.toPx() else 2.5.dp.toPx(), p)
          }
        }
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 48f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
      }
    }

    ClockStyle.TIDAL_SINUSOID -> {
      Column(horizontalAlignment = Alignment.Start) {
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 50f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
        Canvas(modifier = Modifier.width(160.dp).height(24.dp)) {
          val p = Path()
          val phase = sec * 0.28f
          for (x in 0..80) {
            val fx = x / 80f
            val y = size.height / 2f + sin(fx * 10f + phase) * (size.height * 0.36f)
            if (x == 0) p.moveTo(0f, y) else p.lineTo(fx * size.width, y)
          }
          drawPath(p, accent, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round))
        }
      }
    }

    ClockStyle.SUNDIAL_GNOMON -> {
      Box(modifier = Modifier.size(ringSize.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val c = Offset(size.width / 2f, size.height / 2f)
          val r = size.minDimension / 2f - 4.dp.toPx()
          drawArc(base.copy(alpha = 0.4f), 180f, 180f, true, Offset(4.dp.toPx(), 4.dp.toPx()), Size(r * 2, r * 2), style = Stroke(1.5.dp.toPx()))
          val shadowAng = (180f + dayProgress * 180f) * PI.toFloat() / 180f
          val tip = Offset(c.x + cos(shadowAng) * r * 0.85f, c.y + sin(shadowAng) * r * 0.85f)
          val gnomon = Path().apply {
            moveTo(c.x - 8.dp.toPx(), c.y)
            lineTo(c.x + 8.dp.toPx(), c.y)
            lineTo(tip.x, tip.y)
            close()
          }
          drawPath(gnomon, accent.copy(alpha = 0.55f))
        }
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = base), modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp))
      }
    }

    ClockStyle.ECLIPSE_CORONA -> {
      Box(modifier = Modifier.size(ringSize.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val c = Offset(size.width / 2f, size.height / 2f)
          val r = size.minDimension / 2f - 4.dp.toPx()
          drawCircle(accent.copy(alpha = 0.25f), r, c)
          drawCircle(Color(0xFF040507), r * 0.80f, c)
          drawCircle(accent, r * 0.81f, c, style = Stroke(2.dp.toPx()))
        }
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White))
      }
    }

    else -> Unit
  }
}

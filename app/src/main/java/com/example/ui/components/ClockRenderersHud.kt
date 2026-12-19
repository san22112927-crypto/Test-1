package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HudFamilyClock(data: ClockRenderData) {
  val base = data.baseColor
  val accent = data.accentColor

  when (data.settings.style) {
    ClockStyle.FUTURISTIC_HUD -> {
      val hudShape = RoundedCornerShape(14.dp)
      Column(
        modifier = Modifier.clip(hudShape).background(Color(0x6606090F)).border(1.dp, accent.copy(alpha = 0.45f), hudShape).padding(horizontal = 14.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(Modifier.size(7.dp).clip(CircleShape).background(accent))
          Text("SYS // ${data.amPmStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp, color = accent))
          Text(data.compactDateStr.uppercase(data.locale), style = TextStyle(fontFamily = data.fontFamily, fontSize = 9.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.9.sp, color = base.copy(alpha = 0.70f)))
        }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 58f).sp, fontWeight = data.customWeight, letterSpacing = (1.1f + data.extraTracking).sp, fontFeatureSettings = "tnum", color = base, shadow = data.shadow))
          Text(data.secStr, style = TextStyle(fontFamily = data.fontFamily, fontSize = (data.settings.sizeSp * 0.46f).coerceIn(11f, 22f).sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum", color = accent), modifier = Modifier.padding(bottom = 3.dp))
        }
        Canvas(modifier = Modifier.width(120.dp).height(3.dp)) {
          drawRoundRect(base.copy(alpha = 0.16f), cornerRadius = CornerRadius(4f, 4f))
          drawRoundRect(accent, size = Size(size.width * ((data.nowSecond + 1) / 60f), size.height), cornerRadius = CornerRadius(4f, 4f))
        }
      }
    }

    ClockStyle.BINARY_MATRIX_DOTS -> {
      val digits = listOf(data.calHour24 / 10, data.calHour24 % 10, data.calMinute / 10, data.calMinute % 10, data.nowSecond / 10, data.nowSecond % 10)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        digits.forEachIndexed { colIdx, digit ->
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (bit in 3 downTo 0) {
              val on = ((digit shr bit) and 1) == 1
              Box(Modifier.size(9.dp).clip(CircleShape).background(if (on) (if (colIdx >= 4) accent else base) else base.copy(alpha = 0.16f)))
            }
          }
        }
      }
    }

    ClockStyle.HEXADECIMAL_TIME -> {
      val hexStr = "0x${data.calHour24.toString(16).uppercase().padStart(2, '0')}:${data.calMinute.toString(16).uppercase().padStart(2, '0')}"
      Column {
        Text("HEX_CLK", fontFamily = FontFamily.Monospace, fontSize = 9.sp, letterSpacing = 1.4.sp, color = accent)
        Text(hexStr, style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = data.settings.sizeSp.coerceIn(22f, 46f).sp, fontWeight = FontWeight.Bold, color = base, shadow = data.shadow))
      }
    }

    ClockStyle.MORSE_CODE_PULSE -> {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 44f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
        val morse = "${toMorse(data.paddedHourStr)} / ${toMorse(data.minStr)}"
        Text(morse, style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold, color = accent))
      }
    }

    ClockStyle.TERMINAL_BASH_PROMPT -> {
      Column(
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xD9050B07)).border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text("$ date +\"%H:%M\"", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = accent)
        Text("${data.paddedHourStr}:${data.minStr}:${data.secStr}", fontFamily = FontFamily.Monospace, fontSize = data.settings.sizeSp.coerceIn(20f, 42f).sp, fontWeight = FontWeight.Bold, color = base)
      }
    }

    ClockStyle.JSON_OBJECT_CLOCK -> {
      Column(
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xCC0B0E14)).border(1.dp, base.copy(alpha = 0.22f), RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
      ) {
        Text("{ \"hr\": ${data.paddedHourStr},", fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = base)
        Text("  \"min\": ${data.minStr}, \"sec\": ${data.secStr} }", fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = accent)
      }
    }

    ClockStyle.RADAR_SONAR_SWEEP -> {
      val s = (data.settings.sizeSp * 2.9f).coerceIn(90f, 162f)
      Box(modifier = Modifier.size(s.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val r = size.minDimension / 2f
          val c = Offset(size.width / 2f, size.height / 2f)
          drawCircle(Color(0xC0041410), r, c)
          drawCircle(accent.copy(alpha = 0.4f), r - 2.dp.toPx(), c, style = Stroke(1.2.dp.toPx()))
          drawCircle(accent.copy(alpha = 0.25f), r * 0.6f, c, style = Stroke(1.dp.toPx()))
          val ang = (data.nowSecond * 6f - 90f) * PI.toFloat() / 180f
          drawLine(accent, c, Offset(c.x + cos(ang) * (r - 2.dp.toPx()), c.y + sin(ang) * (r - 2.dp.toPx())), 2.dp.toPx())
        }
        Text("${data.paddedHourStr}:${data.minStr}", fontFamily = FontFamily.Monospace, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = base)
      }
    }

    ClockStyle.OSCILLOSCOPE_WAVE -> {
      Column(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xC8051014)).border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp)).padding(10.dp)) {
        Text("${data.paddedHourStr}:${data.minStr} // ${data.secStr}Hz", fontFamily = FontFamily.Monospace, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = base)
        Canvas(modifier = Modifier.width(150.dp).height(22.dp)) {
          val p = Path()
          for (i in 0..75) {
            val x = (i / 75f) * size.width
            val y = size.height / 2f + sin(i * 0.35f + data.nowSecond * 0.6f) * (size.height * 0.4f)
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
          }
          drawPath(p, accent, style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round))
        }
      }
    }

    ClockStyle.EQUALIZER_BARS -> {
      Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val heights = listOf((data.calHour12 / 12f), (data.calMinute / 60f), ((data.nowSecond % 15) / 15f), ((data.nowSecond % 30) / 30f), 0.72f)
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom, modifier = Modifier.height(34.dp)) {
          heights.forEachIndexed { i, h ->
            Box(Modifier.width(4.dp).fillMaxHeight(h.coerceIn(0.22f, 1f)).clip(CircleShape).background(if (i % 2 == 0) accent else base))
          }
        }
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 48f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
      }
    }

    ClockStyle.FLIGHT_ALTIMETER -> {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xCC060C12)).border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
      ) {
        Text("ALT", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent)
        Text("${data.paddedHourStr}${data.minStr}", fontFamily = FontFamily.Monospace, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = base)
        Text("FT·${data.secStr}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = base.copy(alpha = 0.72f))
      }
    }

    ClockStyle.F1_PIT_TELEMETRY -> {
      Column(
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xD90A0B0F)).border(1.dp, Color(0xFFEF4444).copy(alpha = 0.75f), RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 7.dp),
      ) {
        Text("SECTOR ${data.calHour12} · TELEMETRY", fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, color = Color(0xFFEF4444))
        Text("${data.paddedHourStr}:${data.minStr}.${data.secStr}", fontFamily = FontFamily.Monospace, fontSize = data.settings.sizeSp.coerceIn(20f, 42f).sp, fontWeight = FontWeight.Black, color = base)
      }
    }

    ClockStyle.CYBER_BRACKET_VISOR -> {
      Box(
        modifier = Modifier.clip(CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp))
          .background(Color(0xB8060A14))
          .border(1.5.dp, accent, CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp))
          .padding(horizontal = 16.dp, vertical = 8.dp),
      ) {
        Text("[ ${data.paddedHourStr} : ${data.minStr} ]", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 44f).sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = base))
      }
    }

    ClockStyle.MATRIX_DATA_STREAM -> {
      val matrixGreen = Color(0xFF22C55E)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column {
          Text("01", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = matrixGreen.copy(alpha = 0.55f))
          Text("10", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = matrixGreen)
          Text("01", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = matrixGreen.copy(alpha = 0.75f))
        }
        Text("${data.paddedHourStr}:${data.minStr}", fontFamily = FontFamily.Monospace, fontSize = data.settings.sizeSp.coerceIn(22f, 48f).sp, fontWeight = FontWeight.Bold, color = matrixGreen)
      }
    }

    ClockStyle.UTC_ZULU_DISPATCH -> {
      val utcFmt = SimpleDateFormat("HH:mm 'Z'", data.locale).apply { timeZone = TimeZone.getTimeZone("UTC") }
      val utcText = utcFmt.format(Date())
      Column {
        Text("${data.paddedHourStr}:${data.minStr} LOC", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 44f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
        Text("UTC // $utcText", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp, color = accent)
      }
    }

    else -> Unit
  }
}

private fun toMorse(digits: String): String =
  digits.map {
    when (it) {
      '0' -> "-----"; '1' -> ".----"; '2' -> "..---"; '3' -> "...--"; '4' -> "....-"
      '5' -> "....."; '6' -> "-...."; '7' -> "--..."; '8' -> "---.."; '9' -> "----."
      else -> " "
    }
  }.joinToString(" ")

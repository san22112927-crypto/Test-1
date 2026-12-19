package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
fun HardwareFamilyClock(data: ClockRenderData) {
  val base = data.baseColor
  val accent = data.accentColor

  when (data.settings.style) {
    ClockStyle.SPLIT_FLAP_FLIP -> {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf(data.paddedHourStr, data.minStr).forEach { unit ->
          Box(
            modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xDD111318)).border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(unit, style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 52f).sp, fontWeight = FontWeight.ExtraBold, fontFeatureSettings = "tnum", color = base))
            Box(Modifier.matchParentSize()) {
              Box(Modifier.fillMaxWidth().height(1.5.dp).align(Alignment.Center).background(Color.Black.copy(alpha = 0.72f)))
            }
          }
        }
      }
    }

    ClockStyle.NIXIE_TUBE_GLOW -> {
      val nixieOrange = Color(0xFFFF7A1A)
      Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        "${data.paddedHourStr}:${data.minStr}".forEach { ch ->
          Box(
            modifier = Modifier.clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
              .background(Color(0xCC1B0F08))
              .border(1.dp, nixieOrange.copy(alpha = 0.45f), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
              .padding(horizontal = if (ch == ':') 4.dp else 9.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(ch.toString(), style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 44f).sp, fontWeight = FontWeight.Light, color = nixieOrange))
          }
        }
      }
    }

    ClockStyle.SEVEN_SEGMENT_LED -> {
      SevenSegmentClockCanvas(
        text = "${data.paddedHourStr}:${data.minStr}",
        litColor = accent,
        unlitColor = base.copy(alpha = 0.12f),
        heightDp = (data.settings.sizeSp * 1.4f).coerceIn(32f, 68f),
      )
    }

    ClockStyle.FOURTEEN_SEGMENT_ALPHANUM -> {
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xD9080B0E)).border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 7.dp),
      ) {
        Text(
          text = "${data.paddedHourStr}:${data.minStr} ${data.amPmStr}",
          style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 42f).sp, fontWeight = FontWeight.Bold, letterSpacing = 2.4.sp, fontFeatureSettings = "tnum", color = accent),
        )
      }
    }

    ClockStyle.DOT_MATRIX -> {
      DotMatrixClockCanvas(
        text = "${data.paddedHourStr}:${data.minStr}",
        dotColor = base,
        accentColor = accent,
        heightDp = (data.settings.sizeSp * 1.2f).coerceIn(28f, 72f),
      )
    }

    ClockStyle.SOLARI_BOARD -> {
      Column(
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xEB101216)).border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text("DEPARTURE // LOCAL", fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp, color = Color(0xFFFACC15))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          "${data.paddedHourStr}:${data.minStr}".forEach { ch ->
            Box(Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFF1F232A)).padding(horizontal = 6.dp, vertical = 3.dp)) {
              Text(ch.toString(), style = TextStyle(fontFamily = data.fontFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum", color = Color.White))
            }
          }
        }
      }
    }

    ClockStyle.EINK_INK_SLAB -> {
      Box(
        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFF4F1EA)).border(2.dp, Color(0xFF141414), RoundedCornerShape(4.dp)).padding(horizontal = 16.dp, vertical = 8.dp),
      ) {
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 52f).sp, fontWeight = FontWeight.Black, fontFeatureSettings = "tnum", color = Color(0xFF141414)))
      }
    }

    ClockStyle.CASSETTE_COUNTER -> {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xCC181A1F)).border(1.dp, base.copy(alpha = 0.3f), RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
      ) {
        Text("REC", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
        Box(Modifier.background(Color(0xFF0A0C10)).padding(horizontal = 8.dp, vertical = 4.dp)) {
          Text("${data.paddedHourStr}${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 22.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum", color = Color.White))
        }
        Text("${data.secStr}s", style = TextStyle(fontSize = 11.sp, fontFeatureSettings = "tnum", color = accent))
      }
    }

    ClockStyle.VFD_CYAN_TUBE -> {
      val vfdCyan = Color(0xFF5EEAD4)
      Box(
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xE0041316)).border(1.dp, vfdCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
      ) {
        Column {
          Text("VFD-88", fontSize = 8.sp, letterSpacing = 1.5.sp, color = vfdCyan.copy(alpha = 0.7f))
          Text("${data.paddedHourStr}:${data.minStr}:${data.secStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 44f).sp, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum", color = vfdCyan))
        }
      }
    }

    ClockStyle.MECHANICAL_ODOMETER -> {
      val digits = listOf(data.paddedHourStr[0], data.paddedHourStr[1], data.minStr[0], data.minStr[1], data.secStr[0], data.secStr[1])
      Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        digits.forEachIndexed { idx, d ->
          val isSec = idx >= 4
          Box(
            modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(if (isSec) Color(0xFFE4E4E7) else Color(0xFF15181E)).border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp)).padding(horizontal = 7.dp, vertical = 6.dp),
          ) {
            Text(d.toString(), style = TextStyle(fontFamily = data.fontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum", color = if (isSec) Color(0xFF111214) else Color.White))
          }
        }
      }
    }

    ClockStyle.BRASS_PRESSURE_GAUGE -> {
      val dialSize = (data.settings.sizeSp * 2.95f).coerceIn(92f, 168f)
      val brass = Color(0xFFD97706)
      Box(modifier = Modifier.size(dialSize.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val r = size.minDimension / 2f
          val c = Offset(size.width / 2f, size.height / 2f)
          drawCircle(Color(0xCC16110C), r - 2.dp.toPx(), c)
          drawCircle(brass, r - 2.dp.toPx(), c, style = Stroke(3.dp.toPx()))
          val ang = (135f + (data.calMinute / 60f) * 270f) * PI.toFloat() / 180f
          drawLine(Color(0xFFEF4444), c, Offset(c.x + cos(ang) * r * 0.72f, c.y + sin(ang) * r * 0.72f), 2.4.dp.toPx(), StrokeCap.Round)
          drawCircle(brass, 4.dp.toPx(), c)
        }
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFEF3C7)), modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp))
      }
    }

    ClockStyle.TAPE_REEL_TIME -> {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xBD0D1016)).border(1.dp, base.copy(alpha = 0.25f), RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
      ) {
        ReelSpool(data.nowSecond * 6f, accent)
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum", color = base))
        ReelSpool(data.nowSecond * 6f + 60f, accent)
      }
    }

    ClockStyle.THERMOMETER_COLUMN -> {
      val hrFrac = (data.calHour24 + data.calMinute / 60f) / 24f
      val minFrac = data.calMinute / 60f
      Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Canvas(modifier = Modifier.width(26.dp).height(56.dp)) {
          drawRoundRect(base.copy(alpha = 0.18f), Offset.Zero, Size(10.dp.toPx(), size.height), CornerRadius(8f, 8f))
          drawRoundRect(base, Offset(0f, size.height * (1f - hrFrac)), Size(10.dp.toPx(), size.height * hrFrac), CornerRadius(8f, 8f))
          drawRoundRect(base.copy(alpha = 0.18f), Offset(14.dp.toPx(), 0f), Size(10.dp.toPx(), size.height), CornerRadius(8f, 8f))
          drawRoundRect(accent, Offset(14.dp.toPx(), size.height * (1f - minFrac)), Size(10.dp.toPx(), size.height * minFrac), CornerRadius(8f, 8f))
        }
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 48f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
      }
    }

    ClockStyle.ABACUS_BEADS -> {
      Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 42f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
        val hTens = data.calHour24 / 10
        val hOnes = data.calHour24 % 10
        val mTens = data.calMinute / 10
        val mOnes = data.calMinute % 10
        listOf(hTens, hOnes, mTens, mOnes).forEach { v ->
          Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            for (bit in 3 downTo 0) {
              val active = ((v shr bit) and 1) == 1
              Box(Modifier.size(8.dp).clip(CircleShape).background(if (active) accent else base.copy(alpha = 0.2f)))
            }
          }
        }
      }
    }

    else -> Unit
  }
}

@Composable
private fun ReelSpool(angleDeg: Float, accent: Color) {
  Canvas(modifier = Modifier.size(28.dp)) {
    val r = size.minDimension / 2f
    val c = Offset(size.width / 2f, size.height / 2f)
    drawCircle(Color.White.copy(alpha = 0.25f), r, c, style = Stroke(1.6.dp.toPx()))
    for (i in 0..2) {
      val a = (angleDeg + i * 120f) * PI.toFloat() / 180f
      drawLine(accent, c, Offset(c.x + cos(a) * r * 0.75f, c.y + sin(a) * r * 0.75f), 2.dp.toPx(), StrokeCap.Round)
    }
    drawCircle(Color.White, 2.5.dp.toPx(), c)
  }
}

@Composable
private fun SevenSegmentClockCanvas(text: String, litColor: Color, unlitColor: Color, heightDp: Float) {
  val widthDp = heightDp * (text.length * 0.54f)
  Canvas(modifier = Modifier.width(widthDp.dp).height(heightDp.dp)) {
    val slotW = size.width / text.length.coerceAtLeast(1)
    text.forEachIndexed { idx, ch ->
      val x0 = idx * slotW + 3.dp.toPx()
      val w = (slotW - 6.dp.toPx()).coerceAtLeast(6f)
      if (ch == ':') {
        drawCircle(litColor, 2.5.dp.toPx(), Offset(x0 + w / 2f, size.height * 0.34f))
        drawCircle(litColor, 2.5.dp.toPx(), Offset(x0 + w / 2f, size.height * 0.66f))
      } else {
        val mask = when (ch) {
          '0' -> 0b1111110; '1' -> 0b0110000; '2' -> 0b1101101; '3' -> 0b1111001; '4' -> 0b0110011
          '5' -> 0b1011011; '6' -> 0b1011111; '7' -> 0b1110000; '8' -> 0b1111111; '9' -> 0b1111011
          else -> 0
        }
        val t = 3.2.dp.toPx()
        val h2 = size.height / 2f
        val segs = listOf(
          Offset(x0, t) to Offset(x0 + w, t),                         // A top
          Offset(x0 + w, t) to Offset(x0 + w, h2),                   // B top-right
          Offset(x0 + w, h2) to Offset(x0 + w, size.height - t),     // C bot-right
          Offset(x0, size.height - t) to Offset(x0 + w, size.height - t), // D bot
          Offset(x0, h2) to Offset(x0, size.height - t),             // E bot-left
          Offset(x0, t) to Offset(x0, h2),                           // F top-left
          Offset(x0, h2) to Offset(x0 + w, h2),                      // G mid
        )
        segs.forEachIndexed { sIdx, (p1, p2) ->
          val on = ((mask shr (6 - sIdx)) and 1) == 1
          drawLine(if (on) litColor else unlitColor, p1, p2, t, StrokeCap.Round)
        }
      }
    }
  }
}

package com.example.ui.components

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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockStyle

@Composable
fun ConsoleAndBentoClock(data: ClockRenderData) {
  val base = data.baseColor
  val accent = data.accentColor

  when (data.settings.style) {
    ClockStyle.GEOMETRIC_GRID -> {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        val tileShape = RoundedCornerShape(14.dp)
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.clip(tileShape).background(Color(0x52090B0E)).border(1.dp, base.copy(alpha = 0.22f), tileShape).padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
          Text(data.paddedHourStr, style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 56f).sp, fontWeight = FontWeight.Bold, letterSpacing = data.extraTracking.sp, fontFeatureSettings = "tnum", color = base))
          Text(data.amPmStr, style = TextStyle(fontFamily = data.fontFamily, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp, color = accent))
        }
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.clip(tileShape).background(accent.copy(alpha = 0.14f)).border(1.dp, accent.copy(alpha = 0.42f), tileShape).padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
          Text(data.minStr, style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 56f).sp, fontWeight = data.customWeight, letterSpacing = data.extraTracking.sp, fontFeatureSettings = "tnum", color = base))
          Text(if (data.settings.animateSeconds) ":${data.secStr}" else data.compactDateStr.uppercase(data.locale), style = TextStyle(fontFamily = data.fontFamily, fontSize = 9.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.7.sp, color = base.copy(alpha = 0.78f)), maxLines = 1)
        }
      }
    }

    ClockStyle.GLASS_MORPHIC_SPLIT -> {
      val glassShape = RoundedCornerShape(20.dp)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.clip(glassShape).background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.05f)))).border(1.dp, Color.White.copy(alpha = 0.28f), glassShape).padding(horizontal = 16.dp, vertical = 10.dp),
      ) {
        Text(if (data.settings.animateSeconds) "${data.paddedHourStr}:${data.minStr}:${data.secStr}" else "${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 52f).sp, fontWeight = data.customWeight, letterSpacing = (-0.5f + data.extraTracking).sp, fontFeatureSettings = "tnum", color = base, shadow = data.shadow))
        if (data.settings.showDate) {
          Box(Modifier.width(1.dp).height((data.settings.sizeSp * 0.85f).dp).background(Color.White.copy(alpha = 0.24f)))
          Column {
            Text(data.amPmStr, style = TextStyle(fontFamily = data.fontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp, color = accent))
            Text(data.dateStr, style = TextStyle(fontFamily = data.fontFamily, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = base.copy(alpha = 0.86f)))
          }
        }
      }
    }

    ClockStyle.FROSTED_BENTO_QUAD -> {
      Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        listOf(data.paddedHourStr, data.minStr, data.amPmStr).forEachIndexed { idx, txt ->
          Box(
            modifier = Modifier.clip(RoundedCornerShape(12.dp))
              .background(if (idx == 2) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.12f))
              .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
              .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(txt, style = TextStyle(fontFamily = data.fontFamily, fontSize = if (idx == 2) 12.sp else 24.sp, fontWeight = FontWeight.Bold, color = base))
          }
        }
      }
    }

    ClockStyle.PS5_FLOATING_PILL -> {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.clip(CircleShape).background(Color(0x990A1020)).border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), CircleShape).padding(horizontal = 16.dp, vertical = 7.dp),
      ) {
        Text("PS5", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp, color = Color(0xFF38BDF8))
        Text("${data.hourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 22.sp, fontWeight = FontWeight.Light, color = Color.White))
        Text(data.dateStr, fontSize = 11.sp, color = Color.White.copy(alpha = 0.72f))
      }
    }

    ClockStyle.XBOX_BLADE_COUNTER -> {
      val xboxGreen = Color(0xFF107C10)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xD90E1114)).border(1.dp, xboxGreen.copy(alpha = 0.8f), RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
      ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF22C55E)))
        Text("${data.hourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White))
        Text(data.amPmStr, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4ADE80))
      }
    }

    ClockStyle.STEAM_FPS_COUNTER -> {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xCC0D131D)).border(1.dp, Color(0xFF66C0F4).copy(alpha = 0.5f), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
      ) {
        Text("60 FPS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA3E635))
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFC7D5E0)))
      }
    }

    ClockStyle.METRO_LIVE_TILE_CLOCK -> {
      Box(
        modifier = Modifier.clip(RoundedCornerShape(3.dp)).background(accent.copy(alpha = 0.90f)).padding(horizontal = 16.dp, vertical = 10.dp),
      ) {
        Column {
          Text("${data.hourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 44f).sp, fontWeight = FontWeight.Light, color = Color.White))
          Text(data.fullDateStr.lowercase(data.locale), fontSize = 11.sp, color = Color.White.copy(alpha = 0.9f))
        }
      }
    }

    ClockStyle.PILL_STACK_VERTICAL -> {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.Start) {
        Box(Modifier.clip(CircleShape).background(base.copy(alpha = 0.16f)).border(1.dp, base.copy(alpha = 0.35f), CircleShape).padding(horizontal = 14.dp, vertical = 4.dp)) {
          Text(data.paddedHourStr, style = TextStyle(fontFamily = data.fontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = base))
        }
        Box(Modifier.clip(CircleShape).background(accent).padding(horizontal = 14.dp, vertical = 4.dp)) {
          Text(data.minStr, style = TextStyle(fontFamily = data.fontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0A0C10)))
        }
      }
    }

    ClockStyle.CARD_STAMP_POSTAGE -> {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFFF3EFE6)).border(2.dp, Color(0xFF1C1917), RoundedCornerShape(6.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
      ) {
        Text("AIR MAIL", fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp, color = Color(0xFFB91C1C))
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color(0xFF1C1917)))
      }
    }

    ClockStyle.NEUMORPHIC_EMBOSS -> {
      Box(
        modifier = Modifier.clip(RoundedCornerShape(22.dp)).background(Color(0xFF1C1F26)).border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(22.dp)).padding(horizontal = 18.dp, vertical = 10.dp),
      ) {
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 46f).sp, fontWeight = FontWeight.SemiBold, color = base, shadow = data.shadow))
      }
    }

    ClockStyle.BRUTALIST_BOX_STAMP -> {
      Box(
        modifier = Modifier.background(accent).border(3.dp, Color.Black).padding(horizontal = 14.dp, vertical = 6.dp),
      ) {
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 46f).sp, fontWeight = FontWeight.Black, color = Color.Black))
      }
    }

    ClockStyle.MAC_MENU_BAR_TIME -> {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.clip(CircleShape).background(Color(0x9E141821)).border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape).padding(horizontal = 14.dp, vertical = 6.dp),
      ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF22C55E)))
        Text("${data.dateStr}  ${data.hourStr}:${data.minStr} ${data.amPmStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = base))
      }
    }

    ClockStyle.DOUBLE_BORDER_FRAME -> {
      Box(Modifier.border(1.dp, base.copy(alpha = 0.45f), RoundedCornerShape(10.dp)).padding(3.dp)) {
        Box(Modifier.border(1.dp, accent, RoundedCornerShape(7.dp)).padding(horizontal = 14.dp, vertical = 6.dp)) {
          Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 46f).sp, fontWeight = data.customWeight, color = base))
        }
      }
    }

    ClockStyle.FLOATING_RIBBON_TAG -> {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(6.dp).height(34.dp).background(accent))
        Box(Modifier.background(Color(0xCC0D1017)).padding(horizontal = 14.dp, vertical = 6.dp)) {
          Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = base))
        }
      }
    }

    else -> Unit
  }
}

@Composable
fun EditorialAndWordClock(data: ClockRenderData) {
  val base = data.baseColor
  val accent = data.accentColor

  when (data.settings.style) {
    ClockStyle.WORD_CLOCK -> {
      Text(
        text = spokenTimeWordsHelper(data.calHour12, data.calMinute),
        style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(18f, 38f).sp, lineHeight = (data.settings.sizeSp.coerceIn(18f, 38f) * 1.1f).sp, fontWeight = data.customWeight, letterSpacing = data.extraTracking.sp, color = base, shadow = data.shadow, textAlign = data.textAlign),
      )
    }

    ClockStyle.WORD_MATRIX_GRID -> {
      val hrWord = hourName(data.calHour12)
      val qualifier = when {
        data.calMinute == 0 -> "O'CLOCK"
        data.calMinute < 15 -> "PAST"
        data.calMinute < 30 -> "QUARTER"
        data.calMinute < 45 -> "HALF"
        else -> "TO NEXT"
      }
      Column(modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0x9E080A0E)).border(1.dp, base.copy(alpha = 0.2f), RoundedCornerShape(14.dp)).padding(12.dp)) {
        Text("IT IS", fontSize = 11.sp, letterSpacing = 2.sp, color = accent, fontWeight = FontWeight.Bold)
        Text("$qualifier $hrWord", fontFamily = data.fontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = base)
        Text("MINUTE ${data.minStr}", fontSize = 10.sp, letterSpacing = 1.6.sp, color = base.copy(alpha = 0.5f))
      }
    }

    ClockStyle.POETIC_TIME_OF_DAY -> {
      val phrase = when (data.calHour24) {
        in 5..8 -> "First Light"
        in 9..11 -> "Bright Morning"
        in 12..14 -> "High Noon"
        in 15..17 -> "Golden Hour"
        in 18..20 -> "Blue Dusk"
        else -> "Deep Midnight"
      }
      Column {
        Text(phrase, fontFamily = data.fontFamily, fontSize = 15.sp, fontStyle = FontStyle.Italic, color = accent)
        Text("${data.hourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 50f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
      }
    }

    ClockStyle.FUZZY_QUARTER_PAST -> {
      val nextHr = if (data.calHour12 == 12) 1 else data.calHour12 + 1
      val text = when {
        data.calMinute < 8 -> "Around ${hourName(data.calHour12).lowercase()}"
        data.calMinute < 23 -> "Quarter past ${hourName(data.calHour12).lowercase()}"
        data.calMinute < 38 -> "Half past ${hourName(data.calHour12).lowercase()}"
        data.calMinute < 53 -> "Quarter to ${hourName(nextHr).lowercase()}"
        else -> "Almost ${hourName(nextHr).lowercase()}"
      }
      Text(text, style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(18f, 34f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
    }

    ClockStyle.ROMAN_NUMERAL_DIGITAL -> {
      val rom = "${toRoman(data.calHour12)} · ${if (data.calMinute == 0) "O" else toRoman(data.calMinute)}"
      Text(rom, style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 40f).sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.6.sp, color = base, shadow = data.shadow))
    }

    ClockStyle.JAPANESE_KANJI_TIME -> {
      val kanji = "${toKanjiNum(data.calHour12)}時 ${toKanjiNum(data.calMinute)}分"
      Column {
        Text(kanji, style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 38f).sp, fontWeight = FontWeight.Medium, color = base, shadow = data.shadow))
        Text("${data.paddedHourStr}:${data.minStr}", fontSize = 11.sp, color = accent, letterSpacing = 1.2.sp)
      }
    }

    ClockStyle.BRAILLE_TACTILE_DOTS -> {
      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(20f, 42f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
        Text("⠏⠗⠑⠎⠑⠝⠞ · ${data.paddedHourStr}·${data.minStr}", fontSize = 13.sp, color = accent, letterSpacing = 1.4.sp)
      }
    }

    ClockStyle.NEWSPAPER_MASTHEAD -> {
      Column(modifier = Modifier.fillMaxWidth(0.84f), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(base.copy(alpha = 0.55f)))
        Text("THE DAILY EDITION", fontSize = 9.sp, letterSpacing = 2.6.sp, fontWeight = FontWeight.Bold, color = accent, modifier = Modifier.padding(vertical = 3.dp))
        Text("${data.hourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(26f, 56f).sp, fontWeight = FontWeight.Black, color = base, shadow = data.shadow))
        Box(Modifier.fillMaxWidth().height(1.dp).background(base.copy(alpha = 0.55f)))
      }
    }

    ClockStyle.CALLIGRAPHY_SIGNATURE -> {
      Text("${data.hourStr}·${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(26f, 58f).sp, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Normal, color = base, shadow = data.shadow))
    }

    ClockStyle.TYPEWRITER_SLIP -> {
      Column(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFF6F1E7)).border(1.dp, Color(0xFF78716C), RoundedCornerShape(4.dp)).padding(horizontal = 14.dp, vertical = 8.dp)) {
        Text("LOG // ${data.dateStr}", fontSize = 9.sp, letterSpacing = 1.sp, color = Color(0xFF78716C))
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1917)))
      }
    }

    ClockStyle.CHALK_SLATE_SKETCH -> {
      Column(modifier = Modifier.border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 8.dp)) {
        Text("${data.hourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(24f, 48f).sp, fontWeight = FontWeight.Normal, color = Color(0xFFF5F5F4), shadow = data.shadow))
        Text("~ ${data.compactDateStr}", fontSize = 11.sp, color = accent)
      }
    }

    ClockStyle.EDITORIAL_BYLINE -> {
      Box(modifier = Modifier.padding(vertical = 22.dp, horizontal = 8.dp), contentAlignment = Alignment.Center) {
        Text("VOL.${data.paddedHourStr} · NO.${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = base, shadow = data.shadow), modifier = Modifier.rotate(-90f))
      }
    }

    ClockStyle.ARCHITECT_DIMENSION -> {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("<- ${data.paddedHourStr}:${data.minStr} ->", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(18f, 38f).sp, letterSpacing = 1.2.sp, color = base, shadow = data.shadow))
        Box(Modifier.width(120.dp).height(1.dp).background(accent))
        Text("SCALE 1:60 // ${data.secStr}", fontSize = 9.sp, letterSpacing = 1.4.sp, color = accent)
      }
    }

    ClockStyle.MINIMAL_DOT_COUNT -> {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = data.fontFamily, fontSize = data.settings.sizeSp.coerceIn(22f, 48f).sp, fontWeight = data.customWeight, color = base, shadow = data.shadow))
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
          val lit = ((data.calMinute / 15) + 1).coerceIn(1, 4)
          for (i in 1..4) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(if (i <= lit) accent else base.copy(alpha = 0.25f)))
          }
        }
      }
    }

    else -> Unit
  }
}

private fun hourName(h: Int): String =
  when (h) {
    1 -> "ONE"; 2 -> "TWO"; 3 -> "THREE"; 4 -> "FOUR"; 5 -> "FIVE"; 6 -> "SIX"
    7 -> "SEVEN"; 8 -> "EIGHT"; 9 -> "NINE"; 10 -> "TEN"; 11 -> "ELEVEN"; else -> "TWELVE"
  }

private fun spokenTimeWordsHelper(hour12: Int, minute: Int): String {
  val nums = mapOf(
    1 to "One", 2 to "Two", 3 to "Three", 4 to "Four", 5 to "Five", 6 to "Six",
    7 to "Seven", 8 to "Eight", 9 to "Nine", 10 to "Ten", 11 to "Eleven", 12 to "Twelve",
    13 to "Thirteen", 14 to "Fourteen", 15 to "Fifteen", 16 to "Sixteen", 17 to "Seventeen",
    18 to "Eighteen", 19 to "Nineteen", 20 to "Twenty", 30 to "Thirty", 40 to "Forty", 50 to "Fifty",
  )
  val hWord = nums[hour12] ?: hour12.toString()
  if (minute == 0) return "$hWord O'Clock"
  if (minute < 10) return "$hWord Oh ${nums[minute]}"
  if (minute <= 20 || minute % 10 == 0) return "$hWord ${nums[minute]}"
  return "$hWord ${nums[(minute / 10) * 10]} ${nums[minute % 10]}"
}

private fun toRoman(num: Int): String {
  if (num <= 0) return "N"
  val vals = listOf(50 to "L", 40 to "XL", 10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I")
  var n = num
  val sb = StringBuilder()
  for ((v, s) in vals) {
    while (n >= v) {
      sb.append(s)
      n -= v
    }
  }
  return sb.toString()
}

private fun toKanjiNum(num: Int): String {
  val k = arrayOf("〇", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十")
  if (num <= 10) return k[num]
  if (num < 20) return "十${k[num % 10]}"
  val tens = num / 10
  val ones = num % 10
  return "${k[tens]}十${if (ones == 0) "" else k[ones]}"
}

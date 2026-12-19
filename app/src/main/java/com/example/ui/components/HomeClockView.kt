package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockOrientation
import com.example.model.ClockSettings
import com.example.model.ClockStyle
import com.example.model.ListAlignment
import com.example.model.toComposeColor
import com.example.ui.theme.toComposeFontWeight
import com.example.ui.theme.toFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun HomeClockView(
  settings: ClockSettings,
  containerWidthPx: Int,
  containerHeightPx: Int,
  modifier: Modifier = Modifier,
  arrangeMode: Boolean = false,
  onRepositionFinished: ((Float, Float) -> Unit)? = null,
) {
  if (settings.style == ClockStyle.NONE) return

  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  val needsSecondsTick =
    settings.animateSeconds ||
      settings.style in
      setOf(
        ClockStyle.ANALOG_SWISS_RAILWAY,
        ClockStyle.ANALOG_MINIMAL,
        ClockStyle.ANALOG_CHRONOGRAPH,
        ClockStyle.ANALOG_BAUHAUS,
        ClockStyle.ORBIT_RING,
        ClockStyle.CHRONO_KINETIC,
        ClockStyle.FUTURISTIC_HUD,
        ClockStyle.RADAR_SONAR_SWEEP,
        ClockStyle.OSCILLOSCOPE_WAVE,
        ClockStyle.EQUALIZER_BARS,
        ClockStyle.F1_PIT_TELEMETRY,
        ClockStyle.MECHANICAL_ODOMETER,
        ClockStyle.PENDULUM_SWING,
        ClockStyle.HOURGLASS_SAND_BAR,
        ClockStyle.TIDAL_SINUSOID,
        ClockStyle.TAPE_REEL_TIME,
        ClockStyle.CASSETTE_COUNTER,
        ClockStyle.VFD_CYAN_TUBE,
      )

  LaunchedEffect(needsSecondsTick) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      val nextDelay =
        if (needsSecondsTick) (1_000L - (nowMillis % 1_000L)).coerceIn(250L, 1_000L)
        else (60_000L - (nowMillis % 60_000L)).coerceIn(1_000L, 60_000L)
      delay(nextDelay)
    }
  }

  val locale = Locale.getDefault()
  val cal = remember { Calendar.getInstance() }
  val dateObj = remember { Date() }
  val formatters = remember(locale) {
    object {
      val h24 = SimpleDateFormat("HH", locale)
      val h12 = SimpleDateFormat("h", locale)
      val h12Pad = SimpleDateFormat("hh", locale)
      val min = SimpleDateFormat("mm", locale)
      val amPm = SimpleDateFormat("a", locale)
      val shortDate = SimpleDateFormat("EEE, MMM d", locale)
      val fullDate = SimpleDateFormat("EEEE, MMM d", locale)
      val compactDate = SimpleDateFormat("EEE · dd MMM", locale)
    }
  }

  val nowMinute = nowMillis / 60_000L
  val nowSecond = ((nowMillis / 1_000L) % 60L).toInt()
  val cachedMinuteText =
    remember(nowMinute, settings.use24Hour, locale) {
      dateObj.time = nowMillis
      cal.timeInMillis = nowMillis
      val hStr = (if (settings.use24Hour) formatters.h24 else formatters.h12).format(dateObj)
      val pHour = (if (settings.use24Hour) formatters.h24 else formatters.h12Pad).format(dateObj)
      val mStr = formatters.min.format(dateObj)
      val amPmStr = if (settings.use24Hour) "24H" else formatters.amPm.format(dateObj).uppercase(locale)
      val dStr = formatters.shortDate.format(dateObj)
      val fDate = formatters.fullDate.format(dateObj)
      val cDate = formatters.compactDate.format(dateObj)
      val h12Val = cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
      val mVal = cal.get(Calendar.MINUTE)
      val hr12Raw = cal.get(Calendar.HOUR) % 12
      val hr24 = cal.get(Calendar.HOUR_OF_DAY)
      arrayOf(hStr, pHour, mStr, dStr, fDate, cDate, amPmStr, h12Val.toString(), mVal.toString(), hr12Raw.toString(), hr24.toString())
    }

  val baseColor = settings.colorArgb.toComposeColor().copy(alpha = settings.alpha.coerceIn(0.15f, 1f))
  val accentColor = settings.accentColorArgb.toComposeColor().copy(alpha = settings.alpha.coerceIn(0.25f, 1f))
  val fontFamily = settings.font.toFontFamily()
  val customWeight = settings.fontWeight.toComposeFontWeight()
  val extraTracking = settings.letterSpacingSp.coerceIn(-3f, 8f)
  val shadow =
    if (settings.shadowEnabled) Shadow(color = Color.Black.copy(alpha = 0.60f), offset = Offset(0f, 2f), blurRadius = 8f)
    else null

  val colAlign = when (settings.alignment) {
    ListAlignment.START -> Alignment.Start
    ListAlignment.CENTER -> Alignment.CenterHorizontally
    ListAlignment.END -> Alignment.End
  }
  val textAlign = when (settings.alignment) {
    ListAlignment.START -> TextAlign.Start
    ListAlignment.CENTER -> TextAlign.Center
    ListAlignment.END -> TextAlign.End
  }

  val data = ClockRenderData(
    settings = settings,
    hourStr = cachedMinuteText[0],
    paddedHourStr = cachedMinuteText[1],
    minStr = cachedMinuteText[2],
    dateStr = cachedMinuteText[3],
    fullDateStr = cachedMinuteText[4],
    compactDateStr = cachedMinuteText[5],
    amPmStr = cachedMinuteText[6],
    calHour12 = cachedMinuteText[7].toInt(),
    calMinute = cachedMinuteText[8].toInt(),
    calHourMod12 = cachedMinuteText[9].toInt(),
    calHour24 = cachedMinuteText[10].toInt(),
    secStr = remember(nowSecond) { if (nowSecond < 10) "0$nowSecond" else nowSecond.toString() },
    nowSecond = nowSecond,
    baseColor = baseColor,
    accentColor = accentColor,
    fontFamily = fontFamily,
    customWeight = customWeight,
    extraTracking = extraTracking,
    shadow = shadow,
    textAlign = textAlign,
    locale = locale,
  )

  var clockWidthPx by remember { mutableIntStateOf(0) }
  var clockHeightPx by remember { mutableIntStateOf(0) }
  var dragDx by remember { mutableFloatStateOf(0f) }
  var dragDy by remember { mutableFloatStateOf(0f) }

  val availW = (containerWidthPx - clockWidthPx).coerceAtLeast(1).toFloat()
  val availH = (containerHeightPx - clockHeightPx).coerceAtLeast(1).toFloat()
  val xOffset = ((settings.xFraction.coerceIn(0.02f, 0.96f) * availW) + dragDx).coerceIn(0f, availW).roundToInt()
  val yOffset = ((settings.yFraction.coerceIn(0.02f, 0.86f) * availH) + dragDy).coerceIn(0f, availH).roundToInt()

  Box(modifier = modifier.fillMaxSize().statusBarsPadding()) {
    Column(
      horizontalAlignment = colAlign,
      modifier =
        Modifier.align(Alignment.TopStart)
          .offset { IntOffset(xOffset, yOffset) }
          .onSizeChanged {
            clockWidthPx = it.width
            clockHeightPx = it.height
          }
          .graphicsLayer { rotationZ = settings.orientation.degrees }
          .then(
            if (arrangeMode) {
              Modifier.clip(RoundedCornerShape(14.dp))
                .background(Color(0x55060709))
                .border(1.dp, Color.White.copy(alpha = 0.78f), RoundedCornerShape(14.dp))
                .pointerInput(containerWidthPx, containerHeightPx, clockWidthPx, clockHeightPx, settings.xFraction, settings.yFraction) {
                  detectDragGestures(
                    onDragEnd = {
                      val nextX = (settings.xFraction + (dragDx / availW)).coerceIn(0.02f, 0.96f)
                      val nextY = (settings.yFraction + (dragDy / availH)).coerceIn(0.02f, 0.86f)
                      dragDx = 0f
                      dragDy = 0f
                      onRepositionFinished?.invoke(nextX, nextY)
                    },
                    onDragCancel = { dragDx = 0f; dragDy = 0f },
                  ) { change, dragAmount ->
                    change.consume()
                    dragDx += dragAmount.x
                    dragDy += dragAmount.y
                  }
                }
                .padding(horizontal = 12.dp, vertical = 8.dp)
            } else {
              Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            }
          )
          .testTag("home_clock_view"),
    ) {
      if (arrangeMode) {
        Text("DRAG CLOCK", fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = Color.White, modifier = Modifier.padding(bottom = 3.dp))
      }

      if (settings.showDate && settings.style == ClockStyle.EDITORIAL_STACKED) {
        Text(
          text = data.fullDateStr.uppercase(locale),
          style = TextStyle(fontFamily = fontFamily, fontSize = 11.sp, letterSpacing = (2.0f + extraTracking * 0.4f).sp, fontWeight = FontWeight.Medium, color = accentColor.copy(alpha = (settings.alpha * 0.90f).coerceIn(0.25f, 1f)), shadow = shadow),
          textAlign = textAlign,
        )
      }

      val isStackedOrientation = settings.orientation == ClockOrientation.STACKED
      when (settings.style) {
        ClockStyle.NONE -> Unit

        ClockStyle.TOP_LEFT_COMPACT -> {
          val compactTime = when {
            isStackedOrientation -> "${data.paddedHourStr}\n${data.minStr}"
            settings.animateSeconds -> "${data.hourStr}:${data.minStr}:${data.secStr}"
            else -> "${data.hourStr}:${data.minStr}"
          }
          Text(
            text = compactTime,
            style = TextStyle(fontFamily = fontFamily, fontSize = settings.sizeSp.coerceIn(16f, 64f).sp, lineHeight = (settings.sizeSp * 0.92f).sp, fontWeight = customWeight, letterSpacing = (-0.6f + extraTracking).sp, fontFeatureSettings = "tnum", color = baseColor, shadow = shadow, textAlign = textAlign),
          )
          if (settings.showDate) {
            Text(text = data.dateStr, style = TextStyle(fontFamily = fontFamily, fontSize = (settings.sizeSp * 0.44f).coerceIn(10f, 16f).sp, fontWeight = FontWeight.Medium, letterSpacing = (0.2f + extraTracking * 0.25f).sp, color = baseColor.copy(alpha = (settings.alpha * 0.82f).coerceIn(0.2f, 1f)), shadow = shadow))
          }
        }

        ClockStyle.MINIMAL_INLINE, ClockStyle.MONO_TECHNICAL, ClockStyle.SERIF_DISPLAY, ClockStyle.ULTRA_CONDENSED_TOWER, ClockStyle.GIANT_WATERMARK -> {
          val display = if (isStackedOrientation) "${data.paddedHourStr}\n${data.minStr}" else if (settings.animateSeconds) "${data.paddedHourStr}:${data.minStr}:${data.secStr}" else "${data.hourStr}:${data.minStr}"
          val weight = when (settings.style) {
            ClockStyle.MINIMAL_INLINE -> if (settings.fontWeight == 600) FontWeight.Light else customWeight
            ClockStyle.SERIF_DISPLAY -> if (settings.fontWeight == 600) FontWeight.Normal else customWeight
            ClockStyle.ULTRA_CONDENSED_TOWER -> FontWeight.Black
            else -> customWeight
          }
          val spacing = when (settings.style) {
            ClockStyle.MONO_TECHNICAL -> 1.4f + extraTracking
            ClockStyle.ULTRA_CONDENSED_TOWER -> -2.2f + extraTracking
            else -> -0.6f + extraTracking
          }
          val color = if (settings.style == ClockStyle.GIANT_WATERMARK) baseColor.copy(alpha = 0.26f) else baseColor
          val size = if (settings.style == ClockStyle.GIANT_WATERMARK) (settings.sizeSp * 1.45f).coerceIn(48f, 130f) else settings.sizeSp
          Text(
            text = display,
            style = TextStyle(fontFamily = fontFamily, fontSize = size.sp, lineHeight = (size * 0.90f).sp, fontWeight = weight, letterSpacing = spacing.sp, fontFeatureSettings = "tnum", color = color, shadow = if (settings.style == ClockStyle.GIANT_WATERMARK) null else shadow, textAlign = textAlign),
          )
        }

        ClockStyle.EDITORIAL_STACKED -> {
          Text(
            text = "${data.paddedHourStr}\n${data.minStr}",
            style = TextStyle(fontFamily = fontFamily, fontSize = settings.sizeSp.sp, lineHeight = (settings.sizeSp * 0.88f).sp, fontWeight = if (settings.fontWeight == 600) FontWeight.Bold else customWeight, letterSpacing = (-1.5f + extraTracking).sp, fontFeatureSettings = "tnum", color = baseColor, shadow = shadow, textAlign = textAlign),
          )
        }

        ClockStyle.SWISS_SPLIT -> {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(data.paddedHourStr, style = TextStyle(fontFamily = fontFamily, fontSize = settings.sizeSp.sp, fontWeight = customWeight, letterSpacing = extraTracking.sp, fontFeatureSettings = "tnum", color = baseColor, shadow = shadow))
            Spacer(Modifier.width(8.dp))
            Box(Modifier.width(2.dp).height((settings.sizeSp * 0.72f).dp).clip(CircleShape).background(accentColor.copy(alpha = 0.85f)))
            Spacer(Modifier.width(8.dp))
            Text(if (settings.animateSeconds) "${data.minStr}:${data.secStr}" else data.minStr, style = TextStyle(fontFamily = fontFamily, fontSize = settings.sizeSp.sp, fontWeight = FontWeight.Light, letterSpacing = extraTracking.sp, fontFeatureSettings = "tnum", color = baseColor.copy(alpha = 0.90f), shadow = shadow))
          }
        }

        ClockStyle.PILL_CAPSULE -> {
          val capsuleTime = if (settings.animateSeconds) "${data.hourStr}:${data.minStr}:${data.secStr}" else "${data.hourStr}:${data.minStr}"
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.36f)).border(1.dp, accentColor.copy(alpha = 0.42f), CircleShape).padding(horizontal = 14.dp, vertical = 6.dp),
          ) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(accentColor))
            Text(capsuleTime, style = TextStyle(fontFamily = fontFamily, fontSize = settings.sizeSp.coerceIn(14f, 44f).sp, fontWeight = customWeight, letterSpacing = extraTracking.sp, fontFeatureSettings = "tnum", color = baseColor))
            if (settings.showDate) {
              Text(data.dateStr, style = TextStyle(fontFamily = fontFamily, fontSize = (settings.sizeSp * 0.50f).coerceIn(10f, 15f).sp, fontWeight = FontWeight.Medium, color = baseColor.copy(alpha = 0.80f)))
            }
          }
        }

        ClockStyle.DUAL_TONE_HERO -> {
          Row(verticalAlignment = Alignment.Bottom) {
            Text(data.paddedHourStr, style = TextStyle(fontFamily = fontFamily, fontSize = settings.sizeSp.sp, fontWeight = if (settings.fontWeight == 600) FontWeight.Black else customWeight, letterSpacing = extraTracking.sp, fontFeatureSettings = "tnum", color = baseColor, shadow = shadow))
            Text(":${data.minStr}", style = TextStyle(fontFamily = fontFamily, fontSize = (settings.sizeSp * 0.74f).sp, fontWeight = FontWeight.Light, letterSpacing = extraTracking.sp, fontFeatureSettings = "tnum", color = accentColor.copy(alpha = 0.85f), shadow = shadow))
          }
        }

        ClockStyle.OUTLINE_HOLLOW -> {
          Text(
            text = if (isStackedOrientation) "${data.paddedHourStr}\n${data.minStr}" else "${data.paddedHourStr}:${data.minStr}",
            style = TextStyle(fontFamily = fontFamily, fontSize = settings.sizeSp.sp, lineHeight = (settings.sizeSp * 0.90f).sp, fontWeight = if (settings.fontWeight == 600) FontWeight.Black else customWeight, letterSpacing = extraTracking.sp, fontFeatureSettings = "tnum", color = baseColor, drawStyle = Stroke(width = 3.5f), shadow = shadow),
          )
        }

        ClockStyle.VERTICAL_RAIL -> {
          Box(modifier = Modifier.padding(vertical = 18.dp, horizontal = 4.dp), contentAlignment = Alignment.Center) {
            Text("${data.paddedHourStr} · ${data.minStr}", style = TextStyle(fontFamily = fontFamily, fontSize = settings.sizeSp.coerceIn(18f, 42f).sp, fontWeight = customWeight, letterSpacing = (2.0f + extraTracking).sp, fontFeatureSettings = "tnum", color = baseColor, shadow = shadow), modifier = Modifier.rotate(-90f))
          }
        }

        ClockStyle.SWISS_RAILWAY_BADGE -> {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFFE5E5E5)).padding(horizontal = 12.dp, vertical = 6.dp),
          ) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFDC2626)))
            Text("${data.paddedHourStr}:${data.minStr}", style = TextStyle(fontFamily = fontFamily, fontSize = settings.sizeSp.coerceIn(18f, 40f).sp, fontWeight = FontWeight.Bold, color = Color(0xFF111111)))
          }
        }

        ClockStyle.OFFSET_ASYMMETRIC -> {
          Column(horizontalAlignment = Alignment.Start) {
            Text(data.paddedHourStr, style = TextStyle(fontFamily = fontFamily, fontSize = settings.sizeSp.coerceIn(22f, 54f).sp, fontWeight = FontWeight.Black, color = baseColor, shadow = shadow))
            Text(data.minStr, style = TextStyle(fontFamily = fontFamily, fontSize = settings.sizeSp.coerceIn(22f, 54f).sp, fontWeight = FontWeight.Light, color = accentColor, shadow = shadow), modifier = Modifier.padding(start = 26.dp))
          }
        }

        // 2. Analog Family (16)
        ClockStyle.ANALOG_MINIMAL, ClockStyle.ANALOG_SWISS_RAILWAY, ClockStyle.ANALOG_BAUHAUS, ClockStyle.ANALOG_CHRONOGRAPH,
        ClockStyle.ANALOG_DIVE_BEZEL, ClockStyle.ANALOG_PILOT_AVIATOR, ClockStyle.ANALOG_ROMAN_CLASSIC, ClockStyle.ANALOG_SUNBURST,
        ClockStyle.ANALOG_POLAR_RING, ClockStyle.ANALOG_DUAL_TIME, ClockStyle.ANALOG_SKELETON_GEAR, ClockStyle.ANALOG_SQUARE_TANK,
        ClockStyle.ANALOG_SECTOR_DIAL, ClockStyle.ANALOG_DAYLIGHT_DISK, ClockStyle.ANALOG_DOT_INDEX, ClockStyle.ANALOG_NO_HANDS_ORBIT -> {
          AnalogFamilyClock(data)
        }

        // 3. Hardware Family (14)
        ClockStyle.SPLIT_FLAP_FLIP, ClockStyle.NIXIE_TUBE_GLOW, ClockStyle.SEVEN_SEGMENT_LED, ClockStyle.FOURTEEN_SEGMENT_ALPHANUM,
        ClockStyle.DOT_MATRIX, ClockStyle.SOLARI_BOARD, ClockStyle.EINK_INK_SLAB, ClockStyle.CASSETTE_COUNTER,
        ClockStyle.VFD_CYAN_TUBE, ClockStyle.MECHANICAL_ODOMETER, ClockStyle.BRASS_PRESSURE_GAUGE, ClockStyle.TAPE_REEL_TIME,
        ClockStyle.THERMOMETER_COLUMN, ClockStyle.ABACUS_BEADS -> {
          HardwareFamilyClock(data)
        }

        // 4. HUD Family (14)
        ClockStyle.FUTURISTIC_HUD, ClockStyle.BINARY_MATRIX_DOTS, ClockStyle.HEXADECIMAL_TIME, ClockStyle.MORSE_CODE_PULSE,
        ClockStyle.TERMINAL_BASH_PROMPT, ClockStyle.JSON_OBJECT_CLOCK, ClockStyle.RADAR_SONAR_SWEEP, ClockStyle.OSCILLOSCOPE_WAVE,
        ClockStyle.EQUALIZER_BARS, ClockStyle.FLIGHT_ALTIMETER, ClockStyle.F1_PIT_TELEMETRY, ClockStyle.CYBER_BRACKET_VISOR,
        ClockStyle.MATRIX_DATA_STREAM, ClockStyle.UTC_ZULU_DISPATCH -> {
          HudFamilyClock(data)
        }

        // 5. Orbital & Astronomy Family (14)
        ClockStyle.ORBIT_RING, ClockStyle.CHRONO_KINETIC, ClockStyle.SOLAR_ZENITH_ARC, ClockStyle.LUNAR_PHASE_DIAL,
        ClockStyle.DAY_PROGRESS_BAR, ClockStyle.POMODORO_RING_60, ClockStyle.CONCENTRIC_HALO, ClockStyle.SPIRAL_HELIX_DIAL,
        ClockStyle.HOURGLASS_SAND_BAR, ClockStyle.PENDULUM_SWING, ClockStyle.CONSTELLATION_NODES, ClockStyle.TIDAL_SINUSOID,
        ClockStyle.SUNDIAL_GNOMON, ClockStyle.ECLIPSE_CORONA -> {
          OrbitalFamilyClock(data)
        }

        // 6. Bento, Glass & Console Family (14)
        ClockStyle.GEOMETRIC_GRID, ClockStyle.GLASS_MORPHIC_SPLIT, ClockStyle.FROSTED_BENTO_QUAD, ClockStyle.PS5_FLOATING_PILL,
        ClockStyle.XBOX_BLADE_COUNTER, ClockStyle.STEAM_FPS_COUNTER, ClockStyle.METRO_LIVE_TILE_CLOCK, ClockStyle.PILL_STACK_VERTICAL,
        ClockStyle.CARD_STAMP_POSTAGE, ClockStyle.NEUMORPHIC_EMBOSS, ClockStyle.BRUTALIST_BOX_STAMP, ClockStyle.MAC_MENU_BAR_TIME,
        ClockStyle.DOUBLE_BORDER_FRAME, ClockStyle.FLOATING_RIBBON_TAG -> {
          ConsoleAndBentoClock(data)
        }

        // 7. Editorial & Word Art Family (14)
        ClockStyle.WORD_CLOCK, ClockStyle.WORD_MATRIX_GRID, ClockStyle.POETIC_TIME_OF_DAY, ClockStyle.FUZZY_QUARTER_PAST,
        ClockStyle.ROMAN_NUMERAL_DIGITAL, ClockStyle.JAPANESE_KANJI_TIME, ClockStyle.BRAILLE_TACTILE_DOTS, ClockStyle.NEWSPAPER_MASTHEAD,
        ClockStyle.CALLIGRAPHY_SIGNATURE, ClockStyle.TYPEWRITER_SLIP, ClockStyle.CHALK_SLATE_SKETCH, ClockStyle.EDITORIAL_BYLINE,
        ClockStyle.ARCHITECT_DIMENSION, ClockStyle.MINIMAL_DOT_COUNT -> {
          EditorialAndWordClock(data)
        }
      }

      if (
        settings.showDate &&
          settings.style !in
          setOf(
            ClockStyle.EDITORIAL_STACKED,
            ClockStyle.TOP_LEFT_COMPACT,
            ClockStyle.PILL_CAPSULE,
            ClockStyle.GEOMETRIC_GRID,
            ClockStyle.FUTURISTIC_HUD,
            ClockStyle.GLASS_MORPHIC_SPLIT,
            ClockStyle.METRO_LIVE_TILE_CLOCK,
            ClockStyle.PS5_FLOATING_PILL,
            ClockStyle.MAC_MENU_BAR_TIME,
            ClockStyle.TYPEWRITER_SLIP,
            ClockStyle.CHALK_SLATE_SKETCH,
          )
      ) {
        Text(
          text = data.fullDateStr,
          style = TextStyle(fontFamily = fontFamily, fontSize = 13.sp, letterSpacing = (0.4f + extraTracking * 0.25f).sp, fontWeight = FontWeight.Medium, color = baseColor.copy(alpha = (settings.alpha * 0.85f).coerceIn(0.2f, 1f)), shadow = shadow, textAlign = textAlign),
          modifier = Modifier.padding(top = 4.dp),
        )
      }
    }
  }
}

@Composable
internal fun DotMatrixClockCanvas(
  text: String,
  dotColor: Color,
  accentColor: Color,
  heightDp: Float,
) {
  val widthDp = heightDp * (text.length * 0.65f)
  Canvas(modifier = Modifier.width(widthDp.dp).height(heightDp.dp)) {
    val rows = 7
    val glyphCols = 4
    val spacingCols = 1
    val totalCols = text.length * (glyphCols + spacingCols) - spacingCols
    val dotR = (size.height / (rows * 2.4f)).coerceAtLeast(1.6f)
    val stepX = size.width / totalCols.coerceAtLeast(1)
    val stepY = size.height / rows

    var colOffset = 0
    text.forEach { ch ->
      val grid = dotMatrixGlyph(ch)
      val isColon = ch == ':'
      for (r in 0 until rows) {
        val bits = grid[r]
        for (c in 0 until glyphCols) {
          val on = ((bits shr (glyphCols - 1 - c)) and 1) == 1
          drawCircle(
            color = when {
              on && isColon -> accentColor
              on -> dotColor
              else -> dotColor.copy(alpha = 0.12f)
            },
            radius = dotR,
            center = Offset((colOffset + c + 0.5f) * stepX, (r + 0.5f) * stepY),
          )
        }
      }
      colOffset += glyphCols + spacingCols
    }
  }
}

private fun dotMatrixGlyph(ch: Char): IntArray =
  when (ch) {
    '0' -> intArrayOf(0b0110, 0b1001, 0b1001, 0b1001, 0b1001, 0b1001, 0b0110)
    '1' -> intArrayOf(0b0010, 0b0110, 0b0010, 0b0010, 0b0010, 0b0010, 0b0111)
    '2' -> intArrayOf(0b0110, 0b1001, 0b0001, 0b0010, 0b0100, 0b1000, 0b1111)
    '3' -> intArrayOf(0b0110, 0b1001, 0b0001, 0b0110, 0b0001, 0b1001, 0b0110)
    '4' -> intArrayOf(0b1001, 0b1001, 0b1001, 0b1111, 0b0001, 0b0001, 0b0001)
    '5' -> intArrayOf(0b1111, 0b1000, 0b1110, 0b0001, 0b0001, 0b1001, 0b0110)
    '6' -> intArrayOf(0b0110, 0b1000, 0b1110, 0b1001, 0b1001, 0b1001, 0b0110)
    '7' -> intArrayOf(0b1111, 0b0001, 0b0010, 0b0100, 0b0100, 0b0100, 0b0100)
    '8' -> intArrayOf(0b0110, 0b1001, 0b1001, 0b0110, 0b1001, 0b1001, 0b0110)
    '9' -> intArrayOf(0b0110, 0b1001, 0b1001, 0b0111, 0b0001, 0b0001, 0b0110)
    else -> intArrayOf(0b0000, 0b0000, 0b0110, 0b0000, 0b0110, 0b0000, 0b0000)
  }

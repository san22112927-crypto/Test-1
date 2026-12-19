package com.example.ui.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.model.ClockSettings
import java.util.Locale

@Immutable
data class ClockRenderData(
  val settings: ClockSettings,
  val hourStr: String,
  val paddedHourStr: String,
  val minStr: String,
  val secStr: String,
  val amPmStr: String,
  val dateStr: String,
  val fullDateStr: String,
  val compactDateStr: String,
  val calHour24: Int,
  val calHour12: Int,
  val calHourMod12: Int,
  val calMinute: Int,
  val nowSecond: Int,
  val baseColor: Color,
  val accentColor: Color,
  val fontFamily: FontFamily,
  val customWeight: FontWeight,
  val extraTracking: Float,
  val shadow: Shadow?,
  val textAlign: TextAlign,
  val locale: Locale,
)

package com.example.ui.screens.customize

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.HomeClockView
import com.example.ui.components.WallpaperCanvas
import com.example.ui.theme.toComposeFontWeight
import com.example.ui.theme.toFontFamily
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun ClockStudioScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val clock = state.settings.clock
  val wall = state.settings.wallpaper

  var previewW by remember { mutableIntStateOf(300) }
  var previewH by remember { mutableIntStateOf(320) }

  StudioScaffold(title = "Clock Studio", onBack = onBack) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(250.dp)
          .clip(RoundedCornerShape(24.dp))
          .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
          .onSizeChanged {
            previewW = it.width
            previewH = it.height
          }
          .testTag("clock_studio_preview"),
    ) {
      WallpaperCanvas(
        wallpaper = wall,
        clock = clock,
        clockTemporarilyHidden = false,
        pauseAnimations = false,
      ) {
        HomeClockView(
          settings = clock.copy(sizeSp = (clock.sizeSp * 0.72f).coerceIn(16f, 64f)),
          containerWidthPx = previewW,
          containerHeightPx = previewH,
        )
      }
      Surface(
        color = Color(0xCC0A0D14),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
      ) {
        Text(
          text = "${clock.style.displayName} • ${clock.orientation.displayName}",
          color = Color.White,
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
      }
      OutlinedButton(
        onClick = {
          scope.launch {
            viewModel.settingsRepo.updateClock { ClockSettings() }
            viewModel.showStatus("Clock reset to defaults")
          }
        },
        modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp).height(32.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
      ) {
        Text("Reset", fontSize = 11.sp, color = Color.White)
      }
    }

    val clockFamilies = remember {
      listOf("All") + ClockStyle.entries.map { it.family }.distinct()
    }
    var selectedClockFamily by remember { mutableStateOf("All") }
    val visibleClockStyles = remember(selectedClockFamily, clock.style) {
      val list = if (selectedClockFamily == "All") ClockStyle.entries else ClockStyle.entries.filter { it.family == selectedClockFamily || it == clock.style }
      list
    }

    StudioCard(
      title = "Clock Architecture (${ClockStyle.entries.size - 1} Styles)",
      subtitle = "100 distinct clock systems across analog, hardware, HUD, orbital, console & editorial families",
    ) {
      ChipSelectorRow(
        label = "Clock Family",
        options = clockFamilies,
        selected = selectedClockFamily,
        labelProvider = { it },
        onSelect = { selectedClockFamily = it },
      )

      ChipSelectorRow(
        label = "Clock Style (${visibleClockStyles.size})",
        options = visibleClockStyles,
        selected = clock.style,
        labelProvider = { it.displayName },
        onSelect = { style ->
          scope.launch {
            viewModel.settingsRepo.updateClock { current ->
              if (style == ClockStyle.TOP_LEFT_COMPACT) {
                current.copy(style = style, sizeSp = 28f, xFraction = 0.06f, yFraction = 0.06f)
              } else {
                current.copy(style = style)
              }
            }
          }
        },
      )

      if (clock.style != ClockStyle.NONE) {
        ChipSelectorRow(
          label = "Clock Orientation",
          options = ClockOrientation.entries,
          selected = clock.orientation,
          labelProvider = { it.displayName },
          onSelect = { orient -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(orientation = orient) } } },
        )

        OutlinedButton(
          onClick = { viewModel.setHomeArrangeMode(true) },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Drag Clock Position Directly on Home")
        }

        ChipSelectorRow(
          label = "Text Alignment",
          options = ListAlignment.entries,
          selected = clock.alignment,
          labelProvider = { it.displayName },
          onSelect = { align -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(alignment = align) } } },
        )

        LabeledSliderRow(
          label = "Clock Size",
          value = clock.sizeSp,
          valueRange = 16f..110f,
          valueDisplay = "${clock.sizeSp.roundToInt()} sp",
          onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(sizeSp = v) } } },
        )
        LabeledSliderRow(
          label = "Horizontal Offset",
          value = clock.xFraction * 100f,
          valueRange = 2f..94f,
          valueDisplay = "${(clock.xFraction * 100).roundToInt()}%",
          onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(xFraction = v / 100f) } } },
        )
        LabeledSliderRow(
          label = "Vertical Offset",
          value = clock.yFraction * 100f,
          valueRange = 2f..82f,
          valueDisplay = "${(clock.yFraction * 100).roundToInt()}%",
          onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(yFraction = v / 100f) } } },
        )
      }
    }

    if (clock.style != ClockStyle.NONE) {
      StudioCard(title = "Typography & Colors") {
        FontSelectorRow(
          label = "Clock Typeface",
          selected = clock.font,
          onSelect = { f -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(font = f) } } },
        )
        FontWeightSelectorRow(
          label = "Font Weight",
          selectedWeight = clock.fontWeight,
          onSelect = { w -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(fontWeight = w) } } },
        )
        LabeledSliderRow(
          label = "Letter Spacing",
          value = clock.letterSpacingSp,
          valueRange = -3f..8f,
          valueDisplay = String.format("%+.1f sp", clock.letterSpacingSp),
          onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(letterSpacingSp = v) } } },
        )
        ColorSwatchRow(
          label = "Primary Digit Color",
          selectedArgb = clock.colorArgb,
          onSelect = { c -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(colorArgb = c) } } },
        )
        ColorSwatchRow(
          label = "Accent / Split Color",
          selectedArgb = clock.accentColorArgb,
          onSelect = { c -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(accentColorArgb = c) } } },
        )
        LabeledSliderRow(
          label = "Clock Opacity",
          value = clock.alpha * 100f,
          valueRange = 25f..100f,
          valueDisplay = "${(clock.alpha * 100).roundToInt()}%",
          onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(alpha = v / 100f) } } },
        )
      }

      StudioCard(title = "Display Behavior & Depth") {
        LabeledSwitchRow(
          label = "Show Date Line",
          checked = clock.showDate,
          onCheckedChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(showDate = v) } } },
        )
        LabeledSwitchRow(
          label = "24-Hour Time Format",
          checked = clock.use24Hour,
          onCheckedChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(use24Hour = v) } } },
        )
        LabeledSwitchRow(
          label = "Live Seconds Readout",
          checked = clock.animateSeconds,
          onCheckedChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(animateSeconds = v) } } },
        )
        LabeledSwitchRow(
          label = "Drop Shadow",
          checked = clock.shadowEnabled,
          onCheckedChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(shadowEnabled = v) } } },
        )
        LabeledSwitchRow(
          label = "Depth Subject Overlap",
          description = "Places foreground terrain silhouettes in front of clock numerals.",
          checked = clock.depthLayerEnabled,
          onCheckedChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(depthLayerEnabled = v) } } },
        )
        if (clock.depthLayerEnabled) {
          LabeledSliderRow(
            label = "Subject Horizon Split",
            value = clock.depthSplitRatio * 100f,
            valueRange = 20f..75f,
            valueDisplay = "${(clock.depthSplitRatio * 100).roundToInt()}%",
            onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(depthSplitRatio = v / 100f) } } },
          )
        }
      }
    }
  }
}

@Composable
fun TypographyStudioScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val clock = state.settings.clock
  val appList = state.settings.appList
  val alphaNav = state.settings.alphabetNav
  val music = state.settings.musicPlayer

  StudioScaffold(title = "Typography Studio", onBack = onBack) {
    // Typography Specimen Stage
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(Color(0xFF0A0D14))
          .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
          .padding(18.dp)
          .testTag("typography_specimen_card"),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "10:24",
        style =
          TextStyle(
            fontFamily = clock.font.toFontFamily(),
            fontSize = 36.sp,
            fontWeight = clock.fontWeight.toComposeFontWeight(),
            letterSpacing = clock.letterSpacingSp.sp,
            color = clock.colorArgb.toComposeColor(),
          ),
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          listOf("A — Camera", "D — Designs", "M — Music").forEach { item ->
            Text(
              text = item,
              style =
                TextStyle(
                  fontFamily = appList.font.toFontFamily(),
                  fontSize = appList.textSizeSp.coerceIn(13f, 22f).sp,
                  fontWeight = appList.fontWeight.toComposeFontWeight(),
                  letterSpacing = appList.letterSpacingSp.sp,
                  color = appList.textColorArgb.toComposeColor().copy(alpha = appList.textAlpha),
                ),
            )
          }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          listOf("A", "M", "Z").forEach { l ->
            Text(
              text = l,
              fontFamily = alphaNav.font.toFontFamily(),
              fontSize = alphaNav.letterSizeSp.coerceIn(10f, 16f).sp,
              fontWeight = alphaNav.fontWeight.toComposeFontWeight(),
              color = if (l == "M") alphaNav.activeColorArgb.toComposeColor() else alphaNav.colorArgb.toComposeColor(),
            )
          }
        }
      }
      Button(
        onClick = {
          scope.launch {
            viewModel.settingsRepo.updateAppList { it.copy(font = clock.font, fontWeight = clock.fontWeight) }
            viewModel.settingsRepo.updateAlphabetNav { it.copy(font = clock.font) }
            viewModel.settingsRepo.updateMusicPlayer { it.copy(font = clock.font) }
            viewModel.showStatus("Synced ${clock.font.displayName} across launcher")
          }
        },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("Unify Clock Font (${clock.font.displayName}) Everywhere")
      }
    }

    StudioCard(title = "Clock Typography") {
      FontSelectorRow(
        label = "Clock Font",
        selected = clock.font,
        onSelect = { f -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(font = f) } } },
      )
      FontWeightSelectorRow(
        label = "Clock Weight",
        selectedWeight = clock.fontWeight,
        onSelect = { w -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(fontWeight = w) } } },
      )
      LabeledSliderRow(
        label = "Clock Letter Tracking",
        value = clock.letterSpacingSp,
        valueRange = -3f..8f,
        valueDisplay = String.format("%+.1f sp", clock.letterSpacingSp),
        onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(letterSpacingSp = v) } } },
      )
    }

    StudioCard(title = "App Drawer Typography") {
      FontSelectorRow(
        label = "App Name Font",
        selected = appList.font,
        onSelect = { f -> scope.launch { viewModel.settingsRepo.updateAppList { it.copy(font = f) } } },
      )
      FontWeightSelectorRow(
        label = "App Name Weight",
        selectedWeight = appList.fontWeight,
        onSelect = { w -> scope.launch { viewModel.settingsRepo.updateAppList { it.copy(fontWeight = w) } } },
      )
      LabeledSliderRow(
        label = "App Text Size",
        value = appList.textSizeSp,
        valueRange = 13f..26f,
        valueDisplay = "${appList.textSizeSp.roundToInt()} sp",
        onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateAppList { it.copy(textSizeSp = v) } } },
      )
      LabeledSliderRow(
        label = "Letter Spacing",
        value = appList.letterSpacingSp,
        valueRange = -2f..6f,
        valueDisplay = String.format("%+.1f sp", appList.letterSpacingSp),
        onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateAppList { it.copy(letterSpacingSp = v) } } },
      )
      LabeledSliderRow(
        label = "Text Opacity",
        value = appList.textAlpha * 100f,
        valueRange = 30f..100f,
        valueDisplay = "${(appList.textAlpha * 100).roundToInt()}%",
        onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateAppList { it.copy(textAlpha = v / 100f) } } },
      )
    }

    StudioCard(title = "Alphabet Index & Media Card") {
      FontSelectorRow(
        label = "A–Z Index Font",
        selected = alphaNav.font,
        onSelect = { f -> scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(font = f) } } },
      )
      FontWeightSelectorRow(
        label = "A–Z Letter Weight",
        selectedWeight = alphaNav.fontWeight,
        onSelect = { w -> scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(fontWeight = w) } } },
      )
      FontSelectorRow(
        label = "Music Card Font",
        selected = music.font,
        onSelect = { f -> scope.launch { viewModel.settingsRepo.updateMusicPlayer { it.copy(font = f) } } },
      )
    }
  }
}

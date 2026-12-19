package com.example.ui.screens.customize

import android.app.WallpaperManager
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.HomeClockView
import com.example.ui.components.WallpaperCanvas
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun WallpaperStudioScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val wall = state.settings.wallpaper
  val clock = state.settings.clock

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        viewModel.saveCustomWallpaperFromUri(uri)
      }
    }

  var previewW by remember { mutableIntStateOf(300) }
  var previewH by remember { mutableIntStateOf(400) }

  StudioScaffold(title = "Wallpaper Studio", onBack = onBack) {
    // Live Interactive Preview Window
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(280.dp)
          .clip(RoundedCornerShape(22.dp))
          .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
          .onSizeChanged {
            previewW = it.width
            previewH = it.height
          }
    ) {
      WallpaperCanvas(
        wallpaper = wall,
        clock = clock,
        clockTemporarilyHidden = false,
        pauseAnimations = false,
      ) {
        HomeClockView(
          settings = clock.copy(sizeSp = (clock.sizeSp * 0.72f).coerceIn(14f, 64f)),
          containerWidthPx = previewW,
          containerHeightPx = previewH,
        )
      }
      Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
      ) {
        Text(
          text = "Live Preview • ${wall.source.displayName}",
          fontSize = 11.sp,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
      }
    }

    StudioCard(
      title = "Wallpaper Source",
      subtitle = "Depth scenes, 60 FPS live motion canvases, your photo gallery, or system live wallpaper",
    ) {
      ChipSelectorRow(
        label = "Mode",
        options = WallpaperSource.entries,
        selected = wall.source,
        labelProvider = { it.displayName },
        onSelect = { src ->
          scope.launch { viewModel.settingsRepo.updateWallpaper { it.copy(source = src) } }
        },
      )

      if (wall.source == WallpaperSource.BUNDLED) {
        LazyRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(BundledWallpaper.entries, key = { it.id }) { preset ->
            val selected = wall.bundledId == preset.id
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier =
                Modifier.width(96.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .clickable {
                    scope.launch {
                      viewModel.settingsRepo.updateWallpaper {
                        it.copy(source = WallpaperSource.BUNDLED, bundledId = preset.id)
                      }
                      viewModel.settingsRepo.updateClock {
                        it.copy(depthSplitRatio = preset.defaultDepthSplit)
                      }
                    }
                  },
            ) {
              Image(
                painter = painterResource(id = preset.drawableResId),
                contentDescription = preset.displayName,
                contentScale = ContentScale.Crop,
                modifier =
                  Modifier.size(width = 96.dp, height = 132.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                      width = if (selected) 2.5.dp else 1.dp,
                      color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                      shape = RoundedCornerShape(16.dp),
                    ),
              )
              Spacer(Modifier.height(4.dp))
              Text(
                preset.displayName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
              )
            }
          }
        }
      } else if (wall.source == WallpaperSource.LIVE_CANVAS) {
        LazyRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(LiveWallpaperPreset.entries, key = { it.id }) { preset ->
            val selected = wall.livePresetId == preset.id
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier =
                Modifier.width(96.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .clickable {
                    scope.launch {
                      viewModel.settingsRepo.updateWallpaper {
                        it.copy(source = WallpaperSource.LIVE_CANVAS, livePresetId = preset.id)
                      }
                    }
                  },
            ) {
              Box(
                modifier =
                  Modifier.size(width = 96.dp, height = 132.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                      Brush.verticalGradient(
                        listOf(
                          preset.primaryArgb.toComposeColor(),
                          preset.secondaryArgb.toComposeColor(),
                          preset.accentArgb.toComposeColor().copy(alpha = 0.55f),
                        )
                      )
                    )
                    .border(
                      width = if (selected) 2.5.dp else 1.dp,
                      color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                      shape = RoundedCornerShape(16.dp),
                    )
              )
              Spacer(Modifier.height(4.dp))
              Text(
                preset.displayName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
              )
            }
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Button(
          onClick = {
            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
          },
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("Pick Photo")
        }

        OutlinedButton(
          onClick = {
            runCatching {
              context.startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.onFailure {
              viewModel.showStatus("System live wallpaper chooser unavailable on this device.")
            }
          },
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("System Live")
        }
      }

      LabeledSliderRow(
        label = "Background Dim",
        value = wall.dimAlpha * 100f,
        valueRange = 0f..65f,
        valueDisplay = "${(wall.dimAlpha * 100).roundToInt()}%",
        onValueChange = { pct ->
          scope.launch { viewModel.settingsRepo.updateWallpaper { it.copy(dimAlpha = pct / 100f) } }
        },
      )
    }

    StudioCard(
      title = "Apply to Android System Home & Lock Screen",
      subtitle =
        "Syncs static wallpapers or a still gradient snapshot of live scenes to Android System Home and Lock Screen. Android OS controls Recent Apps background independently from third-party launchers.",
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        FilledTonalButton(
          enabled = wall.source != WallpaperSource.SYSTEM_LIVE,
          onClick = { viewModel.applyWallpaperToSystemScreens(WallpaperManager.FLAG_SYSTEM) },
          modifier = Modifier.weight(1f),
        ) {
          Text("System Home", fontSize = 12.sp)
        }
        FilledTonalButton(
          enabled = wall.source != WallpaperSource.SYSTEM_LIVE,
          onClick = { viewModel.applyWallpaperToSystemScreens(WallpaperManager.FLAG_LOCK) },
          modifier = Modifier.weight(1f),
        ) {
          Text("Lock Screen", fontSize = 12.sp)
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Button(
          enabled = wall.source != WallpaperSource.SYSTEM_LIVE,
          onClick = {
            viewModel.applyWallpaperToSystemScreens(WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK)
          },
          modifier = Modifier.weight(1f),
        ) {
          Text("Apply to Both", fontSize = 12.sp)
        }
        OutlinedButton(
          onClick = {
            scope.launch {
              viewModel.settingsRepo.updateWallpaper { WallpaperSettings() }
              viewModel.showStatus("Wallpaper reset to default scene")
            }
          },
          modifier = Modifier.weight(1f),
        ) {
          Text("Reset Wallpaper", fontSize = 12.sp)
        }
      }
    }

    StudioCard(
      title = "Clock & Depth Typography",
      subtitle = "Tuck a minimal clock into the top-left corner, layer behind peaks, or select No Clock",
    ) {
      ChipSelectorRow(
        label = "Clock Style",
        options = ClockStyle.entries,
        selected = clock.style,
        labelProvider = { it.displayName },
        onSelect = { style ->
          scope.launch {
            viewModel.settingsRepo.updateClock { current ->
              if (style == ClockStyle.TOP_LEFT_COMPACT) {
                current.copy(style = style, sizeSp = 26f, xFraction = 0.06f, yFraction = 0.06f)
              } else {
                current.copy(style = style)
              }
            }
          }
        },
      )

      if (clock.style != ClockStyle.NONE) {
        FontSelectorRow(
          label = "Clock Font",
          selected = clock.font,
          onSelect = { font ->
            scope.launch { viewModel.settingsRepo.updateClock { it.copy(font = font) } }
          },
        )

        ColorSwatchRow(
          label = "Clock Color",
          selectedArgb = clock.colorArgb,
          onSelect = { argb ->
            scope.launch { viewModel.settingsRepo.updateClock { it.copy(colorArgb = argb) } }
          },
        )

        LabeledSliderRow(
          label = "Clock Size",
          value = clock.sizeSp,
          valueRange = 16f..110f,
          valueDisplay = "${clock.sizeSp.roundToInt()} sp",
          onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(sizeSp = v) } } },
        )

        LabeledSliderRow(
          label = "Vertical Position",
          value = clock.yFraction * 100f,
          valueRange = 2f..82f,
          valueDisplay = "${(clock.yFraction * 100).roundToInt()}%",
          onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(yFraction = v / 100f) } } },
        )

        LabeledSliderRow(
          label = "Horizontal Position",
          value = clock.xFraction * 100f,
          valueRange = 2f..94f,
          valueDisplay = "${(clock.xFraction * 100).roundToInt()}%",
          onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(xFraction = v / 100f) } } },
        )

        OutlinedButton(
          onClick = { viewModel.setHomeArrangeMode(true) },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Drag Clock Directly on Home Screen")
        }

        LabeledSliderRow(
          label = "Clock Opacity",
          value = clock.alpha * 100f,
          valueRange = 25f..100f,
          valueDisplay = "${(clock.alpha * 100).roundToInt()}%",
          onValueChange = { v -> scope.launch { viewModel.settingsRepo.updateClock { it.copy(alpha = v / 100f) } } },
        )

        LabeledSwitchRow(
          label = "Depth Subject Overlap",
          description = "Places foreground peaks & silhouettes in front of the clock on static/custom photos.",
          checked = clock.depthLayerEnabled,
          onCheckedChange = { checked ->
            scope.launch { viewModel.settingsRepo.updateClock { it.copy(depthLayerEnabled = checked) } }
          },
        )

        if (clock.depthLayerEnabled) {
          LabeledSliderRow(
            label = "Subject Horizon Calibration",
            value = clock.depthSplitRatio * 100f,
            valueRange = 20f..75f,
            valueDisplay = "${(clock.depthSplitRatio * 100).roundToInt()}%",
            onValueChange = { v ->
              scope.launch { viewModel.settingsRepo.updateClock { it.copy(depthSplitRatio = v / 100f) } }
            },
          )
        }

        LabeledSwitchRow(
          label = "Soft Drop Shadow",
          checked = clock.shadowEnabled,
          onCheckedChange = { checked ->
            scope.launch { viewModel.settingsRepo.updateClock { it.copy(shadowEnabled = checked) } }
          },
        )

        LabeledSwitchRow(
          label = "Show Date",
          checked = clock.showDate,
          onCheckedChange = { checked ->
            scope.launch { viewModel.settingsRepo.updateClock { it.copy(showDate = checked) } }
          },
        )

        LabeledSwitchRow(
          label = "24-Hour Format",
          checked = clock.use24Hour,
          onCheckedChange = { checked ->
            scope.launch { viewModel.settingsRepo.updateClock { it.copy(use24Hour = checked) } }
          },
        )

        LabeledSwitchRow(
          label = "Show Seconds",
          checked = clock.animateSeconds,
          onCheckedChange = { checked ->
            scope.launch { viewModel.settingsRepo.updateClock { it.copy(animateSeconds = checked) } }
          },
        )
      }
    }

    StudioCard(
      title = "Ambient Wallpaper Effects",
      subtitle = "Optional subtle particles paused automatically while browsing apps",
    ) {
      ChipSelectorRow(
        label = "Effect",
        options = WallpaperEffect.entries,
        selected = wall.effect,
        labelProvider = { it.displayName },
        onSelect = { fx ->
          scope.launch { viewModel.settingsRepo.updateWallpaper { it.copy(effect = fx) } }
        },
      )

      if (wall.effect != WallpaperEffect.NONE) {
        LabeledSliderRow(
          label = "Speed",
          value = wall.effectSpeed * 100f,
          valueRange = 25f..220f,
          valueDisplay = String.format("%.1fx", wall.effectSpeed),
          onValueChange = { v ->
            scope.launch { viewModel.settingsRepo.updateWallpaper { it.copy(effectSpeed = v / 100f) } }
          },
        )
        LabeledSliderRow(
          label = "Intensity",
          value = wall.effectIntensity * 100f,
          valueRange = 10f..100f,
          valueDisplay = "${(wall.effectIntensity * 100).roundToInt()}%",
          onValueChange = { v ->
            scope.launch { viewModel.settingsRepo.updateWallpaper { it.copy(effectIntensity = v / 100f) } }
          },
        )
        LabeledSliderRow(
          label = "Visibility",
          value = wall.effectVisibility * 100f,
          valueRange = 15f..100f,
          valueDisplay = "${(wall.effectVisibility * 100).roundToInt()}%",
          onValueChange = { v ->
            scope.launch { viewModel.settingsRepo.updateWallpaper { it.copy(effectVisibility = v / 100f) } }
          },
        )
        LabeledSwitchRow(
          label = "Battery / Performance Mode",
          description = "Caps particle count and slows motion rate for sustained 60 FPS.",
          checked = wall.batterySaverMode,
          onCheckedChange = { checked ->
            scope.launch { viewModel.settingsRepo.updateWallpaper { it.copy(batterySaverMode = checked) } }
          },
        )
      }
    }
  }
}

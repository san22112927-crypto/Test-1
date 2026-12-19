package com.example.ui.screens.customize

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.apps.IconPackHelper
import com.example.model.*
import com.example.ui.components.AlphabetIndexBar
import com.example.ui.components.AppIconCustomizerDialog
import com.example.ui.components.DoodledGlyphCanvas
import com.example.ui.components.ImageCropDialog
import com.example.ui.components.defaultDoodleKeyForApp
import com.example.ui.components.iconForFloatingAction
import com.example.ui.theme.toComposeFontWeight
import com.example.ui.theme.toFontFamily
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun AppListSettingsScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val cfg = state.settings.appList
  val installedPacks = remember { IconPackHelper.getInstalledIconPacks(context.packageManager) }
  var showChooseAppForIcon by remember { mutableStateOf(false) }
  var activeIconAppKey by remember { mutableStateOf<String?>(null) }

  StudioScaffold(title = "App Drawer & Icons", onBack = onBack) {
    // Live WYSIWYG App Drawer & Icons Preview
    val previewBg = cfg.backgroundColorArgb.toComposeColor().copy(alpha = cfg.backgroundAlpha.coerceIn(0.12f, 0.95f))
    val previewTxt = cfg.textColorArgb.toComposeColor().copy(alpha = cfg.textAlpha.coerceIn(0.3f, 1f))
    val previewFont = cfg.font.toFontFamily()
    val previewWeight = cfg.fontWeight.toComposeFontWeight()
    val previewIconSize = (cfg.iconSizeDp * 0.72f).coerceIn(18f, 38f).dp
    val previewIconShape =
      if (cfg.iconStyle == AppIconStyle.MINIMAL_CIRCLE) CircleShape
      else RoundedCornerShape(cfg.iconCornerRadiusDp.coerceIn(0f, 24f).dp)
    val previewSampleApps = remember(state.visibleApps, cfg.listOrder) {
      val base = state.visibleApps.take(4)
      if (cfg.listOrder == AppListOrder.REVERSE_ALPHABETICAL) base.reversed() else base
    }

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF0A101C), Color(0xFF131B2A))))
          .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
          .testTag("app_list_live_preview"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().background(previewBg).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(cfg.spacingDp.coerceIn(2f, 14f).dp),
      ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Live Drawer Preview", style = MaterialTheme.typography.labelSmall, color = previewTxt.copy(alpha = 0.72f))
          TextButton(
            onClick = {
              scope.launch {
                viewModel.settingsRepo.updateAppList { AppListSettings() }
                viewModel.showStatus("App Drawer reset to defaults")
              }
            },
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            modifier = Modifier.height(28.dp),
          ) {
            Text("Reset", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
          }
        }
        if (cfg.showSectionHeaders) {
          Text(
            text = "A",
            fontFamily = previewFont,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = state.settings.alphabetNav.activeColorArgb.toComposeColor(),
          )
        }
        val names =
          if (previewSampleApps.isNotEmpty()) previewSampleApps.map { it.displayName }
          else listOf("Camera", "Clock", "Messages")
        names.forEachIndexed { idx, appLabel ->
          val iconAlign =
            when (cfg.alignment) {
              ListAlignment.START -> Arrangement.Start
              ListAlignment.CENTER -> Arrangement.Center
              ListAlignment.END -> Arrangement.End
            }
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = iconAlign,
          ) {
            if (cfg.rowOrientation != AppRowOrientation.ICON_END && cfg.iconStyle != AppIconStyle.TEXT_ONLY) {
              Box(
                modifier =
                  Modifier.size(previewIconSize)
                    .clip(previewIconShape)
                    .background(previewTxt.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Apps, contentDescription = null, tint = previewTxt, modifier = Modifier.size(14.dp))
              }
              Spacer(Modifier.width(10.dp))
            }
            Text(
              text = appLabel,
              style =
                TextStyle(
                  fontFamily = previewFont,
                  fontSize = cfg.textSizeSp.coerceIn(13f, 22f).sp,
                  fontWeight = previewWeight,
                  letterSpacing = cfg.letterSpacingSp.sp,
                  color = previewTxt,
                ),
              maxLines = 1,
            )
            if (cfg.rowOrientation == AppRowOrientation.ICON_END && cfg.iconStyle != AppIconStyle.TEXT_ONLY) {
              Spacer(Modifier.width(10.dp))
              Box(
                modifier =
                  Modifier.size(previewIconSize)
                    .clip(previewIconShape)
                    .background(previewTxt.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Apps, contentDescription = null, tint = previewTxt, modifier = Modifier.size(14.dp))
              }
            }
          }
        }
      }
    }

    StudioCard(
      title = "Drawer Layout, Orientation & Order",
      subtitle = "Keep a fast vertical A–Z list while customizing icon placement, flow direction, and transitions",
    ) {
      ChipSelectorRow(
        label = "Row Orientation",
        options = AppRowOrientation.entries,
        selected = cfg.rowOrientation,
        labelProvider = { it.displayName },
        onSelect = { orient ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(rowOrientation = orient) } }
        },
      )

      ChipSelectorRow(
        label = "List Order & Flow",
        options = AppListOrder.entries,
        selected = cfg.listOrder,
        labelProvider = { it.displayName },
        onSelect = { order ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(listOrder = order) } }
        },
      )

      ChipSelectorRow(
        label = "Opening Animation",
        options = ListAnimation.entries,
        selected = cfg.animation,
        labelProvider = { it.displayName },
        onSelect = { anim ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(animation = anim) } }
        },
      )

      LabeledSwitchRow(
        label = "A–Z Section Headers",
        description = "Displays subtle section letters inside vertical list view",
        checked = cfg.showSectionHeaders,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(showSectionHeaders = v) } }
        },
      )
    }

    StudioCard(
      title = "Per-App Icon Modifications & Online Packs",
      subtitle = "Modify any individual app icon with online image URLs, Play Store icon packs, symbols, doodles, or custom shapes (or long-press any app in the list).",
    ) {
      Button(
        onClick = { showChooseAppForIcon = true },
        modifier = Modifier.fillMaxWidth().testTag("open_per_app_icon_studio_btn"),
      ) {
        Icon(Icons.Rounded.Brush, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Modify Individual App Icons (${state.allApps.size})")
      }

      if (installedPacks.isNotEmpty()) {
        ChipSelectorRow(
          label = "Global Icon Pack",
          options = listOf<String?>(null) + installedPacks.map { it.packageName },
          selected = cfg.globalIconPackPackage,
          labelProvider = { pkg ->
            if (pkg == null) "System Default"
            else installedPacks.firstOrNull { it.packageName == pkg }?.label ?: pkg
          },
          onSelect = { pkg ->
            scope.launch { viewModel.settingsRepo.updateAppList { it.copy(globalIconPackPackage = pkg) } }
          },
        )
      }

      OutlinedButton(
        onClick = { IconPackHelper.openPlayStoreIconPackSearch(context) },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.Rounded.Shop, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Browse Icon Packs on Google Play")
      }
    }

    StudioCard(title = "Icon System & Geometry") {
      ChipSelectorRow(
        label = "Icon Style",
        options = AppIconStyle.entries,
        selected = cfg.iconStyle,
        labelProvider = { it.displayName },
        onSelect = { style ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(iconStyle = style) } }
        },
      )

      if (cfg.iconStyle != AppIconStyle.TEXT_ONLY) {
        LabeledSliderRow(
          label = "Icon Size",
          value = cfg.iconSizeDp,
          valueRange = 24f..58f,
          valueDisplay = "${cfg.iconSizeDp.roundToInt()} dp",
          onValueChange = { v ->
            scope.launch { viewModel.settingsRepo.updateAppList { it.copy(iconSizeDp = v) } }
          },
        )
        if (cfg.iconStyle != AppIconStyle.MINIMAL_CIRCLE) {
          LabeledSliderRow(
            label = "Icon Corner Radius",
            value = cfg.iconCornerRadiusDp,
            valueRange = 0f..28f,
            valueDisplay = "${cfg.iconCornerRadiusDp.roundToInt()} dp",
            onValueChange = { v ->
              scope.launch { viewModel.settingsRepo.updateAppList { it.copy(iconCornerRadiusDp = v) } }
            },
          )
        }
      }
    }

    StudioCard(title = "Drawer Typography & Spacing") {
      FontSelectorRow(
        label = "App Name Font",
        selected = cfg.font,
        onSelect = { font ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(font = font) } }
        },
      )
      FontWeightSelectorRow(
        label = "Label Weight",
        selectedWeight = cfg.fontWeight,
        onSelect = { w ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(fontWeight = w) } }
        },
      )

      LabeledSliderRow(
        label = "Text Size",
        value = cfg.textSizeSp,
        valueRange = 13f..26f,
        valueDisplay = "${cfg.textSizeSp.roundToInt()} sp",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(textSizeSp = v) } }
        },
      )
      LabeledSliderRow(
        label = "Letter Spacing",
        value = cfg.letterSpacingSp,
        valueRange = -2f..6f,
        valueDisplay = String.format("%+.1f sp", cfg.letterSpacingSp),
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(letterSpacingSp = v) } }
        },
      )
      LabeledSliderRow(
        label = "Text Opacity",
        value = cfg.textAlpha * 100f,
        valueRange = 30f..100f,
        valueDisplay = "${(cfg.textAlpha * 100).roundToInt()}%",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(textAlpha = v / 100f) } }
        },
      )

      LabeledSliderRow(
        label = "Row Height",
        value = cfg.rowHeightDp,
        valueRange = 48f..84f,
        valueDisplay = "${cfg.rowHeightDp.roundToInt()} dp",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(rowHeightDp = v) } }
        },
      )

      LabeledSliderRow(
        label = "Row / Grid Spacing",
        value = cfg.spacingDp,
        valueRange = 0f..18f,
        valueDisplay = "${cfg.spacingDp.roundToInt()} dp",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(spacingDp = v) } }
        },
      )

      ChipSelectorRow(
        label = "Alignment",
        options = ListAlignment.entries,
        selected = cfg.alignment,
        labelProvider = { it.displayName },
        onSelect = { align ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(alignment = align) } }
        },
      )
    }

    StudioCard(
      title = "Wallpaper Transparency & Colors",
      subtitle = "Lower tint opacity keeps your Home wallpaper crisp right behind app names",
    ) {
      ColorSwatchRow(
        label = "Overlay Tint Color",
        selectedArgb = cfg.backgroundColorArgb,
        onSelect = { c ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(backgroundColorArgb = c) } }
        },
      )
      LabeledSliderRow(
        label = "Overlay Opacity",
        value = cfg.backgroundAlpha * 100f,
        valueRange = 0f..95f,
        valueDisplay = "${(cfg.backgroundAlpha * 100).roundToInt()}%",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(backgroundAlpha = v / 100f) } }
        },
      )
      ColorSwatchRow(
        label = "Text Color",
        selectedArgb = cfg.textColorArgb,
        onSelect = { c ->
          scope.launch { viewModel.settingsRepo.updateAppList { it.copy(textColorArgb = c) } }
        },
      )
    }
  }

  if (showChooseAppForIcon) {
    AlertDialog(
      onDismissRequest = { showChooseAppForIcon = false },
      title = { Text("Choose App to Modify Icon") },
      text = {
        LazyColumn(modifier = Modifier.height(340.dp)) {
          items(state.allApps, key = { it.key }) { appItem ->
            val bmp = remember(appItem.key, appItem.customIconKey, state.iconCacheVersion) {
              viewModel.getCachedAppIcon(appItem)
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .clickable {
                    showChooseAppForIcon = false
                    activeIconAppKey = appItem.key
                  }
                  .padding(vertical = 8.dp, horizontal = 6.dp),
            ) {
              if (bmp != null) {
                Image(bitmap = bmp, contentDescription = null, modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)))
              } else {
                Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(28.dp))
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(appItem.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                val badge =
                  when {
                    appItem.customIconUri != null -> "Custom photo / web icon"
                    appItem.customIconKey?.startsWith("pack:") == true -> "Icon pack override"
                    appItem.customIconKey != null -> "Custom symbol / doodle"
                    appItem.customIconShape != null -> "Shape: ${appItem.customIconShape.displayName}"
                    else -> "System default"
                  }
                Text(badge, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Icon(Icons.Rounded.Edit, contentDescription = "Customize icon", modifier = Modifier.size(18.dp))
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showChooseAppForIcon = false }) { Text("Close") }
      },
    )
  }

  val targetIconApp =
    remember(activeIconAppKey, state.allApps) {
      activeIconAppKey?.let { key -> state.allApps.firstOrNull { it.key == key } }
    }
  targetIconApp?.let { target ->
    AppIconCustomizerDialog(
      app = target,
      allApps = state.allApps,
      iconCacheVersion = state.iconCacheVersion,
      onGetCachedIcon = { item -> viewModel.getCachedAppIcon(item) },
      onSetCustomIcon = { item, key, uri ->
        if (uri != null) {
          viewModel.saveCustomAppIconFromUri(item, uri)
        } else {
          scope.launch { viewModel.appsRepo.setCustomIcon(item, key, null) }
        }
      },
      onSaveCroppedIcon = viewModel::saveCroppedCustomAppIcon,
      onImportIconUrl = { item, url -> viewModel.saveCustomAppIconFromUrl(item, url) },
      onSetCustomIconShape = { item, shape -> viewModel.setCustomAppIconShape(item, shape) },
      onDismiss = { activeIconAppKey = null },
    )
  }
}

@Composable
fun AlphabetNavSettingsScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val cfg = state.settings.alphabetNav
  var previewLetter by remember { mutableStateOf("R") }

  StudioScaffold(title = "Alphabet Navigation", onBack = onBack) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(230.dp)
          .clip(RoundedCornerShape(18.dp))
          .background(Color(0xFF0B0C0E))
          .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
          .padding(16.dp),
    ) {
      Column(modifier = Modifier.align(Alignment.CenterStart)) {
        Text("Interactive Preview", style = MaterialTheme.typography.labelMedium, color = Color(0xFFA1A1AA))
        Spacer(Modifier.height(6.dp))
        Text(
          text = "Selected: $previewLetter",
          style = MaterialTheme.typography.headlineMedium,
          color = Color(0xFFFAFAFA),
        )
        Text(
          text = "Touch or drag the A–Z edge index",
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFFA1A1AA),
        )
      }

      AlphabetIndexBar(
        letters = listOf("A", "C", "E", "G", "L", "M", "P", "R", "S", "T", "Z"),
        activeLetter = previewLetter,
        settings = cfg,
        onLetterSelected = { previewLetter = it },
        modifier =
          Modifier.align(
            if (cfg.position == AlphabetPosition.RIGHT) Alignment.CenterEnd else Alignment.CenterStart
          ),
      )
    }

    StudioCard(title = "Layout & Position") {
      LabeledSwitchRow(
        label = "Show A–Z Index on Home & App List",
        checked = cfg.enabled,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(enabled = v) } }
        },
      )
      ChipSelectorRow(
        label = "Layout Geometry",
        options = AlphabetLayout.entries,
        selected = cfg.layout,
        labelProvider = { it.displayName },
        onSelect = { layout ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(layout = layout) } }
        },
      )
      ChipSelectorRow(
        label = "Screen Edge",
        options = AlphabetPosition.entries,
        selected = cfg.position,
        labelProvider = { it.displayName },
        onSelect = { pos ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(position = pos) } }
        },
      )
      ChipSelectorRow(
        label = "Strip Shape",
        options = ButtonShape.entries,
        selected = cfg.shape,
        labelProvider = { it.displayName },
        onSelect = { s ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(shape = s) } }
        },
      )
    }

    StudioCard(title = "Typography, Spacing & Transparency") {
      FontSelectorRow(
        label = "Index Font",
        selected = cfg.font,
        onSelect = { f ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(font = f) } }
        },
      )
      FontWeightSelectorRow(
        label = "Letter Weight",
        selectedWeight = cfg.fontWeight,
        onSelect = { w ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(fontWeight = w) } }
        },
      )
      LabeledSliderRow(
        label = "Letter Size",
        value = cfg.letterSizeSp,
        valueRange = 9f..18f,
        valueDisplay = "${cfg.letterSizeSp.roundToInt()} sp",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(letterSizeSp = v) } }
        },
      )
      LabeledSliderRow(
        label = "Letter Spacing",
        value = cfg.spacingDp,
        valueRange = 0f..8f,
        valueDisplay = "${cfg.spacingDp.roundToInt()} dp",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(spacingDp = v) } }
        },
      )
      ColorSwatchRow(
        label = "Idle Letter Color",
        selectedArgb = cfg.colorArgb,
        onSelect = { c ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(colorArgb = c) } }
        },
      )
      ColorSwatchRow(
        label = "Active Highlight Color",
        selectedArgb = cfg.activeColorArgb,
        onSelect = { c ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(activeColorArgb = c) } }
        },
      )
      ColorSwatchRow(
        label = "Strip Background Color",
        selectedArgb = cfg.backgroundColorArgb,
        onSelect = { c ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(backgroundColorArgb = c) } }
        },
      )
      LabeledSliderRow(
        label = "Letter Opacity",
        value = cfg.opacity * 100f,
        valueRange = 30f..100f,
        valueDisplay = "${(cfg.opacity * 100).roundToInt()}%",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(opacity = v / 100f) } }
        },
      )
      LabeledSliderRow(
        label = "Background Opacity (0% = Transparent)",
        value = cfg.backgroundAlpha * 100f,
        valueRange = 0f..90f,
        valueDisplay = "${(cfg.backgroundAlpha * 100).roundToInt()}%",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(backgroundAlpha = v / 100f) } }
        },
      )
      LabeledSwitchRow(
        label = "Text Legibility Shadow",
        checked = cfg.shadowEnabled,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(shadowEnabled = v) } }
        },
      )
      LabeledSwitchRow(
        label = "Accent Border",
        checked = cfg.glowEnabled,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(glowEnabled = v) } }
        },
      )
      LabeledSwitchRow(
        label = "Wave Scrub Animation",
        checked = cfg.animateSelection,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateAlphabetNav { it.copy(animateSelection = v) } }
        },
      )
    }
  }
}

@Composable
fun FloatingButtonSettingsScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val cfg = state.settings.floatingButton
  var editingSlot by remember { mutableStateOf<FloatingGestureSlot?>(null) }
  var pendingQuickAccessCropUri by remember { mutableStateOf<Uri?>(null) }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        pendingQuickAccessCropUri = uri
      }
    }

  val customImageBitmap =
    remember(cfg.customImagePath) {
      viewModel.getCachedFloatingButtonImage(cfg.customImagePath)
    }

  val previewShape =
    when (cfg.shape) {
      ButtonShape.CIRCLE, ButtonShape.PILL -> CircleShape
      ButtonShape.SQUIRCLE -> RoundedCornerShape(16.dp)
      ButtonShape.DIAMOND -> RoundedCornerShape(8.dp)
    }
  val singleBinding = cfg.bindings[FloatingGestureSlot.SINGLE_TAP] ?: FloatingGestureBinding()

  StudioScaffold(title = "Floating + Quick Launch", onBack = onBack) {
    // Live Floating Button Stage Preview
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(176.dp)
          .clip(RoundedCornerShape(22.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF0A101D), Color(0xFF151E30))))
          .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
          .padding(14.dp)
          .testTag("floating_button_live_preview"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().align(Alignment.TopStart),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Live Floating (+) Preview", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
        OutlinedButton(
          onClick = {
            scope.launch {
              viewModel.settingsRepo.updateFloatingButton { FloatingButtonSettings() }
              viewModel.showStatus("Floating button reset to defaults")
            }
          },
          modifier = Modifier.height(28.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
        ) {
          Text("Reset", fontSize = 11.sp, color = Color.White)
        }
      }
      if (cfg.enabled) {
        Box(
          modifier =
            Modifier.align(Alignment.BottomEnd)
              .padding(
                end = ((1f - cfg.xFraction.coerceIn(0.1f, 0.9f)) * 120f).dp,
                bottom = ((1f - cfg.yFraction.coerceIn(0.1f, 0.9f)) * 60f).dp,
              )
              .size(cfg.sizeDp.coerceIn(48f, 76f).dp)
              .graphicsLayer {
                rotationZ = if (cfg.shape == ButtonShape.DIAMOND) 45f else 0f
              }
              .clip(previewShape)
              .background(cfg.colorArgb.toComposeColor().copy(alpha = cfg.alpha.coerceIn(0.25f, 1f)))
              .then(
                if (cfg.effect == VisualEffectStyle.RING) {
                  Modifier.border(2.dp, cfg.iconColorArgb.toComposeColor().copy(alpha = 0.7f), previewShape)
                } else Modifier
              ),
          contentAlignment = Alignment.Center,
        ) {
          if (customImageBitmap != null) {
            Image(
              bitmap = customImageBitmap,
              contentDescription = "Custom Floating Quick Access image preview",
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.fillMaxSize()
                  .graphicsLayer {
                    rotationZ = if (cfg.shape == ButtonShape.DIAMOND) -45f else 0f
                  }
                  .testTag("floating_button_preview_custom_image"),
            )
          } else {
            Icon(
              imageVector = iconForFloatingAction(singleBinding.actionType),
              contentDescription = "Floating shortcut preview",
              tint = cfg.iconColorArgb.toComposeColor(),
              modifier =
                Modifier.graphicsLayer {
                  rotationZ = if (cfg.shape == ButtonShape.DIAMOND) -45f else 0f
                },
            )
          }
        }
      } else {
        Text(
          "Button Hidden on Home",
          color = Color.White.copy(alpha = 0.6f),
          modifier = Modifier.align(Alignment.Center),
        )
      }
    }

    StudioCard(
      title = "Direct-Launch Floating (+) Button",
      subtitle = "Tap, long press, or swipe the + trigger to jump straight into your chosen app or tool without an intermediate popup panel.",
    ) {
      LabeledSwitchRow(
        label = "Show Floating (+) Button on Home",
        description = "Enabled by default for immediate one-thumb app launch",
        checked = cfg.enabled,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateFloatingButton { it.copy(enabled = v) } }
        },
      )
      FilledTonalButton(
        onClick = { viewModel.setHomeArrangeMode(true) },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.Rounded.OpenWith, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Reposition (+) on Home Screen")
      }
      LabeledSliderRow(
        label = "Horizontal Position",
        value = cfg.xFraction * 100f,
        valueRange = 4f..92f,
        valueDisplay = "${(cfg.xFraction * 100).roundToInt()}%",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateFloatingButton { it.copy(xFraction = v / 100f) } }
        },
      )
      LabeledSliderRow(
        label = "Vertical Position",
        value = cfg.yFraction * 100f,
        valueRange = 8f..90f,
        valueDisplay = "${(cfg.yFraction * 100).roundToInt()}%",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateFloatingButton { it.copy(yFraction = v / 100f) } }
        },
      )
    }

    StudioCard(
      title = "Custom Button Image",
      subtitle = "Upload a JPG, PNG, or WebP photo, crop & zoom it inside the button shape, and keep it saved offline.",
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        FilledTonalButton(
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          modifier = Modifier.weight(1f).testTag("floating_btn_pick_image_btn"),
        ) {
          Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(if (cfg.customImagePath != null) "Change Image" else "Upload Image")
        }
        if (cfg.customImagePath != null) {
          OutlinedButton(
            onClick = { viewModel.clearFloatingButtonCustomImage() },
            modifier = Modifier.testTag("floating_btn_reset_image_btn"),
          ) {
            Text("Reset Icon")
          }
        }
      }
      if (cfg.customImagePath != null) {
        Text(
          text = "Custom cropped image active on the Home Quick Access button.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    StudioCard(
      title = "Direct (+) Button Gestures",
      subtitle = "Tap any gesture slot below to launch a specific app or action immediately.",
    ) {
      FloatingGestureSlot.entries.forEachIndexed { idx, slot ->
        val binding = cfg.bindings[slot] ?: FloatingGestureBinding()
        val summary =
          when {
            binding.actionType == FloatingActionType.LAUNCH_APP && !binding.customLabel.isNullOrBlank() ->
              binding.customLabel
            binding.actionType == FloatingActionType.LAUNCH_APP ->
              "First Available App (Tap to Pick)"
            else -> binding.actionType.displayName
          }
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .clickable { editingSlot = slot }
              .padding(vertical = 11.dp, horizontal = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(slot.displayName, fontWeight = FontWeight.Medium)
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = summary,
              color = MaterialTheme.colorScheme.primary,
              style = MaterialTheme.typography.labelLarge,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
          }
        }
        if (idx < FloatingGestureSlot.entries.lastIndex) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
      }
    }

    StudioCard(title = "Button Shape & Finish") {
      ChipSelectorRow(
        label = "Shape",
        options = ButtonShape.entries,
        selected = cfg.shape,
        labelProvider = { it.displayName },
        onSelect = { s ->
          scope.launch { viewModel.settingsRepo.updateFloatingButton { it.copy(shape = s) } }
        },
      )
      ChipSelectorRow(
        label = "Style",
        options = VisualEffectStyle.entries,
        selected = cfg.effect,
        labelProvider = { it.displayName },
        onSelect = { fx ->
          scope.launch { viewModel.settingsRepo.updateFloatingButton { it.copy(effect = fx) } }
        },
      )
      LabeledSliderRow(
        label = "Button Size",
        value = cfg.sizeDp,
        valueRange = 48f..84f,
        valueDisplay = "${cfg.sizeDp.roundToInt()} dp",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateFloatingButton { it.copy(sizeDp = v) } }
        },
      )
      LabeledSliderRow(
        label = "Transparency",
        value = cfg.alpha * 100f,
        valueRange = 25f..100f,
        valueDisplay = "${(cfg.alpha * 100).roundToInt()}%",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateFloatingButton { it.copy(alpha = v / 100f) } }
        },
      )
      ColorSwatchRow(
        label = "Button Color",
        selectedArgb = cfg.colorArgb,
        onSelect = { c ->
          scope.launch { viewModel.settingsRepo.updateFloatingButton { it.copy(colorArgb = c) } }
        },
      )
      ColorSwatchRow(
        label = "Icon Color",
        selectedArgb = cfg.iconColorArgb,
        onSelect = { c ->
          scope.launch { viewModel.settingsRepo.updateFloatingButton { it.copy(iconColorArgb = c) } }
        },
      )
      LabeledSwitchRow(
        label = "Drop Shadow",
        checked = cfg.shadowEnabled,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateFloatingButton { it.copy(shadowEnabled = v) } }
        },
      )
      LabeledSwitchRow(
        label = "Press Response Animation",
        checked = cfg.animateInteractions,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateFloatingButton { it.copy(animateInteractions = v) } }
        },
      )
    }
  }

  val activeDialogTitle = editingSlot?.let { "${it.displayName} Direct Launch" }

  if (activeDialogTitle != null) {
    var tabIdx by remember(editingSlot) { mutableIntStateOf(0) }
    var activeLetter by remember(editingSlot) { mutableStateOf<String?>(null) }
    val letters = remember(state.allApps) { state.allApps.map { it.indexLetter }.distinct().sorted() }
    val filteredApps =
      remember(state.allApps, activeLetter) {
        if (activeLetter == null) state.allApps
        else state.allApps.filter { it.indexLetter == activeLetter }
      }

    fun applyBindingSelection(binding: FloatingGestureBinding) {
      val slotTarget = editingSlot ?: return
      editingSlot = null
      scope.launch {
        viewModel.settingsRepo.updateFloatingButton { current ->
          val next = current.bindings.toMutableMap()
          next[slotTarget] = binding
          current.copy(bindings = next)
        }
      }
    }

    AlertDialog(
      onDismissRequest = { editingSlot = null },
      title = { Text(activeDialogTitle) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = tabIdx == 0, onClick = { tabIdx = 0 }, label = { Text("Pick 1 App") })
            FilterChip(selected = tabIdx == 1, onClick = { tabIdx = 1 }, label = { Text("Actions") })
          }
          if (tabIdx == 0) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              item(key = "all_apps") {
                FilterChip(
                  selected = activeLetter == null,
                  onClick = { activeLetter = null },
                  label = { Text("All", fontSize = 11.sp) },
                  shape = CircleShape,
                )
              }
              items(letters, key = { it }) { l ->
                FilterChip(
                  selected = activeLetter == l,
                  onClick = { activeLetter = if (activeLetter == l) null else l },
                  label = { Text(l, fontSize = 11.sp) },
                  shape = CircleShape,
                )
              }
            }
            LazyColumn(modifier = Modifier.height(270.dp)) {
              items(filteredApps, key = { it.key }) { appItem ->
                val bmp =
                  remember(appItem.key, appItem.customIconKey, state.iconCacheVersion) {
                    viewModel.getCachedAppIcon(appItem)
                  }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .clickable {
                        applyBindingSelection(
                          FloatingGestureBinding(
                            actionType = FloatingActionType.LAUNCH_APP,
                            targetPackage = appItem.packageName,
                            targetActivity = appItem.activityName,
                            customLabel = appItem.displayName,
                          )
                        )
                      }
                      .padding(vertical = 8.dp, horizontal = 6.dp),
                ) {
                  if (bmp != null) {
                    Image(
                      bitmap = bmp,
                      contentDescription = null,
                      modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)),
                    )
                  }
                  Text(appItem.displayName, modifier = Modifier.weight(1f), maxLines = 1)
                }
              }
            }
          } else {
            LazyColumn(modifier = Modifier.height(310.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              items(FloatingActionType.entries.filter { it != FloatingActionType.LAUNCH_APP }, key = { it.name }) { action ->
                TextButton(
                  onClick = { applyBindingSelection(FloatingGestureBinding(actionType = action)) },
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(action.displayName, modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { editingSlot = null }) { Text("Close") }
      },
    )
  }

  val cropUri = pendingQuickAccessCropUri
  if (cropUri != null) {
    ImageCropDialog(
      title = "Crop Button Image",
      subtitle = "Drag to position • Slider to zoom inside button shape",
      imageUri = cropUri,
      targetShape = previewShape,
      onApply = { offX, offY, zoom ->
        viewModel.saveCroppedFloatingButtonImage(cropUri, offX, offY, zoom)
        pendingQuickAccessCropUri = null
      },
      onCancel = { pendingQuickAccessCropUri = null },
    )
  }
}

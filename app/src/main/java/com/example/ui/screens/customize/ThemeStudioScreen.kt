package com.example.ui.screens.customize

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.ThemeJsonCodec
import com.example.model.ClockStyle
import com.example.model.LiveWallpaperPreset
import com.example.model.ModularTheme
import com.example.model.ThemeModuleType
import com.example.model.WallpaperSource
import com.example.model.toComposeColor
import com.example.ui.components.HomeClockView
import com.example.ui.components.WallpaperCanvas
import com.example.ui.theme.toFontFamily
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.launch

@Composable
fun ThemeStudioScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current

  val defaultTheme = state.themes.firstOrNull()
  var componentMix by remember(state.themes.size) {
    mutableStateOf(
      if (defaultTheme != null) ThemeModuleType.entries.associateWith { defaultTheme }
      else emptyMap()
    )
  }
  var pickingModule by remember { mutableStateOf<ThemeModuleType?>(null) }
  var selectedMixModules by remember { mutableStateOf(ThemeModuleType.entries.toSet()) }
  var selectedCollection by remember { mutableStateOf("All") }
  var pickerCollection by remember { mutableStateOf("All") }
  var showMixerBoard by remember { mutableStateOf(false) }

  var showSaveDialog by remember { mutableStateOf(false) }
  var editingTheme by remember { mutableStateOf<ModularTheme?>(null) }
  var showImportDialog by remember { mutableStateOf(false) }
  var exportedJsonPreview by remember { mutableStateOf<ModularTheme?>(null) }
  var preserveUserSetup by remember { mutableStateOf(true) }
  val initialSettingsSnapshot = remember { state.settings }
  var hasPendingRevert by remember { mutableStateOf(false) }
  var previewW by remember { mutableIntStateOf(300) }
  var previewH by remember { mutableIntStateOf(210) }

  val themeFileLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        runCatching {
          context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        viewModel.importThemeFromDocumentUri(uri)
        showImportDialog = false
      }
    }

  val collections =
    remember(state.themes) {
      listOf("All") + state.themes.map { it.category }.distinct()
    }

  val filteredThemes =
    remember(state.themes, selectedCollection) {
      state.themes.filter { theme ->
        selectedCollection == "All" || theme.category == selectedCollection
      }
    }

  StudioScaffold(
    title = "Themes (${state.themes.size})",
    onBack = onBack,
    scrollable = false,
    actions = {
      IconButton(
        onClick = { showImportDialog = true },
        modifier = Modifier.testTag("theme_upload_btn"),
      ) {
        Icon(Icons.Rounded.FileUpload, contentDescription = "Upload or import theme JSON")
      }
      IconButton(onClick = { showSaveDialog = true }) {
        Icon(Icons.Rounded.Save, contentDescription = "Save current setup as theme")
      }
    },
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().testTag("themes_lazy_list"),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      contentPadding = PaddingValues(bottom = 28.dp),
    ) {
      item(key = "live_theme_stage") {
        val cur = state.settings
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth().testTag("theme_studio_live_preview"),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .height(176.dp)
                  .clip(RoundedCornerShape(18.dp))
                  .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                  .onSizeChanged {
                    previewW = it.width
                    previewH = it.height
                  },
            ) {
              WallpaperCanvas(
                wallpaper = cur.wallpaper,
                clock = cur.clock,
                clockTemporarilyHidden = false,
                pauseAnimations = true,
              ) {
                if (cur.clock.style != ClockStyle.NONE) {
                  HomeClockView(
                    settings = cur.clock.copy(sizeSp = (cur.clock.sizeSp * 0.48f).coerceIn(16f, 38f)),
                    containerWidthPx = previewW,
                    containerHeightPx = previewH,
                  )
                }
              }
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                  Modifier.align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(Color(0x9906080D))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
              ) {
                Surface(shape = CircleShape, color = cur.clock.accentColorArgb.toComposeColor()) {
                  Spacer(Modifier.size(10.dp))
                }
                Text(
                  text = "${cur.uiSurface.displayName} • ${cur.clock.style.displayName} • ${cur.appList.font.displayName}",
                  color = Color.White,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
              }
            }

            LabeledSwitchRow(
              label = "Preserve My Setup (Colors & Surface)",
              description = "Keeps your chosen clock style, fonts, wallpaper, and drawer layout intact when switching themes.",
              checked = preserveUserSetup,
              onCheckedChange = { preserveUserSetup = it },
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              if (hasPendingRevert) {
                OutlinedButton(
                  onClick = {
                    scope.launch {
                      viewModel.settingsRepo.updateUiSurface(initialSettingsSnapshot.uiSurface)
                      viewModel.settingsRepo.updateClock { initialSettingsSnapshot.clock }
                      viewModel.settingsRepo.updateAppList { initialSettingsSnapshot.appList }
                      viewModel.settingsRepo.updateAlphabetNav { initialSettingsSnapshot.alphabetNav }
                      viewModel.settingsRepo.updateFloatingButton { initialSettingsSnapshot.floatingButton }
                      viewModel.settingsRepo.updateMusicPlayer { initialSettingsSnapshot.musicPlayer }
                      hasPendingRevert = false
                      viewModel.showStatus("Reverted theme changes")
                    }
                  },
                  modifier = Modifier.weight(1f),
                ) {
                  Text("Cancel / Revert")
                }
              }
              OutlinedButton(
                onClick = {
                  scope.launch {
                    viewModel.settingsRepo.resetVisualSettings()
                    hasPendingRevert = false
                    viewModel.showStatus("Visual settings reset to defaults")
                  }
                },
                modifier = Modifier.weight(1f),
              ) {
                Text("Reset Defaults")
              }
            }
          }
        }
      }

      item(key = "mixer_banner") {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              FilledTonalButton(
                onClick = { themeFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                shape = CircleShape,
                modifier = Modifier.weight(1f).testTag("upload_theme_file_btn"),
              ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Upload .json", fontSize = 12.sp)
              }
              OutlinedButton(
                onClick = { showImportDialog = true },
                shape = CircleShape,
                modifier = Modifier.weight(1f).testTag("import_theme_url_btn"),
              ) {
                Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Paste / URL", fontSize = 12.sp)
              }
            }

            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { showMixerBoard = !showMixerBoard }
                  .padding(vertical = 2.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Component Mixer Studio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                  "Mix wallpaper, clock, widget deck, 100+ fonts & icons from different themes",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Icon(
                imageVector = if (showMixerBoard) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = "Toggle component mixer",
              )
            }

            if (showMixerBoard) {
              ThemeModuleType.entries.forEachIndexed { idx, module ->
                val assigned = componentMix[module] ?: defaultTheme
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .clickable { pickingModule = module }
                      .padding(vertical = 8.dp, horizontal = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(module.displayName, fontWeight = FontWeight.Medium)
                  Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                      if (assigned != null) {
                        SwatchDot(assigned.accentColorArgb.toComposeColor())
                        Text(assigned.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                      } else {
                        Text("Select", fontSize = 12.sp)
                      }
                      Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                  }
                }
                if (idx < ThemeModuleType.entries.lastIndex) {
                  HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
              }

              Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                FilledTonalButton(
                  onClick = {
                    if (state.themes.isNotEmpty()) {
                      componentMix = ThemeModuleType.entries.associateWith { state.themes.random() }
                    }
                  },
                  modifier = Modifier.weight(1f),
                  shape = CircleShape,
                ) {
                  Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Random Mix")
                }
                Button(
                  onClick = {
                    scope.launch {
                      viewModel.settingsRepo.applyComponentMix(componentMix)
                      viewModel.showStatus("Applied custom multi-theme mix")
                    }
                  },
                  modifier = Modifier.weight(1f),
                  shape = CircleShape,
                ) {
                  Text("Apply Mix")
                }
              }
            }
          }
        }
      }

      item(key = "filter_controls") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(collections, key = { it }) { col ->
              FilterChip(
                selected = selectedCollection == col,
                onClick = { selectedCollection = col },
                label = { Text(col) },
                shape = CircleShape,
              )
            }
          }

          LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(ThemeModuleType.entries, key = { it.name }) { module ->
              val active = module in selectedMixModules
              FilterChip(
                selected = active,
                onClick = {
                  selectedMixModules =
                    if (active && selectedMixModules.size > 1) selectedMixModules - module
                    else selectedMixModules + module
                },
                label = { Text(module.displayName, fontSize = 11.sp) },
                shape = CircleShape,
              )
            }
          }
        }
      }

      items(filteredThemes, key = { it.id }) { theme ->
        val isActive = state.settings.activeThemeId == theme.id
        ThemePreviewRowCard(
          theme = theme,
          isActive = isActive,
          partialModeCount = if (selectedMixModules.size == ThemeModuleType.entries.size) null else selectedMixModules.size,
          onApply = {
            scope.launch {
              if (preserveUserSetup && selectedMixModules.size == ThemeModuleType.entries.size) {
                viewModel.settingsRepo.applyThemePaletteAndSurface(theme)
                viewModel.showStatus("Applied ${theme.name} palette & surface (setup preserved)")
              } else {
                viewModel.settingsRepo.applyTheme(theme, selectedMixModules)
                viewModel.showStatus("Applied ${theme.name} (${selectedMixModules.size} module(s))")
              }
              hasPendingRevert = true
            }
          },
          onDuplicate = {
            scope.launch {
              viewModel.settingsRepo.duplicateTheme(theme)
              viewModel.showStatus("Duplicated ${theme.name}")
            }
          },
          onExport = { exportedJsonPreview = theme },
          onEdit = { editingTheme = theme },
          onDelete = { scope.launch { viewModel.settingsRepo.deleteCustomTheme(theme.id) } },
        )
      }
    }
  }

  pickingModule?.let { module ->
    val pickList =
      remember(state.themes, pickerCollection) {
        if (pickerCollection == "All") state.themes
        else state.themes.filter { it.category == pickerCollection }
      }
    AlertDialog(
      onDismissRequest = { pickingModule = null },
      title = { Text("Pick Source for ${module.displayName}") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(collections, key = { it }) { col ->
              FilterChip(
                selected = pickerCollection == col,
                onClick = { pickerCollection = col },
                label = { Text(col, fontSize = 11.sp) },
                shape = CircleShape,
              )
            }
          }
          LazyColumn(modifier = Modifier.height(300.dp)) {
            items(pickList, key = { it.id }) { theme ->
              TextButton(
                onClick = {
                  componentMix = componentMix.toMutableMap().apply { put(module, theme) }
                  pickingModule = null
                },
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  SwatchDot(theme.accentColorArgb.toComposeColor())
                  Column(modifier = Modifier.weight(1f)) {
                    Text(theme.name, fontWeight = FontWeight.SemiBold)
                    val detail =
                      when (module) {
                        ThemeModuleType.UI_SURFACE -> theme.uiSurface.displayName
                        ThemeModuleType.CLOCK -> theme.clock.style.displayName
                        ThemeModuleType.FONT -> theme.appList.font.displayName
                        ThemeModuleType.ICONS -> theme.appList.iconStyle.displayName
                        ThemeModuleType.ALPHABET -> theme.alphabetNav.layout.displayName
                        ThemeModuleType.WALLPAPER_EFFECTS -> theme.wallpaper.source.displayName
                        ThemeModuleType.FLOATING_BUTTON -> theme.floatingButton.shape.displayName
                        ThemeModuleType.MUSIC_PLAYER -> theme.musicPlayer.shape.displayName
                        ThemeModuleType.WIDGET_GRID -> "${theme.widgetDashboard.columns} Col • ${theme.widgetDashboard.cardCornerRadiusDp.toInt()}dp"
                      }
                    Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
              }
            }
          }
        }
      },
      confirmButton = { TextButton(onClick = { pickingModule = null }) { Text("Close") } },
    )
  }

  if (showSaveDialog || editingTheme != null) {
    val target = editingTheme
    var name by remember(target?.id) { mutableStateOf(target?.name ?: "My Custom Theme") }
    var desc by remember(target?.id) { mutableStateOf(target?.description ?: "Personal modular mix") }
    AlertDialog(
      onDismissRequest = { showSaveDialog = false; editingTheme = null },
      title = { Text(if (target == null) "Save Custom Theme" else "Edit Theme Details") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Theme Name") }, singleLine = true)
          OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            scope.launch {
              viewModel.settingsRepo.saveCurrentAsCustomTheme(name, desc, target?.id, state.settings)
              showSaveDialog = false
              editingTheme = null
              viewModel.showStatus("Saved theme $name")
            }
          }
        ) { Text("Save") }
      },
      dismissButton = {
        TextButton(onClick = { showSaveDialog = false; editingTheme = null }) { Text("Cancel") }
      },
    )
  }

  if (showImportDialog) {
    var jsonInput by remember { mutableStateOf("") }
    var urlInput by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showImportDialog = false },
      title = { Text("Upload or Import Theme") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          FilledTonalButton(
            onClick = { themeFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Choose Theme .json File")
          }
          OutlinedTextField(
            value = urlInput,
            onValueChange = { urlInput = it },
            label = { Text("Or fetch HTTPS Theme JSON URL") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          if (urlInput.isNotBlank()) {
            Button(
              onClick = {
                viewModel.importThemeFromUrl(urlInput)
                showImportDialog = false
              },
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text("Download & Apply URL")
            }
          }
          OutlinedTextField(
            value = jsonInput,
            onValueChange = { jsonInput = it },
            label = { Text("Or paste LAWNCHER theme JSON") },
            minLines = 4,
            maxLines = 7,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            scope.launch {
              val imported = viewModel.settingsRepo.importThemeJson(jsonInput)
              if (imported != null) {
                viewModel.settingsRepo.applyTheme(imported)
                showImportDialog = false
                viewModel.showStatus("Imported & applied ${imported.name}")
              } else {
                viewModel.showStatus("Invalid theme JSON format.")
              }
            }
          }
        ) { Text("Import JSON") }
      },
      dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("Cancel") } },
    )
  }

  exportedJsonPreview?.let { theme ->
    val json = remember(theme.id) { ThemeJsonCodec.encode(theme) }
    AlertDialog(
      onDismissRequest = { exportedJsonPreview = null },
      title = { Text("Export ${theme.name}") },
      text = {
        Text(text = json.take(650) + if (json.length > 650) "\n..." else "", style = MaterialTheme.typography.bodySmall)
      },
      confirmButton = {
        TextButton(
          onClick = {
            clipboard.setText(AnnotatedString(json))
            exportedJsonPreview = null
            viewModel.showStatus("Theme JSON copied to clipboard")
          }
        ) { Text("Copy JSON") }
      },
      dismissButton = { TextButton(onClick = { exportedJsonPreview = null }) { Text("Close") } },
    )
  }
}

@Composable
private fun ThemePreviewRowCard(
  theme: ModularTheme,
  isActive: Boolean,
  partialModeCount: Int?,
  onApply: () -> Unit,
  onDuplicate: () -> Unit,
  onExport: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val accent = theme.accentColorArgb.toComposeColor()
  val livePreset =
    remember(theme.wallpaper.livePresetId, theme.wallpaper.source) {
      if (theme.wallpaper.source == WallpaperSource.LIVE_CANVAS) {
        LiveWallpaperPreset.entries.firstOrNull { it.id == theme.wallpaper.livePresetId }
      } else null
    }
  val previewBgTop = livePreset?.primaryArgb?.toComposeColor() ?: theme.appList.backgroundColorArgb.toComposeColor()
  val previewBgBot = livePreset?.secondaryArgb?.toComposeColor() ?: accent.copy(alpha = 0.35f)
  val clockColor = theme.clock.colorArgb.toComposeColor()

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = if (isActive) 4.dp else 1.dp,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .clickable(onClick = onApply),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Multi-component Designer Miniature Preview Card (Clock + Bento Grid + App Strip + Bottom-Right +)
      val tileRadius = (theme.widgetDashboard.cardCornerRadiusDp * 0.35f).coerceIn(2f, 10f).dp
      val fabColor = theme.floatingButton.colorArgb.toComposeColor()
      val labelColor = theme.appList.textColorArgb.toComposeColor()
      Box(
        modifier =
          Modifier.size(width = 86.dp, height = 118.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(previewBgTop, previewBgBot)))
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(18.dp)),
      ) {
        // Mini Hero Clock
        Text(
          text = "10:24",
          fontFamily = theme.clock.font.toFontFamily(),
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = clockColor,
          modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 8.dp),
        )

        // Mini Bento 2-Col Widget Tiles preview
        Row(
          horizontalArrangement = Arrangement.spacedBy(3.dp),
          modifier =
            Modifier.align(Alignment.CenterStart)
              .padding(start = 8.dp, end = 12.dp, top = 4.dp),
        ) {
          Box(
            modifier =
              Modifier.weight(1f)
                .height(22.dp)
                .clip(RoundedCornerShape(tileRadius))
                .background(Color.Black.copy(alpha = theme.widgetDashboard.cardAlpha.coerceIn(0.25f, 0.85f) * 0.65f))
                .then(
                  if (theme.widgetDashboard.showCardBorders) {
                    Modifier.border(0.75.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(tileRadius))
                  } else Modifier
                ),
          )
          Box(
            modifier =
              Modifier.weight(1f)
                .height(22.dp)
                .clip(RoundedCornerShape(tileRadius))
                .background(accent.copy(alpha = 0.22f))
                .then(
                  if (theme.widgetDashboard.showCardBorders) {
                    Modifier.border(0.75.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(tileRadius))
                  } else Modifier
                ),
          )
        }

        // Mini App List Rows Preview
        Column(
          verticalArrangement = Arrangement.spacedBy(3.5.dp),
          modifier = Modifier.align(Alignment.BottomStart).padding(start = 8.dp, bottom = 9.dp),
        ) {
          listOf(34.dp, 26.dp, 30.dp).forEachIndexed { idx, lineWidth ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(5.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (idx == 2) accent.copy(alpha = 0.85f) else labelColor.copy(alpha = 0.72f))
              )
              Box(
                modifier =
                  Modifier.height(2.8.dp)
                    .width(lineWidth)
                    .clip(CircleShape)
                    .background(labelColor.copy(alpha = if (idx == 2) 0.78f else 0.56f))
              )
            }
          }
        }

        // Mini A-Z Strip edge
        Box(
          modifier =
            Modifier.align(Alignment.CenterEnd)
              .padding(end = 5.dp)
              .width(2.5.dp)
              .height(46.dp)
              .clip(CircleShape)
              .background(theme.alphabetNav.activeColorArgb.toComposeColor().copy(alpha = 0.85f))
        )

        // Mini Bottom-Right Floating +
        Box(
          modifier =
            Modifier.align(Alignment.BottomEnd)
              .padding(6.dp)
              .size(13.dp)
              .clip(CircleShape)
              .background(fabColor),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "+",
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = theme.floatingButton.iconColorArgb.toComposeColor(),
          )
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = theme.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          if (isActive) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
              Text(
                text = "Active",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
        }

        Text(
          text = theme.description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Text(
          text = "${theme.category} • ${theme.uiSurface.displayName} • ${theme.clock.font.displayName}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          FilledTonalButton(
            onClick = onApply,
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            modifier = Modifier.height(32.dp),
          ) {
            Text(
              text = if (partialModeCount == null) "Apply" else "Apply ($partialModeCount)",
              fontSize = 12.sp,
            )
          }
          IconButton(onClick = onDuplicate, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate theme", modifier = Modifier.size(16.dp))
          }
          IconButton(onClick = onExport, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Rounded.Share, contentDescription = "Export theme JSON", modifier = Modifier.size(16.dp))
          }
          if (!theme.isBuiltIn) {
            IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
              Icon(Icons.Rounded.Edit, contentDescription = "Edit custom theme", modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
              Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete custom theme", modifier = Modifier.size(16.dp))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SwatchDot(color: Color) {
  Box(
    modifier =
      Modifier.size(16.dp)
        .clip(CircleShape)
        .background(color)
        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
  )
}

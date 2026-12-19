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
import androidx.compose.foundation.shape.CutCornerShape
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
import com.example.model.LauncherUiSurface
import com.example.model.ModularTheme
import com.example.ui.components.HomeClockView
import com.example.ui.components.HomeSurfaceStage
import com.example.ui.components.WallpaperCanvas
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.launch

@Composable
fun UiSurfacesStudioScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  val scope = rememberCoroutineScope()
  val currentSurface = state.settings.uiSurface
  var previewSurface by remember(currentSurface) { mutableStateOf(currentSurface) }
  var previewW by remember { mutableIntStateOf(300) }
  var previewH by remember { mutableIntStateOf(250) }

  val categories = remember {
    listOf("All") + LauncherUiSurface.entries.map { it.category }.distinct()
  }
  var selectedCategory by remember { mutableStateOf("All") }
  var showImportDialog by remember { mutableStateOf(false) }

  val filtered = remember(selectedCategory) {
    LauncherUiSurface.entries.filter { selectedCategory == "All" || it.category == selectedCategory }
  }

  val fileLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        runCatching {
          context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        viewModel.importThemeFromDocumentUri(uri)
        showImportDialog = false
      }
    }

  StudioScaffold(
    title = "15 Ready-Made UIs",
    onBack = onBack,
    scrollable = false,
    actions = {
      IconButton(
        onClick = { showImportDialog = true },
        modifier = Modifier.testTag("ui_surface_import_btn"),
      ) {
        Icon(Icons.Rounded.FileUpload, contentDescription = "Upload UI layout JSON")
      }
      IconButton(
        onClick = {
          val snapshot =
            ModularTheme(
              id = "surface_${previewSurface.name.lowercase()}",
              name = previewSurface.displayName,
              description = previewSurface.tagline,
              uiSurface = previewSurface,
              clock = state.settings.clock,
              appList = state.settings.appList,
              widgetDashboard = state.settings.widgetDashboard,
              alphabetNav = state.settings.alphabetNav,
              wallpaper = state.settings.wallpaper,
              floatingButton = state.settings.floatingButton,
              musicPlayer = state.settings.musicPlayer,
            )
          clipboard.setText(AnnotatedString(ThemeJsonCodec.encode(snapshot)))
          viewModel.showStatus("Copied ${previewSurface.displayName} JSON to clipboard")
        },
      ) {
        Icon(Icons.Rounded.Share, contentDescription = "Share active UI JSON")
      }
    },
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().testTag("ui_surfaces_grid"),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      contentPadding = PaddingValues(bottom = 28.dp),
    ) {
      item(key = "live_surface_preview") {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth().testTag("ui_surface_live_preview"),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .height(250.dp)
                  .clip(RoundedCornerShape(18.dp))
                  .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                  .onSizeChanged {
                    previewW = it.width
                    previewH = it.height
                  },
            ) {
              WallpaperCanvas(
                wallpaper = state.settings.wallpaper,
                clock = state.settings.clock,
                clockTemporarilyHidden = false,
                pauseAnimations = true,
              ) {
                HomeClockView(
                  settings = state.settings.clock.copy(sizeSp = (state.settings.clock.sizeSp * 0.45f).coerceIn(14f, 32f)),
                  containerWidthPx = previewW,
                  containerHeightPx = previewH,
                )
              }
              HomeSurfaceStage(
                surface = previewSurface,
                settings = state.settings.copy(uiSurface = previewSurface),
                apps = state.visibleApps.take(8),
                playback = state.playbackState,
                onGetCachedIcon = { appItem -> viewModel.getCachedAppIcon(appItem) },
                onLaunchApp = {},
                onOpenAppList = {},
                onOpenLeftWidgets = {},
                onOpenCustomize = {},
                onOpenUiSwitcher = {},
              )
              Surface(
                shape = CircleShape,
                color = Color(0xCC06080D),
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
              ) {
                Text(
                  text =
                    if (previewSurface == currentSurface) "Active • ${previewSurface.displayName}"
                    else "Previewing • ${previewSurface.displayName}",
                  color = Color.White,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              Button(
                enabled = previewSurface != currentSurface,
                onClick = { viewModel.setUiSurface(previewSurface) },
                modifier = Modifier.weight(1f).testTag("ui_surface_apply_btn"),
              ) {
                Text("Apply")
              }
              OutlinedButton(
                enabled = previewSurface != currentSurface,
                onClick = { previewSurface = currentSurface },
                modifier = Modifier.weight(1f).testTag("ui_surface_cancel_btn"),
              ) {
                Text("Cancel")
              }
              OutlinedButton(
                onClick = {
                  previewSurface = LauncherUiSurface.WALLPAPER_MINIMAL
                  viewModel.setUiSurface(LauncherUiSurface.WALLPAPER_MINIMAL)
                },
                modifier = Modifier.weight(1f).testTag("ui_surface_reset_btn"),
              ) {
                Text("Reset")
              }
            }
          }
        }
      }

      item(key = "surface_intro") {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Instant Frontend Layouts",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Tap any surface below to preview how your wallpaper, clock, and launcher controls look before applying—keeping your existing clock, fonts, and widgets intact.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FilledTonalButton(
                onClick = { fileLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                shape = CircleShape,
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Upload UI", fontSize = 12.sp)
              }
              OutlinedButton(
                onClick = { showImportDialog = true },
                shape = CircleShape,
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Download URL", fontSize = 12.sp)
              }
            }
          }
        }
      }

      item(key = "surface_categories") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(categories, key = { it }) { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(cat) },
              shape = CircleShape,
            )
          }
        }
      }

      val pairs = filtered.chunked(2)
      items(pairs, key = { pair -> "row_${pair.first().name}" }) { pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          pair.forEach { preset ->
            UiSurfaceGridCard(
              preset = preset,
              isSelected = previewSurface == preset,
              onSelect = { previewSurface = preset },
              modifier = Modifier.weight(1f),
            )
          }
          if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
      }
    }
  }

  if (showImportDialog) {
    var urlInput by remember { mutableStateOf("") }
    var jsonInput by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showImportDialog = false },
      title = { Text("Download or Paste UI Layout") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = urlInput,
            onValueChange = { urlInput = it },
            label = { Text("HTTPS UI/Theme JSON URL") },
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
            ) { Text("Download & Apply URL") }
          }
          OutlinedTextField(
            value = jsonInput,
            onValueChange = { jsonInput = it },
            label = { Text("Or paste JSON") },
            minLines = 3,
            maxLines = 6,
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
                viewModel.showStatus("Applied ${imported.name}")
              } else {
                viewModel.showStatus("Invalid JSON format.")
              }
            }
          }
        ) { Text("Apply JSON") }
      },
      dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("Cancel") } },
    )
  }
}

@Composable
private fun UiSurfaceGridCard(
  preset: LauncherUiSurface,
  isSelected: Boolean,
  onSelect: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette =
    when (preset) {
      LauncherUiSurface.PS5_CONSOLE_HUB -> Triple(Color(0xFF0A1428), Color(0xFF38BDF8), Color.White)
      LauncherUiSurface.XBOX_DYNAMIC_BLADES -> Triple(Color(0xFF0D1B10), Color(0xFF22C55E), Color.White)
      LauncherUiSurface.GAMING_STEAM_DECK -> Triple(Color(0xFF101522), Color(0xFF60A5FA), Color.White)
      LauncherUiSurface.MONOLITH_NOIR -> Triple(Color(0xFF040406), Color.White, Color.White)
      LauncherUiSurface.DAYLIGHT_SWISS_LIGHT -> Triple(Color(0xFFF4F4F0), Color(0xFFDC2626), Color(0xFF111214))
      LauncherUiSurface.NOTHING_GLYPH_OS -> Triple(Color(0xFF09090B), Color(0xFFEF4444), Color.White)
      LauncherUiSurface.APPLE_GLASS_BENTO -> Triple(Color(0xFF1E293B), Color(0xFF7DD3FC), Color.White)
      LauncherUiSurface.JAPANDI_EDITORIAL -> Triple(Color(0xFFF3EFE6), Color(0xFFB45309), Color(0xFF292524))
      LauncherUiSurface.RETRO_CRT_TERMINAL -> Triple(Color(0xFF021107), Color(0xFF4ADE80), Color(0xFF4ADE80))
      LauncherUiSurface.MAC_STAGE_DOCK -> Triple(Color(0xFF0F172A), Color(0xFFA78BFA), Color.White)
      LauncherUiSurface.CYBER_HUD_DECK -> Triple(Color(0xFF070F1C), Color(0xFF22D3EE), Color(0xFFFF2A85))
      LauncherUiSurface.METRO_LIVE_TILES -> Triple(Color(0xFF005A9E), Color(0xFFD83B01), Color.White)
      LauncherUiSurface.EINK_PAPER_READER -> Triple(Color(0xFFF8F7F2), Color(0xFF111111), Color(0xFF111111))
      LauncherUiSurface.CINEMA_POSTER_STAGE -> Triple(Color(0xFF0D0814), Color(0xFFF59E0B), Color.White)
      LauncherUiSurface.WALLPAPER_MINIMAL -> Triple(Color(0xFF0A0D14), Color(0xFF93C5FD), Color.White)
    }

  val cardShape =
    if (preset == LauncherUiSurface.CYBER_HUD_DECK) CutCornerShape(14.dp)
    else RoundedCornerShape(20.dp)

  Surface(
    shape = cardShape,
    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = if (isSelected) 4.dp else 1.dp,
    modifier =
      modifier
        .clip(cardShape)
        .border(
          width = if (isSelected) 2.dp else 1.dp,
          color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
          shape = cardShape,
        )
        .clickable(onClick = onSelect)
        .testTag("ui_surface_card_${preset.name}"),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      // Mini Schematic Wireframe Stage
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(74.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(palette.first, palette.first.copy(alpha = 0.85f))))
            .border(1.dp, palette.second.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(8.dp),
      ) {
        Box(
          modifier =
            Modifier.align(Alignment.TopStart)
              .size(width = 34.dp, height = 8.dp)
              .clip(CircleShape)
              .background(palette.second.copy(alpha = 0.9f))
        )
        Row(
          modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          repeat(3) { idx ->
            Box(
              modifier =
                Modifier.weight(if (idx == 0) 1.4f else 1f)
                  .height(if (idx == 0) 24.dp else 18.dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(palette.third.copy(alpha = if (idx == 0) 0.25f else 0.14f))
                  .border(0.75.dp, palette.second.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            )
          }
        }
        if (isSelected) {
          Icon(
            Icons.Rounded.CheckCircle,
            contentDescription = "Active UI",
            tint = palette.second,
            modifier = Modifier.align(Alignment.TopEnd).size(16.dp),
          )
        }
      }

      Text(
        text = preset.displayName,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = preset.tagline,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
        Text(
          text = preset.category,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
      }
    }
  }
}

package com.example.ui.screens.customize

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppFolder
import com.example.model.InstalledApp
import com.example.model.toComposeColor
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun UsageBreakerSettingsScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val cfg = state.settings.usageBreaker
  val onBreak = cfg.globalBreakUntilMillis > System.currentTimeMillis()
  var editingPkg by remember { mutableStateOf<String?>(null) }

  StudioScaffold(title = "Usage Breaker", onBack = onBack) {
    // Live Mindful Pause Gate Preview
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      modifier =
        Modifier.fillMaxWidth()
          .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
          .testTag("usage_breaker_preview"),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Text(
            text = if (cfg.enabled) "Live Intervention Preview" else "Interventions Paused (Preview)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
          )
        }
        Text(
          text = "Take a breath before opening guarded apps: ${cfg.pauseDelaySeconds}s pause • ${cfg.dailyScreenGoalMinutes}m daily goal",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          AssistChip(onClick = {}, label = { Text("Wait ${cfg.pauseDelaySeconds}s") })
          AssistChip(onClick = {}, label = { Text("Stay Focused") })
        }
      }
    }

    StudioCard(
      title = "Digital Wellbeing & Mindful Friction",
      subtitle = "Track daily launcher pauses and enforce gentle breathing countdowns before opening distracting apps—with zero invasive system permissions.",
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "On-Device Mindful Shield Active",
          color = MaterialTheme.colorScheme.secondary,
          fontWeight = FontWeight.Medium,
          modifier = Modifier.weight(1f),
        )
        Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
          Text(
            text = "Private • Local",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      LabeledSwitchRow(
        label = "Enable Usage Breaker Interventions",
        checked = cfg.enabled,
        onCheckedChange = { v ->
          scope.launch { viewModel.settingsRepo.updateUsageBreaker { it.copy(enabled = v) } }
        },
      )

      LabeledSliderRow(
        label = "Mindful Pause Countdown",
        value = cfg.pauseDelaySeconds.toFloat(),
        valueRange = 2f..20f,
        valueDisplay = "${cfg.pauseDelaySeconds}s",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateUsageBreaker { it.copy(pauseDelaySeconds = v.roundToInt()) } }
        },
      )

      LabeledSliderRow(
        label = "Daily Screen Goal",
        value = cfg.dailyScreenGoalMinutes.toFloat(),
        valueRange = 30f..360f,
        valueDisplay = "${cfg.dailyScreenGoalMinutes}m",
        onValueChange = { v ->
          scope.launch { viewModel.settingsRepo.updateUsageBreaker { it.copy(dailyScreenGoalMinutes = v.roundToInt()) } }
        },
      )

      Button(
        onClick = { if (onBreak) viewModel.clearGlobalUsageBreak() else viewModel.startGlobalUsageBreak(15) },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.Rounded.Shield, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(if (onBreak) "End 15-Minute Mindful Break" else "Start 15-Minute Mindful Break")
      }
    }

    StudioCard(title = "Apps & Daily Limits", subtitle = "Tap any app to configure a mindful launch pause or daily time limit.") {
      val appsByPkg = remember(state.allApps) { state.allApps.associateBy { it.packageName } }
      state.usageSummaries.take(35).forEach { summary ->
        val appItem = appsByPkg[summary.packageName]
        val displayName = appItem?.displayName ?: summary.packageName.substringAfterLast('.')
        val rule = summary.rule
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { editingPkg = summary.packageName }
              .padding(vertical = 8.dp, horizontal = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(displayName, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
              text =
                if (rule != null) "Limit: ${rule.dailyLimitMinutes}m • Pause: ${if (rule.mindfulPauseEnabled) "On" else "Off"}"
                else "No limit set",
              style = MaterialTheme.typography.bodySmall,
              color = if (rule != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(
            text = "${summary.minutesUsedToday}m today",
            style = MaterialTheme.typography.labelLarge,
          )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
      }
    }
  }

  editingPkg?.let { pkg ->
    val existing = state.usageSummaries.firstOrNull { it.packageName == pkg }?.rule
    var limitMin by remember(pkg) { mutableFloatStateOf((existing?.dailyLimitMinutes ?: 30).toFloat()) }
    var pauseOn by remember(pkg) { mutableStateOf(existing?.mindfulPauseEnabled ?: true) }
    AlertDialog(
      onDismissRequest = { editingPkg = null },
      title = { Text("Guard App") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          LabeledSliderRow(
            label = "Daily Limit",
            value = limitMin,
            valueRange = 5f..180f,
            valueDisplay = "${limitMin.roundToInt()} min",
            onValueChange = { limitMin = it },
          )
          LabeledSwitchRow(
            label = "Mindful Countdown Before Opening",
            checked = pauseOn,
            onCheckedChange = { pauseOn = it },
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.setUsageRule(pkg, limitMin.roundToInt(), pauseOn)
            editingPkg = null
          }
        ) { Text("Save Rule") }
      },
      dismissButton = {
        Row {
          if (existing != null) {
            TextButton(onClick = { viewModel.removeUsageRule(pkg); editingPkg = null }) { Text("Remove") }
          }
          TextButton(onClick = { editingPkg = null }) { Text("Cancel") }
        }
      },
    )
  }
}

@Composable
fun AppFoldersSettingsScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
) {
  var showCreateDialog by remember { mutableStateOf(false) }
  var editingAppsForFolder by remember { mutableStateOf<AppFolder?>(null) }
  val appsByPkg = remember(state.allApps) { state.allApps.associateBy { it.packageName } }

  StudioScaffold(
    title = "App Folders Studio",
    onBack = onBack,
    actions = {
      IconButton(onClick = { showCreateDialog = true }) {
        Icon(Icons.Rounded.CreateNewFolder, contentDescription = "Create folder")
      }
    },
  ) {
    StudioCard(
      title = "Widget Grouper & Folder Clusters",
      subtitle = "Group apps and preview every cluster card live before showing it in the Widget Closet or pinning an independent widget to the Main Screen.",
    ) {
      Button(onClick = { showCreateDialog = true }, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Rounded.Add, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Create New App Folder")
      }
    }

    if (state.folders.isEmpty()) {
      StudioCard(
        title = "No Folders Created Yet",
        subtitle = "Create a folder above to group your favorite apps and preview your cluster card live.",
      ) {}
    }

    state.folders.forEach { folder ->
      StudioCard(
        title = folder.name,
        subtitle = "${folder.packages.size} apps • ${folder.columns} columns • ${folder.cardHeightDp.roundToInt()}dp height",
      ) {
        // Live WYSIWYG Folder Grouper Preview matching LeftFoldersDrawer & Home Folder Widget rendering
        FolderGrouperLivePreview(
          folder = folder,
          appsByPkg = appsByPkg,
          viewModel = viewModel,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          FilledTonalButton(onClick = { editingAppsForFolder = folder }, modifier = Modifier.weight(1f)) {
            Text("Edit Apps", fontSize = 12.sp)
          }
          OutlinedButton(onClick = { viewModel.pinFolderAsHomeWidget(folder) }, modifier = Modifier.weight(1f)) {
            Text("Pin to Home", fontSize = 12.sp)
          }
          OutlinedButton(
            onClick = {
              viewModel.updateFolder(
                folder.copy(
                  columns = 4,
                  iconSizeDp = 36f,
                  cardWidthFraction = 1f,
                  cardHeightDp = 178f,
                  cornerRadiusDp = 24f,
                  bgAlpha = 0.78f,
                  showLabels = true,
                )
              )
            },
          ) {
            Text("Reset", fontSize = 12.sp)
          }
          IconButton(onClick = { viewModel.deleteFolder(folder.id) }) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete folder")
          }
        }

        LabeledSwitchRow(
          label = "Show in Left Widget Closet",
          description = "Display this folder cluster inside the left-side Widget Closet panel",
          checked = folder.showInCloset,
          onCheckedChange = { v -> viewModel.updateFolder(folder.copy(showInCloset = v)) },
        )

        ChipSelectorRow(
          label = "Grid Columns",
          options = listOf(2, 3, 4),
          selected = folder.columns,
          labelProvider = { "$it Cols" },
          onSelect = { cols -> viewModel.updateFolder(folder.copy(columns = cols)) },
        )
        LabeledSliderRow(
          label = "Card Width",
          value = folder.cardWidthFraction * 100f,
          valueRange = 45f..100f,
          valueDisplay = "${(folder.cardWidthFraction * 100).roundToInt()}%",
          onValueChange = { v -> viewModel.updateFolder(folder.copy(cardWidthFraction = v / 100f)) },
        )
        LabeledSliderRow(
          label = "Card Height",
          value = folder.cardHeightDp,
          valueRange = 110f..340f,
          valueDisplay = "${folder.cardHeightDp.roundToInt()} dp",
          onValueChange = { v -> viewModel.updateFolder(folder.copy(cardHeightDp = v)) },
        )
        LabeledSliderRow(
          label = "Icon Size",
          value = folder.iconSizeDp,
          valueRange = 26f..58f,
          valueDisplay = "${folder.iconSizeDp.roundToInt()} dp",
          onValueChange = { v -> viewModel.updateFolder(folder.copy(iconSizeDp = v)) },
        )
        LabeledSliderRow(
          label = "Corner Radius",
          value = folder.cornerRadiusDp,
          valueRange = 0f..34f,
          valueDisplay = "${folder.cornerRadiusDp.roundToInt()} dp",
          onValueChange = { v -> viewModel.updateFolder(folder.copy(cornerRadiusDp = v)) },
        )
        LabeledSliderRow(
          label = "Card Opacity",
          value = folder.bgAlpha * 100f,
          valueRange = 15f..95f,
          valueDisplay = "${(folder.bgAlpha * 100).roundToInt()}%",
          onValueChange = { v -> viewModel.updateFolder(folder.copy(bgAlpha = v / 100f)) },
        )
        ColorSwatchRow(
          label = "Folder Background Color",
          selectedArgb = folder.bgColorArgb,
          onSelect = { c -> viewModel.updateFolder(folder.copy(bgColorArgb = c)) },
        )
        ColorSwatchRow(
          label = "Folder Accent Color",
          selectedArgb = folder.accentColorArgb,
          onSelect = { c -> viewModel.updateFolder(folder.copy(accentColorArgb = c)) },
        )
        LabeledSwitchRow(
          label = "Show App Names",
          checked = folder.showLabels,
          onCheckedChange = { v -> viewModel.updateFolder(folder.copy(showLabels = v)) },
        )
      }
    }
  }

  if (showCreateDialog) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showCreateDialog = false },
      title = { Text("Create App Folder") },
      text = {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Folder Name (e.g. Games, Work)") }, singleLine = true)
      },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.createFolder(name.ifBlank { "Custom Folder" }, state.visibleApps.take(4).map { it.packageName })
            showCreateDialog = false
          }
        ) { Text("Create") }
      },
      dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } },
    )
  }

  editingAppsForFolder?.let { folder ->
    var selectedPkgs by remember(folder.id) { mutableStateOf(folder.packages.toSet()) }
    AlertDialog(
      onDismissRequest = { editingAppsForFolder = null },
      title = { Text("Apps in ${folder.name}") },
      text = {
        LazyColumn(modifier = Modifier.height(340.dp)) {
          items(state.allApps, key = { it.key }) { appItem ->
            val checked = appItem.packageName in selectedPkgs
            LabeledSwitchRow(
              label = appItem.displayName,
              checked = checked,
              onCheckedChange = { isChecked ->
                selectedPkgs =
                  if (isChecked) selectedPkgs + appItem.packageName
                  else selectedPkgs - appItem.packageName
              },
            )
          }
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.updateFolder(folder.copy(packages = selectedPkgs.toList()))
            editingAppsForFolder = null
          }
        ) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { editingAppsForFolder = null }) { Text("Cancel") } },
    )
  }
}

@Composable
private fun FolderGrouperLivePreview(
  folder: AppFolder,
  appsByPkg: Map<String, InstalledApp>,
  viewModel: LauncherViewModel,
) {
  val bg = folder.bgColorArgb.toComposeColor().copy(alpha = folder.bgAlpha.coerceIn(0.15f, 0.96f))
  val accent = folder.accentColorArgb.toComposeColor()
  val shape = RoundedCornerShape(folder.cornerRadiusDp.coerceIn(0f, 36f).dp)
  val folderApps =
    remember(folder.packages, appsByPkg) {
      folder.packages.mapNotNull { appsByPkg[it] }.take(folder.columns.coerceIn(2, 4) * 2)
    }

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .background(
          Brush.linearGradient(
            listOf(Color(0xFF0A101D), Color(0xFF141C2B)),
          )
        )
        .padding(12.dp)
        .testTag("folder_grouper_preview_${folder.id}"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth(folder.cardWidthFraction.coerceIn(0.45f, 1f))
          .heightIn(min = 104.dp, max = folder.cardHeightDp.coerceIn(110f, 240f).dp)
          .clip(shape)
          .background(bg)
          .border(1.dp, accent.copy(alpha = 0.48f), shape)
          .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = folder.name,
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            buildString {
              append(if (folder.showInCloset) "Closet" else "Hidden in Closet")
              append(" • ${folder.packages.size} apps")
            },
          color = accent,
          fontSize = 10.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }

      if (folderApps.isEmpty()) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        ) {
          repeat(folder.columns.coerceIn(2, 4)) { idx ->
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.weight(1f),
            ) {
              Box(
                modifier =
                  Modifier.size((folder.iconSizeDp * 0.8f).coerceIn(22f, 44f).dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Apps, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
              }
              if (folder.showLabels) {
                Spacer(Modifier.height(3.dp))
                Text("App ${idx + 1}", color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp, maxLines = 1)
              }
            }
          }
        }
      } else {
        val rows = folderApps.chunked(folder.columns.coerceIn(2, 4))
        rows.forEach { rowApps ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowApps.forEach { appItem ->
              val iconBmp = remember(appItem.key) { viewModel.getCachedAppIcon(appItem) }
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f),
              ) {
                val iconSz = (folder.iconSizeDp * 0.8f).coerceIn(22f, 44f).dp
                if (iconBmp != null) {
                  Image(
                    bitmap = iconBmp,
                    contentDescription = appItem.displayName,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.size(iconSz).clip(RoundedCornerShape(10.dp)),
                  )
                } else {
                  Box(
                    modifier = Modifier.size(iconSz).clip(CircleShape).background(accent.copy(alpha = 0.28f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(appItem.indexLetter, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                  }
                }
                if (folder.showLabels) {
                  Spacer(Modifier.height(3.dp))
                  Text(
                    text = appItem.displayName,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
            repeat((folder.columns.coerceIn(2, 4) - rowApps.size).coerceAtLeast(0)) {
              Spacer(Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}


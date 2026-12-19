package com.example.ui.screens.customize

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.*
import com.example.ui.components.HomeClockView
import com.example.ui.components.WallpaperCanvas
import com.example.ui.theme.toFontFamily
import com.example.util.LauncherLinks
import com.example.viewmodel.CustomizeSectionId
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.launch

private enum class StudioCategory(val label: String) {
  ALL("All"),
  LOOK_AND_FEEL("Look & Feel"),
  NAVIGATION("Navigation"),
  WIDGETS_FOLDERS("Widgets & Folders"),
  WELLBEING("Wellbeing & Audio"),
}

private data class DashboardItemSpec(
  val sectionId: CustomizeSectionId,
  val category: StudioCategory,
  val title: String,
  val subtitle: String,
  val badge: String,
  val icon: ImageVector,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizeDashboardScreen(
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onBack: () -> Unit,
  onSelectSection: (CustomizeSectionId) -> Unit,
) {
  BackHandler(onBack = onBack)

  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val s = state.settings
  val activeThemeName = state.themes.firstOrNull { it.id == s.activeThemeId }?.name ?: "Custom Mix"
  var selectedCategory by remember { mutableStateOf(StudioCategory.ALL) }

  val itemsList =
    remember(s, state.themes.size, state.folders.size, state.homeWidgets.size, state.closetWidgets.size, state.allApps.size, state.hiddenApps.size, state.hasNotificationAccess) {
      listOf(
        DashboardItemSpec(
          sectionId = CustomizeSectionId.UI_SURFACES,
          category = StudioCategory.LOOK_AND_FEEL,
          title = "UI Surfaces (${LauncherUiSurface.entries.size})",
          subtitle = "PS5, Xbox, Steam Deck, Monochrome, Swiss Light, Glass Bento, CRT & more",
          badge = s.uiSurface.displayName,
          icon = Icons.Rounded.DashboardCustomize,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.THEME_STUDIO,
          category = StudioCategory.LOOK_AND_FEEL,
          title = "Themes (${state.themes.size})",
          subtitle = "Curated full identities + modular component mixer & JSON upload",
          badge = activeThemeName,
          icon = Icons.Rounded.Palette,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.WALLPAPER_STUDIO,
          category = StudioCategory.LOOK_AND_FEEL,
          title = "Wallpaper & Depth Scenes",
          subtitle = "Live motion canvases, bundled depth scenes, custom photos & ambient effects",
          badge = s.wallpaper.source.displayName,
          icon = Icons.Rounded.Wallpaper,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.CLOCK_STUDIO,
          category = StudioCategory.LOOK_AND_FEEL,
          title = "Clock Studio (${ClockStyle.entries.size - 1} Styles)",
          subtitle = "Swiss splits, HUD telemetry, kinetic chronos, glass tiles & depth layering",
          badge = s.clock.style.displayName,
          icon = Icons.Rounded.Schedule,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.TYPOGRAPHY_STUDIO,
          category = StudioCategory.LOOK_AND_FEEL,
          title = "Typography & Weights",
          subtitle = "Fine-tune fonts, weights, tracking & opacity across ${LauncherFont.entries.size} typefaces",
          badge = "${s.clock.font.displayName} / ${s.appList.font.displayName}",
          icon = Icons.Rounded.TextFields,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.APP_LIST,
          category = StudioCategory.NAVIGATION,
          title = "App Drawer, Grids & Icons",
          subtitle = "List or 2–3 column Bento grids, doodles, cloned or custom photo icons",
          badge = "${if (s.appList.gridColumns > 1) "${s.appList.gridColumns}-Col Grid" else "List"} • ${s.appList.iconStyle.displayName}",
          icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.ALPHABET_NAV,
          category = StudioCategory.NAVIGATION,
          title = "Alphabet Edge Index",
          subtitle = "Straight line, round arc, or soft oval edge A–Z scrubber",
          badge = "${s.alphabetNav.layout.displayName} • ${s.alphabetNav.position.displayName}",
          icon = Icons.Rounded.SortByAlpha,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.FLOATING_BUTTON,
          category = StudioCategory.NAVIGATION,
          title = "Floating (+) Quick Launch",
          subtitle = "Tap, long press, or swipe the + button to launch straight into any app",
          badge = if (s.floatingButton.enabled) "Direct Launch" else "Hidden",
          icon = Icons.Rounded.AddCircleOutline,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.APP_FOLDERS,
          category = StudioCategory.WIDGETS_FOLDERS,
          title = "App Folder Clusters",
          subtitle = "Optional custom app folders inside the horizontal widget deck",
          badge = "${state.folders.size} folders",
          icon = Icons.Rounded.FolderOpen,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.WIDGETS,
          category = StudioCategory.WIDGETS_FOLDERS,
          title = "Widgets & Widget Closet",
          subtitle = "Independent Main Screen widgets & left Widget Closet stack",
          badge = "${state.homeWidgets.size} home • ${state.closetWidgets.size} closet",
          icon = Icons.Rounded.Widgets,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.MUSIC_PLAYER,
          category = StudioCategory.WIDGETS_FOLDERS,
          title = "Floating Music Card",
          subtitle = "Shows automatically on playback or pinned cleanly on Home",
          badge = if (s.musicPlayer.alwaysShowWhenIdle) "Pinned" else "Auto on Play",
          icon = Icons.Rounded.MusicNote,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.USAGE_BREAKER,
          category = StudioCategory.WELLBEING,
          title = "Usage Breaker",
          subtitle = "Screen-time limits, mindful launch pauses & break passes",
          badge = if (s.usageBreaker.enabled) "${s.usageBreaker.pauseDelaySeconds}s pause" else "Paused",
          icon = Icons.Rounded.Shield,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.ZEN_MODE,
          category = StudioCategory.WELLBEING,
          title = "Zen Mode",
          subtitle = "Timed focus sessions & scheduled quiet hours",
          badge = if (s.zenMode.active) "Focus Active" else "${state.allApps.count { it.isZenRestricted }} paused",
          icon = Icons.Rounded.SelfImprovement,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.SECRET_GESTURE,
          category = StudioCategory.WELLBEING,
          title = "Secret Gesture",
          subtitle = "Private symbol or two-finger tap zone for hidden vault",
          badge = if (s.secretGesture.enabled) s.secretGesture.gestureType.displayName else "Off",
          icon = Icons.Rounded.Gesture,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.NOTIFICATIONS,
          category = StudioCategory.WELLBEING,
          title = "Notifications",
          subtitle = "Inline summaries in app list, privacy hides & quick reply",
          badge = if (state.hasNotificationAccess) "Active" else "Setup Needed",
          icon = Icons.Rounded.NotificationsActive,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.APP_LOCK,
          category = StudioCategory.WELLBEING,
          title = "App Lock",
          subtitle = "Biometric & PIN gate for selected apps",
          badge = if (s.appLock.enabled) "${state.allApps.count { it.isLocked }} locked" else "Off",
          icon = Icons.Rounded.Lock,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.HIDDEN_APPS,
          category = StudioCategory.WELLBEING,
          title = "Hidden Apps",
          subtitle = "Restore hidden apps or toggle visibility cleanly",
          badge = "${state.hiddenApps.size} hidden",
          icon = Icons.Rounded.VisibilityOff,
        ),
        DashboardItemSpec(
          sectionId = CustomizeSectionId.GENERAL,
          category = StudioCategory.WELLBEING,
          title = "General & Audio",
          subtitle = "Default Home role, welcome chime, wallpaper tap & reset",
          badge = s.general.welcomeSound.displayName,
          icon = Icons.Rounded.Tune,
        ),
      )
    }

  val groupedSections =
    remember(selectedCategory, itemsList) {
      val filtered =
        if (selectedCategory == StudioCategory.ALL) itemsList
        else itemsList.filter { it.category == selectedCategory }
      StudioCategory.entries
        .filter { it != StudioCategory.ALL }
        .mapNotNull { cat ->
          val groupItems = filtered.filter { it.category == cat }
          if (groupItems.isEmpty()) null else cat to groupItems
        }
    }

  val showcaseThemes = remember(state.themes) { state.themes.take(24) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(
              painter = painterResource(R.drawable.lawncher_logo),
              contentDescription = "LAWNCHER logo",
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(34.dp).clip(CircleShape),
            )
            Column {
              Text(stringResource(R.string.customize_title), fontWeight = FontWeight.SemiBold)
              Text(
                text = "LAWNCHER • $activeThemeName",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("customize_back_btn")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Return to home screen")
          }
        },
        actions = {
          FilledTonalButton(
            onClick = { viewModel.setHomeArrangeMode(true) },
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            modifier = Modifier.padding(end = 8.dp).testTag("customize_arrange_home_btn"),
          ) {
            Icon(Icons.Rounded.OpenWith, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Arrange", fontSize = 12.sp)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
      )
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      val gridColumns = if (maxWidth >= 680.dp) 3 else 2

      LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize().testTag("customize_dashboard_grid"),
      ) {
        item(key = "live_preview_stage") {
          Box(modifier = Modifier.padding(bottom = 12.dp)) {
            LiveMiniLauncherStage(
              state = state,
              onTapClock = { onSelectSection(CustomizeSectionId.CLOCK_STUDIO) },
              onTapFolders = { onSelectSection(CustomizeSectionId.APP_FOLDERS) },
              onTapAppList = { onSelectSection(CustomizeSectionId.APP_LIST) },
              onTapAlphabet = { onSelectSection(CustomizeSectionId.ALPHABET_NAV) },
              onTapButton = { onSelectSection(CustomizeSectionId.FLOATING_BUTTON) },
              onArrangeHome = { viewModel.setHomeArrangeMode(true) },
            )
          }
        }

        item(key = "theme_showcase_strip") {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = "Theme Gallery",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "Tap to preview live, or open all ${state.themes.size}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                  onClick = { viewModel.shuffleModularVibe() },
                  shape = CircleShape,
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                  modifier = Modifier.height(34.dp).testTag("remix_vibe_btn"),
                ) {
                  Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(15.dp))
                  Spacer(Modifier.width(5.dp))
                  Text("Remix", fontSize = 12.sp)
                }
                TextButton(
                  onClick = { onSelectSection(CustomizeSectionId.THEME_STUDIO) },
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  modifier = Modifier.height(34.dp),
                ) {
                  Text("All ${state.themes.size}", fontSize = 12.sp)
                }
              }
            }

            LazyRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              items(showcaseThemes, key = { it.id }) { theme ->
                val isSelected = s.activeThemeId == theme.id
                val accent = theme.accentColorArgb.toComposeColor()
                val bgTone = theme.appList.backgroundColorArgb.toComposeColor()
                Surface(
                  shape = RoundedCornerShape(20.dp),
                  color =
                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainer,
                  tonalElevation = if (isSelected) 4.dp else 1.dp,
                  modifier =
                    Modifier.width(126.dp)
                      .clip(RoundedCornerShape(20.dp))
                      .clickable {
                        scope.launch {
                          viewModel.settingsRepo.applyThemePaletteAndSurface(theme)
                          viewModel.showStatus("Applied ${theme.name} (layout & clock preserved)")
                        }
                      },
                ) {
                  Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Box(
                        modifier =
                          Modifier.size(30.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(bgTone, accent))),
                        contentAlignment = Alignment.Center,
                      ) {
                        Text(
                          text = "10",
                          fontFamily = theme.clock.font.toFontFamily(),
                          fontSize = 11.sp,
                          fontWeight = FontWeight.Bold,
                          color = if (accent.luminance() > 0.55f) Color(0xFF0A0B0E) else Color.White,
                        )
                      }
                      if (isSelected) {
                        Icon(
                          Icons.Rounded.CheckCircle,
                          contentDescription = "Active theme",
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(16.dp),
                        )
                      }
                    }
                    Text(
                      text = theme.name,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = theme.category,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }

            LazyRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(StudioCategory.entries, key = { it.name }) { cat ->
                FilterChip(
                  selected = selectedCategory == cat,
                  onClick = { selectedCategory = cat },
                  label = { Text(cat.label) },
                  shape = CircleShape,
                )
              }
            }
          }
        }

        groupedSections.forEach { (category, groupItems) ->
          item(key = "hdr_${category.name}") {
            Text(
              text = category.label,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 2.dp),
            )
          }

          val rows = groupItems.chunked(gridColumns)
          items(rows, key = { row -> "grid_${category.name}_${row.first().sectionId.name}" }) { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              rowItems.forEach { spec ->
                PixelStudioGridTile(
                  spec = spec,
                  onClick = { onSelectSection(spec.sectionId) },
                  modifier = Modifier.weight(1f),
                )
              }
              repeat((gridColumns - rowItems.size).coerceAtLeast(0)) {
                Spacer(Modifier.weight(1f))
              }
            }
          }
        }

        item(key = "official_links_footer") {
          Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(
                  painter = painterResource(R.drawable.lawncher_logo),
                  contentDescription = null,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.size(36.dp).clip(CircleShape),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text("LAWNCHER Online & Themes", fontWeight = FontWeight.SemiBold)
                  Text(
                    "Open the official website, source repo, or upload custom theme JSON files.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilledTonalButton(
                  onClick = { LauncherLinks.openExternalUrl(context, LauncherLinks.OFFICIAL_WEBSITE_URL) },
                  shape = CircleShape,
                  modifier = Modifier.weight(1f).testTag("open_official_website_btn"),
                ) {
                  Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Official Website", fontSize = 12.sp)
                }
                OutlinedButton(
                  onClick = { LauncherLinks.openExternalUrl(context, LauncherLinks.GITHUB_REPO_URL) },
                  shape = CircleShape,
                  modifier = Modifier.weight(1f).testTag("open_github_repo_btn"),
                ) {
                  Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("GitHub Repo", fontSize = 12.sp)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PixelStudioGridTile(
  spec: DashboardItemSpec,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isFeatured =
    spec.sectionId == CustomizeSectionId.UI_SURFACES || spec.sectionId == CustomizeSectionId.THEME_STUDIO
  Surface(
    shape = RoundedCornerShape(22.dp),
    color =
      if (isFeatured) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
      else MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = if (isFeatured) 3.dp else 1.dp,
    modifier =
      modifier
        .heightIn(min = 148.dp)
        .clip(RoundedCornerShape(22.dp))
        .clickable(onClick = onClick)
        .testTag("dashboard_card_${spec.sectionId.name}"),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(
                if (isFeatured) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.primaryContainer,
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = spec.icon,
            contentDescription = null,
            tint =
              if (isFeatured) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
        Icon(
          imageVector = Icons.Rounded.ArrowOutward,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(16.dp),
        )
      }

      Spacer(Modifier.height(10.dp))

      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = spec.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = spec.subtitle,
          style = MaterialTheme.typography.bodySmall,
          fontSize = 11.sp,
          lineHeight = 14.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(Modifier.height(8.dp))

      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
      ) {
        Text(
          text = spec.badge,
          style = MaterialTheme.typography.labelSmall,
          fontSize = 10.sp,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
      }
    }
  }
}

@Composable
private fun LiveMiniLauncherStage(
  state: LauncherUiState,
  onTapClock: () -> Unit,
  onTapFolders: () -> Unit,
  onTapAppList: () -> Unit,
  onTapAlphabet: () -> Unit,
  onTapButton: () -> Unit,
  onArrangeHome: () -> Unit,
) {
  val s = state.settings
  var stageW by remember { mutableIntStateOf(300) }
  var stageH by remember { mutableIntStateOf(220) }
  var stageTab by remember { mutableIntStateOf(0) } // 0 = Home, 1 = Drawer, 2 = Quick +

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(248.dp)
        .clip(RoundedCornerShape(28.dp))
        .onSizeChanged {
          stageW = it.width
          stageH = it.height
        }
        .testTag("customize_live_preview_stage"),
  ) {
    WallpaperCanvas(
      wallpaper = s.wallpaper,
      clock = s.clock,
      clockTemporarilyHidden = stageTab != 0,
      pauseAnimations = false,
    ) {
      if (stageTab == 0 && s.clock.style != ClockStyle.NONE) {
        HomeClockView(
          settings = s.clock.copy(sizeSp = (s.clock.sizeSp * 0.52f).coerceIn(16f, 42f)),
          containerWidthPx = stageW,
          containerHeightPx = stageH,
        )
      }
    }

    // Stage Mode Toggle Pill Bar at top-right
    Row(
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      modifier =
        Modifier.align(Alignment.TopEnd)
          .padding(10.dp)
          .clip(CircleShape)
          .background(Color(0x99060709))
          .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
      listOf("Home", "Drawer").forEachIndexed { idx, label ->
        Surface(
          shape = CircleShape,
          color = if (stageTab == idx) Color.White else Color.Transparent,
          modifier = Modifier.clip(CircleShape).clickable { stageTab = idx },
        ) {
          Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (stageTab == idx) Color(0xFF060709) else Color.White.copy(alpha = 0.85f),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }
    }

    val textColor = s.appList.textColorArgb.toComposeColor()
    val fontFamily = s.appList.font.toFontFamily()
    Column(
      verticalArrangement = Arrangement.spacedBy(5.dp),
      modifier =
        Modifier.align(Alignment.BottomStart)
          .padding(start = 16.dp, bottom = 54.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(s.appList.backgroundColorArgb.toComposeColor().copy(alpha = if (stageTab == 1) 0.56f else s.appList.backgroundAlpha.coerceIn(0.10f, 0.85f)))
          .clickable(onClick = onTapAppList)
          .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
      val sampleApps = if (stageTab == 1) listOf("Browser", "Camera", "Messages", "Notes") else listOf("Camera", "Messages", "Notes")
      sampleApps.forEach { sample ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (s.appList.iconStyle != AppIconStyle.TEXT_ONLY) {
            Box(
              modifier =
                Modifier.size(11.dp)
                  .clip(if (s.appList.iconStyle == AppIconStyle.MINIMAL_CIRCLE) CircleShape else RoundedCornerShape((s.appList.iconCornerRadiusDp / 4f).dp))
                  .background(textColor.copy(alpha = 0.84f))
            )
          }
          Text(text = sample, fontFamily = fontFamily, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = textColor)
        }
      }
    }

    if (s.alphabetNav.enabled && stageTab != 2) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier =
          Modifier.align(if (s.alphabetNav.position == AlphabetPosition.RIGHT) Alignment.CenterEnd else Alignment.CenterStart)
            .padding(horizontal = 10.dp)
            .clip(CircleShape)
            .background(
              if (s.alphabetNav.backgroundAlpha > 0.01f) {
                s.alphabetNav.backgroundColorArgb.toComposeColor().copy(alpha = s.alphabetNav.backgroundAlpha)
              } else Color.Transparent
            )
            .clickable(onClick = onTapAlphabet)
            .padding(horizontal = 6.dp, vertical = 8.dp),
      ) {
        listOf("A", "D", "M", "S", "Z").forEach { l ->
          Text(
            text = l,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (l == "M") s.alphabetNav.activeColorArgb.toComposeColor() else s.alphabetNav.colorArgb.toComposeColor(),
          )
        }
      }
    }

    if (s.floatingButton.enabled) {
      val btnColor = s.floatingButton.colorArgb.toComposeColor()
      val btnShape =
        when (s.floatingButton.shape) {
          ButtonShape.CIRCLE, ButtonShape.PILL -> CircleShape
          ButtonShape.SQUIRCLE -> RoundedCornerShape(10.dp)
          ButtonShape.DIAMOND -> RoundedCornerShape(6.dp)
        }
      Box(
        modifier =
          Modifier.align(Alignment.BottomEnd)
            .padding(end = 36.dp, bottom = 54.dp)
            .size(32.dp)
            .clip(btnShape)
            .background(btnColor.copy(alpha = s.floatingButton.alpha))
            .clickable(onClick = onTapButton),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Edit Shortcut Button", tint = s.floatingButton.iconColorArgb.toComposeColor(), modifier = Modifier.size(16.dp))
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .fillMaxWidth()
          .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC060709))))
          .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      StageHotspotPill("Clock", onTapClock)
      StageHotspotPill("Folders", onTapFolders)
      StageHotspotPill("Apps", onTapAppList)
      StageHotspotPill("A–Z", onTapAlphabet)
      Spacer(Modifier.weight(1f))
      StageHotspotPill("Arrange", onArrangeHome)
    }
  }
}

@Composable
private fun StageHotspotPill(label: String, onClick: () -> Unit) {
  Surface(
    shape = CircleShape,
    color = Color.White.copy(alpha = 0.18f),
    modifier = Modifier.clip(CircleShape).clickable(onClick = onClick),
  ) {
    Text(
      text = label,
      color = Color.White,
      fontSize = 11.sp,
      fontWeight = FontWeight.Medium,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
    )
  }
}

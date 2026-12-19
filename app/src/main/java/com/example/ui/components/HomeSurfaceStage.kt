package com.example.ui.components

import android.content.Context
import android.os.BatteryManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.toFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeSurfaceStage(
  surface: LauncherUiSurface,
  settings: LauncherSettings,
  apps: List<InstalledApp>,
  playback: MediaPlaybackState,
  onGetCachedIcon: (InstalledApp) -> ImageBitmap?,
  onLaunchApp: (InstalledApp) -> Unit,
  onOpenAppList: () -> Unit,
  onOpenLeftWidgets: () -> Unit,
  onOpenCustomize: () -> Unit,
  onOpenUiSwitcher: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (surface == LauncherUiSurface.WALLPAPER_MINIMAL) return

  val context = LocalContext.current
  val batteryPct =
    remember(context) {
      val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
      bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 1..100 } ?: 86
    }
  val accent = settings.clock.accentColorArgb.toComposeColor()
  val font = settings.appList.font.toFontFamily()
  val quickApps = remember(apps) { apps.take(8) }
  val startPad = if (settings.alphabetNav.enabled && settings.alphabetNav.position == AlphabetPosition.LEFT) 40.dp else 16.dp
  val endPad = if (settings.alphabetNav.enabled && settings.alphabetNav.position == AlphabetPosition.RIGHT) 40.dp else 16.dp

  val screenBackdropTint =
    when (surface) {
      LauncherUiSurface.DAYLIGHT_SWISS_LIGHT -> Color(0xECF4F4F0)
      LauncherUiSurface.EINK_PAPER_READER -> Color(0xF6F6F5F0)
      LauncherUiSurface.JAPANDI_EDITORIAL -> Color(0xDDF3EFE6)
      LauncherUiSurface.MONOLITH_NOIR -> Color(0xCC030406)
      LauncherUiSurface.RETRO_CRT_TERMINAL -> Color(0xBB030C06)
      else -> Color.Transparent
    }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .then(if (screenBackdropTint != Color.Transparent) Modifier.background(screenBackdropTint) else Modifier)
        .systemBarsPadding()
        .padding(start = startPad, end = endPad, top = 8.dp, bottom = 92.dp)
        .testTag("home_surface_stage_${surface.name}"),
  ) {
    when (surface) {
      LauncherUiSurface.PS5_CONSOLE_HUB -> {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          // PS5 Top Console Navigation Pills
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
              SurfacePill(label = "Home", active = true, accent = accent, textColor = Color.White, onClick = onOpenAppList)
              SurfacePill(label = "Widgets", active = false, accent = accent, textColor = Color.White, onClick = onOpenLeftWidgets)
              SurfacePill(label = "Studios", active = false, accent = accent, textColor = Color.White, onClick = onOpenCustomize)
            }
            Surface(shape = CircleShape, color = Color(0x660A0D16), modifier = Modifier.clickable(onClick = onOpenUiSwitcher)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              ) {
                Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                Text("${batteryPct}%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
              }
            }
          }

          // PS5 Center/Bottom Horizontal Game-Style App Tile Carousel + Hero Banner
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              quickApps.forEachIndexed { idx, appItem ->
                val activeTile = idx == 0
                Box(
                  modifier =
                    Modifier.size(if (activeTile) 86.dp else 72.dp)
                      .clip(RoundedCornerShape(20.dp))
                      .background(Brush.linearGradient(listOf(Color(0xCC0D1322), Color(0xCC172136))))
                      .border(
                        width = if (activeTile) 2.dp else 1.dp,
                        color = if (activeTile) accent else Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(20.dp),
                      )
                      .clickable { onLaunchApp(appItem) }
                      .padding(8.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SurfaceAppIcon(appItem = appItem, icon = onGetCachedIcon(appItem), sizeDp = if (activeTile) 40 else 32)
                    Text(
                      text = appItem.displayName,
                      color = Color.White,
                      fontSize = 10.sp,
                      fontFamily = font,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }

            val heroApp = quickApps.firstOrNull()
            Surface(
              shape = RoundedCornerShape(22.dp),
              color = Color(0xB8090D16),
              modifier =
                Modifier.fillMaxWidth()
                  .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                  .clickable { heroApp?.let(onLaunchApp) ?: onOpenAppList() },
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text("READY TO PLAY • PS5 HUB", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                  Text(
                    text = if (playback.isActive && playback.title.isNotBlank()) playback.title else heroApp?.displayName ?: "Open Library",
                    color = Color.White,
                    fontFamily = font,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                  )
                  Text(
                    text = "${apps.size} installed apps • Tap to launch",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                  )
                }
                Box(
                  modifier = Modifier.clip(CircleShape).background(Color.White).padding(horizontal = 16.dp, vertical = 9.dp),
                ) {
                  Text("Play", color = Color(0xFF060709), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
              }
            }
          }
        }
      }

      LauncherUiSurface.XBOX_DYNAMIC_BLADES -> {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF107C10)))
              Text("XBOX GUIDE", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              SurfacePill(label = "UI", active = false, accent = Color(0xFF22C55E), textColor = Color.White, onClick = onOpenUiSwitcher)
              SurfacePill(label = "${batteryPct}%", active = true, accent = Color(0xFF107C10), textColor = Color.White, onClick = onOpenCustomize)
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
              val lead = quickApps.firstOrNull()
              Column(
                modifier =
                  Modifier.weight(1.4f)
                    .height(126.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xCC131814))
                    .border(2.dp, Color(0xFF22C55E), RoundedCornerShape(14.dp))
                    .clickable { lead?.let(onLaunchApp) ?: onOpenAppList() }
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
              ) {
                Text("JUMP BACK IN", color = Color(0xFF4ADE80), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(lead?.displayName ?: "Apps", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("Resume instantly →", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
              }
              Column(
                modifier =
                  Modifier.weight(1f)
                    .height(126.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xCC181B20))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenLeftWidgets)
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
              ) {
                Icon(Icons.Rounded.Widgets, contentDescription = null, tint = Color(0xFF4ADE80))
                Text("Widget Deck", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              quickApps.drop(1).take(4).forEach { appItem ->
                SurfaceAppTile(
                  appItem = appItem,
                  icon = onGetCachedIcon(appItem),
                  bg = Color(0xCC1A1D22),
                  border = Color.White.copy(alpha = 0.18f),
                  textColor = Color.White,
                  shape = RoundedCornerShape(12.dp),
                  font = font,
                  modifier = Modifier.weight(1f),
                  onClick = { onLaunchApp(appItem) },
                )
              }
            }
          }
        }
      }

      LauncherUiSurface.GAMING_STEAM_DECK -> {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xB8090D16))
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("STEAM DECK MODE • 60 FPS", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            Text("BAT $batteryPct% • ${apps.size} INSTALLED", color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
          }

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              quickApps.forEachIndexed { idx, appItem ->
                Column(
                  modifier =
                    Modifier.width(120.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .background(if (idx == 0) accent.copy(alpha = 0.24f) else Color(0xCC0D121D))
                      .border(if (idx == 0) 2.dp else 1.dp, if (idx == 0) accent else Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                      .clickable { onLaunchApp(appItem) }
                      .padding(10.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  SurfaceAppIcon(appItem = appItem, icon = onGetCachedIcon(appItem), sizeDp = 36)
                  Text(appItem.displayName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text("LAUNCH", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              SurfacePill(label = "Library (${apps.size})", active = true, accent = accent, textColor = Color.White, onClick = onOpenAppList)
              SurfacePill(label = "Switch UI", active = false, accent = accent, textColor = Color.White, onClick = onOpenUiSwitcher)
              SurfacePill(label = "Customize", active = false, accent = accent, textColor = Color.White, onClick = onOpenCustomize)
            }
          }
        }
      }

      LauncherUiSurface.MONOLITH_NOIR -> {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(4.dp))
                .background(Color(0xCC000000))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("MONOLITH // PINNED", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, letterSpacing = 1.6.sp)
              Text("UI ↗", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onOpenUiSwitcher))
            }
            quickApps.take(5).forEach { appItem ->
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable { onLaunchApp(appItem) }
                    .padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(appItem.displayName, color = Color.White, fontFamily = font, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text("→", color = Color.White.copy(alpha = 0.45f), fontSize = 14.sp)
              }
            }
          }
        }
      }

      LauncherUiSurface.DAYLIGHT_SWISS_LIGHT -> {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .border(1.5.dp, Color(0xFF111214), RoundedCornerShape(8.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("SWISS DAYLIGHT INDEX", color = Color(0xFFDC2626), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
              Text("${batteryPct}% PWR • UI", color = Color(0xFF111214), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onOpenUiSwitcher))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              quickApps.take(4).forEach { appItem ->
                SurfaceAppTile(
                  appItem = appItem,
                  icon = onGetCachedIcon(appItem),
                  bg = Color(0xFFF4F4F0),
                  border = Color(0x33111214),
                  textColor = Color(0xFF111214),
                  shape = RoundedCornerShape(6.dp),
                  font = font,
                  modifier = Modifier.weight(1f),
                  onClick = { onLaunchApp(appItem) },
                )
              }
            }
          }
        }
      }

      LauncherUiSurface.NOTHING_GLYPH_OS -> {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(shape = CircleShape, color = Color(0xCC09090B), modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)) {
              Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                Text("GLYPH OS • ${batteryPct}%", color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.sp)
              }
            }
            SurfacePill(label = "SURFACE", active = false, accent = Color(0xFFEF4444), textColor = Color.White, onClick = onOpenUiSwitcher)
          }

          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            quickApps.take(4).forEach { appItem ->
              SurfaceAppTile(
                appItem = appItem,
                icon = onGetCachedIcon(appItem),
                bg = Color(0xCC09090B),
                border = Color.White.copy(alpha = 0.28f),
                textColor = Color.White,
                shape = CircleShape,
                font = FontFamily.Monospace,
                modifier = Modifier.weight(1f),
                onClick = { onLaunchApp(appItem) },
              )
            }
          }
        }
      }

      LauncherUiSurface.APPLE_GLASS_BENTO -> {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier =
                  Modifier.weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.08f))))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                    .clickable(onClick = onOpenLeftWidgets)
                    .padding(14.dp),
              ) {
                Text("GLASS BENTO", color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("${batteryPct}% Battery", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("${apps.size} Apps", color = accent, fontSize = 12.sp)
              }
              Column(
                modifier =
                  Modifier.weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.08f))))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                    .clickable(onClick = onOpenUiSwitcher)
                    .padding(14.dp),
              ) {
                Text("SURFACE", color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Switch Layout", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text("15 Ready UIs", color = accent, fontSize = 12.sp)
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
              quickApps.take(4).forEach { appItem ->
                SurfaceAppTile(
                  appItem = appItem,
                  icon = onGetCachedIcon(appItem),
                  bg = Color.White.copy(alpha = 0.16f),
                  border = Color.White.copy(alpha = 0.32f),
                  textColor = Color.White,
                  shape = RoundedCornerShape(22.dp),
                  font = font,
                  modifier = Modifier.weight(1f),
                  onClick = { onLaunchApp(appItem) },
                )
              }
            }
          }
        }
      }

      LauncherUiSurface.JAPANDI_EDITORIAL -> {
        val dateText = remember { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date()) }
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFFFAF6EE))
                .border(1.dp, Color(0xFFD6CEC0), RoundedCornerShape(26.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(dateText, color = Color(0xFF78716C), fontFamily = font, fontSize = 12.sp)
              Text("Atelier UI", color = Color(0xFFB45309), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onOpenUiSwitcher))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              quickApps.take(4).forEach { appItem ->
                SurfaceAppTile(
                  appItem = appItem,
                  icon = onGetCachedIcon(appItem),
                  bg = Color(0xFFF0E9DC),
                  border = Color(0xFFD6CEC0),
                  textColor = Color(0xFF292524),
                  shape = RoundedCornerShape(18.dp),
                  font = font,
                  modifier = Modifier.weight(1f),
                  onClick = { onLaunchApp(appItem) },
                )
              }
            }
          }
        }
      }

      LauncherUiSurface.RETRO_CRT_TERMINAL -> {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .background(Color(0xD9021107))
                .border(1.5.dp, Color(0xFF4ADE80), RoundedCornerShape(4.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("lawncher@os:~$ ls pinned/", color = Color(0xFF4ADE80), fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
              Text("[UI]", color = Color(0xFF86EFAC), fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.clickable(onClick = onOpenUiSwitcher))
            }
            quickApps.take(5).forEach { appItem ->
              Text(
                text = "> ./launch \"${appItem.displayName.lowercase(Locale.getDefault())}\"",
                color = Color(0xFF4ADE80),
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().clickable { onLaunchApp(appItem) }.padding(vertical = 3.dp),
              )
            }
          }
        }
      }

      LauncherUiSurface.MAC_STAGE_DOCK -> {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
          // Floating Top Desktop Bar
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(CircleShape)
                .background(Color(0x990C1018))
                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("LAWNCHER Desktop", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Widgets", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, modifier = Modifier.clickable(onClick = onOpenLeftWidgets))
              Text("Surfaces", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onOpenUiSwitcher))
            }
          }

          // Bottom Translucent Dock Shelf
          Row(
            modifier =
              Modifier.align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xAA10141E))
                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(26.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            quickApps.take(5).forEach { appItem ->
              Box(modifier = Modifier.clickable { onLaunchApp(appItem) }) {
                SurfaceAppIcon(appItem = appItem, icon = onGetCachedIcon(appItem), sizeDp = 42)
              }
            }
          }
        }
      }

      LauncherUiSurface.CYBER_HUD_DECK -> {
        val cyberShape = CutCornerShape(14.dp)
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(cyberShape)
                .background(Color(0xCC060C16))
                .border(1.5.dp, Color(0xFF22D3EE), cyberShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("NETRUNNER // DECK_01", color = Color(0xFF22D3EE), fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
              Text("BAT:${batteryPct}%", color = Color(0xFFFF2A85), fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onOpenUiSwitcher))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              quickApps.take(4).forEach { appItem ->
                SurfaceAppTile(
                  appItem = appItem,
                  icon = onGetCachedIcon(appItem),
                  bg = Color(0xFF0B1628),
                  border = Color(0x8822D3EE),
                  textColor = Color(0xFFE0F2FE),
                  shape = CutCornerShape(10.dp),
                  font = FontFamily.Monospace,
                  modifier = Modifier.weight(1f),
                  onClick = { onLaunchApp(appItem) },
                )
              }
            }
          }
        }
      }

      LauncherUiSurface.METRO_LIVE_TILES -> {
        val tileColors = listOf(Color(0xFF0078D7), Color(0xFF107C10), Color(0xFFD83B01), Color(0xFF5C2D91))
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            quickApps.take(4).forEachIndexed { idx, appItem ->
              SurfaceAppTile(
                appItem = appItem,
                icon = onGetCachedIcon(appItem),
                bg = tileColors[idx % tileColors.size],
                border = Color.White.copy(alpha = 0.2f),
                textColor = Color.White,
                shape = RoundedCornerShape(3.dp),
                font = font,
                modifier = Modifier.weight(1f),
                onClick = { onLaunchApp(appItem) },
              )
            }
          }
        }
      }

      LauncherUiSurface.EINK_PAPER_READER -> {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .background(Color(0xFFF6F5F0))
                .border(1.5.dp, Color(0xFF111111), RoundedCornerShape(4.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("E-INK PAPER SHELF", color = Color(0xFF111111), fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
              Text("Change UI", color = Color(0xFF111111), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(onClick = onOpenUiSwitcher))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              quickApps.take(4).forEach { appItem ->
                SurfaceAppTile(
                  appItem = appItem,
                  icon = onGetCachedIcon(appItem),
                  bg = Color.White,
                  border = Color(0xFF111111),
                  textColor = Color(0xFF111111),
                  shape = RoundedCornerShape(4.dp),
                  font = font,
                  modifier = Modifier.weight(1f),
                  onClick = { onLaunchApp(appItem) },
                )
              }
            }
          }
        }
      }

      LauncherUiSurface.CINEMA_POSTER_STAGE -> {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xCC06070B), Color(0xAA171022))))
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("2.39:1 SPOTLIGHT REEL", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
              Text("UI ▾", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp, modifier = Modifier.clickable(onClick = onOpenUiSwitcher))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
              quickApps.take(4).forEach { appItem ->
                SurfaceAppTile(
                  appItem = appItem,
                  icon = onGetCachedIcon(appItem),
                  bg = Color.White.copy(alpha = 0.08f),
                  border = Color.White.copy(alpha = 0.16f),
                  textColor = Color.White,
                  shape = RoundedCornerShape(12.dp),
                  font = font,
                  modifier = Modifier.weight(1f),
                  onClick = { onLaunchApp(appItem) },
                )
              }
            }
          }
        }
      }

      LauncherUiSurface.WALLPAPER_MINIMAL -> Unit
    }
  }
}

@Composable
private fun SurfacePill(
  label: String,
  active: Boolean,
  accent: Color,
  textColor: Color,
  onClick: () -> Unit,
) {
  Surface(
    shape = CircleShape,
    color = if (active) accent else Color(0x660A0D16),
    modifier =
      Modifier.clip(CircleShape)
        .border(1.dp, if (active) accent else Color.White.copy(alpha = 0.22f), CircleShape)
        .clickable(onClick = onClick),
  ) {
    Text(
      text = label,
      color = if (active) Color(0xFF060709) else textColor,
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
    )
  }
}

@Composable
private fun SurfaceAppIcon(
  appItem: InstalledApp,
  icon: ImageBitmap?,
  sizeDp: Int,
) {
  if (icon != null) {
    Image(
      bitmap = icon,
      contentDescription = appItem.displayName,
      contentScale = ContentScale.Crop,
      modifier = Modifier.size(sizeDp.dp).clip(RoundedCornerShape(10.dp)),
    )
  } else {
    Box(
      modifier = Modifier.size(sizeDp.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = appItem.displayName.take(1).uppercase(),
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = (sizeDp * 0.44f).sp,
      )
    }
  }
}

@Composable
private fun SurfaceAppTile(
  appItem: InstalledApp,
  icon: ImageBitmap?,
  bg: Color,
  border: Color,
  textColor: Color,
  shape: Shape,
  font: FontFamily,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
    modifier =
      modifier
        .clip(shape)
        .background(bg)
        .border(1.dp, border, shape)
        .clickable(onClick = onClick)
        .padding(horizontal = 6.dp, vertical = 10.dp),
  ) {
    SurfaceAppIcon(appItem = appItem, icon = icon, sizeDp = 30)
    Text(
      text = appItem.displayName,
      color = textColor,
      fontFamily = font,
      fontSize = 10.sp,
      fontWeight = FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.toFontFamily
import kotlin.math.roundToInt

@Composable
fun MusicPlayerCard(
  settings: MusicPlayerSettings,
  playback: MediaPlaybackState,
  hasMediaSessionPermission: Boolean,
  containerWidthPx: Int,
  containerHeightPx: Int,
  onPlayPause: () -> Unit,
  onSkipNext: () -> Unit,
  onSkipPrevious: () -> Unit,
  onToggleMode: () -> Unit,
  onOpenPlayerApp: () -> Unit,
  onGrantMediaAccess: () -> Unit,
  modifier: Modifier = Modifier,
  repositionMode: Boolean = false,
  onRepositionFinished: ((Float, Float) -> Unit)? = null,
) {
  if (
    !settings.enabled ||
      containerWidthPx <= 0 ||
      containerHeightPx <= 0 ||
      (!playback.isActive && !settings.alwaysShowWhenIdle && !repositionMode)
  ) {
    return
  }

  val shape: Shape =
    when (settings.shape) {
      ButtonShape.CIRCLE, ButtonShape.PILL -> RoundedCornerShape(28.dp)
      ButtonShape.SQUIRCLE -> RoundedCornerShape(20.dp)
      ButtonShape.DIAMOND -> RoundedCornerShape(10.dp)
    }

  val bgColor =
    settings.backgroundColorArgb.toComposeColor().copy(alpha = settings.backgroundAlpha.coerceIn(0.2f, 0.96f))
  val accentColor = settings.accentColorArgb.toComposeColor()
  val textColor = settings.textColorArgb.toComposeColor()
  val fontFamily = settings.font.toFontFamily()

  var dragDx by remember { mutableFloatStateOf(0f) }
  var dragDy by remember { mutableFloatStateOf(0f) }
  val maxHorizontalSpan = (containerWidthPx * 0.35f).coerceAtLeast(1f)
  val yOffset = ((settings.yFraction.coerceIn(0.12f, 0.86f) * containerHeightPx) + dragDy).roundToInt()
  val xShift = (((settings.xFraction - 0.5f) * maxHorizontalSpan) + dragDx).roundToInt()

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .offset { IntOffset(xShift, yOffset) },
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth(settings.widthFraction.coerceIn(0.60f, 0.94f))
          .then(
            if (settings.effect == VisualEffectStyle.GLOW) {
              Modifier.shadow(14.dp, shape, ambientColor = accentColor, spotColor = accentColor)
            } else {
              Modifier.shadow(6.dp, shape)
            }
          )
          .clip(shape)
          .background(bgColor)
          .then(
            if (repositionMode) {
              Modifier.border(1.5.dp, Color(0xFF38BDF8), shape)
                .pointerInput(containerWidthPx, containerHeightPx, settings.xFraction, settings.yFraction) {
                  detectDragGestures(
                    onDragEnd = {
                      val nextX = (settings.xFraction + (dragDx / maxHorizontalSpan)).coerceIn(0.20f, 0.80f)
                      val nextY =
                        (settings.yFraction + (dragDy / containerHeightPx.coerceAtLeast(1).toFloat()))
                          .coerceIn(0.12f, 0.84f)
                      dragDx = 0f
                      dragDy = 0f
                      onRepositionFinished?.invoke(nextX, nextY)
                    },
                    onDragCancel = {
                      dragDx = 0f
                      dragDy = 0f
                    },
                  ) { change, dragAmount ->
                    change.consume()
                    dragDx += dragAmount.x
                    dragDy += dragAmount.y
                  }
                }
            } else {
              when (settings.effect) {
                VisualEffectStyle.RING -> Modifier.border(1.5.dp, accentColor.copy(alpha = 0.7f), shape)
                VisualEffectStyle.FROST, VisualEffectStyle.GLOW ->
                  Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), shape)
                VisualEffectStyle.NONE -> Modifier
              }
            }
          )
          .padding(horizontal = 14.dp, vertical = 12.dp)
          .testTag("music_player_card")
    ) {
      if (!hasMediaSessionPermission) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
              text = "Media controls ready",
              fontFamily = fontFamily,
              fontSize = 14.sp,
              fontWeight = FontWeight.SemiBold,
              color = textColor,
            )
            Text(
              text = "Allow notification access to read active track metadata.",
              fontFamily = fontFamily,
              fontSize = 11.sp,
              color = textColor.copy(alpha = 0.72f),
              maxLines = 2,
            )
          }
          TextButton(onClick = onGrantMediaAccess) {
            Text("Enable", color = accentColor, fontFamily = fontFamily)
          }
        }
      } else if (!playback.isActive) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Rounded.MusicNote,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column {
              Text(
                text = "No active playback",
                fontFamily = fontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = textColor,
              )
              Text(
                text = playback.outputDeviceName,
                fontFamily = fontFamily,
                fontSize = 11.sp,
                color = textColor.copy(alpha = 0.65f),
              )
            }
          }
          IconButton(onClick = onPlayPause, modifier = Modifier.size(48.dp)) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = "Resume media playback",
              tint = accentColor,
            )
          }
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (playback.artwork != null) {
            Image(
              bitmap = playback.artwork.asImageBitmap(),
              contentDescription = "Album artwork",
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.size(if (settings.mode == MusicPlayerMode.EXPANDED) 52.dp else 42.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { onOpenPlayerApp() },
            )
          } else {
            Box(
              modifier =
                Modifier.size(if (settings.mode == MusicPlayerMode.EXPANDED) 52.dp else 42.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(accentColor.copy(alpha = 0.18f))
                  .clickable { onOpenPlayerApp() },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Album,
                contentDescription = "Open music app",
                tint = accentColor,
              )
            }
          }

          Spacer(Modifier.width(12.dp))

          Column(
            modifier = Modifier.weight(1f).clickable { onToggleMode() },
          ) {
            Text(
              text = playback.title.ifBlank { "Playing audio" },
              fontFamily = fontFamily,
              fontSize = 14.sp,
              fontWeight = FontWeight.SemiBold,
              color = textColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            val subtitle =
              listOfNotNull(
                playback.artist.takeIf { it.isNotBlank() },
                playback.outputDeviceName,
              ).joinToString(" · ")
            Text(
              text = subtitle,
              fontFamily = fontFamily,
              fontSize = 11.sp,
              color = textColor.copy(alpha = 0.72f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          IconButton(
            onClick = onSkipPrevious,
            enabled = playback.canSkipPrevious || playback.isActive,
            modifier = Modifier.size(44.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.SkipPrevious,
              contentDescription = "Previous track",
              tint = textColor.copy(alpha = if (playback.canSkipPrevious) 0.92f else 0.45f),
            )
          }

          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(CircleShape)
                .background(accentColor)
                .clickable { onPlayPause() },
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = if (playback.isPlaying) "Pause" else "Play",
              tint = Color(0xFF06121E),
            )
          }

          IconButton(
            onClick = onSkipNext,
            enabled = playback.canSkipNext || playback.isActive,
            modifier = Modifier.size(44.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.SkipNext,
              contentDescription = "Next track",
              tint = textColor.copy(alpha = if (playback.canSkipNext) 0.92f else 0.45f),
            )
          }
        }

        AnimatedVisibility(visible = settings.mode == MusicPlayerMode.EXPANDED) {
          Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
            HorizontalDivider(color = textColor.copy(alpha = 0.12f))
            Spacer(Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = listOfNotNull(playback.appLabel, playback.album.takeIf { it.isNotBlank() }).joinToString(" — ")
                  .ifBlank { "Active MediaSession" },
                fontFamily = fontFamily,
                fontSize = 11.sp,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = playback.outputDeviceName,
                fontFamily = fontFamily,
                fontSize = 11.sp,
                color = textColor.copy(alpha = 0.68f),
              )
            }

            if (playback.queueTitles.isNotEmpty()) {
              Spacer(Modifier.height(6.dp))
              Text(
                text = "Up Next",
                fontFamily = fontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = textColor.copy(alpha = 0.55f),
              )
              playback.queueTitles.take(3).forEach { q ->
                Text(
                  text = "• $q",
                  fontFamily = fontFamily,
                  fontSize = 11.sp,
                  color = textColor.copy(alpha = 0.80f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}

package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.os.PowerManager
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.model.BundledWallpaper
import com.example.model.ClockSettings
import com.example.model.ClockStyle
import com.example.model.LiveWallpaperPreset
import com.example.model.WallpaperEffect
import com.example.model.WallpaperSettings
import com.example.model.WallpaperSource
import com.example.model.toComposeColor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object WallpaperBitmapCache {
  val baseCache = LruCache<String, Bitmap>(4)
  val layerCache = LruCache<String, Pair<ImageBitmap, ImageBitmap?>>(8)

  fun clearCustomEntries() {
    layerCache.evictAll()
    baseCache.evictAll()
  }
}

@Composable
fun WallpaperCanvas(
  wallpaper: WallpaperSettings,
  clock: ClockSettings,
  clockTemporarilyHidden: Boolean,
  pauseAnimations: Boolean,
  modifier: Modifier = Modifier,
  clockContent: @Composable BoxScope.() -> Unit,
) {
  val context = LocalContext.current
  val systemPowerSave =
    remember(context) {
      (context.getSystemService(Context.POWER_SERVICE) as? PowerManager)?.isPowerSaveMode == true
    }
  val effectiveBatterySaver = wallpaper.batterySaverMode || systemPowerSave
  val effectivePause = pauseAnimations || systemPowerSave
  val customMtime =
    remember(wallpaper.customUri, wallpaper.source) {
      if (wallpaper.source == WallpaperSource.CUSTOM_IMAGE && !wallpaper.customUri.isNullOrBlank()) {
        runCatching { java.io.File(wallpaper.customUri).lastModified() }.getOrDefault(0L)
      } else 0L
    }
  val baseKey = "${wallpaper.source.name}_${wallpaper.bundledId}_${wallpaper.customUri}_$customMtime"
  val isStaticBitmapSource =
    wallpaper.source == WallpaperSource.BUNDLED || wallpaper.source == WallpaperSource.CUSTOM_IMAGE
  val showDepth =
    isStaticBitmapSource &&
      clock.depthLayerEnabled &&
      clock.style != ClockStyle.NONE &&
      !clockTemporarilyHidden
  val layerKey = "${baseKey}_${showDepth}_${(clock.depthSplitRatio * 100).toInt()}"

  val cachedNow = remember(layerKey, isStaticBitmapSource) {
    if (isStaticBitmapSource) WallpaperBitmapCache.layerCache.get(layerKey) else null
  }
  val loadedWallpaper by
    produceState<Pair<ImageBitmap?, ImageBitmap?>>(
      initialValue = cachedNow ?: (null to null),
      key1 = layerKey,
      key2 = isStaticBitmapSource,
    ) {
      if (!isStaticBitmapSource) {
        value = null to null
        return@produceState
      }
      val hit = WallpaperBitmapCache.layerCache.get(layerKey)
      if (hit != null) {
        value = hit
        return@produceState
      }
      value =
        withContext(Dispatchers.IO) {
          val baseBmp =
            WallpaperBitmapCache.baseCache.get(baseKey)
              ?: loadWallpaperBitmap(context, wallpaper)?.also {
                WallpaperBitmapCache.baseCache.put(baseKey, it)
              }
              ?: return@withContext (null to null)

          val foregroundBmp =
            if (showDepth) {
              extractDepthForegroundBitmap(baseBmp, clock.depthSplitRatio)
            } else {
              null
            }
          val pair = baseBmp.asImageBitmap() to foregroundBmp?.asImageBitmap()
          WallpaperBitmapCache.layerCache.put(layerKey, pair)
          pair
        }
    }

  Box(modifier = modifier.fillMaxSize()) {
    val baseBitmap = loadedWallpaper.first
    val foregroundBitmap = loadedWallpaper.second

    when {
      wallpaper.source == WallpaperSource.LIVE_CANVAS -> {
        val preset =
          remember(wallpaper.livePresetId) {
            LiveWallpaperPreset.entries.firstOrNull { it.id == wallpaper.livePresetId }
              ?: LiveWallpaperPreset.AURORA_SILK
          }
        LiveMotionWallpaper(
          preset = preset,
          paused = effectivePause,
          batterySaver = effectiveBatterySaver,
          modifier = Modifier.fillMaxSize(),
        )
      }
      wallpaper.source != WallpaperSource.SYSTEM_LIVE && baseBitmap != null -> {
        Image(
          bitmap = baseBitmap,
          contentDescription = null,
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop,
        )
      }
      wallpaper.source != WallpaperSource.SYSTEM_LIVE -> {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(Color(0xFF0A0B0E), Color(0xFF13161D), Color(0xFF07080A))
                )
              )
        )
      }
    }

    if (wallpaper.dimAlpha > 0.01f) {
      Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = wallpaper.dimAlpha))
      )
    }

    if (!clockTemporarilyHidden && clock.style != ClockStyle.NONE) {
      clockContent()
    }

    if (foregroundBitmap != null && !clockTemporarilyHidden && clock.style != ClockStyle.NONE) {
      Image(
        bitmap = foregroundBitmap,
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
      )
    }

    if (wallpaper.effect != WallpaperEffect.NONE && !effectivePause) {
      AmbientEffectOverlay(
        effect = wallpaper.effect,
        speed = wallpaper.effectSpeed,
        intensity = wallpaper.effectIntensity,
        visibility = wallpaper.effectVisibility,
        batterySaver = effectiveBatterySaver,
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}

@Composable
private fun LiveMotionWallpaper(
  preset: LiveWallpaperPreset,
  paused: Boolean,
  batterySaver: Boolean,
  modifier: Modifier = Modifier,
) {
  var phaseSeconds by remember { mutableFloatStateOf(0f) }

  LaunchedEffect(preset.id, paused, batterySaver) {
    if (paused) return@LaunchedEffect
    var lastNanos = 0L
    val rate = if (batterySaver) 0.55f else 1f
    while (true) {
      withFrameNanos { now ->
        if (lastNanos != 0L) {
          val dt = ((now - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
          phaseSeconds += dt * rate
        }
        lastNanos = now
      }
    }
  }

  val cPrimary = remember(preset) { preset.primaryArgb.toComposeColor() }
  val cSecondary = remember(preset) { preset.secondaryArgb.toComposeColor() }
  val cAccent = remember(preset) { preset.accentArgb.toComposeColor() }
  val reusablePath = remember { Path() }

  Canvas(modifier = modifier.background(cPrimary)) {
    val t = phaseSeconds
    val w = size.width
    val h = size.height
    val minDim = minOf(w, h)

    // Base soft directional gradient
    drawRect(
      brush =
        Brush.linearGradient(
          colors = listOf(cPrimary, cSecondary, cPrimary),
          start = Offset(0f, 0f),
          end = Offset(w, h),
        )
    )

    when (preset) {
      LiveWallpaperPreset.AURORA_SILK -> {
        val waveCx1 = w * (0.35f + 0.18f * sin(t * 0.35f))
        val waveCy1 = h * (0.32f + 0.12f * cos(t * 0.28f))
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(cAccent.copy(alpha = 0.32f), Color.Transparent),
              center = Offset(waveCx1, waveCy1),
              radius = minDim * 0.85f,
            ),
          radius = minDim * 0.85f,
          center = Offset(waveCx1, waveCy1),
        )
        val waveCx2 = w * (0.72f + 0.15f * cos(t * 0.25f))
        val waveCy2 = h * (0.68f + 0.14f * sin(t * 0.31f))
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(cSecondary.copy(alpha = 0.55f), Color.Transparent),
              center = Offset(waveCx2, waveCy2),
              radius = minDim * 0.78f,
            ),
          radius = minDim * 0.78f,
          center = Offset(waveCx2, waveCy2),
        )
      }
      LiveWallpaperPreset.TOPOGRAPHY_INK -> {
        val rings = 8
        val stroke = Stroke(width = 1.6f, cap = StrokeCap.Round)
        for (i in 0 until rings) {
          reusablePath.reset()
          val baseY = h * (0.18f + i * 0.09f)
          val amp = minDim * (0.03f + 0.01f * (i % 3))
          val steps = 16
          for (s in 0..steps) {
            val frac = s / steps.toFloat()
            val px = frac * w
            val py =
              baseY +
                sin(frac * PI.toFloat() * 2.2f + t * 0.45f + i * 0.55f) * amp +
                cos(frac * PI.toFloat() * 1.3f - t * 0.30f + i) * (amp * 0.5f)
            if (s == 0) reusablePath.moveTo(px, py) else reusablePath.lineTo(px, py)
          }
          drawPath(
            path = reusablePath,
            color = cAccent.copy(alpha = 0.12f + (i % 2) * 0.06f),
            style = stroke,
          )
        }
      }
      LiveWallpaperPreset.NOCTURNE_MESH -> {
        val cx = w * (0.5f + 0.22f * sin(t * 0.22f))
        val cy = h * (0.45f + 0.16f * cos(t * 0.19f))
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(cAccent.copy(alpha = 0.28f), cSecondary.copy(alpha = 0.35f), Color.Transparent),
              center = Offset(cx, cy),
              radius = minDim * 0.95f,
            ),
          radius = minDim * 0.95f,
          center = Offset(cx, cy),
        )
      }
      LiveWallpaperPreset.TIDAL_ORBIT -> {
        val center = Offset(w * 0.5f, h * 0.52f)
        for (ring in 1..5) {
          val radius = minDim * (0.18f + ring * 0.13f) + sin(t * 0.6f + ring) * 8f
          drawCircle(
            color = cAccent.copy(alpha = 0.14f),
            radius = radius,
            center = center,
            style = Stroke(width = 1.8f),
          )
          val angle = t * (0.28f / ring) + ring * 1.1f
          val orb = Offset(center.x + cos(angle) * radius, center.y + sin(angle) * radius)
          drawCircle(
            color = cAccent.copy(alpha = 0.55f),
            radius = 4.5f,
            center = orb,
          )
        }
      }
      LiveWallpaperPreset.PRISM_PAPER -> {
        val gx = w * (0.45f + 0.20f * cos(t * 0.25f))
        val gy = h * (0.35f + 0.18f * sin(t * 0.20f))
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(Color.White.copy(alpha = 0.55f), cSecondary.copy(alpha = 0.25f), Color.Transparent),
              center = Offset(gx, gy),
              radius = minDim * 0.9f,
            ),
          radius = minDim * 0.9f,
          center = Offset(gx, gy),
        )
        drawCircle(
          color = cAccent.copy(alpha = 0.08f),
          radius = minDim * 0.42f,
          center = Offset(w * 0.5f, h * 0.5f),
          style = Stroke(width = 1.5f),
        )
      }
      LiveWallpaperPreset.SOLAR_ECLIPSE -> {
        val sunCenter = Offset(w * 0.5f, h * (0.44f + 0.02f * sin(t * 0.3f)))
        val r = minDim * 0.26f
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(cAccent.copy(alpha = 0.42f), cSecondary.copy(alpha = 0.22f), Color.Transparent),
              center = sunCenter,
              radius = r * 2.2f,
            ),
          radius = r * 2.2f,
          center = sunCenter,
        )
        drawCircle(color = Color(0xFF050507), radius = r, center = sunCenter)
        drawCircle(
          color = cAccent.copy(alpha = 0.48f),
          radius = r,
          center = sunCenter,
          style = Stroke(width = 2f),
        )
      }
      LiveWallpaperPreset.SYNTH_HORIZON -> {
        val horizonY = h * 0.56f
        val sunCenter = Offset(w * 0.5f, horizonY - minDim * 0.08f)
        val sunR = minDim * 0.25f
        drawCircle(
          brush = Brush.verticalGradient(listOf(Color(0xFFFFD166), cAccent, Color(0xFF7B2CBF))),
          radius = sunR,
          center = sunCenter,
        )
        drawLine(
          color = cAccent.copy(alpha = 0.65f),
          start = Offset(0f, horizonY),
          end = Offset(w, horizonY),
          strokeWidth = 2.5f,
        )
        val motionOffset = (t * 0.22f) % 1f
        for (i in 1..8) {
          val prog = ((i / 8f) + motionOffset / 8f).coerceIn(0.02f, 1f)
          val y = horizonY + (h - horizonY) * (prog * prog)
          drawLine(
            color = cAccent.copy(alpha = 0.18f + prog * 0.22f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.5f,
          )
        }
        for (col in -3..3) {
          drawLine(
            color = Color(0xFF00F0FF).copy(alpha = 0.18f),
            start = Offset(w * 0.5f + col * (w * 0.06f), horizonY),
            end = Offset(w * 0.5f + col * (w * 0.28f), h),
            strokeWidth = 1.4f,
          )
        }
      }
      LiveWallpaperPreset.MATCHA_MIST -> {
        val cx1 = w * (0.30f + 0.14f * cos(t * 0.22f))
        val cy1 = h * (0.36f + 0.10f * sin(t * 0.18f))
        drawCircle(
          brush = Brush.radialGradient(listOf(cAccent.copy(alpha = 0.24f), Color.Transparent), Offset(cx1, cy1), minDim * 0.88f),
          radius = minDim * 0.88f,
          center = Offset(cx1, cy1),
        )
        val cx2 = w * (0.76f + 0.12f * sin(t * 0.19f))
        val cy2 = h * (0.72f + 0.10f * cos(t * 0.24f))
        drawCircle(
          brush = Brush.radialGradient(listOf(cSecondary.copy(alpha = 0.65f), Color.Transparent), Offset(cx2, cy2), minDim * 0.82f),
          radius = minDim * 0.82f,
          center = Offset(cx2, cy2),
        )
      }
      LiveWallpaperPreset.SANDSTONE_WARM -> {
        val gx = w * (0.55f + 0.15f * sin(t * 0.16f))
        val gy = h * (0.30f + 0.12f * cos(t * 0.14f))
        drawCircle(
          brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.45f), cSecondary.copy(alpha = 0.30f), Color.Transparent), Offset(gx, gy), minDim * 0.92f),
          radius = minDim * 0.92f,
          center = Offset(gx, gy),
        )
        for (arc in 1..3) {
          drawCircle(
            color = cAccent.copy(alpha = 0.07f),
            radius = minDim * (0.28f + arc * 0.18f),
            center = Offset(w * 0.82f, h * 0.86f),
            style = Stroke(width = 1.4f),
          )
        }
      }
      LiveWallpaperPreset.CYBER_GRID -> {
        val step = (minDim * 0.12f).coerceAtLeast(36f)
        val driftY = (t * 28f) % step
        var y = driftY
        while (y < h) {
          drawLine(cAccent.copy(alpha = 0.11f), Offset(0f, y), Offset(w, y), strokeWidth = 1.2f)
          y += step
        }
        var x = 0f
        while (x < w) {
          drawLine(cAccent.copy(alpha = 0.09f), Offset(x, 0f), Offset(x, h), strokeWidth = 1.2f)
          x += step
        }
        val pulseCenter = Offset(w * (0.5f + 0.2f * sin(t * 0.45f)), h * (0.45f + 0.18f * cos(t * 0.38f)))
        drawCircle(
          brush = Brush.radialGradient(listOf(cAccent.copy(alpha = 0.25f), Color.Transparent), pulseCenter, minDim * 0.7f),
          radius = minDim * 0.7f,
          center = pulseCenter,
        )
      }
    }
  }
}

private data class AmbientParticle(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var radius: Float,
  var phase: Float,
  var alphaScale: Float,
)

@Composable
private fun AmbientEffectOverlay(
  effect: WallpaperEffect,
  speed: Float,
  intensity: Float,
  visibility: Float,
  batterySaver: Boolean,
  modifier: Modifier = Modifier,
) {
  val count =
    remember(intensity, batterySaver, effect) {
      val maxCount = if (batterySaver) 16 else 44
      (8 + (intensity.coerceIn(0.1f, 1f) * maxCount)).toInt()
    }

  val particles =
    remember(count, effect) {
      val rng = Random(effect.ordinal * 997 + count)
      Array(count) {
        AmbientParticle(
          x = rng.nextFloat(),
          y = rng.nextFloat(),
          vx = (rng.nextFloat() - 0.5f) * 0.04f,
          vy =
            when (effect) {
              WallpaperEffect.RAIN -> 0.55f + rng.nextFloat() * 0.45f
              WallpaperEffect.SNOW -> 0.06f + rng.nextFloat() * 0.08f
              WallpaperEffect.BUBBLES -> -(0.04f + rng.nextFloat() * 0.06f)
              WallpaperEffect.FIREFLIES -> (rng.nextFloat() - 0.5f) * 0.03f
              WallpaperEffect.NONE -> 0f
            },
          radius =
            when (effect) {
              WallpaperEffect.RAIN -> 1.4f
              WallpaperEffect.SNOW -> 2f + rng.nextFloat() * 3.5f
              WallpaperEffect.BUBBLES -> 4f + rng.nextFloat() * 10f
              WallpaperEffect.FIREFLIES -> 2.2f + rng.nextFloat() * 3.0f
              WallpaperEffect.NONE -> 0f
            },
          phase = rng.nextFloat() * 6.28f,
          alphaScale = 0.4f + rng.nextFloat() * 0.6f,
        )
      }
    }

  var frameTick by remember { mutableLongStateOf(0L) }
  LaunchedEffect(effect, speed, batterySaver) {
    var lastNanos = 0L
    while (true) {
      withFrameNanos { now ->
        if (lastNanos != 0L) {
          val dt = ((now - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
          val effectiveDt = dt * speed.coerceIn(0.2f, 2.5f) * (if (batterySaver) 0.6f else 1f)
          for (p in particles) {
            p.phase += effectiveDt * 2.1f
            p.x += (p.vx + if (effect == WallpaperEffect.SNOW) sin(p.phase) * 0.02f else 0f) * effectiveDt
            p.y += p.vy * effectiveDt
            if (effect == WallpaperEffect.FIREFLIES) {
              p.x += cos(p.phase * 0.8f) * 0.015f * effectiveDt
              p.y += sin(p.phase * 1.1f) * 0.015f * effectiveDt
            }
            if (p.y > 1.05f) p.y = -0.05f
            if (p.y < -0.05f) p.y = 1.05f
            if (p.x > 1.05f) p.x = -0.05f
            if (p.x < -0.05f) p.x = 1.05f
          }
        }
        lastNanos = now
        frameTick = now
      }
    }
  }

  Canvas(modifier = modifier) {
    val tick = frameTick
    val baseAlpha = visibility.coerceIn(0.1f, 1f)
    val w = size.width
    val h = size.height

    for (p in particles) {
      val px = p.x * w
      val py = p.y * h
      val alpha = (baseAlpha * p.alphaScale).coerceIn(0f, 1f)
      when (effect) {
        WallpaperEffect.SNOW -> {
          drawCircle(
            color = Color.White.copy(alpha = alpha * 0.72f),
            radius = p.radius,
            center = Offset(px, py),
          )
        }
        WallpaperEffect.RAIN -> {
          drawLine(
            color = Color(0xFFBAE6FD).copy(alpha = alpha * 0.45f),
            start = Offset(px, py),
            end = Offset(px - 4f, py + 24f),
            strokeWidth = p.radius,
          )
        }
        WallpaperEffect.BUBBLES -> {
          drawCircle(
            color = Color(0xFFE0F2FE).copy(alpha = alpha * 0.24f),
            radius = p.radius,
            center = Offset(px, py),
          )
        }
        WallpaperEffect.FIREFLIES -> {
          val pulse = 0.45f + 0.55f * ((sin(p.phase + (tick % 1000L) * 0f) + 1f) * 0.5f)
          drawCircle(
            color = Color(0xFFFDE68A).copy(alpha = alpha * pulse * 0.75f),
            radius = p.radius * (0.9f + pulse * 0.5f),
            center = Offset(px, py),
          )
        }
        WallpaperEffect.NONE -> Unit
      }
    }
  }
}

private fun loadWallpaperBitmap(context: Context, wallpaper: WallpaperSettings): Bitmap? {
  val opts =
    BitmapFactory.Options().apply {
      inJustDecodeBounds = true
      inPreferredConfig = Bitmap.Config.RGB_565
    }
  return when (wallpaper.source) {
    WallpaperSource.SYSTEM_LIVE, WallpaperSource.LIVE_CANVAS -> null
    WallpaperSource.BUNDLED -> {
      val bundled =
        BundledWallpaper.entries.firstOrNull { it.id == wallpaper.bundledId }
          ?: BundledWallpaper.F1_PADDOCK
      BitmapFactory.decodeResource(context.resources, bundled.drawableResId, opts)
      opts.inSampleSize = calculateInSampleSize(opts.outWidth, opts.outHeight, 1080, 1920)
      opts.inJustDecodeBounds = false
      BitmapFactory.decodeResource(context.resources, bundled.drawableResId, opts)
    }
    WallpaperSource.CUSTOM_IMAGE -> {
      val path = wallpaper.customUri ?: return null
      BitmapFactory.decodeFile(path, opts)
      opts.inSampleSize = calculateInSampleSize(opts.outWidth, opts.outHeight, 1080, 1920)
      opts.inJustDecodeBounds = false
      BitmapFactory.decodeFile(path, opts)
    }
  }
}

private fun calculateInSampleSize(width: Int, height: Int, reqW: Int, reqH: Int): Int {
  var inSampleSize = 1
  if (height > reqH || width > reqW) {
    val halfH = height / 2
    val halfW = width / 2
    while (halfH / inSampleSize >= reqH && halfW / inSampleSize >= reqW) {
      inSampleSize *= 2
    }
  }
  return inSampleSize
}

private fun extractDepthForegroundBitmap(source: Bitmap, splitRatio: Float): Bitmap? {
  val maxDim = 320
  val scale = minOf(maxDim.toFloat() / source.width, maxDim.toFloat() / source.height, 1f)
  val w = (source.width * scale).toInt().coerceAtLeast(32)
  val h = (source.height * scale).toInt().coerceAtLeast(32)
  val scaled = Bitmap.createScaledBitmap(source, w, h, true)
  val pixels = IntArray(w * h)
  scaled.getPixels(pixels, 0, w, 0, 0, w, h)

  val skyRows = (h * 0.15f).toInt().coerceAtLeast(4)
  var sumR = 0L
  var sumG = 0L
  var sumB = 0L
  var skyCount = 0L
  for (y in 0 until skyRows step 2) {
    for (x in 0 until w step 2) {
      val c = pixels[y * w + x]
      sumR += AndroidColor.red(c)
      sumG += AndroidColor.green(c)
      sumB += AndroidColor.blue(c)
      skyCount++
    }
  }
  val skyR = (sumR / skyCount.coerceAtLeast(1)).toInt()
  val skyG = (sumG / skyCount.coerceAtLeast(1)).toInt()
  val skyB = (sumB / skyCount.coerceAtLeast(1)).toInt()
  val skyLum = 0.299f * skyR + 0.587f * skyG + 0.114f * skyB

  val clampedSplit = splitRatio.coerceIn(0.18f, 0.78f)
  val horizonY = (h * clampedSplit).toInt()
  val upperBandStart = (h * (clampedSplit - 0.26f).coerceAtLeast(0.08f)).toInt()

  val lowDistSq = 26 * 26
  val peakDistSq = 68 * 68

  val outPixels = IntArray(w * h)
  for (y in 0 until h) {
    for (x in 0 until w) {
      val idx = y * w + x
      if (y < upperBandStart) {
        outPixels[idx] = 0
        continue
      }
      val c = pixels[idx]
      val r = (c ushr 16) and 0xFF
      val g = (c ushr 8) and 0xFF
      val b = c and 0xFF
      val lum = 0.299f * r + 0.587f * g + 0.114f * b

      val dr = r - skyR
      val dg = g - skyG
      val db = b - skyB
      val distSq = dr * dr + dg * dg + db * db

      val isForeground =
        if (y >= horizonY) {
          distSq > lowDistSq || lum < skyLum * 0.78f
        } else {
          val isDarkSilhouette = lum < skyLum * 0.62f && abs(skyLum - lum) > 28f
          val isDistinctPeak = distSq > peakDistSq && lum < skyLum * 0.85f
          isDarkSilhouette || isDistinctPeak
        }

      outPixels[idx] = if (isForeground) c else 0
    }
  }

  val result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
  result.setPixels(outPixels, 0, w, 0, 0, w, h)
  if (scaled !== source) scaled.recycle()
  return result
}

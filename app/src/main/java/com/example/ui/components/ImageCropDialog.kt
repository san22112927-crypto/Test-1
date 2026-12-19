package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Shared crop, zoom (1x–4x), and pan/reposition dialog used by both
 * per-app custom icons and the Floating Quick Access button custom image.
 * Reads image bounds first and applies EXIF orientation off the main thread.
 */
@Composable
fun ImageCropDialog(
  title: String,
  subtitle: String,
  imageUri: Uri,
  targetShape: Shape,
  onApply: (offsetXFraction: Float, offsetYFraction: Float, zoomScale: Float) -> Unit,
  onCancel: () -> Unit,
) {
  val context = LocalContext.current
  val density = LocalDensity.current
  var previewBitmap by remember(imageUri) { mutableStateOf<Bitmap?>(null) }
  var loadFailed by remember(imageUri) { mutableStateOf(false) }

  LaunchedEffect(imageUri) {
    val bmp =
      withContext(Dispatchers.IO) {
        runCatching {
          val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
          context.contentResolver.openInputStream(imageUri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
          val maxD = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
          var sample = 1
          while (maxD / sample > 768) sample *= 2
          val decoded =
            context.contentResolver.openInputStream(imageUri)?.use {
              BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
            } ?: return@runCatching null

          val rotationDegrees =
            runCatching {
              context.contentResolver.openInputStream(imageUri)?.use { stream ->
                when (ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                  ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                  ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                  ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                  else -> 0f
                }
              } ?: 0f
            }.getOrDefault(0f)

          if (rotationDegrees == 0f) {
            decoded
          } else {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            if (rotated != decoded) decoded.recycle()
            rotated
          }
        }.getOrNull()
      }
    previewBitmap = bmp
    loadFailed = (bmp == null)
  }

  var zoomScale by remember(imageUri) { mutableFloatStateOf(1.1f) }
  var offsetXFraction by remember(imageUri) { mutableFloatStateOf(0f) }
  var offsetYFraction by remember(imageUri) { mutableFloatStateOf(0f) }

  val boxSizeDp = 216.dp
  val boxSizePx = with(density) { boxSizeDp.toPx() }

  AlertDialog(
    onDismissRequest = onCancel,
    modifier = Modifier.testTag("custom_icon_crop_dialog"),
    title = {
      Column {
        Text(title)
        Text(
          subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    text = {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(boxSizeDp)
              .clip(targetShape)
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.72f), targetShape)
              .pointerInput(imageUri, boxSizePx) {
                detectDragGestures { change, dragAmount ->
                  change.consume()
                  val bmp = previewBitmap ?: return@detectDragGestures
                  val srcW = bmp.width.toFloat().coerceAtLeast(1f)
                  val srcH = bmp.height.toFloat().coerceAtLeast(1f)
                  val baseScale = maxOf(boxSizePx / srcW, boxSizePx / srcH) * zoomScale.coerceIn(1f, 4f)
                  val drawnW = srcW * baseScale
                  val drawnH = srcH * baseScale
                  val maxShiftX = ((drawnW - boxSizePx) / 2f).coerceAtLeast(1f)
                  val maxShiftY = ((drawnH - boxSizePx) / 2f).coerceAtLeast(1f)
                  offsetXFraction = (offsetXFraction + dragAmount.x / maxShiftX).coerceIn(-1f, 1f)
                  offsetYFraction = (offsetYFraction + dragAmount.y / maxShiftY).coerceIn(-1f, 1f)
                }
              },
        ) {
          val bmp = previewBitmap
          if (bmp != null) {
            val imgBmp = remember(bmp) { bmp.asImageBitmap() }
            Canvas(modifier = Modifier.fillMaxSize()) {
              val srcW = bmp.width.toFloat().coerceAtLeast(1f)
              val srcH = bmp.height.toFloat().coerceAtLeast(1f)
              val baseScale = maxOf(size.width / srcW, size.height / srcH) * zoomScale.coerceIn(1f, 4f)
              val drawnW = srcW * baseScale
              val drawnH = srcH * baseScale
              val maxShiftX = ((drawnW - size.width) / 2f).coerceAtLeast(0f)
              val maxShiftY = ((drawnH - size.height) / 2f).coerceAtLeast(0f)
              val left = (size.width - drawnW) / 2f + (offsetXFraction.coerceIn(-1f, 1f) * maxShiftX)
              val top = (size.height - drawnH) / 2f + (offsetYFraction.coerceIn(-1f, 1f) * maxShiftY)
              drawImage(
                image = imgBmp,
                dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                dstSize = IntSize(drawnW.roundToInt().coerceAtLeast(1), drawnH.roundToInt().coerceAtLeast(1)),
                filterQuality = FilterQuality.High,
              )
              drawLine(
                color = Color.White.copy(alpha = 0.28f),
                start = Offset(size.width / 2f, 0f),
                end = Offset(size.width / 2f, size.height),
                strokeWidth = 1.5f,
              )
              drawLine(
                color = Color.White.copy(alpha = 0.28f),
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 1.5f,
              )
            }
          } else if (loadFailed) {
            Text(
              "Unable to decode image",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
              textAlign = TextAlign.Center,
            )
          } else {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
          }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Zoom / Scale", style = MaterialTheme.typography.labelMedium)
            Text(
              "${"%.1f".format(zoomScale)}x",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Slider(
            value = zoomScale,
            onValueChange = { zoomScale = it },
            valueRange = 1f..4f,
            modifier = Modifier.testTag("crop_zoom_slider"),
          )
        }
      }
    },
    confirmButton = {
      Button(
        enabled = !loadFailed && previewBitmap != null,
        onClick = { onApply(offsetXFraction, offsetYFraction, zoomScale) },
        modifier = Modifier.testTag("crop_apply_btn"),
      ) {
        Text("Apply")
      }
    },
    dismissButton = {
      Row {
        TextButton(
          onClick = {
            zoomScale = 1f
            offsetXFraction = 0f
            offsetYFraction = 0f
          }
        ) {
          Text("Reset")
        }
        TextButton(onClick = onCancel) {
          Text("Cancel")
        }
      }
    },
  )
}

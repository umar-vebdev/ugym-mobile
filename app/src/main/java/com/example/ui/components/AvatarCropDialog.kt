package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.i18n.LocalUGymStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.min

private fun clampCropOffsets(
  bmpW: Float,
  bmpH: Float,
  cropDiameterPx: Float,
  newScale: Float,
  x: Float,
  y: Float,
): Pair<Float, Float> {
  if (cropDiameterPx <= 0f || bmpW <= 0f || bmpH <= 0f) return 0f to 0f
  val baseScale = max(cropDiameterPx / bmpW, cropDiameterPx / bmpH)
  val maxX = ((bmpW * baseScale * newScale - cropDiameterPx) / 2f).coerceAtLeast(0f)
  val maxY = ((bmpH * baseScale * newScale - cropDiameterPx) / 2f).coerceAtLeast(0f)
  return x.coerceIn(-maxX, maxX) to y.coerceIn(-maxY, maxY)
}

/**
 * Social-network style circular avatar editor with pinch-to-zoom, pan/drag,
 * double-tap zoom, zoom slider, and exact 512x512 JPEG crop output.
 */
@Composable
fun AvatarCropDialog(
  imageUri: Uri,
  onConfirm: (Uri) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val density = LocalDensity.current
  val scope = rememberCoroutineScope()
  val strings = LocalUGymStrings.current

  var bitmap by remember(imageUri) { mutableStateOf<Bitmap?>(null) }
  var isLoading by remember(imageUri) { mutableStateOf(true) }
  var isSaving by remember { mutableStateOf(false) }
  var errorMessage by remember(imageUri) { mutableStateOf<String?>(null) }

  var scale by remember(imageUri) { mutableFloatStateOf(1f) }
  var offsetX by remember(imageUri) { mutableFloatStateOf(0f) }
  var offsetY by remember(imageUri) { mutableFloatStateOf(0f) }
  var measuredCropPx by remember { mutableFloatStateOf(0f) }

  LaunchedEffect(imageUri) {
    isLoading = true
    errorMessage = null
    bitmap = withContext(Dispatchers.IO) { decodeOrientedBitmap(context, imageUri, maxDim = 1600) }
    if (bitmap == null) {
      errorMessage = strings.cropDecodeError
    }
    isLoading = false
  }

  Dialog(
    onDismissRequest = { if (!isSaving) onDismiss() },
    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .background(Color(0xFF0A0B0D)),
    ) {
      // Top Bar
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = { if (!isSaving) onDismiss() },
          enabled = !isSaving,
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = strings.closeButton,
            tint = Color.White,
          )
        }
        Text(
          text = strings.cropPhotoTitle,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
        )
        val canReset = !isSaving && (scale != 1f || offsetX != 0f || offsetY != 0f)
        IconButton(
          onClick = {
            scale = 1f
            offsetX = 0f
            offsetY = 0f
          },
          enabled = canReset,
        ) {
          Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = strings.cropResetDesc,
            tint = if (canReset) Color.White else Color.White.copy(alpha = 0.35f),
          )
        }
      }

      // Interactive Crop Stage
      BoxWithConstraints(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        val stageW = with(density) { maxWidth.toPx() }
        val stageH = with(density) { maxHeight.toPx() }
        val cropDiameterPx = (min(stageW, stageH) - with(density) { 48.dp.toPx() }).coerceAtLeast(200f)
        measuredCropPx = cropDiameterPx

        val bmp = bitmap
        if (isLoading) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        } else if (bmp == null) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = errorMessage ?: strings.cropDecodeError,
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.85f),
              textAlign = TextAlign.Center,
            )
            UGymSecondaryButton(
              text = strings.closeButton,
              onClick = onDismiss,
            )
          }
        } else {
          val bmpW = bmp.width.toFloat()
          val bmpH = bmp.height.toFloat()
          val baseScale = max(cropDiameterPx / bmpW, cropDiameterPx / bmpH)
          val baseDisplayW = bmpW * baseScale
          val baseDisplayH = bmpH * baseScale

          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .pointerInput(bmp, isSaving, cropDiameterPx) {
                  if (isSaving) return@pointerInput
                  detectTransformGestures { _, pan, zoom, _ ->
                    val nextScale = (scale * zoom).coerceIn(1f, 4f)
                    val (cx, cy) = clampCropOffsets(bmpW, bmpH, cropDiameterPx, nextScale, offsetX + pan.x, offsetY + pan.y)
                    scale = nextScale
                    offsetX = cx
                    offsetY = cy
                  }
                }
                .pointerInput(bmp, isSaving, cropDiameterPx) {
                  if (isSaving) return@pointerInput
                  detectTapGestures(
                    onDoubleTap = {
                      val nextScale = if (scale > 1.3f) 1f else 2.2f
                      val (cx, cy) = clampCropOffsets(bmpW, bmpH, cropDiameterPx, nextScale, offsetX, offsetY)
                      scale = nextScale
                      offsetX = cx
                      offsetY = cy
                    },
                  )
                },
            contentAlignment = Alignment.Center,
          ) {
            val imageBitmap = remember(bmp) { bmp.asImageBitmap() }
            Image(
              bitmap = imageBitmap,
              contentDescription = null,
              contentScale = ContentScale.FillBounds,
              modifier =
                Modifier
                  .size(
                    width = with(density) { baseDisplayW.toDp() },
                    height = with(density) { baseDisplayH.toDp() },
                  )
                  .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offsetX
                    translationY = offsetY
                  },
            )

            // Circular Dark Scrim + Crisp White Ring + Subtle 3x3 Grid
            Canvas(
              modifier =
                Modifier
                  .fillMaxSize()
                  .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
            ) {
              val radius = cropDiameterPx / 2f
              val center = Offset(size.width / 2f, size.height / 2f)

              drawRect(color = Color.Black.copy(alpha = 0.66f))
              drawCircle(
                color = Color.Transparent,
                radius = radius,
                center = center,
                blendMode = BlendMode.Clear,
              )

              val guideColor = Color.White.copy(alpha = 0.20f)
              val guideStrokePx = 0.75.dp.toPx()
              val third = cropDiameterPx / 3f
              val left = center.x - radius
              val top = center.y - radius
              for (i in 1..2) {
                val x = left + third * i
                val dy = kotlin.math.sqrt((radius * radius - (x - center.x) * (x - center.x)).coerceAtLeast(0f))
                drawLine(
                  color = guideColor,
                  start = Offset(x, center.y - dy),
                  end = Offset(x, center.y + dy),
                  strokeWidth = guideStrokePx,
                )
                val y = top + third * i
                val dx = kotlin.math.sqrt((radius * radius - (y - center.y) * (y - center.y)).coerceAtLeast(0f))
                drawLine(
                  color = guideColor,
                  start = Offset(center.x - dx, y),
                  end = Offset(center.x + dx, y),
                  strokeWidth = guideStrokePx,
                )
              }

              drawCircle(
                color = Color.White.copy(alpha = 0.88f),
                radius = radius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx()),
              )
            }
          }
        }
      }

      // Bottom Zoom Slider + Actions
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (errorMessage != null && bitmap != null) {
          Text(
            text = errorMessage!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        if (bitmap != null) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "1×",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.72f),
            )
            Slider(
              value = scale,
              enabled = !isSaving,
              onValueChange = { nextScale ->
                val bmp = bitmap ?: return@Slider
                val cropPx = measuredCropPx
                if (cropPx <= 0f) return@Slider
                scale = nextScale
                val (cx, cy) = clampCropOffsets(bmp.width.toFloat(), bmp.height.toFloat(), cropPx, nextScale, offsetX, offsetY)
                offsetX = cx
                offsetY = cy
              },
              valueRange = 1f..4f,
              colors =
                SliderDefaults.colors(
                  thumbColor = MaterialTheme.colorScheme.primary,
                  activeTrackColor = MaterialTheme.colorScheme.primary,
                  inactiveTrackColor = Color.White.copy(alpha = 0.24f),
                ),
              modifier = Modifier.weight(1f),
            )
            Text(
              text = "4×",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.72f),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(
            onClick = { if (!isSaving) onDismiss() },
            enabled = !isSaving,
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text(
              text = strings.cancelButton,
              style = MaterialTheme.typography.labelLarge,
              color = Color.White.copy(alpha = 0.88f),
            )
          }

          Button(
            onClick = {
              val bmp = bitmap ?: return@Button
              if (isSaving) return@Button
              isSaving = true
              errorMessage = null
              scope.launch {
                val croppedUri =
                  withContext(Dispatchers.IO) {
                    cropAvatarToCache(
                      context = context,
                      source = bmp,
                      scale = scale,
                      offsetX = offsetX,
                      offsetY = offsetY,
                      displayCropPx = measuredCropPx.coerceAtLeast(200f),
                    )
                  }
                isSaving = false
                if (croppedUri != null) {
                  onConfirm(croppedUri)
                } else {
                  errorMessage = strings.cropDecodeError
                }
              }
            },
            enabled = bitmap != null && !isSaving,
            shape = CircleShape,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.weight(1.3f).height(48.dp),
          ) {
            if (isSaving) {
              CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
              )
            } else {
              Text(text = strings.cropDoneBtn, style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    }
  }
}

private fun decodeOrientedBitmap(
  context: Context,
  uri: Uri,
  maxDim: Int,
): Bitmap? {
  return runCatching {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    val w = opts.outWidth
    val h = opts.outHeight
    if (w <= 0 || h <= 0) return null

    var sampleSize = 1
    while (max(w, h) / sampleSize > maxDim) {
      sampleSize *= 2
    }

    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val raw =
      context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, decodeOpts)
      } ?: return null

    val orientation =
      runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
          ExifInterface(stream).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL,
          )
        } ?: ExifInterface.ORIENTATION_NORMAL
      }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

    val matrix = Matrix()
    when (orientation) {
      ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
      ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
      ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
      ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
      ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
      ExifInterface.ORIENTATION_TRANSPOSE -> {
        matrix.postRotate(90f)
        matrix.preScale(-1f, 1f)
      }
      ExifInterface.ORIENTATION_TRANSVERSE -> {
        matrix.postRotate(270f)
        matrix.preScale(-1f, 1f)
      }
    }

    if (matrix.isIdentity) {
      raw
    } else {
      val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
      if (rotated != raw) raw.recycle()
      rotated
    }
  }.getOrNull()
}

private fun cropAvatarToCache(
  context: Context,
  source: Bitmap,
  scale: Float,
  offsetX: Float,
  offsetY: Float,
  displayCropPx: Float,
): Uri? {
  return runCatching {
    val outSize = 512
    val outBitmap = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(outBitmap)

    val bmpW = source.width.toFloat()
    val bmpH = source.height.toFloat()
    val baseScale = max(displayCropPx / bmpW, displayCropPx / bmpH)
    val displayedW = bmpW * baseScale * scale
    val displayedH = bmpH * baseScale * scale

    val visibleLeft = (displayedW - displayCropPx) / 2f - offsetX
    val visibleTop = (displayedH - displayCropPx) / 2f - offsetY

    val totalScale = baseScale * scale
    val srcSize = (displayCropPx / totalScale).coerceAtMost(min(bmpW, bmpH))
    val srcLeft = (visibleLeft / totalScale).coerceIn(0f, (bmpW - srcSize).coerceAtLeast(0f))
    val srcTop = (visibleTop / totalScale).coerceIn(0f, (bmpH - srcSize).coerceAtLeast(0f))
    val srcRight = (srcLeft + srcSize).coerceAtMost(bmpW)
    val srcBottom = (srcTop + srcSize).coerceAtMost(bmpH)

    val srcRect = android.graphics.Rect(srcLeft.toInt(), srcTop.toInt(), srcRight.toInt(), srcBottom.toInt())
    val dstRect = RectF(0f, 0f, outSize.toFloat(), outSize.toFloat())
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    canvas.drawBitmap(source, srcRect, dstRect, paint)

    // Remove previous temp crops to prevent unbounded cache growth
    context.cacheDir.listFiles { file ->
      file.name.startsWith("cropped_avatar_") && file.name.endsWith(".jpg")
    }?.forEach { it.delete() }

    val outFile = File(context.cacheDir, "cropped_avatar_${System.currentTimeMillis()}.jpg")
    outFile.outputStream().use { out ->
      outBitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
    }
    outBitmap.recycle()
    Uri.fromFile(outFile)
  }.getOrNull()
}

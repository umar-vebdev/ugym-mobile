package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.i18n.LocalUGymStrings
import com.example.ui.theme.UGymThemeDefaults
import kotlinx.coroutines.delay

enum class FeedbackCategory {
  SUCCESS,
  ERROR,
  WARNING,
  INFO,
}

@Immutable
data class AppFeedbackMessage(
  val message: String,
  val title: String? = null,
  val category: FeedbackCategory = FeedbackCategory.INFO,
  val id: Long = System.nanoTime(),
)

@Immutable
private data class FeedbackPalette(
  val containerColor: Color,
  val contentColor: Color,
  val accentColor: Color,
  val onAccentColor: Color,
  val borderColor: Color,
  val defaultTitle: String,
  val icon: ImageVector,
)

@Composable
private fun feedbackPalette(category: FeedbackCategory): FeedbackPalette {
  val ext = UGymThemeDefaults.extendedColors
  val scheme = MaterialTheme.colorScheme
  val strings = LocalUGymStrings.current
  val cleanSurface = scheme.surface
  return when (category) {
    FeedbackCategory.SUCCESS ->
      FeedbackPalette(
        containerColor = cleanSurface,
        contentColor = scheme.onSurface,
        accentColor = ext.success,
        onAccentColor = ext.onSuccess,
        borderColor = ext.success.copy(alpha = 0.70f),
        defaultTitle = strings.feedbackSuccessTitle,
        icon = Icons.Filled.CheckCircle,
      )
    FeedbackCategory.ERROR ->
      FeedbackPalette(
        containerColor = cleanSurface,
        contentColor = scheme.onSurface,
        accentColor = scheme.error,
        onAccentColor = scheme.onError,
        borderColor = scheme.error.copy(alpha = 0.72f),
        defaultTitle = strings.feedbackErrorTitle,
        icon = Icons.Filled.ErrorOutline,
      )
    FeedbackCategory.WARNING ->
      FeedbackPalette(
        containerColor = cleanSurface,
        contentColor = scheme.onSurface,
        accentColor = ext.warning,
        onAccentColor = ext.onWarning,
        borderColor = ext.warning.copy(alpha = 0.70f),
        defaultTitle = strings.feedbackWarningTitle,
        icon = Icons.Filled.WarningAmber,
      )
    FeedbackCategory.INFO ->
      FeedbackPalette(
        containerColor = cleanSurface,
        contentColor = scheme.onSurface,
        accentColor = scheme.primary,
        onAccentColor = scheme.onPrimary,
        borderColor = scheme.primary.copy(alpha = 0.70f),
        defaultTitle = strings.feedbackInfoTitle,
        icon = Icons.Filled.Info,
      )
  }
}

@Composable
fun UGymToastHost(
  feedback: AppFeedbackMessage?,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  durationMillis: Long? = null,
) {
  var dragOffsetY by remember(feedback?.id) { mutableFloatStateOf(0f) }

  LaunchedEffect(feedback?.id) {
    if (feedback != null) {
      val resolvedDuration =
        durationMillis
          ?: when (feedback.category) {
            FeedbackCategory.ERROR -> 5_200L
            FeedbackCategory.WARNING -> 4_400L
            else -> 3_600L
          }
      delay(resolvedDuration)
      onDismiss()
    }
  }

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(horizontal = 16.dp, vertical = 10.dp),
    contentAlignment = Alignment.TopCenter,
  ) {
    AnimatedVisibility(
      visible = feedback != null,
      enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
      exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
    ) {
      val current = feedback ?: return@AnimatedVisibility
      val liveMode =
        if (current.category == FeedbackCategory.ERROR) LiveRegionMode.Assertive
        else LiveRegionMode.Polite
      UGymFeedbackBanner(
        message = current.message,
        title = current.title,
        category = current.category,
        onDismiss = onDismiss,
        modifier =
          Modifier
            .widthIn(max = 560.dp)
            .graphicsLayer { translationY = dragOffsetY.coerceAtMost(0f) }
            .semantics { liveRegion = liveMode }
            .pointerInput(current.id) {
              detectVerticalDragGestures(
                onDragEnd = {
                  if (dragOffsetY < -48f) {
                    onDismiss()
                  } else {
                    dragOffsetY = 0f
                  }
                },
                onDragCancel = { dragOffsetY = 0f },
                onVerticalDrag = { _, dragAmount ->
                  dragOffsetY = (dragOffsetY + dragAmount).coerceAtMost(0f)
                },
              )
            },
      )
    }
  }
}

@Composable
fun UGymFeedbackBanner(
  message: String,
  category: FeedbackCategory,
  modifier: Modifier = Modifier,
  title: String? = null,
  onDismiss: (() -> Unit)? = null,
) {
  val palette = feedbackPalette(category)
  val strings = LocalUGymStrings.current
  val maxMsgLines = if (category == FeedbackCategory.ERROR) 5 else 3

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = palette.containerColor,
    border = BorderStroke(1.dp, palette.borderColor),
    shadowElevation = if (onDismiss != null) 8.dp else 0.dp,
  ) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = if (onDismiss != null) 4.dp else 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = palette.icon,
        contentDescription = null,
        tint = palette.accentColor,
        modifier = Modifier.size(22.dp),
      )

      Column(
        modifier = Modifier.weight(1f).padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = title ?: palette.defaultTitle,
          style = MaterialTheme.typography.labelLarge,
          color = palette.contentColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = message,
          style = MaterialTheme.typography.bodySmall,
          color = palette.contentColor.copy(alpha = 0.88f),
          maxLines = maxMsgLines,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (onDismiss != null) {
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.size(48.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.Close,
            contentDescription = strings.closeButton,
            tint = palette.contentColor.copy(alpha = 0.78f),
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
fun UGymPopupDialog(
  title: String,
  category: FeedbackCategory,
  confirmText: String,
  cancelText: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
  description: String? = null,
  iconOverride: ImageVector? = null,
  isConfirmLoading: Boolean = false,
  content: (@Composable () -> Unit)? = null,
) {
  val palette = feedbackPalette(category)

  Dialog(
    onDismissRequest = { if (!isConfirmLoading) onDismiss() },
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier =
        Modifier
          .fillMaxWidth()
          .imePadding()
          .padding(horizontal = 24.dp, vertical = 16.dp)
          .widthIn(max = 420.dp),
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, palette.borderColor),
      shadowElevation = 10.dp,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Surface(
          modifier = Modifier.size(48.dp),
          shape = CircleShape,
          color = Color.Transparent,
          border = BorderStroke(1.dp, palette.borderColor),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = iconOverride ?: palette.icon,
              contentDescription = null,
              tint = palette.accentColor,
              modifier = Modifier.size(24.dp),
            )
          }
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          if (!description.isNullOrBlank()) {
            Text(
              text = description,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }

        if (content != null) {
          content()
        }

        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          UGymSecondaryButton(
            text = cancelText,
            onClick = onDismiss,
            enabled = !isConfirmLoading,
            modifier = Modifier.weight(1f),
          )

          Button(
            onClick = onConfirm,
            enabled = !isConfirmLoading,
            modifier = Modifier.weight(1f).height(48.dp),
            shape = CircleShape,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = palette.accentColor,
                contentColor = palette.onAccentColor,
              ),
            contentPadding = PaddingValues(horizontal = 12.dp),
          ) {
            if (isConfirmLoading) {
              CircularProgressIndicator(
                color = palette.onAccentColor,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
              )
            } else {
              Text(
                text = confirmText,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }
      }
    }
  }
}

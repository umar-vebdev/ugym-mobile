package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
  val iconBgColor: Color,
  val borderColor: Color,
  val defaultTitle: String,
  val icon: ImageVector,
)

@Composable
private fun feedbackPalette(category: FeedbackCategory): FeedbackPalette {
  val ext = UGymThemeDefaults.extendedColors
  val scheme = MaterialTheme.colorScheme
  val cardBg = if (ext.isDark) Color(0xFF181B20) else scheme.surfaceContainerLowest
  return when (category) {
    FeedbackCategory.SUCCESS ->
      FeedbackPalette(
        containerColor = if (ext.isDark) Color(0xFF15251D) else ext.successContainer,
        contentColor = if (ext.isDark) Color(0xFFE4E6EB) else ext.onSuccessContainer,
        accentColor = ext.success,
        onAccentColor = ext.onSuccess,
        iconBgColor = ext.success.copy(alpha = 0.16f),
        borderColor = ext.successBorder,
        defaultTitle = "Готово",
        icon = Icons.Filled.CheckCircle,
      )
    FeedbackCategory.ERROR ->
      FeedbackPalette(
        containerColor = if (ext.isDark) Color(0xFF281619) else scheme.errorContainer,
        contentColor = if (ext.isDark) Color(0xFFE4E6EB) else scheme.onErrorContainer,
        accentColor = scheme.primary,
        onAccentColor = scheme.onPrimary,
        iconBgColor = scheme.primary.copy(alpha = 0.16f),
        borderColor = ext.accentSoftBorder,
        defaultTitle = "Ошибка",
        icon = Icons.Filled.ErrorOutline,
      )
    FeedbackCategory.WARNING ->
      FeedbackPalette(
        containerColor = if (ext.isDark) Color(0xFF261F14) else ext.warningContainer,
        contentColor = if (ext.isDark) Color(0xFFE4E6EB) else ext.onWarningContainer,
        accentColor = ext.warning,
        onAccentColor = ext.onWarning,
        iconBgColor = ext.warning.copy(alpha = 0.16f),
        borderColor = ext.warningBorder,
        defaultTitle = "Внимание",
        icon = Icons.Filled.WarningAmber,
      )
    FeedbackCategory.INFO ->
      FeedbackPalette(
        containerColor = cardBg,
        contentColor = scheme.onSurface,
        accentColor = scheme.primary,
        onAccentColor = scheme.onPrimary,
        iconBgColor = ext.accentIconBg,
        borderColor = ext.accentSoftBorder,
        defaultTitle = "Уведомление",
        icon = Icons.Filled.Info,
      )
  }
}

@Composable
fun UGymToastHost(
  feedback: AppFeedbackMessage?,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  durationMillis: Long = 3_600L,
) {
  LaunchedEffect(feedback?.id) {
    if (feedback != null) {
      delay(durationMillis)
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
      UGymFeedbackBanner(
        message = current.message,
        title = current.title,
        category = current.category,
        onDismiss = onDismiss,
        modifier = Modifier.widthIn(max = 560.dp),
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

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = palette.containerColor,
    border = BorderStroke(1.dp, palette.borderColor),
    shadowElevation = if (onDismiss != null) 8.dp else 0.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(palette.iconBgColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = palette.icon,
          contentDescription = null,
          tint = palette.accentColor,
          modifier = Modifier.size(20.dp),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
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
          color = palette.contentColor.copy(alpha = 0.85f),
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (onDismiss != null) {
        Box(
          modifier =
            Modifier
              .size(32.dp)
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 18.dp, color = palette.accentColor),
                role = Role.Button,
                onClick = onDismiss,
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.Close,
            contentDescription = "Закрыть",
            tint = palette.contentColor.copy(alpha = 0.7f),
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
  content: (@Composable () -> Unit)? = null,
) {
  val palette = feedbackPalette(category)

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp)
          .widthIn(max = 420.dp),
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLowest,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      shadowElevation = 10.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier =
            Modifier
              .size(52.dp)
              .clip(CircleShape)
              .background(palette.iconBgColor),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = iconOverride ?: palette.icon,
            contentDescription = null,
            tint = palette.accentColor,
            modifier = Modifier.size(26.dp),
          )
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
          OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.weight(1f).height(46.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
              ),
            contentPadding = PaddingValues(horizontal = 12.dp),
          ) {
            Text(
              text = cancelText,
              style = MaterialTheme.typography.labelLarge,
              textAlign = TextAlign.Center,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          Button(
            onClick = onConfirm,
            modifier = Modifier.weight(1f).height(46.dp),
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = palette.accentColor,
                contentColor = palette.onAccentColor,
              ),
            contentPadding = PaddingValues(horizontal = 12.dp),
          ) {
            Text(
              text = confirmText,
              style = MaterialTheme.typography.labelLarge,
              textAlign = TextAlign.Center,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
    }
  }
}

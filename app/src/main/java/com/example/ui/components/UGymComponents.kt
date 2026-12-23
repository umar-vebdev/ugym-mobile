package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import coil.compose.AsyncImage
import com.example.domain.model.AppNotification
import com.example.ui.i18n.UGymStrings
import com.example.ui.navigation.BottomNavTab
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults

@Composable
fun UGymTopBar(
  title: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  subtitleAbove: Boolean = false,
  subtitleColor: Color? = null,
  leading: (@Composable () -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.statusBars),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f).padding(end = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (leading != null) {
            leading()
          }
          Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            if (!subtitle.isNullOrBlank() && subtitleAbove) {
              Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = subtitleColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text = title,
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank() && !subtitleAbove) {
              Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = subtitleColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          content = actions,
        )
      }
    }
    HorizontalDivider(thickness = 0.75.dp, color = MaterialTheme.colorScheme.outlineVariant)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UGymNotificationsSheet(
  title: String,
  notifications: List<AppNotification>,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      if (notifications.isEmpty()) {
        Text(
          text = "Пока нет уведомлений",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(vertical = 18.dp),
        )
      } else {
        Column(modifier = Modifier.fillMaxWidth()) {
          notifications.forEachIndexed { idx, notification ->
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = notification.title,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Text(
                  text = notification.timeLabel,
                  style = MonoTextStyles.small,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = notification.body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (idx < notifications.lastIndex) {
              HorizontalDivider(thickness = 0.75.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
          }
        }
      }
    }
  }
}

@Composable
fun UGymCard(
  modifier: Modifier = Modifier,
  borderColor: Color? = null,
  containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
  onClick: (() -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  val shape = RoundedCornerShape(16.dp)
  val clickModifier =
    if (onClick != null) {
      Modifier.clickable(role = Role.Button, onClick = onClick)
    } else {
      Modifier
    }
  val resolvedBorder = BorderStroke(0.75.dp, borderColor ?: MaterialTheme.colorScheme.outlineVariant)
  Surface(
    modifier = modifier.clip(shape).then(clickModifier),
    shape = shape,
    color = containerColor,
    shadowElevation = 0.dp,
    border = resolvedBorder,
    content = content,
  )
}

@Composable
fun StatusPill(
  text: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
  borderColor: Color = contentColor.copy(alpha = 0.30f),
  dotColor: Color? = null,
  leadingIcon: ImageVector? = null,
) {
  Row(
    modifier =
      modifier
        .clip(CircleShape)
        .background(containerColor)
        .border(1.dp, borderColor, CircleShape)
        .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    if (leadingIcon != null) {
      Icon(
        imageVector = leadingIcon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(13.dp),
      )
    } else if (dotColor != null) {
      Box(
        modifier =
          Modifier
            .size(6.dp)
            .clip(CircleShape)
            .background(dotColor),
      )
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = contentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun SuccessBadge(
  text: String,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  overPhoto: Boolean = false,
) {
  val ext = UGymThemeDefaults.extendedColors
  val accent = ext.success
  val bg = if (overPhoto) ext.photoOverlayBg else Color.Transparent
  val border = if (overPhoto) accent.copy(alpha = 0.45f) else ext.successBorder
  StatusPill(
    text = text,
    containerColor = bg,
    contentColor = accent,
    borderColor = border,
    dotColor = null,
    modifier = modifier,
    leadingIcon = leadingIcon,
  )
}

@Composable
fun WarningBadge(
  text: String,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
) {
  val ext = UGymThemeDefaults.extendedColors
  StatusPill(
    text = text,
    containerColor = Color.Transparent,
    contentColor = ext.warning,
    borderColor = ext.warningBorder,
    dotColor = null,
    modifier = modifier,
    leadingIcon = leadingIcon,
  )
}

@Composable
fun AccentBadge(
  text: String,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
) {
  val ext = UGymThemeDefaults.extendedColors
  StatusPill(
    text = text,
    containerColor = Color.Transparent,
    contentColor = MaterialTheme.colorScheme.primary,
    borderColor = ext.accentSoftBorder,
    dotColor = null,
    modifier = modifier,
    leadingIcon = leadingIcon,
  )
}

@Composable
fun PhotoOverlayPill(
  text: String,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  iconTint: Color = MaterialTheme.colorScheme.primary,
  textColor: Color = Color(0xFFF3F2EF),
  borderColor: Color = Color(0x2EFFFFFF),
  mono: Boolean = true,
) {
  Row(
    modifier =
      modifier
        .clip(CircleShape)
        .background(Color(0xC2121315))
        .border(0.75.dp, borderColor, CircleShape)
        .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    if (leadingIcon != null) {
      Icon(
        imageVector = leadingIcon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(13.dp),
      )
    }
    Text(
      text = text,
      style = if (mono) MonoTextStyles.small else MaterialTheme.typography.labelSmall,
      color = textColor,
      maxLines = 1,
    )
  }
}

@Composable
fun UGymCircleIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  tint: Color = MaterialTheme.colorScheme.onSurface,
  containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
  badgeCount: Int = 0,
) {
  Box(modifier = modifier) {
    IconButton(
      onClick = onClick,
      modifier = Modifier.size(40.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = contentDescription,
          tint = tint,
          modifier = Modifier.size(18.dp),
        )
      }
    }
    if (badgeCount > 0) {
      Box(
        modifier =
          Modifier
            .align(Alignment.TopEnd)
            .offset(x = 2.dp, y = (-2).dp)
            .size(18.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = badgeCount.toString(),
          style = MonoTextStyles.small,
          color = MaterialTheme.colorScheme.onPrimary,
        )
      }
    }
  }
}

@Composable
fun LanguageTogglePill(
  currentCode: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  Box(
    modifier =
      modifier
        .testTag("language_toggle_button")
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .clickable(role = Role.Button, onClick = onClick)
        .padding(
          horizontal = if (compact) 11.dp else 13.dp,
          vertical = 8.dp,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = currentCode,
      style = if (compact) MonoTextStyles.small else MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun HeaderActionPill(
  text: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  iconTint: Color = MaterialTheme.colorScheme.primary,
  accentOutlined: Boolean = false,
) {
  val ext = UGymThemeDefaults.extendedColors
  Surface(
    modifier =
      modifier
        .clip(CircleShape)
        .clickable(role = Role.Button, onClick = onClick),
    shape = CircleShape,
    color = if (accentOutlined) Color(0x40000000) else MaterialTheme.colorScheme.surfaceContainerLow,
    border =
      BorderStroke(
        1.dp,
        if (accentOutlined) ext.accentSoftBorder else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = if (accentOutlined) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun SlidingPillSwitcher(
  items: List<String>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
  pagerPosition: Float? = null,
  compact: Boolean = true,
) {
  if (items.isEmpty()) return
  val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
  val density = LocalDensity.current
  val tabBounds = remember(items.size) { Array(items.size) { 0f to 0f } }
  var measuredVersion by remember(items.size) { mutableIntStateOf(0) }

  // Target pill left & width either from live pager position or selectedIndex
  val (targetX, targetW) =
    remember(safeIndex, pagerPosition, measuredVersion) {
      if (pagerPosition != null && items.size > 1) {
        val clamped = pagerPosition.coerceIn(0f, (items.size - 1).toFloat())
        val lo = clamped.toInt().coerceIn(0, items.lastIndex)
        val hi = (lo + 1).coerceIn(0, items.lastIndex)
        val frac = clamped - lo
        val (x1, w1) = tabBounds[lo]
        val (x2, w2) = tabBounds[hi]
        (x1 + (x2 - x1) * frac) to (w1 + (w2 - w1) * frac)
      } else {
        tabBounds[safeIndex]
      }
    }

  val animatedX by
    animateFloatAsState(
      targetValue = targetX,
      animationSpec =
        if (pagerPosition != null) {
          snap()
        } else {
          spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
        },
      label = "sliding_pill_x",
    )
  val animatedW by
    animateFloatAsState(
      targetValue = targetW,
      animationSpec =
        if (pagerPosition != null) {
          snap()
        } else {
          spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
        },
      label = "sliding_pill_w",
    )

  val pillHeight = if (compact) 28.dp else 36.dp
  val horizontalPad = if (compact) 12.dp else 16.dp
  val ext = UGymThemeDefaults.extendedColors

  Box(
    modifier =
      modifier
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
        .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
        .padding(3.dp),
  ) {
    if (animatedW > 1f) {
      Box(
        modifier =
          Modifier
            .offset { IntOffset(animatedX.roundToInt(), 0) }
            .width(with(density) { animatedW.toDp() })
            .height(pillHeight)
            .clip(CircleShape)
            .background(ext.ctaContainer),
      )
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      items.forEachIndexed { idx, label ->
        val active =
          if (pagerPosition != null) {
            pagerPosition.roundToInt().coerceIn(0, items.lastIndex) == idx
          } else {
            idx == safeIndex
          }
        val textColor by
          animateColorAsState(
            targetValue =
              if (active) {
                ext.onCtaContainer
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
            animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
            label = "sliding_pill_text_$idx",
          )

        Box(
          modifier =
            Modifier
              .height(pillHeight)
              .onGloballyPositioned { coords ->
                val x = coords.positionInParent().x
                val w = coords.size.width.toFloat()
                if (tabBounds[idx].first != x || tabBounds[idx].second != w) {
                  tabBounds[idx] = x to w
                  measuredVersion++
                }
              }
              .clip(CircleShape)
              .semantics { selected = active }
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
              ) { onSelect(idx) }
              .padding(horizontal = horizontalPad),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = label,
            style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
            color = textColor,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
fun SegmentedTabBar(
  tabs: List<String>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
  useBorderedTrack: Boolean = true,
) {
  val safeIndex = selectedIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))
  val tabHeight = 42.dp

  Column(modifier = modifier.fillMaxWidth()) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
      val count = tabs.size.coerceAtLeast(1)
      val slotWidth = maxWidth / count
      val indicatorWidth = (slotWidth * 0.56f).coerceIn(36.dp, 76.dp)
      val indicatorOffset by
        animateDpAsState(
          targetValue = slotWidth * safeIndex + (slotWidth - indicatorWidth) / 2f,
          animationSpec =
            spring(
              dampingRatio = Spring.DampingRatioNoBouncy,
              stiffness = Spring.StiffnessMediumLow,
            ),
          label = "x_tab_indicator_offset",
        )

      Row(modifier = Modifier.fillMaxWidth()) {
        tabs.forEachIndexed { index, title ->
          val active = index == safeIndex
          val textColor by
            animateColorAsState(
              targetValue =
                if (active) {
                  MaterialTheme.colorScheme.onSurface
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
              animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
              label = "x_tab_text_color_$index",
            )
          Box(
            modifier =
              Modifier
                .weight(1f)
                .height(tabHeight)
                .semantics { selected = active }
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  role = Role.Tab,
                ) { onSelect(index) }
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = title,
              style = MaterialTheme.typography.labelLarge,
              color = textColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      // Signature X Blue sliding underline pill
      Box(
        modifier =
          Modifier
            .align(Alignment.BottomStart)
            .offset(x = indicatorOffset)
            .width(indicatorWidth)
            .height(3.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
      )
    }
    HorizontalDivider(thickness = 0.75.dp, color = MaterialTheme.colorScheme.outlineVariant)
  }
}

@Composable
fun DirectionalTabContent(
  selectedIndex: Int,
  modifier: Modifier = Modifier,
  label: String = "directional_tab_content",
  content: @Composable (Int) -> Unit,
) {
  AnimatedContent(
    targetState = selectedIndex,
    modifier = modifier,
    transitionSpec = {
      val forward = targetState > initialState
      val enter =
        slideInHorizontally(
          animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
          initialOffsetX = { fullWidth -> if (forward) fullWidth else -fullWidth },
        )
      val exit =
        slideOutHorizontally(
          animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
          targetOffsetX = { fullWidth -> if (forward) -fullWidth else fullWidth },
        )
      (enter togetherWith exit).using(SizeTransform(clip = false))
    },
    label = label,
    content = { tab -> content(tab) },
  )
}

@Composable
fun AsyncOrLocalImage(
  @DrawableRes localRes: Int?,
  remoteUrl: String?,
  contentDescription: String,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
  fallbackInitials: String? = null,
) {
  when {
    !remoteUrl.isNullOrBlank() ->
      AsyncImage(
        model = remoteUrl,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        placeholder = localRes?.let { painterResource(it) },
        error = localRes?.let { painterResource(it) },
      )
    localRes != null ->
      Image(
        painter = painterResource(localRes),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
      )
    !fallbackInitials.isNullOrBlank() ->
      Box(
        modifier = modifier.background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = fallbackInitials,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
    else ->
      Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
      )
  }
}

fun initialsFor(fullName: String): String {
  val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
  return when {
    parts.isEmpty() -> "?"
    parts.size == 1 -> parts[0].take(1).uppercase()
    else -> (parts[0].take(1) + parts[1].take(1)).uppercase()
  }
}

@Composable
fun UGymBottomBar(
  selectedTab: BottomNavTab,
  strings: UGymStrings,
  onSelectTab: (BottomNavTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptic = LocalHapticFeedback.current
  val density = LocalDensity.current
  val tabs = BottomNavTab.entries
  val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
  val latestOnSelectTab by rememberUpdatedState(onSelectTab)

  var isDragging by remember { mutableStateOf(false) }
  var dragOffsetPx by remember { mutableFloatStateOf(0f) }
  var hoveredIndex by remember(selectedIndex) { mutableIntStateOf(selectedIndex) }
  val activeVisualIndex = if (isDragging) hoveredIndex else selectedIndex

  val ext = UGymThemeDefaults.extendedColors

  // Floating rounded island dock with smooth draggable capsule indicator
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 14.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
      shape = CircleShape,
      color = if (ext.isDark) Color(0xF20D0F12) else Color(0xF7FFFFFF),
      border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
      shadowElevation = if (ext.isDark) 0.dp else 8.dp,
    ) {
      BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().padding(5.dp),
      ) {
        val count = tabs.size
        val slotWidthDp = maxWidth / count
        val slotWidthPx = with(density) { slotWidthDp.toPx() }
        val maxOffsetPx = (slotWidthPx * (count - 1)).coerceAtLeast(0f)
        val targetOffsetPx = if (isDragging) dragOffsetPx else selectedIndex * slotWidthPx

        val animatedOffsetPx by
          animateFloatAsState(
            targetValue = targetOffsetPx,
            animationSpec =
              if (isDragging) {
                snap()
              } else {
                spring(
                  dampingRatio = Spring.DampingRatioLowBouncy,
                  stiffness = Spring.StiffnessMedium,
                )
              },
            label = "island_dock_offset",
          )

        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(54.dp)
              .pointerInput(count, slotWidthPx) {
                detectHorizontalDragGestures(
                  onDragStart = { startOffset ->
                    isDragging = true
                    val clamped = (startOffset.x - slotWidthPx / 2f).coerceIn(0f, maxOffsetPx)
                    dragOffsetPx = clamped
                    val idx = ((clamped + slotWidthPx / 2f) / slotWidthPx).toInt().coerceIn(0, count - 1)
                    hoveredIndex = idx
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  },
                  onHorizontalDrag = { change, dragAmount ->
                    change.consume()
                    dragOffsetPx = (dragOffsetPx + dragAmount).coerceIn(0f, maxOffsetPx)
                    val idx = ((dragOffsetPx + slotWidthPx / 2f) / slotWidthPx).toInt().coerceIn(0, count - 1)
                    if (idx != hoveredIndex) {
                      hoveredIndex = idx
                      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                  },
                  onDragEnd = {
                    val targetTab = tabs[hoveredIndex.coerceIn(0, count - 1)]
                    isDragging = false
                    latestOnSelectTab(targetTab)
                  },
                  onDragCancel = {
                    isDragging = false
                  },
                )
              },
        ) {
          // Concentric full-capsule indicator (R_inner = R_outer - 5dp)
          Box(
            modifier =
              Modifier
                .offset { IntOffset(animatedOffsetPx.roundToInt(), 0) }
                .width(slotWidthDp)
                .height(54.dp)
                .clip(CircleShape)
                .background(
                  if (isDragging) MaterialTheme.colorScheme.surfaceContainerLow
                  else Color.Transparent,
                )
                .border(
                  width = 1.dp,
                  color = ext.accentSoftBorder,
                  shape = CircleShape,
                ),
          )

          Row(
            modifier = Modifier.fillMaxWidth().height(54.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            tabs.forEachIndexed { idx, tab ->
              val isActive = idx == activeVisualIndex
              val (label, icon, tag) =
                when (tab) {
                  BottomNavTab.HOME ->
                    Triple(
                      strings.navHome,
                      if (isActive) Icons.Filled.Home else Icons.Outlined.Home,
                      "nav_home",
                    )
                  BottomNavTab.GYMS ->
                    Triple(
                      strings.navGyms,
                      if (isActive) Icons.Filled.Explore else Icons.Outlined.Explore,
                      "nav_gyms",
                    )
                  BottomNavTab.CHECK_IN ->
                    Triple(
                      strings.navCheckIn,
                      if (isActive) Icons.Filled.QrCodeScanner else Icons.Outlined.QrCodeScanner,
                      "nav_check_in",
                    )
                  BottomNavTab.DIARY ->
                    Triple(
                      strings.navDiary,
                      if (isActive) Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter,
                      "nav_diary",
                    )
                  BottomNavTab.PROFILE ->
                    Triple(
                      strings.navProfile,
                      if (isActive) Icons.Filled.Person else Icons.Outlined.Person,
                      "nav_profile",
                    )
                }

              BottomNavItem(
                label = label,
                icon = icon,
                selected = isActive,
                onClick = { onSelectTab(tab) },
                testTag = tag,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RowScope.BottomNavItem(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val color by
    animateColorAsState(
      targetValue =
        if (selected) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
      animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
      label = "nav_item_color_$testTag",
    )
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val pressScale by animateFloatAsState(if (pressed) 0.92f else 1f, label = "nav_item_scale")

  Column(
    modifier =
      Modifier
        .weight(1f)
        .height(54.dp)
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
        }
        .clip(CircleShape)
        .testTag(testTag)
        .semantics { this.selected = selected }
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          role = Role.Tab,
          onClick = onClick,
        )
        .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = color,
      modifier = Modifier.size(19.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 11.sp),
      color = color,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

/**
 * Crisp dynamic QR matrix renderer matching the Figma dark/light QR visual
 * and rotating deterministic data modules each 60-second cycle seed.
 */
@Composable
fun DynamicQrMatrixCanvas(
  seed: Int,
  modifier: Modifier = Modifier,
  payload: String? = null,
  foregroundColor: Color = Color(0xFFE4E6EB),
) {
  val fg = foregroundColor
  val effectiveSeed = if (!payload.isNullOrBlank()) payload.hashCode() else seed
  Canvas(modifier = modifier) {
    val scale = size.width / 120f
    val strokeW = 4.5f * scale

    fun drawFinder(x: Float, y: Float) {
      drawRect(
        color = fg,
        topLeft = Offset(x * scale, y * scale),
        size = Size(28f * scale, 28f * scale),
        style = Stroke(width = strokeW),
      )
      drawRect(
        color = fg,
        topLeft = Offset((x + 8f) * scale, (y + 8f) * scale),
        size = Size(12f * scale, 12f * scale),
      )
    }

    drawFinder(8f, 8f)
    drawFinder(84f, 8f)
    drawFinder(8f, 84f)

    val cell = 6f
    for (row in 0..15) {
      for (col in 0..15) {
        val x = 10f + col * cell
        val y = 10f + row * cell
        val inTopLeft = row < 5 && col < 5
        val inTopRight = row < 5 && col > 10
        val inBottomLeft = row > 10 && col < 5
        if (inTopLeft || inTopRight || inBottomLeft) continue

        val hash = ((row * 31 + col * 17 + effectiveSeed * 13) xor (row * col + effectiveSeed * 7)) and 0xFF
        if (hash % 2 == 0 || (row == 6 && col % 2 == 0) || (col == 6 && row % 2 == 0)) {
          drawRect(
            color = fg,
            topLeft = Offset(x * scale, y * scale),
            size = Size((cell - 0.5f) * scale, (cell - 0.5f) * scale),
          )
        }
      }
    }
  }
}


@Composable
fun UGymFormSheetHeader(
  title: String,
  subtitle: String? = null,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.headlineMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    if (!subtitle.isNullOrBlank()) {
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    HorizontalDivider(
      modifier = Modifier.padding(top = 10.dp),
      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
    )
  }
}

@Composable
fun UGymFormSection(
  title: String,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = title.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    content()
  }
}

@Composable
fun UGymFormField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  label: String? = null,
  placeholder: String? = null,
  leadingIcon: ImageVector? = null,
  keyboardType: KeyboardType = KeyboardType.Text,
  visualTransformation: VisualTransformation = VisualTransformation.None,
  singleLine: Boolean = true,
  fieldModifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    if (!label.isNullOrBlank()) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      placeholder =
        if (!placeholder.isNullOrBlank()) {
          {
            Text(
              text = placeholder,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        } else {
          null
        },
      leadingIcon =
        if (leadingIcon != null) {
          {
            Icon(
              imageVector = leadingIcon,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(19.dp),
            )
          }
        } else {
          null
        },
      singleLine = singleLine,
      keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
      visualTransformation = visualTransformation,
      shape = RoundedCornerShape(12.dp),
      textStyle = MaterialTheme.typography.bodyMedium,
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          focusedTextColor = MaterialTheme.colorScheme.onSurface,
          unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
          cursorColor = MaterialTheme.colorScheme.primary,
        ),
      modifier = Modifier.fillMaxWidth().then(fieldModifier),
    )
  }
}

@Composable
fun UGymFormActions(
  cancelText: String,
  confirmText: String,
  onCancel: () -> Unit,
  onConfirm: () -> Unit,
  confirmEnabled: Boolean = true,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(top = 6.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    UGymSecondaryButton(
      text = cancelText,
      onClick = onCancel,
      modifier = Modifier.weight(1f),
    )
    UGymPrimaryButton(
      text = confirmText,
      onClick = onConfirm,
      enabled = confirmEnabled,
      modifier = Modifier.weight(1.25f),
    )
  }
}

/**
 * Signature X monochrome inverse CTA pill button (white on dark, black on light)
 * with subtle press-scale animation and haptic feedback.
 */
@Composable
fun UGymPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null,
  height: androidx.compose.ui.unit.Dp = 46.dp,
) {
  val ext = UGymThemeDefaults.extendedColors
  val haptic = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(if (pressed && enabled) 0.97f else 1f, label = "cta_scale")

  Button(
    onClick = {
      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
      onClick()
    },
    enabled = enabled,
    interactionSource = interactionSource,
    shape = CircleShape,
    colors =
      ButtonDefaults.buttonColors(
        containerColor = ext.ctaContainer,
        contentColor = ext.onCtaContainer,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
      ),
    contentPadding = PaddingValues(horizontal = 16.dp),
    modifier =
      modifier
        .height(height)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        },
  ) {
    if (leadingIcon != null) {
      Icon(
        imageVector = leadingIcon,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

/**
 * Signature X outlined pill secondary button.
 */
@Composable
fun UGymSecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null,
  iconTint: Color = MaterialTheme.colorScheme.onSurface,
  height: androidx.compose.ui.unit.Dp = 46.dp,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(if (pressed && enabled) 0.97f else 1f, label = "sec_cta_scale")

  Surface(
    modifier =
      modifier
        .height(height)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(CircleShape)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(),
          enabled = enabled,
          role = Role.Button,
          onClick = onClick,
        ),
    shape = CircleShape,
    color = Color.Transparent,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

/**
 * Signature #4: Subtle breathing live status dot (active pass / live workout).
 */
@Composable
fun LiveStatusDot(
  color: Color,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "live_status_dot")
  val haloAlpha by
    transition.animateFloat(
      initialValue = 0.14f,
      targetValue = 0.42f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1500, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "live_dot_alpha",
    )
  val haloScale by
    transition.animateFloat(
      initialValue = 0.85f,
      targetValue = 1.2f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1500, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "live_dot_scale",
    )

  Box(
    modifier = modifier.size(14.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier
          .size(12.dp)
          .graphicsLayer {
            scaleX = haloScale
            scaleY = haloScale
            alpha = haloAlpha
          }
          .clip(CircleShape)
          .background(color),
    )
    Box(
      modifier =
        Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(color),
    )
  }
}

/**
 * Signature #3: Precision 2.5dp Strava/Whoop-inspired thin animated progress bar.
 */
@Composable
fun XThinProgressBar(
  progress: Float,
  modifier: Modifier = Modifier,
  fillColor: Color = MaterialTheme.colorScheme.primary,
  trackColor: Color = MaterialTheme.colorScheme.outlineVariant,
) {
  val animatedProgress by
    animateFloatAsState(
      targetValue = progress.coerceIn(0f, 1f),
      animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
      label = "x_thin_progress",
    )
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(3.dp)
        .clip(CircleShape)
        .background(trackColor),
  ) {
    if (animatedProgress > 0f) {
      Box(
        modifier =
          Modifier
            .fillMaxHeight()
            .fillMaxWidth(animatedProgress.coerceAtLeast(0.03f))
            .clip(CircleShape)
            .background(fillColor),
      )
    }
  }
}

/**
 * Signature #2: X Threads style row with a status node and vertical connecting thread line.
 */
@Composable
fun XThreadRow(
  isFirst: Boolean,
  isLast: Boolean,
  nodeColor: Color,
  modifier: Modifier = Modifier,
  nodeContent: (@Composable () -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  val lineColor = MaterialTheme.colorScheme.outlineVariant
  Row(
    modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Left thread rail
    Column(
      modifier = Modifier.width(28.dp).fillMaxHeight(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top connector
      Box(
        modifier =
          Modifier
            .width(1.5.dp)
            .height(14.dp)
            .background(if (isFirst) Color.Transparent else lineColor),
      )
      // Status node
      if (nodeContent != null) {
        nodeContent()
      } else {
        Box(
          modifier =
            Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(nodeColor),
        )
      }
      // Bottom connector
      Box(
        modifier =
          Modifier
            .width(1.5.dp)
            .weight(1f)
            .background(if (isLast) Color.Transparent else lineColor),
      )
    }

    // Right content
    Box(
      modifier = Modifier.weight(1f).padding(top = 6.dp, bottom = if (isLast) 4.dp else 14.dp),
    ) {
      content()
    }
  }
}

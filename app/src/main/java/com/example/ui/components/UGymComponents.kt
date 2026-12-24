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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.text.input.ImeAction
import com.example.ui.i18n.LocalUGymStrings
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
  val strings = LocalUGymStrings.current
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      if (notifications.isEmpty()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.NotificationsNone,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(36.dp),
          )
          Text(
            text = strings.notificationsEmpty,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp),
        ) {
          itemsIndexed(
            items = notifications,
            key = { idx, item -> "${item.id}_$idx" },
          ) { idx, notification ->
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  modifier = Modifier.weight(1f).padding(end = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  if (notification.isUnread) {
                    Box(
                      modifier =
                        Modifier
                          .size(7.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.primary),
                    )
                  }
                  Text(
                    text = notification.title,
                    style =
                      if (notification.isUnread) MaterialTheme.typography.titleMedium
                      else MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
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
  val bg = if (overPhoto) ext.photoOverlayBg else ext.successContainer
  val fg = if (overPhoto) ext.success else ext.onSuccessContainer
  val border = if (overPhoto) ext.success.copy(alpha = 0.45f) else ext.successBorder
  StatusPill(
    text = text,
    containerColor = bg,
    contentColor = fg,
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
    containerColor = ext.warningContainer,
    contentColor = ext.onWarningContainer,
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
    containerColor = ext.accentSoftBg,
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
  val ext = UGymThemeDefaults.extendedColors
  Row(
    modifier =
      modifier
        .clip(CircleShape)
        .background(ext.photoOverlayBg)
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
      modifier = Modifier.size(48.dp),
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
      val badgeText = if (badgeCount > 99) "99+" else badgeCount.toString()
      Box(
        modifier =
          Modifier
            .align(Alignment.TopEnd)
            .offset(x = (-2).dp, y = 2.dp)
            .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = badgeText,
          style = MonoTextStyles.small.copy(fontSize = 11.sp, lineHeight = 13.sp),
          color = MaterialTheme.colorScheme.onPrimary,
          maxLines = 1,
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
        .heightIn(min = 48.dp)
        .clip(CircleShape)
        .clickable(role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.surfaceContainerLow)
          .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
          .padding(
            horizontal = if (compact) 11.dp else 13.dp,
            vertical = 7.dp,
          ),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = currentCode,
        style = if (compact) MonoTextStyles.small else MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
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
  Box(
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .clip(CircleShape)
        .clickable(role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = CircleShape,
      color = if (accentOutlined) ext.accentSoftBg else MaterialTheme.colorScheme.surfaceContainerLow,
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

  val pillHeight = if (compact) 32.dp else 40.dp
  val horizontalPad = if (compact) 12.dp else 16.dp
  val ext = UGymThemeDefaults.extendedColors
  val scrollModifier =
    if (items.size > 2) Modifier.horizontalScroll(rememberScrollState()) else Modifier

  Box(
    modifier =
      modifier
        .then(scrollModifier)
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
              .heightIn(min = pillHeight)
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
                indication = ripple(),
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
            overflow = TextOverflow.Ellipsis,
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
  val tabHeight = 48.dp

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
                  indication = ripple(),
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
        modifier =
          modifier
            .background(MaterialTheme.colorScheme.primaryContainer)
            .semantics {
              if (contentDescription.isNotBlank()) this.contentDescription = contentDescription
            },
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
        modifier =
          modifier
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .semantics {
              if (contentDescription.isNotBlank()) this.contentDescription = contentDescription
            },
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
      color = ext.bottomBarBg,
      border = BorderStroke(0.75.dp, ext.bottomBarBorder),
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
                  else ext.accentSoftBg,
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
      contentDescription = null,
      tint = color,
      modifier = Modifier.size(19.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 13.sp),
      color = color,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

/**
 * Renders a real, ISO/IEC 18004 scannable QR code (ECC Level M, Byte mode)
 * with a mandatory white quiet zone so turnstiles and phone scanners can read it in both themes.
 */
@Composable
fun DynamicQrMatrixCanvas(
  seed: Int,
  modifier: Modifier = Modifier,
  payload: String? = null,
  foregroundColor: Color = Color.Black,
) {
  val strings = LocalUGymStrings.current
  val effectivePayload = if (!payload.isNullOrBlank()) payload else "ugym-pass-$seed"
  val matrix = remember(effectivePayload) { QrCodeEncoder.encode(effectivePayload) }
  Canvas(
    modifier =
      modifier
        .background(Color.White, RoundedCornerShape(12.dp))
        .semantics { contentDescription = strings.qrCodeContentDesc },
  ) {
    val quietModules = 4f
    val totalModules = matrix.size + quietModules * 2f
    val moduleSize = minOf(size.width, size.height) / totalModules
    val startX = (size.width - totalModules * moduleSize) / 2f + quietModules * moduleSize
    val startY = (size.height - totalModules * moduleSize) / 2f + quietModules * moduleSize

    drawRect(color = Color.White, size = size)

    for (r in 0 until matrix.size) {
      for (c in 0 until matrix.size) {
        if (matrix[r, c]) {
          drawRect(
            color = foregroundColor,
            topLeft = Offset(startX + c * moduleSize, startY + r * moduleSize),
            // +0.5px overlap prevents anti-aliasing hairline gaps between adjacent modules
            size = Size(moduleSize + 0.5f, moduleSize + 0.5f),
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
  trailingIcon: (@Composable () -> Unit)? = null,
  keyboardType: KeyboardType = KeyboardType.Text,
  imeAction: ImeAction = ImeAction.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
  visualTransformation: VisualTransformation = VisualTransformation.None,
  singleLine: Boolean = true,
  maxLines: Int = if (singleLine) 1 else 4,
  isError: Boolean = false,
  supportingText: String? = null,
  enabled: Boolean = true,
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
        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      enabled = enabled,
      isError = isError,
      placeholder =
        if (!placeholder.isNullOrBlank()) {
          {
            Text(
              text = placeholder,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.80f),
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
      trailingIcon = trailingIcon,
      supportingText =
        if (!supportingText.isNullOrBlank()) {
          {
            Text(
              text = supportingText,
              style = MaterialTheme.typography.bodySmall,
              color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        } else {
          null
        },
      singleLine = singleLine,
      maxLines = maxLines,
      keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
      keyboardActions = keyboardActions,
      visualTransformation = visualTransformation,
      shape = RoundedCornerShape(12.dp),
      textStyle = MaterialTheme.typography.bodyMedium,
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          errorBorderColor = MaterialTheme.colorScheme.error,
          focusedTextColor = MaterialTheme.colorScheme.onSurface,
          unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
          cursorColor = MaterialTheme.colorScheme.primary,
        ),
      modifier =
        Modifier
          .fillMaxWidth()
          .semantics {
            if (!label.isNullOrBlank()) {
              contentDescription = label
            }
          }
          .then(fieldModifier),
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
  isConfirmLoading: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(top = 6.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    UGymSecondaryButton(
      text = cancelText,
      onClick = onCancel,
      enabled = !isConfirmLoading,
      modifier = Modifier.weight(1f),
    )
    UGymPrimaryButton(
      text = confirmText,
      onClick = onConfirm,
      enabled = confirmEnabled && !isConfirmLoading,
      isLoading = isConfirmLoading,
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
  isLoading: Boolean = false,
  leadingIcon: ImageVector? = null,
  height: androidx.compose.ui.unit.Dp = 48.dp,
) {
  val ext = UGymThemeDefaults.extendedColors
  val haptic = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val isInteractive = enabled && !isLoading
  val scale by animateFloatAsState(if (pressed && isInteractive) 0.97f else 1f, label = "cta_scale")

  Button(
    onClick = {
      if (isLoading) return@Button
      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
      onClick()
    },
    enabled = isInteractive,
    interactionSource = interactionSource,
    shape = CircleShape,
    colors =
      ButtonDefaults.buttonColors(
        containerColor = ext.ctaContainer,
        contentColor = ext.onCtaContainer,
        disabledContainerColor = if (isLoading) ext.ctaContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        disabledContentColor = if (isLoading) ext.onCtaContainer else MaterialTheme.colorScheme.onSurfaceVariant,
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
    if (isLoading) {
      CircularProgressIndicator(
        color = ext.onCtaContainer,
        strokeWidth = 2.dp,
        modifier = Modifier.size(18.dp),
      )
    } else {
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
  height: androidx.compose.ui.unit.Dp = 48.dp,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(if (pressed && enabled) 0.97f else 1f, label = "sec_cta_scale")
  val borderColor =
    if (enabled) MaterialTheme.colorScheme.outline
    else MaterialTheme.colorScheme.outlineVariant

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
    border = BorderStroke(1.dp, borderColor),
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
          tint = if (enabled) iconTint else MaterialTheme.colorScheme.onSurfaceVariant,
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
  val clampedProgress = progress.coerceIn(0f, 1f)
  val animatedProgress by
    animateFloatAsState(
      targetValue = clampedProgress,
      animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
      label = "x_thin_progress",
    )
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(3.dp)
        .clip(CircleShape)
        .background(trackColor)
        .semantics {
          progressBarRangeInfo = ProgressBarRangeInfo(clampedProgress, 0f..1f)
        },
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

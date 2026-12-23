package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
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
  val ext = UGymThemeDefaults.extendedColors
  val bottomEdgeColor = if (ext.isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.06f)

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface),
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f).padding(end = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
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
    HorizontalDivider(thickness = 0.5.dp, color = bottomEdgeColor)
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
        UGymCard(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = "Пока нет уведомлений",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
          )
        }
      } else {
        notifications.forEach { notification ->
          UGymCard(modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.padding(14.dp),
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
  val ext = UGymThemeDefaults.extendedColors
  val shape = RoundedCornerShape(20.dp)
  val clickModifier =
    if (onClick != null) {
      Modifier.clickable(role = Role.Button, onClick = onClick)
    } else {
      Modifier
    }
  val resolvedBorder =
    when {
      borderColor != null && borderColor != MaterialTheme.colorScheme.outlineVariant ->
        BorderStroke(1.dp, borderColor)
      !ext.isDark -> BorderStroke(0.5.dp, Color(0x0F000000))
      else -> null
    }
  Surface(
    modifier = modifier.clip(shape).then(clickModifier),
    shape = shape,
    color = containerColor,
    shadowElevation = if (ext.isDark) 0.dp else 1.dp,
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

  Box(
    modifier =
      modifier
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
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
            .background(MaterialTheme.colorScheme.primary),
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
                MaterialTheme.colorScheme.onPrimary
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
  val tabGap = 4.dp
  val tabHeight = 38.dp

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
        .then(
          if (useBorderedTrack) {
            Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
          } else {
            Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
          },
        )
        .padding(4.dp),
  ) {
    val count = tabs.size.coerceAtLeast(1)
    val slotWidth = (maxWidth - tabGap * (count - 1)) / count
    val indicatorOffset by
      animateDpAsState(
        targetValue = (slotWidth + tabGap) * safeIndex,
        animationSpec =
          spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
          ),
        label = "segmented_tab_indicator_offset",
      )

    // Smooth sliding Tactile Matte Pill indicator
    val ext = UGymThemeDefaults.extendedColors
    val pillBg = if (ext.isDark) Color(0xFF2A2D35) else Color(0xFFEFECE6)
    val pillBorder = if (ext.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
    Box(
      modifier =
        Modifier
          .offset(x = indicatorOffset)
          .width(slotWidth)
          .height(tabHeight)
          .clip(RoundedCornerShape(10.dp))
          .background(pillBg)
          .border(1.dp, pillBorder, RoundedCornerShape(10.dp)),
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(tabGap),
    ) {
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
            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
            label = "segmented_tab_text_color_$index",
          )
        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(tabHeight)
              .clip(RoundedCornerShape(10.dp))
              .semantics { selected = active }
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
              ) { onSelect(index) }
              .padding(horizontal = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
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
  val ext = UGymThemeDefaults.extendedColors
  val haptic = LocalHapticFeedback.current
  val density = LocalDensity.current
  val tabs = BottomNavTab.entries
  val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
  val latestOnSelectTab by rememberUpdatedState(onSelectTab)

  val dockShape = RoundedCornerShape(28.dp)
  val dockBg = if (ext.isDark) Color(0xFF1B1D22) else Color.White
  val dockBorder =
    if (ext.isDark) {
      BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
    } else {
      BorderStroke(1.dp, Color.Black.copy(alpha = 0.07f))
    }
  val mattePillBg = if (ext.isDark) Color(0xFF2A2D35) else Color(0xFFEFECE6)
  val mattePillBorder = if (ext.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)

  var isDragging by remember { mutableStateOf(false) }
  var dragOffsetPx by remember { mutableFloatStateOf(0f) }
  var hoveredIndex by remember(selectedIndex) { mutableIntStateOf(selectedIndex) }
  val activeVisualIndex = if (isDragging) hoveredIndex else selectedIndex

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
      shape = dockShape,
      color = dockBg,
      shadowElevation = if (ext.isDark) 12.dp else 8.dp,
      border = dockBorder,
    ) {
      BoxWithConstraints(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 5.dp, vertical = 5.dp),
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
            label = "bottom_bar_pill_offset",
          )
        val pillScaleX by
          animateFloatAsState(
            targetValue = if (isDragging) 1.06f else 1f,
            animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
            label = "bottom_bar_pill_scale_x",
          )
        val pillScaleY by
          animateFloatAsState(
            targetValue = if (isDragging) 1.03f else 1f,
            animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
            label = "bottom_bar_pill_scale_y",
          )

        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(52.dp)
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
          // Draggable Tactile Matte Pill (Option 1: Revolut / Linear / Oura style)
          Box(
            modifier =
              Modifier
                .offset { IntOffset(animatedOffsetPx.roundToInt(), 0) }
                .width(slotWidthDp)
                .height(52.dp)
                .graphicsLayer {
                  scaleX = pillScaleX
                  scaleY = pillScaleY
                }
                .clip(RoundedCornerShape(22.dp))
                .background(mattePillBg)
                .border(1.dp, mattePillBorder, RoundedCornerShape(22.dp)),
          )

          // 5 Tab Items cleanly laid out without extra per-button rings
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
      animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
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
        .padding(horizontal = 2.dp)
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
        }
        .clip(RoundedCornerShape(24.dp))
        .testTag(testTag)
        .semantics { this.selected = selected }
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          role = Role.Tab,
          onClick = onClick,
        )
        .padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = color,
      modifier = Modifier.size(22.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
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

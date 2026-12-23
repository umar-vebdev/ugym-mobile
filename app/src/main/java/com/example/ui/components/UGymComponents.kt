package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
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
      HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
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
  borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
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
  Surface(
    modifier = modifier.clip(shape).then(clickModifier),
    shape = shape,
    color = containerColor,
    border = BorderStroke(1.dp, borderColor),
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
  textColor: Color = Color(0xFFE4E6EB),
  borderColor: Color = Color(0x26FFFFFF),
  mono: Boolean = true,
) {
  Row(
    modifier =
      modifier
        .clip(CircleShape)
        .background(Color(0xBF000000))
        .border(1.dp, borderColor, CircleShape)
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
            .background(containerColor)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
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
  Surface(
    modifier =
      modifier
        .testTag("language_toggle_button")
        .clip(CircleShape)
        .clickable(role = Role.Button, onClick = onClick),
    shape = CircleShape,
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Box(
      modifier =
        Modifier.padding(
          horizontal = if (compact) 11.dp else 13.dp,
          vertical = if (compact) 8.dp else 8.dp,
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

    // Smooth sliding active pill indicator
    Box(
      modifier =
        Modifier
          .offset(x = indicatorOffset)
          .width(slotWidth)
          .height(tabHeight)
          .clip(RoundedCornerShape(10.dp))
          .background(MaterialTheme.colorScheme.surfaceContainerLow)
          .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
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
          animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
          initialOffsetX = { fullWidth -> if (forward) fullWidth / 3 else -fullWidth / 3 },
        ) + fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
      val exit =
        slideOutHorizontally(
          animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
          targetOffsetX = { fullWidth -> if (forward) -fullWidth / 3 else fullWidth / 3 },
        ) + fadeOut(animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing))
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
  val overhang = 18.dp
  Box(
    modifier = modifier.fillMaxWidth(),
    contentAlignment = Alignment.BottomCenter,
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().padding(top = overhang),
      color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
      Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .windowInsetsPadding(WindowInsets.navigationBars)
              .padding(horizontal = 4.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          BottomNavItem(
            label = strings.navHome,
            icon = if (selectedTab == BottomNavTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
            selected = selectedTab == BottomNavTab.HOME,
            onClick = { onSelectTab(BottomNavTab.HOME) },
            testTag = "nav_home",
          )
          BottomNavItem(
            label = strings.navGyms,
            icon = if (selectedTab == BottomNavTab.GYMS) Icons.Filled.Explore else Icons.Outlined.Explore,
            selected = selectedTab == BottomNavTab.GYMS,
            onClick = { onSelectTab(BottomNavTab.GYMS) },
            testTag = "nav_gyms",
          )
          Box(modifier = Modifier.weight(1f).height(48.dp))
          BottomNavItem(
            label = strings.navDiary,
            icon =
              if (selectedTab == BottomNavTab.DIARY) {
                Icons.Filled.FitnessCenter
              } else {
                Icons.Outlined.FitnessCenter
              },
            selected = selectedTab == BottomNavTab.DIARY,
            onClick = { onSelectTab(BottomNavTab.DIARY) },
            testTag = "nav_diary",
          )
          BottomNavItem(
            label = strings.navProfile,
            icon =
              if (selectedTab == BottomNavTab.PROFILE) {
                Icons.Filled.Person
              } else {
                Icons.Outlined.Person
              },
            selected = selectedTab == BottomNavTab.PROFILE,
            onClick = { onSelectTab(BottomNavTab.PROFILE) },
            testTag = "nav_profile",
          )
        }
      }
    }

    // Raised Center Coral QR Action matching Figma
    val centerInteraction = remember { MutableInteractionSource() }
    val centerPressed by centerInteraction.collectIsPressedAsState()
    val centerScale by animateFloatAsState(if (centerPressed) 0.92f else 1f, label = "center_qr_scale")
    Column(
      modifier =
        Modifier
          .align(Alignment.BottomCenter)
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(bottom = 8.dp)
          .graphicsLayer {
            scaleX = centerScale
            scaleY = centerScale
          }
          .testTag("nav_check_in")
          .semantics { selected = selectedTab == BottomNavTab.CHECK_IN }
          .clickable(
            interactionSource = centerInteraction,
            indication = null,
            role = Role.Tab,
          ) { onSelectTab(BottomNavTab.CHECK_IN) },
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector =
            if (selectedTab == BottomNavTab.CHECK_IN) {
              Icons.Filled.QrCodeScanner
            } else {
              Icons.Outlined.QrCodeScanner
            },
          contentDescription = strings.navCheckIn,
          tint = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.size(24.dp),
        )
      }
      Text(
        text = strings.navCheckIn,
        style = MaterialTheme.typography.labelSmall,
        color =
          if (selectedTab == BottomNavTab.CHECK_IN) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.onSurface
          },
        maxLines = 1,
      )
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
  val color =
    if (selected) {
      MaterialTheme.colorScheme.primary
    } else {
      MaterialTheme.colorScheme.onSurfaceVariant
    }
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val pressScale by animateFloatAsState(if (pressed) 0.92f else 1f, label = "nav_item_scale")

  Column(
    modifier =
      Modifier
        .weight(1f)
        .height(48.dp)
        .padding(horizontal = 2.dp)
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
        }
        .clip(RoundedCornerShape(14.dp))
        .testTag(testTag)
        .semantics { this.selected = selected }
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary),
          role = Role.Tab,
          onClick = onClick,
        )
        .padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.Bottom),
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

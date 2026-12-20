package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymCircleIconButton
import com.example.ui.components.UGymPopupDialog
import com.example.ui.components.WarningBadge
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.viewmodel.UGymUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
  state: UGymUiState,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  onToggleLanguage: () -> Unit,
  onTogglePush: (Boolean) -> Unit,
  onOpenMemberships: () -> Unit,
  onOpenReceipts: () -> Unit,
  onOpenBookings: () -> Unit,
  onOpenVisits: () -> Unit,
  onLogout: () -> Unit,
  onDeleteAccount: () -> Unit,
) {
  var showLogoutDialog by remember { mutableStateOf(false) }
  var showDeleteDialog by remember { mutableStateOf(false) }

  if (showLogoutDialog) {
    UGymPopupDialog(
      title = strings.logoutConfirmTitle,
      description = "Вы всегда сможете снова войти по email или номеру телефона.",
      category = FeedbackCategory.WARNING,
      confirmText = strings.btnLogout,
      cancelText = strings.cancelButton,
      iconOverride = Icons.AutoMirrored.Filled.Logout,
      onConfirm = {
        showLogoutDialog = false
        onLogout()
      },
      onDismiss = { showLogoutDialog = false },
    )
  }

  if (showDeleteDialog) {
    UGymPopupDialog(
      title = strings.deleteAccountTitle,
      description = strings.deleteAccountDesc,
      category = FeedbackCategory.ERROR,
      confirmText = strings.btnDeleteAccount,
      cancelText = strings.cancelButton,
      iconOverride = Icons.Outlined.DeleteOutline,
      onConfirm = {
        showDeleteDialog = false
        onDeleteAccount()
      },
      onDismiss = { showDeleteDialog = false },
    )
  }

  Box(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = contentPadding.calculateTopPadding() + 16.dp,
          bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.profileTitle,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            LanguageTogglePill(
              currentCode = state.language.code,
              onClick = onToggleLanguage,
            )
            UGymCircleIconButton(
              icon = Icons.Outlined.Notifications,
              contentDescription = strings.notificationsTitle,
              onClick = onOpenVisits,
            )
          }
        }
      }

      // User Identity Card
      item {
        UGymCard(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            AsyncOrLocalImage(
              localRes = state.user.avatarRes,
              remoteUrl = state.user.avatarUrl,
              contentDescription = state.user.fullName,
              modifier =
                Modifier
                  .size(56.dp)
                  .clip(CircleShape)
                  .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
            )
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = state.user.fullName,
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (state.user.emailVerified) {
                  SuccessBadge(
                    text = strings.emailVerified,
                    leadingIcon = Icons.Filled.Verified,
                  )
                } else {
                  WarningBadge(text = strings.emailUnverified)
                }
              }
              Text(
                text = "${state.user.email} · ${state.user.phone}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Quick Stats Summary (3 columns)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ProfileStatCard(
            value = state.passes.size.toString(),
            label = strings.statMemberships,
            valueColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
          ProfileStatCard(
            value = state.user.totalVisitsCount.toString(),
            label = strings.statVisits,
            valueColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
          ProfileStatCard(
            value = state.user.totalReceiptsCount.toString(),
            label = strings.statReceipts,
            valueColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Client Sections
      item {
        UGymCard(modifier = Modifier.fillMaxWidth()) {
          Column {
            ProfileMenuRow(
              icon = Icons.Outlined.CardMembership,
              title = strings.secMyMemberships,
              subtitle = "Titan Fitness, Олимп Парк · активны",
              iconContainer = MaterialTheme.colorScheme.secondaryContainer,
              iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
              onClick = onOpenMemberships,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ProfileMenuRow(
              icon = Icons.AutoMirrored.Outlined.ReceiptLong,
              title = strings.secRequestsPurchases,
              subtitle = "1 ожидает оплаты · ${state.user.totalReceiptsCount} чека",
              onClick = onOpenReceipts,
              testTag = "profile_receipts_row",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ProfileMenuRow(
              icon = Icons.Outlined.EventAvailable,
              title = strings.secMyBookings,
              subtitle = "Сегодня, 18:30 · Функциональный тренинг",
              onClick = onOpenBookings,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ProfileMenuRow(
              icon = Icons.Outlined.History,
              title = strings.secVisitHistory,
              subtitle = "Последний визит: 17 дек в 19:05",
              onClick = onOpenVisits,
              testTag = "profile_visits_row",
            )
          }
        }
      }

      // Settings & Preferences
      item {
        UGymCard(modifier = Modifier.fillMaxWidth()) {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Language,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(20.dp),
                )
                Column {
                  Text(
                    text = strings.prefLanguage,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = state.language.displayLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              LanguageTogglePill(
                currentCode = "RU / TJ",
                onClick = onToggleLanguage,
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.NotificationsActive,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(20.dp),
                )
                Column {
                  Text(
                    text = strings.prefPush,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = strings.prefPushDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = state.pushEnabled,
                onCheckedChange = onTogglePush,
                colors =
                  SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                  ),
                modifier = Modifier.testTag("push_notifications_switch"),
              )
            }
          }
        }
      }

      // Account Actions
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("logout_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                contentColor = MaterialTheme.colorScheme.onSurface,
              ),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Logout,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = strings.btnLogout,
              style = MaterialTheme.typography.labelLarge,
              modifier = Modifier.padding(start = 8.dp),
            )
          }

          TextButton(
            onClick = { showDeleteDialog = true },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("delete_account_button"),
            colors =
              ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.error,
              ),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = strings.btnDeleteAccount,
              style = MaterialTheme.typography.labelMedium,
              modifier = Modifier.padding(start = 6.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileStatCard(
  value: String,
  label: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  UGymCard(modifier = modifier) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(text = value, style = MonoTextStyles.medium, color = valueColor)
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun ProfileMenuRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  iconContainer: Color = MaterialTheme.colorScheme.surfaceContainerLow,
  iconTint: Color = MaterialTheme.colorScheme.onSurface,
  testTag: String? = null,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp, vertical = 2.dp)
        .clip(RoundedCornerShape(12.dp))
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .clickable(role = Role.Button, onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 14.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier = Modifier.weight(1f).padding(end = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(iconContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(20.dp),
        )
      }
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    Icon(
      imageVector = Icons.Filled.ChevronRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(20.dp),
    )
  }
}

package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymPopupDialog
import com.example.ui.components.WarningBadge
import com.example.ui.components.initialsFor
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState

@Composable
fun ProfileScreen(
  state: UGymUiState,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  onToggleLanguage: () -> Unit,
  onToggleDarkTheme: () -> Unit = {},
  onTogglePush: (Boolean) -> Unit,
  onOpenVisits: () -> Unit,
  onUpdateProfile: (fullName: String, phone: String) -> Unit = { _, _ -> },
  onUpdatePhoto: (Uri) -> Unit = {},
  onRemovePhoto: () -> Unit = {},
  onLogout: () -> Unit,
  onDeleteAccount: () -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  var showLogoutDialog by remember { mutableStateOf(false) }
  var showDeleteDialog by remember { mutableStateOf(false) }
  var showEditDialog by remember { mutableStateOf(false) }
  var draftName by remember(state.user.fullName) { mutableStateOf(state.user.fullName) }
  var draftPhone by remember(state.user.phone) { mutableStateOf(state.user.phone) }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
      if (uri != null) {
        onUpdatePhoto(uri)
      }
    }

  val openPhotoPicker = {
    photoPickerLauncher.launch(
      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
    )
  }

  if (showEditDialog) {
    UGymPopupDialog(
      title = "Редактировать профиль",
      category = FeedbackCategory.INFO,
      confirmText = strings.saveButton,
      cancelText = strings.cancelButton,
      iconOverride = Icons.Outlined.Edit,
      onConfirm = {
        onUpdateProfile(draftName, draftPhone)
        showEditDialog = false
      },
      onDismiss = { showEditDialog = false },
      content = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            AsyncOrLocalImage(
              localRes = state.user.avatarRes,
              remoteUrl = state.user.avatarUrl,
              contentDescription = state.user.fullName,
              fallbackInitials = initialsFor(state.user.fullName),
              modifier =
                Modifier
                  .size(56.dp)
                  .clip(CircleShape)
                  .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                  .clickable(onClick = openPhotoPicker),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              OutlinedButton(
                onClick = openPhotoPicker,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.PhotoCamera,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Выбрать фото",
                  style = MaterialTheme.typography.labelMedium,
                  modifier = Modifier.padding(start = 6.dp),
                )
              }
              if (!state.user.avatarUrl.isNullOrBlank() || state.user.avatarRes != null) {
                TextButton(
                  onClick = onRemovePhoto,
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                  colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                  Text(text = "Удалить фото", style = MaterialTheme.typography.labelSmall)
                }
              }
            }
          }

          OutlinedTextField(
            value = draftName,
            onValueChange = { draftName = it },
            label = { Text(strings.labelFullName) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input"),
          )
          OutlinedTextField(
            value = draftPhone,
            onValueChange = { draftPhone = it },
            label = { Text("Телефон") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("edit_profile_phone_input"),
          )
        }
      },
    )
  }

  if (showLogoutDialog) {
    UGymPopupDialog(
      title = strings.logoutConfirmTitle,
      description = "Вы всегда сможете снова войти по email или номеру телефона.",
      category = FeedbackCategory.INFO,
      confirmText = "Выйти",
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
      confirmText = "Удалить",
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
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // User Identity & Edit Card (Figma 21:930)
      item {
        UGymCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              AsyncOrLocalImage(
                localRes = state.user.avatarRes,
                remoteUrl = state.user.avatarUrl,
                contentDescription = state.user.fullName,
                fallbackInitials = initialsFor(state.user.fullName),
                modifier =
                  Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .clickable(onClick = openPhotoPicker)
                    .testTag("profile_avatar_edit_button"),
              )
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Text(
                  text = state.user.fullName,
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = state.user.phone.ifBlank { state.user.email },
                  style = MonoTextStyles.small,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.user.emailVerified) {
                  SuccessBadge(
                    text = strings.emailVerified,
                    leadingIcon = Icons.Outlined.Verified,
                  )
                } else {
                  WarningBadge(text = strings.emailUnverified)
                }
              }
            }

            OutlinedButton(
              onClick = {
                draftName = state.user.fullName
                draftPhone = state.user.phone
                showEditDialog = true
              },
              modifier = Modifier.fillMaxWidth().height(46.dp).testTag("edit_profile_button"),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              colors =
                ButtonDefaults.outlinedButtonColors(
                  containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                  contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
              Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Редактировать",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(start = 8.dp),
              )
            }
          }
        }
      }

      // Settings Card with Dark Crimson Icon Badges (Figma 21:930)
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
                Box(
                  modifier =
                    Modifier
                      .size(38.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(ext.accentIconBg),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp),
                  )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                Box(
                  modifier =
                    Modifier
                      .size(38.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(ext.accentIconBg),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector =
                      if (state.isDarkTheme) Icons.Outlined.DarkMode
                      else Icons.Outlined.LightMode,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp),
                  )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = strings.prefTheme,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = if (state.isDarkTheme) strings.prefThemeDark else strings.prefThemeLight,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = state.isDarkTheme,
                onCheckedChange = { onToggleDarkTheme() },
                colors =
                  SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                  ),
                modifier = Modifier.testTag("theme_toggle_switch"),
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
                Box(
                  modifier =
                    Modifier
                      .size(38.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(ext.accentIconBg),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp),
                  )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                  ),
                modifier = Modifier.testTag("push_notifications_switch"),
              )
            }
          }
        }
      }

      // Account Actions (Figma 21:930)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("logout_button"),
            shape = RoundedCornerShape(14.dp),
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
              modifier = Modifier.size(19.dp),
            )
            Text(
              text = strings.btnLogout,
              style = MaterialTheme.typography.labelLarge,
              modifier = Modifier.padding(start = 8.dp),
            )
          }

          TextButton(
            onClick = { showDeleteDialog = true },
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("delete_account_button"),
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

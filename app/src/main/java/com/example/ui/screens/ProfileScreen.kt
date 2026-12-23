package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.model.WorkoutCalendarDay
import java.util.Calendar
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.AvatarCropDialog
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymFormActions
import com.example.ui.components.UGymFormField
import com.example.ui.components.UGymFormSection
import com.example.ui.components.UGymFormSheetHeader
import com.example.ui.components.UGymPopupDialog
import com.example.ui.components.UGymSecondaryButton
import com.example.ui.components.WarningBadge
import com.example.ui.components.initialsFor
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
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
  var showAvatarPreview by remember { mutableStateOf(false) }
  var pendingCropUri by remember { mutableStateOf<Uri?>(null) }
  var draftName by remember(state.user.fullName) { mutableStateOf(state.user.fullName) }
  var draftPhone by remember(state.user.phone) { mutableStateOf(state.user.phone) }
  val haptic = LocalHapticFeedback.current

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
      if (uri != null) {
        pendingCropUri = uri
      }
    }

  pendingCropUri?.let { rawUri ->
    AvatarCropDialog(
      imageUri = rawUri,
      onConfirm = { croppedUri ->
        pendingCropUri = null
        onUpdatePhoto(croppedUri)
      },
      onDismiss = { pendingCropUri = null },
    )
  }

  val openPhotoPicker = {
    photoPickerLauncher.launch(
      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
    )
  }

  if (showAvatarPreview) {
    var expanded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { expanded = true }
    val scale by
      animateFloatAsState(
        targetValue = if (expanded) 1f else 0.72f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "avatar_preview_scale",
      )
    val alpha by
      animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "avatar_preview_alpha",
      )

    Dialog(
      onDismissRequest = { showAvatarPreview = false },
      properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.84f * alpha))
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
            ) { showAvatarPreview = false },
        contentAlignment = Alignment.Center,
      ) {
        Column(
          modifier =
            Modifier.graphicsLayer {
              scaleX = scale
              scaleY = scale
              this.alpha = alpha
            },
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(280.dp)
                .clip(CircleShape)
                .border(
                  width = 2.5.dp,
                  brush =
                    Brush.linearGradient(
                      colors = listOf(MaterialTheme.colorScheme.primary, ext.success),
                    ),
                  shape = CircleShape,
                )
                .padding(5.dp)
                .clip(CircleShape),
          ) {
            AsyncOrLocalImage(
              localRes = state.user.avatarRes,
              remoteUrl = state.user.avatarUrl,
              contentDescription = state.user.fullName,
              fallbackInitials = initialsFor(state.user.fullName),
              modifier = Modifier.fillMaxSize().clip(CircleShape),
            )
          }
          Text(
            text = state.user.fullName,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
          )
        }
      }
    }
  }

  if (showEditDialog) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showEditDialog = false },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
      shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        UGymFormSheetHeader(
          title = "Редактировать профиль",
          subtitle = "Обновите аватар и контактные данные",
        )

        UGymFormSection(title = "Фото профиля") {
          Surface(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = openPhotoPicker),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Box(modifier = Modifier.size(56.dp)) {
                AsyncOrLocalImage(
                  localRes = state.user.avatarRes,
                  remoteUrl = state.user.avatarUrl,
                  contentDescription = state.user.fullName,
                  fallbackInitials = initialsFor(state.user.fullName),
                  modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
                Box(
                  modifier =
                    Modifier
                      .align(Alignment.BottomEnd)
                      .size(22.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.primary)
                      .border(2.dp, MaterialTheme.colorScheme.surfaceContainerLow, CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(12.dp),
                  )
                }
              }

              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = "Изменить фото",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Обрезка и зум после выбора",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              if (!state.user.avatarUrl.isNullOrBlank() || state.user.avatarRes != null) {
                IconButton(onClick = onRemovePhoto, modifier = Modifier.size(36.dp)) {
                  Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Удалить фото",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }
        }

        UGymFormSection(title = "Личные данные") {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            UGymFormField(
              value = draftName,
              onValueChange = { draftName = it },
              label = strings.labelFullName,
              placeholder = "Введите имя и фамилию",
              leadingIcon = Icons.Outlined.Person,
              fieldModifier = Modifier.testTag("edit_profile_name_input"),
            )
            UGymFormField(
              value = draftPhone,
              onValueChange = { draftPhone = it },
              label = "Телефон",
              placeholder = "+992 90 000 00 00",
              leadingIcon = Icons.Outlined.Phone,
              keyboardType = KeyboardType.Phone,
              fieldModifier = Modifier.testTag("edit_profile_phone_input"),
            )
          }
        }

        UGymFormActions(
          cancelText = strings.cancelButton,
          confirmText = strings.saveButton,
          confirmEnabled = draftName.trim().isNotEmpty(),
          onCancel = { showEditDialog = false },
          onConfirm = {
            onUpdateProfile(draftName, draftPhone)
            showEditDialog = false
          },
        )
      }
    }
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
      // X-style Minimalist Profile Header: Avatar + Outlined Edit Pill + Verified Bio + Inline Stats
      item {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier
                  .size(80.dp)
                  .clip(CircleShape)
                  .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                  .padding(3.dp)
                  .clip(CircleShape)
                  .combinedClickable(
                    onClick = openPhotoPicker,
                    onLongClick = {
                      haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                      showAvatarPreview = true
                    },
                  )
                  .testTag("profile_avatar_edit_button"),
            ) {
              AsyncOrLocalImage(
                localRes = state.user.avatarRes,
                remoteUrl = state.user.avatarUrl,
                contentDescription = state.user.fullName,
                fallbackInitials = initialsFor(state.user.fullName),
                modifier = Modifier.fillMaxSize().clip(CircleShape),
              )
            }

            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                modifier =
                  Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenVisits),
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = strings.secVisitHistory,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }

              Surface(
                modifier =
                  Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable {
                      draftName = state.user.fullName
                      draftPhone = state.user.phone
                      showEditDialog = true
                    }
                    .testTag("edit_profile_button"),
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Редактировать",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }

          // X Bio Block: Name + Blue Verified Checkmark + @handle/phone + Inline Stats
          Column(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Text(
                text = state.user.fullName,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (state.user.emailVerified) {
                Icon(
                  imageVector = Icons.Filled.Verified,
                  contentDescription = strings.emailVerified,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(19.dp),
                )
              }
            }

            Text(
              text =
                listOfNotNull(
                  state.user.email.takeIf { it.isNotBlank() },
                  state.user.phone.takeIf { it.isNotBlank() },
                ).joinToString(" · "),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )

            // X Inline Stats Row ("9 Визитов   2 Абонемента   3 Чека")
            Row(
              modifier = Modifier.padding(top = 4.dp),
              horizontalArrangement = Arrangement.spacedBy(16.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              XInlineStat(
                value = state.user.totalVisitsCount.toString(),
                label = strings.statVisits,
                onClick = onOpenVisits,
              )
              XInlineStat(
                value = state.user.activeMembershipsCount.toString(),
                label = strings.statMemberships,
              )
              XInlineStat(
                value = state.user.totalReceiptsCount.toString(),
                label = strings.statReceipts,
                onClick = onOpenVisits,
              )
            }
          }
        }
      }

      // GitHub-style Workout Intensity & Visits Contribution Graph
      item {
        WorkoutContributionGraphCard(
          days = state.workoutCalendar.days,
          isDark = ext.isDark,
        )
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

      // Account Actions (X Pill Outlined Logout + Text Delete)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          UGymSecondaryButton(
            text = strings.btnLogout,
            leadingIcon = Icons.AutoMirrored.Filled.Logout,
            onClick = { showLogoutDialog = true },
            height = 48.dp,
            modifier = Modifier.fillMaxWidth().testTag("logout_button"),
          )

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


@Composable
private fun XInlineStat(
  value: String,
  label: String,
  onClick: (() -> Unit)? = null,
) {
  Row(
    modifier =
      Modifier
        .clip(RoundedCornerShape(6.dp))
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

private data class HeatmapCell(
  val ymd: String,
  val displayDate: String,
  val intensity: Int,
  val totalSets: Int,
  val visitsCount: Int,
  val isFuture: Boolean,
)

private val SHORT_MONTHS_RU =
  listOf("Янв", "Фев", "Мар", "Апр", "Май", "Июн", "Июл", "Авг", "Сен", "Окт", "Ноя", "Дек")

@Composable
private fun WorkoutContributionGraphCard(
  days: List<WorkoutCalendarDay>,
  isDark: Boolean,
) {
  val dayMap = remember(days) { days.associateBy { it.date } }
  val weeksCount = 26 // 6 months crisp scrollable (fits nicely and scrolls smoothly to latest)

  val (weeks, monthHeaders, activeDaysCount) =
    remember(dayMap) {
      val today = Calendar.getInstance()
      val todayYmd =
        "%04d-%02d-%02d".format(
          today.get(Calendar.YEAR),
          today.get(Calendar.MONTH) + 1,
          today.get(Calendar.DAY_OF_MONTH),
        )

      // Align end to Sunday of current week, start to Monday `weeksCount - 1` weeks earlier
      val endCal = Calendar.getInstance()
      val dow = endCal.get(Calendar.DAY_OF_WEEK)
      val daysUntilSunday = if (dow == Calendar.SUNDAY) 0 else (Calendar.SATURDAY - dow + 1)
      endCal.add(Calendar.DAY_OF_MONTH, daysUntilSunday)

      val startCal = (endCal.clone() as Calendar).apply {
        add(Calendar.DAY_OF_MONTH, -(weeksCount * 7 - 1))
      }

      val weeksList = mutableListOf<List<HeatmapCell>>()
      val monthsList = mutableListOf<String?>()
      var lastMonth = -1
      var activeCount = 0

      val cur = startCal.clone() as Calendar
      for (w in 0 until weeksCount) {
        val monthOfWeek = cur.get(Calendar.MONTH)
        if (monthOfWeek != lastMonth) {
          monthsList += SHORT_MONTHS_RU[monthOfWeek]
          lastMonth = monthOfWeek
        } else {
          monthsList += null
        }

        val col = mutableListOf<HeatmapCell>()
        for (d in 0 until 7) {
          val y = cur.get(Calendar.YEAR)
          val m = cur.get(Calendar.MONTH)
          val dayNum = cur.get(Calendar.DAY_OF_MONTH)
          val ymd = "%04d-%02d-%02d".format(y, m + 1, dayNum)
          val isFuture = ymd > todayYmd
          val rec = dayMap[ymd]
          val sets = rec?.totalSets ?: 0
          val visits = rec?.visitsCount ?: 0
          val score = sets + visits * 4
          val level =
            when {
              isFuture || score <= 0 -> 0
              score <= 4 -> 1
              score <= 9 -> 2
              score <= 15 -> 3
              else -> 4
            }
          if (level > 0) activeCount++
          col +=
            HeatmapCell(
              ymd = ymd,
              displayDate = "$dayNum ${SHORT_MONTHS_RU[m].lowercase()}",
              intensity = level,
              totalSets = sets,
              visitsCount = visits,
              isFuture = isFuture,
            )
          cur.add(Calendar.DAY_OF_MONTH, 1)
        }
        weeksList += col
      }
      Triple(weeksList, monthsList, activeCount)
    }

  val palette =
    remember(isDark) {
      if (isDark) {
        listOf(
          Color(0xFF16181C),
          Color(0xFF0A3B28),
          Color(0xFF006D47),
          Color(0xFF009965),
          Color(0xFF00BA7C),
        )
      } else {
        listOf(
          Color(0xFFEFF3F4),
          Color(0xFFBDF2DD),
          Color(0xFF6CE0B5),
          Color(0xFF22C78E),
          Color(0xFF00BA7C),
        )
      }
    }

  var selectedCell by remember { mutableStateOf<HeatmapCell?>(null) }
  val hScroll = rememberScrollState()
  var didAutoScroll by remember { mutableStateOf(false) }
  LaunchedEffect(hScroll.maxValue) {
    if (!didAutoScroll && hScroll.maxValue > 0) {
      hScroll.scrollTo(hScroll.maxValue)
      didAutoScroll = true
    }
  }

  val cellSize = 12.dp
  val cellGap = 3.dp
  val colStep = cellSize + cellGap
  val totalGridWidth = colStep * weeks.size - cellGap

  UGymCard(modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Clean balanced header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "Активность",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "$activeDaysCount активных дн. за 6 мес.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        selectedCell?.let { c ->
          val parts = buildList {
            if (c.totalSets > 0) add("${c.totalSets} подх.")
            if (c.visitsCount > 0) add("${c.visitsCount} виз.")
            if (isEmpty()) add("отдых")
          }
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
          ) {
            Text(
              text = "${c.displayDate} · ${parts.joinToString(", ")}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }
      }

      Row(modifier = Modifier.fillMaxWidth()) {
        // Fixed left weekday labels (Пн, Ср, Пт)
        Column(
          modifier = Modifier.padding(top = 18.dp, end = 8.dp),
          verticalArrangement = Arrangement.spacedBy(cellGap),
        ) {
          listOf("Пн", "", "Ср", "", "Пт", "", "").forEach { label ->
            Box(
              modifier = Modifier.height(cellSize),
              contentAlignment = Alignment.CenterStart,
            ) {
              if (label.isNotEmpty()) {
                Text(
                  text = label,
                  fontSize = 10.sp,
                  lineHeight = 10.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  softWrap = false,
                )
              }
            }
          }
        }

        // Scrollable GitHub contribution grid with decoupled month header overlay (uniform column spacing!)
        Column(
          modifier = Modifier.weight(1f).horizontalScroll(hScroll),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          // Month labels positioned strictly by column index (skip if too close to previous label)
          Box(modifier = Modifier.width(totalGridWidth).height(14.dp)) {
            var lastLabeledWeek = -3
            monthHeaders.forEachIndexed { wIdx, mLabel ->
              if (mLabel != null && wIdx - lastLabeledWeek >= 3) {
                lastLabeledWeek = wIdx
                Text(
                  text = mLabel,
                  fontSize = 10.sp,
                  lineHeight = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  softWrap = false,
                  modifier = Modifier.offset(x = colStep * wIdx),
                )
              }
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(cellGap)) {
            weeks.forEach { week ->
              Column(verticalArrangement = Arrangement.spacedBy(cellGap)) {
                week.forEach { cell ->
                  val isSelected = selectedCell?.ymd == cell.ymd
                  Box(
                    modifier =
                      Modifier
                        .size(cellSize)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                          if (cell.isFuture) palette[0].copy(alpha = 0.35f)
                          else palette[cell.intensity.coerceIn(0, 4)],
                        )
                        .then(
                          if (isSelected) {
                            Modifier.border(1.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(3.dp))
                          } else {
                            Modifier
                          },
                        )
                        .clickable(enabled = !cell.isFuture) {
                          selectedCell = if (isSelected) null else cell
                        },
                  )
                }
              }
            }
          }
        }
      }

      // Clean right-aligned GitHub Legend Row (zero wrapping / zero collision)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "Меньше",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
          )
          palette.forEach { swatch ->
            Box(
              modifier =
                Modifier
                  .size(10.dp)
                  .clip(RoundedCornerShape(2.dp))
                  .background(swatch),
            )
          }
          Text(
            text = "Больше",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
          )
        }
      }
    }
  }
}

package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.model.WorkoutCalendarDay
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.AvatarCropDialog
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymFormActions
import com.example.ui.components.UGymFormField
import com.example.ui.components.UGymFormSection
import com.example.ui.components.UGymFormSheetHeader
import com.example.ui.components.UGymPopupDialog
import com.example.ui.components.UGymSecondaryButton
import com.example.ui.components.initialsFor
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.UGymStrings
import com.example.ui.i18n.formatMembershipsLabel
import com.example.ui.i18n.formatReceiptsLabel
import com.example.ui.i18n.formatVisitsLabel
import com.example.ui.i18n.monthShortName
import com.example.ui.i18n.weekdayShortNames
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  state: UGymUiState,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  onRefresh: () -> Unit = {},
  onToggleLanguage: () -> Unit,
  onToggleDarkTheme: () -> Unit = {},
  onTogglePush: (Boolean) -> Unit,
  onOpenVisits: () -> Unit,
  onOpenMemberships: () -> Unit = {},
  onOpenReceipts: () -> Unit = onOpenVisits,
  onUpdateProfile: (fullName: String, phone: String, onSuccess: () -> Unit) -> Unit = { _, _, cb -> cb() },
  onUpdatePhoto: (Uri) -> Unit = {},
  onRemovePhoto: () -> Unit = {},
  onLogout: () -> Unit,
  onDeleteAccount: () -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  val focusManager = LocalFocusManager.current
  var showLogoutDialog by remember { mutableStateOf(false) }
  var showDeleteDialog by remember { mutableStateOf(false) }
  var showRemovePhotoDialog by remember { mutableStateOf(false) }
  var showEditDialog by remember { mutableStateOf(false) }
  var showAvatarMenu by remember { mutableStateOf(false) }
  var showAvatarPreview by remember { mutableStateOf(false) }
  var pendingCropUri by remember { mutableStateOf<Uri?>(null) }

  var draftName by remember(showEditDialog) { mutableStateOf(state.user.fullName) }
  var draftPhone by remember(showEditDialog) { mutableStateOf(state.user.phone) }
  var phoneError by remember(showEditDialog) { mutableStateOf<String?>(null) }
  var showDiscardEditDialog by remember { mutableStateOf(false) }

  val hasPhoto = !state.user.avatarUrl.isNullOrBlank() || state.user.avatarRes != null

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

  if (showRemovePhotoDialog) {
    UGymPopupDialog(
      title = strings.removePhotoConfirmTitle,
      category = FeedbackCategory.WARNING,
      confirmText = strings.deletePlanAction,
      cancelText = strings.cancelButton,
      iconOverride = Icons.Outlined.DeleteOutline,
      onConfirm = {
        showRemovePhotoDialog = false
        onRemovePhoto()
      },
      onDismiss = { showRemovePhotoDialog = false },
    )
  }

  if (showDiscardEditDialog) {
    UGymPopupDialog(
      title = strings.discardChangesTitle,
      description = strings.discardChangesDesc,
      category = FeedbackCategory.WARNING,
      confirmText = strings.leaveBtn,
      cancelText = strings.stayBtn,
      onConfirm = {
        showDiscardEditDialog = false
        showEditDialog = false
      },
      onDismiss = { showDiscardEditDialog = false },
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
            .background(Color.Black.copy(alpha = 0.88f * alpha))
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
            ) { showAvatarPreview = false },
      ) {
        IconButton(
          onClick = { showAvatarPreview = false },
          modifier =
            Modifier
              .align(Alignment.TopEnd)
              .statusBarsPadding()
              .padding(12.dp)
              .size(48.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = strings.closeButton,
            tint = Color.White,
          )
        }

        Column(
          modifier =
            Modifier
              .align(Alignment.Center)
              .graphicsLayer {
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
    val isEditDirty = draftName != state.user.fullName || draftPhone != state.user.phone

    fun requestCloseEdit() {
      if (isEditDirty) showDiscardEditDialog = true else showEditDialog = false
    }

    ModalBottomSheet(
      onDismissRequest = { requestCloseEdit() },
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
          title = strings.editProfileTitle,
          subtitle = strings.editProfileDesc,
        )

        UGymFormSection(title = strings.profilePhotoSection) {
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
                  text = strings.changePhotoBtn,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              if (hasPhoto) {
                IconButton(
                  onClick = { showRemovePhotoDialog = true },
                  modifier = Modifier.size(48.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = strings.removePhotoBtn,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }
        }

        UGymFormSection(title = strings.labelFullName) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            UGymFormField(
              value = draftName,
              onValueChange = { draftName = it },
              label = strings.labelFullName,
              placeholder = strings.placeholderFullName,
              leadingIcon = Icons.Outlined.Person,
              imeAction = ImeAction.Next,
              keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
              fieldModifier = Modifier.testTag("edit_profile_name_input"),
            )
            UGymFormField(
              value = draftPhone,
              onValueChange = {
                draftPhone = it
                phoneError = null
              },
              label = strings.phoneFieldLabel,
              placeholder = strings.phoneFieldHint,
              leadingIcon = Icons.Outlined.Phone,
              keyboardType = KeyboardType.Phone,
              imeAction = ImeAction.Done,
              keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
              isError = phoneError != null,
              supportingText = phoneError,
              fieldModifier = Modifier.testTag("edit_profile_phone_input"),
            )
          }
        }

        UGymFormActions(
          cancelText = strings.cancelButton,
          confirmText = strings.saveButton,
          confirmEnabled = draftName.trim().isNotEmpty(),
          onCancel = { requestCloseEdit() },
          onConfirm = {
            val trimmedPhone = draftPhone.trim()
            val digits = trimmedPhone.filter { it.isDigit() }
            if (trimmedPhone.isNotEmpty() && digits.length < 7) {
              phoneError = strings.invalidPhoneError
              return@UGymFormActions
            }
            onUpdateProfile(draftName, trimmedPhone) {
              showEditDialog = false
            }
          },
        )
      }
    }
  }

  if (showLogoutDialog) {
    UGymPopupDialog(
      title = strings.logoutConfirmTitle,
      description = strings.confirmLogoutDesc,
      category = FeedbackCategory.INFO,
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
      confirmText = strings.deletePlanAction,
      cancelText = strings.cancelButton,
      iconOverride = Icons.Outlined.DeleteOutline,
      onConfirm = {
        showDeleteDialog = false
        onDeleteAccount()
      },
      onDismiss = { showDeleteDialog = false },
    )
  }

  PullToRefreshBox(
    isRefreshing = state.isLoading,
    onRefresh = onRefresh,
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
      // Profile Header
      item(key = "profile_header") {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box {
              Box(
                modifier =
                  Modifier
                    .size(84.dp)
                    .clickable(role = Role.Button) { showAvatarMenu = true }
                    .testTag("profile_avatar_edit_button"),
              ) {
                Box(
                  modifier =
                    Modifier
                      .fillMaxSize()
                      .clip(CircleShape)
                      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                      .padding(3.dp)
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
                Box(
                  modifier =
                    Modifier
                      .align(Alignment.BottomEnd)
                      .size(26.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.primary)
                      .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = strings.changePhotoBtn,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(14.dp),
                  )
                }
              }

              DropdownMenu(
                expanded = showAvatarMenu,
                onDismissRequest = { showAvatarMenu = false },
              ) {
                if (hasPhoto) {
                  DropdownMenuItem(
                    text = { Text(strings.viewPhotoBtn) },
                    leadingIcon = { Icon(Icons.Outlined.Visibility, contentDescription = null) },
                    onClick = {
                      showAvatarMenu = false
                      showAvatarPreview = true
                    },
                  )
                }
                DropdownMenuItem(
                  text = { Text(strings.changePhotoBtn) },
                  leadingIcon = { Icon(Icons.Outlined.PhotoCamera, contentDescription = null) },
                  onClick = {
                    showAvatarMenu = false
                    openPhotoPicker()
                  },
                )
                if (hasPhoto) {
                  DropdownMenuItem(
                    text = { Text(strings.removePhotoBtn, color = MaterialTheme.colorScheme.error) },
                    leadingIcon = {
                      Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                      )
                    },
                    onClick = {
                      showAvatarMenu = false
                      showRemovePhotoDialog = true
                    },
                  )
                }
              }
            }

            Row(
              horizontalArrangement = Arrangement.spacedBy(2.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(
                onClick = onOpenVisits,
                modifier = Modifier.size(48.dp),
              ) {
                Surface(
                  modifier = Modifier.size(38.dp),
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
              }

              IconButton(
                onClick = { showEditDialog = true },
                modifier = Modifier.size(48.dp).testTag("edit_profile_button"),
              ) {
                Surface(
                  modifier = Modifier.size(38.dp),
                  shape = CircleShape,
                  color = Color.Transparent,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Outlined.Edit,
                      contentDescription = strings.editProfileAction,
                      tint = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }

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

            val contactLine =
              listOfNotNull(
                state.user.email.takeIf { it.isNotBlank() },
                state.user.phone.takeIf { it.isNotBlank() },
              ).joinToString(" · ")
            if (contactLine.isNotBlank()) {
              Text(
                text = contactLine,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Row(
              modifier = Modifier.padding(top = 4.dp),
              horizontalArrangement = Arrangement.spacedBy(16.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              XInlineStat(
                value = state.user.totalVisitsCount.toString(),
                label = formatVisitsLabel(state.user.totalVisitsCount, state.language),
                onClick = onOpenVisits,
              )
              XInlineStat(
                value = state.user.activeMembershipsCount.toString(),
                label = formatMembershipsLabel(state.user.activeMembershipsCount, state.language),
                onClick = onOpenMemberships,
              )
              XInlineStat(
                value = state.user.totalReceiptsCount.toString(),
                label = formatReceiptsLabel(state.user.totalReceiptsCount, state.language),
                onClick = onOpenReceipts,
              )
            }
          }
        }
      }

      // Contribution Heatmap
      item(key = "contribution_graph") {
        WorkoutContributionGraphCard(
          days = state.workoutCalendar.days,
          isDark = ext.isDark,
          strings = strings,
          language = state.language,
        )
      }

      // Settings Card (entire rows are clickable / toggleable)
      item(key = "settings_card") {
        UGymCard(modifier = Modifier.fillMaxWidth()) {
          Column {
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clickable(role = Role.Button, onClick = onToggleLanguage)
                  .padding(horizontal = 16.dp, vertical = 12.dp),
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
                currentCode = state.language.code,
                onClick = onToggleLanguage,
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .toggleable(
                    value = state.isDarkTheme,
                    role = Role.Switch,
                    onValueChange = { onToggleDarkTheme() },
                  )
                  .padding(horizontal = 16.dp, vertical = 14.dp),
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
                    imageVector = if (state.isDarkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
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
                onCheckedChange = null,
                colors =
                  SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outline,
                  ),
                modifier = Modifier.testTag("theme_toggle_switch"),
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .toggleable(
                    value = state.pushEnabled,
                    role = Role.Switch,
                    onValueChange = onTogglePush,
                  )
                  .padding(horizontal = 16.dp, vertical = 14.dp),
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
                onCheckedChange = null,
                colors =
                  SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outline,
                  ),
                modifier = Modifier.testTag("push_notifications_switch"),
              )
            }
          }
        }
      }

      // Account Actions
      item(key = "account_actions") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          UGymSecondaryButton(
            text = strings.btnLogout,
            leadingIcon = Icons.AutoMirrored.Filled.Logout,
            onClick = { showLogoutDialog = true },
            modifier = Modifier.fillMaxWidth().testTag("logout_button"),
          )

          TextButton(
            onClick = { showDeleteDialog = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("delete_account_button"),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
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
        .heightIn(min = 40.dp)
        .clip(RoundedCornerShape(6.dp))
        .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
        .padding(horizontal = 2.dp, vertical = 4.dp),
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

@Composable
private fun WorkoutContributionGraphCard(
  days: List<WorkoutCalendarDay>,
  isDark: Boolean,
  strings: UGymStrings,
  language: AppLanguage,
) {
  val dayMap = remember(days) { days.associateBy { it.date } }
  val weeksCount = 26
  val weekdays = remember(language) { weekdayShortNames(language) }

  val (weeks, monthHeaders, activeDaysCount) =
    remember(dayMap, language) {
      val today = Calendar.getInstance()
      val todayYmd =
        String.format(
          Locale.US,
          "%04d-%02d-%02d",
          today.get(Calendar.YEAR),
          today.get(Calendar.MONTH) + 1,
          today.get(Calendar.DAY_OF_MONTH),
        )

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
          monthsList += monthShortName(monthOfWeek + 1, language)
          lastMonth = monthOfWeek
        } else {
          monthsList += null
        }

        val col = mutableListOf<HeatmapCell>()
        for (d in 0 until 7) {
          val y = cur.get(Calendar.YEAR)
          val m = cur.get(Calendar.MONTH)
          val dayNum = cur.get(Calendar.DAY_OF_MONTH)
          val ymd = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, dayNum)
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
              displayDate = "$dayNum ${monthShortName(m + 1, language)}",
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
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f).padding(end = 8.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = strings.activityTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "$activeDaysCount ${strings.activitySubtitleSuffix}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        selectedCell?.let { c ->
          val parts = buildList {
            if (c.totalSets > 0) add("${c.totalSets} ${strings.setsShort}")
            if (c.visitsCount > 0) add("${c.visitsCount} ${formatVisitsLabel(c.visitsCount, language)}")
            if (isEmpty()) add(strings.activityRest)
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
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.widthIn(max = 180.dp).padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }
      }

      Row(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.padding(top = 18.dp, end = 8.dp),
          verticalArrangement = Arrangement.spacedBy(cellGap),
        ) {
          listOf(weekdays[0], "", weekdays[2], "", weekdays[4], "", "").forEach { label ->
            Box(
              modifier = Modifier.height(cellSize),
              contentAlignment = Alignment.CenterStart,
            ) {
              if (label.isNotEmpty()) {
                Text(
                  text = label,
                  fontSize = 11.sp,
                  lineHeight = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  softWrap = false,
                )
              }
            }
          }
        }

        Column(
          modifier = Modifier.weight(1f).horizontalScroll(hScroll),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Box(modifier = Modifier.width(totalGridWidth).height(14.dp)) {
            var lastLabeledWeek = -3
            monthHeaders.forEachIndexed { wIdx, mLabel ->
              if (mLabel != null && wIdx - lastLabeledWeek >= 3) {
                lastLabeledWeek = wIdx
                Text(
                  text = mLabel,
                  fontSize = 11.sp,
                  lineHeight = 13.sp,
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
                  val cellDesc = buildString {
                    append(cell.displayDate)
                    append(": ")
                    if (cell.totalSets > 0 || cell.visitsCount > 0) {
                      if (cell.totalSets > 0) append("${cell.totalSets} ${strings.setsShort} ")
                      if (cell.visitsCount > 0) append("${cell.visitsCount} ${formatVisitsLabel(cell.visitsCount, language)}")
                    } else {
                      append(strings.activityRest)
                    }
                  }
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
                        .semantics {
                          contentDescription = cellDesc
                          selected = isSelected
                        }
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

      if (activeDaysCount == 0) {
        Text(
          text = strings.activityNoDataHint,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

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
            text = strings.activityLess,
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
            text = strings.activityMore,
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

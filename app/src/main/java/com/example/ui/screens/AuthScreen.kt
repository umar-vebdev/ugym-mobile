package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.DirectionalTabContent
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymFeedbackBanner
import com.example.ui.components.UGymPrimaryButton
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.viewmodel.UGymUiState
import com.example.ui.viewmodel.formatTimerMmSs
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
private val YMD_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
  state: UGymUiState,
  strings: UGymStrings,
  onToggleLanguage: () -> Unit,
  onClearError: () -> Unit = {},
  onGuestCatalog: () -> Unit,
  onSignIn: (String, String) -> Unit,
  onRegister: (
    fullName: String,
    email: String,
    birthDate: String,
    password: String,
    phone: String?,
    onSuccess: () -> Unit,
  ) -> Unit,
  onVerifyOtp: (String) -> Unit,
  onResendOtp: (String) -> Unit,
  onConfirmLater: () -> Unit,
  onResetPassword: (email: String, code: String, newPassword: String, onSuccess: () -> Unit) -> Unit = { _, _, _, _ -> },
) {
  val focusManager = LocalFocusManager.current
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var loginIdentity by rememberSaveable { mutableStateOf("") }
  var loginPassword by rememberSaveable { mutableStateOf("") }
  var loginPasswordVisible by rememberSaveable { mutableStateOf(false) }

  var regName by rememberSaveable { mutableStateOf("") }
  var regEmail by rememberSaveable { mutableStateOf("") }
  var regPhone by rememberSaveable { mutableStateOf("") }
  var regPassword by rememberSaveable { mutableStateOf("") }
  var regPasswordVisible by rememberSaveable { mutableStateOf(false) }
  var regBirthDate by rememberSaveable { mutableStateOf("") }
  var pdpaAccepted by rememberSaveable { mutableStateOf(false) }
  var showDatePicker by remember { mutableStateOf(false) }

  var otpCode by rememberSaveable { mutableStateOf("") }
  var otpEmail by rememberSaveable { mutableStateOf(state.authEmailForOtp) }
  var showResetPassword by rememberSaveable { mutableStateOf(false) }
  var newResetPassword by rememberSaveable { mutableStateOf("") }
  var resetPasswordVisible by rememberSaveable { mutableStateOf(false) }

  var localError by rememberSaveable { mutableStateOf<String?>(null) }

  LaunchedEffect(state.authEmailForOtp) {
    if (state.authEmailForOtp.isNotBlank()) {
      otpEmail = state.authEmailForOtp
    }
  }

  val displayedError = localError ?: state.authErrorMessage

  if (showDatePicker) {
    val pickerState = rememberDatePickerState()
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            pickerState.selectedDateMillis?.let { millis ->
              val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
              }
              regBirthDate = fmt.format(Date(millis))
              localError = null
            }
            showDatePicker = false
          },
        ) {
          Text(strings.calendarApplyBtn)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text(strings.cancelButton)
        }
      },
    ) {
      DatePicker(state = pickerState)
    }
  }

  fun clearAllErrors() {
    localError = null
    onClearError()
  }

  fun submitLogin() {
    clearAllErrors()
    if (loginIdentity.isBlank() || loginPassword.isBlank()) {
      localError = strings.authErrorEmptyFields
      return
    }
    focusManager.clearFocus()
    onSignIn(loginIdentity.trim(), loginPassword)
  }

  fun submitRegister() {
    clearAllErrors()
    val cleanEmail = regEmail.trim()
    when {
      regName.isBlank() || cleanEmail.isBlank() || regPassword.isBlank() || regBirthDate.isBlank() ->
        localError = strings.authErrorEmptyFields
      !EMAIL_REGEX.matches(cleanEmail) ->
        localError = strings.authErrorInvalidEmail
      regPassword.length < 8 ->
        localError = strings.authErrorShortPassword
      !YMD_REGEX.matches(regBirthDate.trim()) ->
        localError = strings.authErrorInvalidDate
      !pdpaAccepted ->
        localError = strings.authErrorPdpaRequired
      else -> {
        focusManager.clearFocus()
        onRegister(
          regName.trim(),
          cleanEmail,
          regBirthDate.trim(),
          regPassword,
          regPhone.trim().takeIf { it.isNotEmpty() },
        ) {
          otpEmail = cleanEmail
          showResetPassword = false
          otpCode = ""
          selectedTab = 2
        }
      }
    }
  }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.surface)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 20.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top Brand & Language Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.FitnessCenter,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(20.dp),
            )
          }
          Text(
            text = "uGym",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          LanguageTogglePill(
            currentCode = state.language.code,
            onClick = onToggleLanguage,
          )
          TextButton(
            onClick = onGuestCatalog,
            modifier = Modifier.heightIn(min = 48.dp).testTag("guest_catalog_button"),
          ) {
            Text(
              text = strings.guestCatalog,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      // Main Auth Content
      Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = strings.authWelcome,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = strings.authSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        SegmentedTabBar(
          tabs = listOf(strings.tabLogin, strings.tabRegister, strings.tabOtp),
          selectedIndex = selectedTab,
          onSelect = {
            selectedTab = it
            clearAllErrors()
          },
        )

        // Error banner ABOVE the card so it is never hidden behind the soft keyboard
        if (displayedError != null) {
          UGymFeedbackBanner(
            message = displayedError,
            category = FeedbackCategory.ERROR,
            onDismiss = { clearAllErrors() },
          )
        }

        DirectionalTabContent(selectedIndex = selectedTab, label = "auth_tab_panel") { tab ->
          when (tab) {
            0 ->
              UGymCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  UGymLabeledInput(
                    label = strings.labelEmailOrPhone,
                    value = loginIdentity,
                    onValueChange = {
                      loginIdentity = it
                      clearAllErrors()
                    },
                    placeholder = "name@mail.tj",
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    testTag = "login_identity_input",
                  )

                  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = strings.labelPassword,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      TextButton(
                        onClick = {
                          clearAllErrors()
                          val candidateEmail = loginIdentity.trim()
                          if (EMAIL_REGEX.matches(candidateEmail)) {
                            otpEmail = candidateEmail
                            onResendOtp(candidateEmail)
                          }
                          showResetPassword = true
                          selectedTab = 2
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                      ) {
                        Text(
                          text = strings.forgotPassword,
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.primary,
                        )
                      }
                    }
                    OutlinedTextField(
                      value = loginPassword,
                      onValueChange = {
                        loginPassword = it
                        clearAllErrors()
                      },
                      modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
                      singleLine = true,
                      visualTransformation =
                        if (loginPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                      trailingIcon = {
                        IconButton(onClick = { loginPasswordVisible = !loginPasswordVisible }) {
                          Icon(
                            imageVector = if (loginPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (loginPasswordVisible) strings.hidePassword else strings.showPassword,
                          )
                        }
                      },
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                      keyboardActions = KeyboardActions(onDone = { submitLogin() }),
                      shape = RoundedCornerShape(12.dp),
                      textStyle = MaterialTheme.typography.bodyMedium,
                      colors = authFieldColors(),
                    )
                  }

                  UGymPrimaryButton(
                    text = strings.btnSignIn,
                    onClick = { submitLogin() },
                    isLoading = state.isAuthLoading,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth().testTag("login_submit_button"),
                  )
                }
              }

            1 ->
              UGymCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  UGymLabeledInput(
                    label = strings.labelFullName,
                    value = regName,
                    onValueChange = {
                      regName = it
                      clearAllErrors()
                    },
                    placeholder = strings.placeholderFullName,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    testTag = "register_name_input",
                  )
                  UGymLabeledInput(
                    label = strings.labelEmailOtp,
                    value = regEmail,
                    onValueChange = {
                      regEmail = it
                      clearAllErrors()
                    },
                    placeholder = "name@mail.tj",
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    testTag = "register_email_input",
                  )
                  UGymLabeledInput(
                    label = strings.labelPhoneOptional,
                    value = regPhone,
                    onValueChange = {
                      regPhone = it
                      clearAllErrors()
                    },
                    placeholder = "+992900000000",
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    testTag = "register_phone_input",
                  )
                  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                      text = strings.labelPassword,
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    OutlinedTextField(
                      value = regPassword,
                      onValueChange = {
                        regPassword = it
                        clearAllErrors()
                      },
                      placeholder = {
                        Text(
                          text = strings.passwordMinHint,
                          style = MaterialTheme.typography.bodyMedium,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      },
                      modifier = Modifier.fillMaxWidth().testTag("register_password_input"),
                      singleLine = true,
                      visualTransformation =
                        if (regPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                      trailingIcon = {
                        IconButton(onClick = { regPasswordVisible = !regPasswordVisible }) {
                          Icon(
                            imageVector = if (regPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (regPasswordVisible) strings.hidePassword else strings.showPassword,
                          )
                        }
                      },
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                      keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                      shape = RoundedCornerShape(12.dp),
                      textStyle = MaterialTheme.typography.bodyMedium,
                      colors = authFieldColors(),
                    )
                  }
                  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                      text = strings.labelBirthDate,
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    OutlinedTextField(
                      value = regBirthDate,
                      onValueChange = {
                        regBirthDate = it
                        clearAllErrors()
                      },
                      placeholder = {
                        Text(
                          text = "YYYY-MM-DD",
                          style = MaterialTheme.typography.bodyMedium,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      },
                      trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                          Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = strings.labelBirthDate,
                          )
                        }
                      },
                      modifier = Modifier.fillMaxWidth().testTag("register_bday_input"),
                      singleLine = true,
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                      keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                      shape = RoundedCornerShape(12.dp),
                      textStyle = MaterialTheme.typography.bodyMedium,
                      colors = authFieldColors(),
                    )
                  }
                  Row(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .toggleable(
                          value = pdpaAccepted,
                          role = Role.Checkbox,
                          onValueChange = {
                            pdpaAccepted = it
                            clearAllErrors()
                          },
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Checkbox(
                      checked = pdpaAccepted,
                      onCheckedChange = null,
                      colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                    )
                    Text(
                      text = strings.pdpaConsent,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  UGymPrimaryButton(
                    text = strings.btnCreateAccount,
                    onClick = { submitRegister() },
                    enabled = pdpaAccepted,
                    isLoading = state.isAuthLoading,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth().testTag("register_submit_button"),
                  )
                }
              }

            else ->
              UGymCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                      text = if (showResetPassword) strings.btnResetPassword else strings.otpTitle,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    val targetLabel = otpEmail.ifBlank { state.user.email }
                    if (targetLabel.isNotBlank()) {
                      Text(
                        text = "${strings.otpSentPrefix} $targetLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }

                  UGymLabeledInput(
                    label = strings.labelEmail,
                    value = otpEmail,
                    onValueChange = {
                      otpEmail = it
                      clearAllErrors()
                    },
                    placeholder = "name@mail.tj",
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    testTag = "otp_email_input",
                  )

                  if (showResetPassword) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(
                        text = strings.labelNewPassword,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      OutlinedTextField(
                        value = newResetPassword,
                        onValueChange = {
                          newResetPassword = it
                          clearAllErrors()
                        },
                        placeholder = {
                          Text(
                            text = strings.passwordMinHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("reset_password_input"),
                        singleLine = true,
                        visualTransformation =
                          if (resetPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                          IconButton(onClick = { resetPasswordVisible = !resetPasswordVisible }) {
                            Icon(
                              imageVector = if (resetPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                              contentDescription = if (resetPasswordVisible) strings.hidePassword else strings.showPassword,
                            )
                          }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        colors = authFieldColors(),
                      )
                    }
                  }

                  // 6-digit OTP box input
                  Box(modifier = Modifier.fillMaxWidth()) {
                    BasicTextField(
                      value = otpCode,
                      onValueChange = { raw ->
                        otpCode = raw.filter { it.isDigit() }.take(6)
                        clearAllErrors()
                      },
                      singleLine = true,
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                      keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                      cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                      modifier =
                        Modifier
                          .fillMaxWidth()
                          .semantics { contentDescription = strings.otpTitle }
                          .testTag("otp_code_input"),
                      decorationBox = {
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                          for (i in 0 until 6) {
                            val ch = otpCode.getOrNull(i)?.toString() ?: ""
                            val isActive = i == otpCode.length.coerceAtMost(5)
                            val borderColor =
                              if (isActive) MaterialTheme.colorScheme.primary
                              else MaterialTheme.colorScheme.outlineVariant
                            Box(
                              modifier =
                                Modifier
                                  .weight(1f)
                                  .height(48.dp)
                                  .clip(RoundedCornerShape(12.dp))
                                  .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                  .border(if (isActive) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(12.dp)),
                              contentAlignment = Alignment.Center,
                            ) {
                              Text(
                                text = ch,
                                style = MonoTextStyles.medium,
                                color = MaterialTheme.colorScheme.onSurface,
                              )
                            }
                          }
                        }
                      },
                    )
                  }

                  UGymPrimaryButton(
                    text = if (showResetPassword) strings.btnResetPassword else strings.btnConfirmEmail,
                    isLoading = state.isAuthLoading,
                    onClick = {
                      clearAllErrors()
                      val targetEmail = otpEmail.trim().ifBlank { state.user.email }
                      if (!EMAIL_REGEX.matches(targetEmail)) {
                        localError = strings.authErrorInvalidEmail
                        return@UGymPrimaryButton
                      }
                      if (showResetPassword) {
                        if (newResetPassword.length < 8) {
                          localError = strings.authErrorShortPassword
                          return@UGymPrimaryButton
                        }
                        onResetPassword(targetEmail, otpCode, newResetPassword) {
                          showResetPassword = false
                          newResetPassword = ""
                          otpCode = ""
                          selectedTab = 0
                        }
                      } else {
                        onVerifyOtp(otpCode)
                      }
                    },
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth().testTag("otp_confirm_button"),
                  )

                  Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    if (state.otpSecondsLeft > 0) {
                      Text(
                        text = "${strings.resendIn} ${formatTimerMmSs(state.otpSecondsLeft)}",
                        style = MonoTextStyles.small,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp),
                      )
                    } else {
                      TextButton(
                        onClick = {
                          val targetEmail = otpEmail.trim().ifBlank { state.user.email }
                          if (EMAIL_REGEX.matches(targetEmail)) onResendOtp(targetEmail)
                          else localError = strings.authErrorInvalidEmail
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                      ) {
                        Text(
                          text = strings.otpResendAction,
                          style = MaterialTheme.typography.labelMedium,
                          color = MaterialTheme.colorScheme.primary,
                        )
                      }
                    }

                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceEvenly,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      TextButton(
                        onClick = {
                          showResetPassword = !showResetPassword
                          clearAllErrors()
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                      ) {
                        Text(
                          text = if (showResetPassword) strings.emailVerifyTitle else strings.forgotPassword,
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.primary,
                        )
                      }
                      if (state.isAuthenticated) {
                        TextButton(
                          onClick = onConfirmLater,
                          modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                          Text(
                            text = strings.confirmLater,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }
                    }
                  }
                }
              }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Footer Note
      Text(
        text = strings.authFooterCashNote,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
      )
    }
  }
}

@Composable
private fun UGymLabeledInput(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  testTag: String,
  keyboardType: KeyboardType = KeyboardType.Text,
  imeAction: ImeAction = ImeAction.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      placeholder = {
        Text(
          text = placeholder,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      modifier = Modifier.fillMaxWidth().testTag(testTag),
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
      keyboardActions = keyboardActions,
      shape = RoundedCornerShape(12.dp),
      textStyle = MaterialTheme.typography.bodyMedium,
      colors = authFieldColors(),
    )
  }
}

@Composable
private fun authFieldColors() =
  OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    cursorColor = MaterialTheme.colorScheme.primary,
  )

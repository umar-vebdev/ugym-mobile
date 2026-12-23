package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.DirectionalTabContent
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymFeedbackBanner
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.viewmodel.UGymUiState
import com.example.ui.viewmodel.formatTimerMmSs

@Composable
fun AuthScreen(
  state: UGymUiState,
  strings: UGymStrings,
  onToggleLanguage: () -> Unit,
  onGuestCatalog: () -> Unit,
  onSignIn: (String, String) -> Unit,
  onRegister: (fullName: String, email: String, birthDate: String, password: String, phone: String?) -> Unit,
  onVerifyOtp: (String) -> Unit,
  onResendOtp: (String) -> Unit,
  onConfirmLater: () -> Unit,
  onResetPassword: (email: String, code: String, newPassword: String) -> Unit = { _, _, _ -> },
) {
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var loginIdentity by rememberSaveable { mutableStateOf("rustam.saidov@mail.tj") }
  var loginPassword by rememberSaveable { mutableStateOf("password123") }

  var regName by rememberSaveable { mutableStateOf("") }
  var regEmail by rememberSaveable { mutableStateOf("") }
  var regPhone by rememberSaveable { mutableStateOf("") }
  var regPassword by rememberSaveable { mutableStateOf("") }
  var regBirthDate by rememberSaveable { mutableStateOf("1998-05-14") }
  var pdpaAccepted by rememberSaveable { mutableStateOf(true) }

  var otpCode by rememberSaveable { mutableStateOf("482916") }
  var otpEmail by rememberSaveable { mutableStateOf(state.authEmailForOtp.ifBlank { state.user.email }) }
  var showResetPassword by rememberSaveable { mutableStateOf(false) }
  var newResetPassword by rememberSaveable { mutableStateOf("") }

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
              contentDescription = "uGym",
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
            modifier = Modifier.testTag("guest_catalog_button"),
          ) {
            Text(
              text = strings.guestCatalog,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      // Main Auth Content
      Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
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
          onSelect = { selectedTab = it },
          useBorderedTrack = true,
        )

        DirectionalTabContent(selectedIndex = selectedTab, label = "auth_tab_panel") { tab ->
          when (tab) {
            0 ->
              UGymCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                  UGymLabeledInput(
                    label = strings.labelEmailOrPhone,
                    value = loginIdentity,
                    onValueChange = { loginIdentity = it },
                    placeholder = "name@mail.tj",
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
                      Text(
                        text = strings.forgotPassword,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier =
                          Modifier
                            .clickable { selectedTab = 2 }
                            .padding(vertical = 4.dp),
                      )
                    }
                    OutlinedTextField(
                      value = loginPassword,
                      onValueChange = { loginPassword = it },
                      modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
                      singleLine = true,
                      visualTransformation = PasswordVisualTransformation(),
                      shape = RoundedCornerShape(12.dp),
                      textStyle = MaterialTheme.typography.bodyMedium,
                      colors = authFieldColors(),
                    )
                  }

                  Button(
                    onClick = { onSignIn(loginIdentity, loginPassword) },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("login_submit_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                      ),
                  ) {
                    Text(
                      text = strings.btnSignIn,
                      style = MaterialTheme.typography.labelLarge,
                    )
                  }
                }
              }

            1 ->
              UGymCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  UGymLabeledInput(
                    label = strings.labelFullName,
                    value = regName,
                    onValueChange = { regName = it },
                    placeholder = "Рустам Саидов",
                    testTag = "register_name_input",
                  )
                  UGymLabeledInput(
                    label = strings.labelEmailOtp,
                    value = regEmail,
                    onValueChange = { regEmail = it },
                    placeholder = "name@mail.tj",
                    keyboardType = KeyboardType.Email,
                    testTag = "register_email_input",
                  )
                  UGymLabeledInput(
                    label = "Телефон (необязательно)",
                    value = regPhone,
                    onValueChange = { regPhone = it },
                    placeholder = "+992900000000",
                    keyboardType = KeyboardType.Phone,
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
                      onValueChange = { regPassword = it },
                      placeholder = {
                        Text(
                          text = "Минимум 8 символов",
                          style = MaterialTheme.typography.bodyMedium,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      },
                      modifier = Modifier.fillMaxWidth().testTag("register_password_input"),
                      singleLine = true,
                      visualTransformation = PasswordVisualTransformation(),
                      shape = RoundedCornerShape(12.dp),
                      textStyle = MaterialTheme.typography.bodyMedium,
                      colors = authFieldColors(),
                    )
                  }
                  UGymLabeledInput(
                    label = strings.labelBirthDate,
                    value = regBirthDate,
                    onValueChange = { regBirthDate = it },
                    placeholder = "YYYY-MM-DD",
                    testTag = "register_bday_input",
                  )
                  Row(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .clickable { pdpaAccepted = !pdpaAccepted },
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Checkbox(
                      checked = pdpaAccepted,
                      onCheckedChange = { pdpaAccepted = it },
                      colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                    )
                    Text(
                      text = strings.pdpaConsent,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.padding(top = 12.dp),
                    )
                  }
                  Button(
                    onClick = {
                      onRegister(
                        regName,
                        regEmail,
                        regBirthDate,
                        regPassword.ifBlank { "password123" },
                        regPhone.takeIf { it.isNotBlank() },
                      )
                      otpEmail = regEmail
                      selectedTab = 2
                    },
                    enabled = pdpaAccepted,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("register_submit_button"),
                    shape = RoundedCornerShape(12.dp),
                  ) {
                    Text(
                      text = strings.btnCreateAccount,
                      style = MaterialTheme.typography.labelLarge,
                    )
                  }
                }
              }

            else ->
              UGymCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                      text = strings.otpTitle,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "${strings.otpSentPrefix} ${otpEmail.ifBlank { state.user.email }}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }

                  UGymLabeledInput(
                    label = "Email",
                    value = otpEmail,
                    onValueChange = { otpEmail = it },
                    placeholder = "name@mail.tj",
                    keyboardType = KeyboardType.Email,
                    testTag = "otp_email_input",
                  )

                  if (showResetPassword) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(
                        text = "Новый пароль",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      OutlinedTextField(
                        value = newResetPassword,
                        onValueChange = { newResetPassword = it },
                        placeholder = {
                          Text(
                            text = "Минимум 8 символов",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("reset_password_input"),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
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
                        val digits = raw.filter { it.isDigit() }.take(6)
                        otpCode = digits
                      },
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                      cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                      modifier = Modifier.fillMaxWidth().testTag("otp_code_input"),
                      decorationBox = {
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                          for (i in 0 until 6) {
                            val ch = otpCode.getOrNull(i)?.toString() ?: ""
                            val borderColor =
                              if (ch.isNotEmpty() || i == otpCode.length) {
                                MaterialTheme.colorScheme.primary
                              } else {
                                MaterialTheme.colorScheme.outlineVariant
                              }
                            Box(
                              modifier =
                                Modifier
                                  .weight(1f)
                                  .height(48.dp)
                                  .clip(RoundedCornerShape(12.dp))
                                  .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                  .border(1.dp, borderColor, RoundedCornerShape(12.dp)),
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

                  Button(
                    onClick = {
                      if (showResetPassword) {
                        onResetPassword(otpEmail.ifBlank { state.user.email }, otpCode, newResetPassword)
                      } else {
                        onVerifyOtp(otpCode)
                      }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("otp_confirm_button"),
                    shape = RoundedCornerShape(12.dp),
                  ) {
                    Text(
                      text = if (showResetPassword) "Сбросить пароль" else strings.btnConfirmEmail,
                      style = MaterialTheme.typography.labelLarge,
                    )
                  }

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    if (state.otpSecondsLeft > 0) {
                      Text(
                        text = "${strings.resendIn} ${formatTimerMmSs(state.otpSecondsLeft)}",
                        style = MonoTextStyles.small,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    } else {
                      TextButton(onClick = { onResendOtp(otpEmail.ifBlank { state.user.email }) }) {
                        Text(
                          text = strings.otpResendAction,
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.primary,
                        )
                      }
                    }
                    TextButton(onClick = { showResetPassword = !showResetPassword }) {
                      Text(
                        text = if (showResetPassword) "Подтверждение email" else strings.forgotPassword,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                    TextButton(onClick = onConfirmLater) {
                      Text(
                        text = strings.confirmLater,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                }
              }
          }
        }

        if (state.authErrorMessage != null) {
          UGymFeedbackBanner(
            message = state.authErrorMessage,
            category = FeedbackCategory.ERROR,
          )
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
      keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
      shape = RoundedCornerShape(12.dp),
      textStyle = MaterialTheme.typography.bodyMedium,
      colors = authFieldColors(),
    )
  }
}

@Composable
private fun authFieldColors() =
  OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
  )

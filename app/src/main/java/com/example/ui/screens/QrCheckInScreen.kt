package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.ui.components.DirectionalTabContent
import com.example.ui.components.DynamicQrMatrixCanvas
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.LiveStatusDot
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.SlidingPillSwitcher
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymFeedbackBanner
import com.example.ui.components.UGymPrimaryButton
import com.example.ui.components.UGymSecondaryButton
import com.example.ui.components.XThinProgressBar
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState
import com.example.ui.viewmodel.formatTimerMmSs

@Composable
fun QrCheckInScreen(
  state: UGymUiState,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  initialTab: Int = 0,
  onSelectPass: (Int) -> Unit = {},
  onRefreshQr: () -> Unit = {},
  onOpenGyms: () -> Unit = {},
  onScanGymQr: (String) -> Unit = {},
  onSimulateScanCheckIn: () -> Unit,
  onDismissCheckInBanner: () -> Unit,
) {
  val context = LocalContext.current
  var selectedTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }
  val activePass = state.passes.getOrNull(state.selectedPassIndex) ?: state.passes.firstOrNull()
  val ext = UGymThemeDefaults.extendedColors

  // Boost screen brightness while showing My QR so turnstile optical scanners read easily
  DisposableEffect(selectedTab, activePass != null) {
    val window = (context as? Activity)?.window
    val prevBrightness = window?.attributes?.screenBrightness ?: -1f
    if (selectedTab == 0 && activePass != null && window != null) {
      val attrs = window.attributes
      attrs.screenBrightness = 1f
      window.attributes = attrs
    }
    onDispose {
      if (window != null) {
        val attrs = window.attributes
        attrs.screenBrightness = prevBrightness
        window.attributes = attrs
      }
    }
  }

  Box(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
          ),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      SegmentedTabBar(
        tabs = listOf(strings.tabMyQr, strings.tabScanner),
        selectedIndex = selectedTab,
        onSelect = {
          selectedTab = it
          if (it == 0) onDismissCheckInBanner()
        },
      )

      DirectionalTabContent(selectedIndex = selectedTab, label = "qr_mode_switch") { tab ->
        if (tab == 0) {
          Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            if (activePass == null) {
              UGymCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(24.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(ext.accentIconBg),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.CardMembership,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(28.dp),
                    )
                  }
                  Text(
                    text = strings.qrNoPassTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                  )
                  Text(
                    text = strings.qrNoPassDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                  )
                  UGymPrimaryButton(
                    text = strings.openGymsCatalogBtn,
                    leadingIcon = Icons.Outlined.Explore,
                    onClick = onOpenGyms,
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }
            } else {
              if (state.passes.size > 1) {
                SlidingPillSwitcher(
                  items = state.passes.map { it.shortLabel },
                  selectedIndex = state.selectedPassIndex,
                  compact = false,
                  onSelect = onSelectPass,
                )
              }

              if (state.qrError != null) {
                UGymFeedbackBanner(
                  title = strings.qrErrorRefresh,
                  message = state.qrError,
                  category = FeedbackCategory.ERROR,
                )
              }

              UGymCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(20.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                  ) {
                    Column(
                      modifier = Modifier.weight(1f).padding(end = 8.dp),
                      verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                      val title =
                        if (activePass.branch.isNotBlank()) {
                          "${activePass.gymName} · ${activePass.branch}"
                        } else {
                          activePass.gymName
                        }
                      Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        text = "${activePass.tariffName} · ${strings.qrRemainingPrefix} ${activePass.remainingPrimaryValue}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      LiveStatusDot(color = ext.success)
                      SuccessBadge(text = activePass.statusLabel.ifBlank { strings.statusActive })
                    }
                  }

                  // Real ISO/IEC 18004 QR code — ALWAYS black on solid white with quiet zone in both themes
                  Box(
                    modifier =
                      Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(
                          1.dp,
                          MaterialTheme.colorScheme.outlineVariant,
                          RoundedCornerShape(16.dp),
                        )
                        .padding(12.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    DynamicQrMatrixCanvas(
                      seed = state.qrCycleSeed,
                      payload = state.qrToken,
                      foregroundColor = Color.Black,
                      modifier = Modifier.size(216.dp).testTag("dynamic_qr_canvas"),
                    )
                  }

                  // Countdown & Progress Bar (switches to warning color at <= 10s)
                  val isExpiringSoon = state.qrSecondsLeft <= 10
                  val timerColor =
                    if (isExpiringSoon) ext.warning else MaterialTheme.colorScheme.primary
                  Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = strings.qrUpdatesLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                      Text(
                        text = formatTimerMmSs(state.qrSecondsLeft),
                        style = MonoTextStyles.medium,
                        color = timerColor,
                      )
                    }
                    val fraction = (state.qrSecondsLeft / 60f).coerceIn(0f, 1f)
                    XThinProgressBar(
                      progress = fraction,
                      fillColor = timerColor,
                    )
                  }

                  UGymSecondaryButton(
                    text = strings.qrRefreshButton,
                    leadingIcon = Icons.Outlined.Refresh,
                    iconTint = MaterialTheme.colorScheme.primary,
                    enabled = !state.isRefreshingQr,
                    onClick = onRefreshQr,
                    modifier = Modifier.fillMaxWidth().testTag("qr_refresh_button"),
                  )
                }
              }

              Text(
                text = strings.qrHelpText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp),
              )
            }
          }
        } else {
          GymScannerViewfinderPanel(
            strings = strings,
            checkInGymName = state.lastCheckInMessage,
            onDismissBanner = onDismissCheckInBanner,
            onScanGymQr = onScanGymQr,
            onSimulateScanCheckIn = onSimulateScanCheckIn,
          )
        }
      }
    }
  }
}

@Composable
private fun GymScannerViewfinderPanel(
  strings: UGymStrings,
  checkInGymName: String?,
  onDismissBanner: () -> Unit,
  onScanGymQr: (String) -> Unit,
  onSimulateScanCheckIn: () -> Unit,
) {
  val context = LocalContext.current
  var hasCameraPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    )
  }
  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasCameraPermission = granted
    }

  val transition = rememberInfiniteTransition(label = "scan_line")
  val lineOffset by
    transition.animateFloat(
      initialValue = 16f,
      targetValue = 172f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1800, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "scan_line_y",
    )

  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    UGymCard(modifier = Modifier.fillMaxWidth()) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        if (!hasCameraPermission) {
          Box(
            modifier =
              Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(UGymThemeDefaults.extendedColors.accentIconBg),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.PhotoCamera,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(30.dp),
            )
          }
          Text(
            text = strings.qrCameraPermissionTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Text(
            text = strings.qrCameraPermissionDesc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          UGymPrimaryButton(
            text = strings.qrGrantPermissionBtn,
            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            modifier = Modifier.fillMaxWidth(),
          )
          UGymSecondaryButton(
            text = strings.qrOpenSettingsBtn,
            onClick = {
              val intent =
                Intent(
                  Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                  Uri.fromParts("package", context.packageName, null),
                )
              runCatching { context.startActivity(intent) }
            },
            modifier = Modifier.fillMaxWidth(),
          )
        } else {
          Box(
            modifier =
              Modifier
                .size(192.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                  width = 2.dp,
                  color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                  shape = RoundedCornerShape(16.dp),
                ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.QrCodeScanner,
              contentDescription = strings.tabScanner,
              tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
              modifier = Modifier.size(48.dp),
            )
            Box(
              modifier =
                Modifier
                  .align(Alignment.TopCenter)
                  .offset(y = lineOffset.dp)
                  .fillMaxWidth(0.84f)
                  .height(2.dp)
                  .background(MaterialTheme.colorScheme.primary),
            )
          }

          Text(
            text = strings.scannerHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }

        if (BuildConfig.DEBUG) {
          UGymPrimaryButton(
            text = strings.scannerSimulateBtn,
            onClick = onSimulateScanCheckIn,
            height = 48.dp,
            modifier = Modifier.fillMaxWidth().testTag("simulate_qr_checkin_button"),
          )
        }
      }
    }

    if (checkInGymName != null) {
      UGymFeedbackBanner(
        title = strings.checkInSuccessTitle,
        message = checkInGymName,
        category = FeedbackCategory.SUCCESS,
        onDismiss = onDismissBanner,
      )
    }
  }
}

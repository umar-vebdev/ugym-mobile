package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.DynamicQrMatrixCanvas
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.DirectionalTabContent
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymFeedbackBanner
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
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
  onOpenHistory: () -> Unit,
  onSimulateScanCheckIn: () -> Unit,
  onDismissCheckInBanner: () -> Unit,
) {
  var selectedTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }
  val activePass = state.passes.getOrNull(state.selectedPassIndex) ?: state.passes.firstOrNull()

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
          top = contentPadding.calculateTopPadding() + 14.dp,
          bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Mode Switcher
      item {
        SegmentedTabBar(
          tabs = listOf(strings.tabMyQr, strings.tabScanner),
          selectedIndex = selectedTab,
          onSelect = {
            selectedTab = it
            if (it == 0) onDismissCheckInBanner()
          },
          useBorderedTrack = true,
        )
      }

      // Panel Content
      item {
        DirectionalTabContent(selectedIndex = selectedTab, label = "qr_mode_switch") { tab ->
          if (tab == 0) {
            Column(
              verticalArrangement = Arrangement.spacedBy(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              // Gym Pass Selector Pills (Figma 21:454: Titan Fitness | Олимп Парк)
              if (state.passes.size > 1) {
                Row(
                  horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  state.passes.forEachIndexed { idx, pass ->
                    val selected = idx == state.selectedPassIndex
                    Surface(
                      modifier =
                        Modifier
                          .clip(CircleShape)
                          .clickable(role = Role.Tab) { onSelectPass(idx) },
                      shape = CircleShape,
                      color =
                        if (selected) {
                          MaterialTheme.colorScheme.primary
                        } else {
                          MaterialTheme.colorScheme.surfaceContainerLowest
                        },
                      border =
                        if (selected) {
                          null
                        } else {
                          BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        },
                    ) {
                      Text(
                        text = pass.gymName,
                        style = MaterialTheme.typography.labelMedium,
                        color =
                          if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                          } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                          },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                      )
                    }
                  }
                }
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
                      Text(
                        text =
                          if (activePass != null) {
                            "${activePass.gymName} · ${activePass.branch}"
                          } else {
                            "Titan Fitness · Центр"
                          },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        text =
                          if (activePass != null) {
                            "${activePass.tariffName} · осталось ${activePass.remainingPrimaryValue}"
                          } else {
                            "Безлимит 30 дней"
                          },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    SuccessBadge(text = strings.statusActive)
                  }

                  // High-Contrast Dark QR Frame matching Figma 21:454
                  Box(
                    modifier =
                      Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                          1.dp,
                          MaterialTheme.colorScheme.outlineVariant,
                          RoundedCornerShape(16.dp),
                        )
                        .padding(18.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    DynamicQrMatrixCanvas(
                      seed = state.qrCycleSeed,
                      payload = state.qrToken,
                      foregroundColor = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.size(192.dp).testTag("dynamic_qr_canvas"),
                    )
                  }

                  // Countdown & Coral Progress Bar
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
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                    val fraction = (state.qrSecondsLeft / 60f).coerceIn(0f, 1f)
                    Box(
                      modifier =
                        Modifier
                          .fillMaxWidth()
                          .height(6.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.surfaceContainer),
                    ) {
                      Box(
                        modifier =
                          Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                      )
                    }
                  }

                  // Refresh Code Button (Figma 21:454)
                  OutlinedButton(
                    onClick = onRefreshQr,
                    modifier = Modifier.fillMaxWidth().height(46.dp).testTag("qr_refresh_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors =
                      ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                      ),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Refresh,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(18.dp),
                    )
                    Text(
                      text = strings.qrRefreshButton,
                      style = MaterialTheme.typography.labelLarge,
                      modifier = Modifier.padding(start = 8.dp),
                    )
                  }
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
          } else {
            GymScannerViewfinderPanel(
              strings = strings,
              checkInGymName = state.lastCheckInMessage,
              onSimulateScanCheckIn = onSimulateScanCheckIn,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GymScannerViewfinderPanel(
  strings: UGymStrings,
  checkInGymName: String?,
  onSimulateScanCheckIn: () -> Unit,
) {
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

        Button(
          onClick = onSimulateScanCheckIn,
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("simulate_qr_checkin_button"),
        ) {
          Text(
            text = strings.scannerSimulateBtn,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }

    if (checkInGymName != null) {
      UGymFeedbackBanner(
        title = strings.checkInSuccessTitle,
        message = checkInGymName,
        category = FeedbackCategory.SUCCESS,
      )
    }
  }
}

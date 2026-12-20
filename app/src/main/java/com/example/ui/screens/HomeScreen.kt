package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.domain.model.MembershipPass
import com.example.domain.model.PassLimitType
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymCircleIconButton
import com.example.ui.components.WarningBadge
import com.example.ui.components.initialsFor
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  state: UGymUiState,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  onToggleDarkTheme: () -> Unit,
  onMarkNotificationsRead: () -> Unit,
  onSwitchPass: () -> Unit,
  onSelectPass: (Int) -> Unit = {},
  onOpenScanner: () -> Unit,
  onOpenMyQr: () -> Unit,
  onOpenSchedule: (String) -> Unit,
  onOpenReceipts: () -> Unit,
  onOpenProfile: () -> Unit = {},
  onOpenGyms: () -> Unit = {},
) {
  var showNotifications by remember { mutableStateOf(false) }

  if (showNotifications) {
    ModalBottomSheet(
      onDismissRequest = { showNotifications = false },
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = strings.notificationsTitle,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        state.notifications.forEach { notification ->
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

  Box(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      contentPadding =
        PaddingValues(
          top = contentPadding.calculateTopPadding() + 16.dp,
          bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // Top Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f),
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
                  .size(44.dp)
                  .clip(CircleShape)
                  .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                  .clickable(onClick = onOpenProfile)
                  .testTag("home_avatar_button"),
            )
            Column {
              Text(
                text = strings.todayDate,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = state.user.firstName,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            UGymCircleIconButton(
              icon =
                if (state.isDarkTheme) {
                  Icons.Outlined.LightMode
                } else {
                  Icons.Outlined.DarkMode
                },
              contentDescription = if (state.isDarkTheme) "Светлая тема" else "Тёмная тема",
              onClick = onToggleDarkTheme,
              modifier = Modifier.testTag("theme_toggle_button"),
            )
            UGymCircleIconButton(
              icon = Icons.Outlined.Notifications,
              contentDescription = strings.notificationsTitle,
              badgeCount = state.unreadNotificationsCount,
              onClick = {
                onMarkNotificationsRead()
                showNotifications = true
              },
              modifier = Modifier.testTag("home_notifications_button"),
            )
          }
        }
      }

      // Active Membership Passes Carousel (bank-card style horizontal pager)
      item {
        val passes = state.passes
        val coroutineScope = rememberCoroutineScope()
        val pagerState =
          rememberPagerState(
            initialPage = state.selectedPassIndex.coerceIn(0, (passes.size - 1).coerceAtLeast(0)),
            pageCount = { passes.size },
          )

        LaunchedEffect(pagerState.settledPage) {
          if (passes.isNotEmpty()) {
            onSelectPass(pagerState.settledPage)
          }
        }

        val activeIndex = pagerState.currentPage.coerceIn(0, (passes.size - 1).coerceAtLeast(0))
        val nextIndex = if (passes.size > 1) (activeIndex + 1) % passes.size else 0
        val nextPass = passes.getOrNull(nextIndex)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.myMembershipTitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (passes.size > 1 && nextPass != null) {
              Text(
                text = "${activeIndex + 1} из ${passes.size} · ${nextPass.gymName} →",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier =
                  Modifier
                    .testTag("switch_pass_button")
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                      onSwitchPass()
                      coroutineScope.launch {
                        pagerState.animateScrollToPage(nextIndex)
                      }
                    }
                    .padding(horizontal = 6.dp, vertical = 10.dp),
              )
            }
          }

          if (passes.isNotEmpty()) {
            HorizontalPager(
              state = pagerState,
              modifier = Modifier.fillMaxWidth().testTag("membership_passes_pager"),
              contentPadding =
                PaddingValues(
                  start = 16.dp,
                  end = if (passes.size > 1) 28.dp else 16.dp,
                ),
              pageSpacing = 12.dp,
            ) { page ->
              val pass = passes[page]
              val matchingGym =
                state.gyms.find {
                  it.id == pass.gymId || it.name.equals(pass.gymName, ignoreCase = true)
                }
              val resolvedPass =
                pass.copy(
                  imageRes = pass.imageRes ?: matchingGym?.imageRes,
                  imageUrl = pass.imageUrl ?: matchingGym?.imageUrl,
                )
              val pageOffset =
                ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                  .absoluteValue
                  .coerceIn(0f, 1f)

              HeroMembershipPassCard(
                pass = resolvedPass,
                strings = strings,
                onOpenScanner = onOpenScanner,
                onOpenMyQr = onOpenMyQr,
                modifier =
                  Modifier.graphicsLayer {
                    val scale = lerp(0.96f, 1f, 1f - pageOffset)
                    scaleY = scale
                    alpha = lerp(0.86f, 1f, 1f - pageOffset)
                  },
              )
            }

            if (passes.size > 1) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                passes.indices.forEach { index ->
                  val isSelected = index == activeIndex
                  Box(
                    modifier =
                      Modifier
                        .height(6.dp)
                        .width(if (isSelected) 20.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                          if (isSelected) {
                            MaterialTheme.colorScheme.primary
                          } else {
                            MaterialTheme.colorScheme.outlineVariant
                          }
                        )
                        .clickable {
                          coroutineScope.launch { pagerState.animateScrollToPage(index) }
                        },
                  )
                }
              }
            }
          } else {
            UGymCard(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(52.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.secondaryContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.CardMembership,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp),
                  )
                }
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = "Нет активных абонементов",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "Выберите зал в каталоге и оформите заявку — оплата на кассе зала",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                  )
                }
                Button(
                  onClick = onOpenGyms,
                  modifier = Modifier.fillMaxWidth().height(48.dp),
                  shape = RoundedCornerShape(12.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Explore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "Открыть каталог залов",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(start = 8.dp),
                  )
                }
              }
            }
          }
        }
      }

      // Pending Membership Request Card
      state.pendingRequest?.let { request ->
        item {
          Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = strings.pendingRequestTitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            UGymCard(
              modifier = Modifier.fillMaxWidth().testTag("pending_request_card"),
              onClick = onOpenReceipts,
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.Top,
                ) {
                  Column(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Text(
                      text = request.gymName,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = request.tariffSummary,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  WarningBadge(text = strings.statusAwaitingPayment)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = request.paymentNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                  )
                  Text(
                    text = "${request.priceTjs} TJS",
                    style = MonoTextStyles.medium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }

      // Upcoming Group Class Booking
      state.upcomingBooking?.let { booking ->
        item {
          Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = strings.upcomingClassTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = strings.scheduleLink,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier =
                  Modifier
                    .testTag("home_schedule_link")
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenSchedule(booking.gymId) }
                    .padding(horizontal = 6.dp, vertical = 10.dp),
              )
            }

            UGymCard(
              modifier = Modifier.fillMaxWidth().testTag("upcoming_booking_card"),
              onClick = { onOpenSchedule(booking.gymId) },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                AsyncOrLocalImage(
                  localRes = booking.trainerAvatarRes,
                  remoteUrl = booking.trainerAvatarUrl,
                  contentDescription = booking.trainerName,
                  modifier =
                    Modifier
                      .size(56.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(12.dp),
                      ),
                )
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = booking.timeLabel,
                      style = MonoTextStyles.small,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                      text = strings.statusBooked,
                      style = MaterialTheme.typography.labelSmall,
                      color = UGymThemeDefaults.extendedColors.success,
                    )
                  }
                  Text(
                    text = booking.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "${booking.trainerName} · ${booking.roomLabel}",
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
  }
}

@Composable
private fun HeroMembershipPassCard(
  pass: MembershipPass,
  strings: UGymStrings,
  onOpenScanner: () -> Unit,
  onOpenMyQr: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  Surface(
    modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
    shape = RoundedCornerShape(16.dp),
    color = primaryColor,
    border = BorderStroke(1.dp, primaryColor),
  ) {
    Column {
      // Hero Image with Cobalt Gradient Overlay
      Box(modifier = Modifier.fillMaxWidth().height(116.dp)) {
        AsyncOrLocalImage(
          localRes = pass.imageRes,
          remoteUrl = pass.imageUrl,
          contentDescription = "${pass.gymName} ${pass.branch}",
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color.Transparent, primaryColor.copy(alpha = 0.65f), primaryColor)
                )
              )
        )
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .align(Alignment.TopCenter)
              .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SuccessBadge(
            text = pass.statusLabel.ifBlank { strings.statusActive },
            overPhoto = true,
          )
          Box(
            modifier =
              Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Text(
              text = pass.validUntilLabel,
              style = MonoTextStyles.small,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
        val titleText =
          if (pass.branch.isNotBlank()) "${pass.gymName} · ${pass.branch}" else pass.gymName
        Text(
          text = titleText,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 16.dp, vertical = 8.dp),
        )
      }

      // Pass Stats & Quick QR Buttons
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Column(
            modifier = Modifier.weight(1f).padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = strings.tariffLabel,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.inversePrimary,
            )
            Text(
              text = pass.tariffName,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text =
                if (pass.remainingLabelType == PassLimitType.VISITS) {
                  strings.remainingVisitsLabel
                } else {
                  strings.remainingLabel
                },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.inversePrimary,
            )
            Text(
              text = pass.remainingPrimaryValue,
              style = MaterialTheme.typography.displayMedium,
              color = MaterialTheme.colorScheme.onPrimary,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          val isDark = UGymThemeDefaults.extendedColors.isDark
          Button(
            onClick = onOpenScanner,
            modifier = Modifier.weight(1f).height(48.dp).testTag("hero_scanner_button"),
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                contentColor =
                  if (isDark) {
                    MaterialTheme.colorScheme.onSurface
                  } else {
                    MaterialTheme.colorScheme.primary
                  },
              ),
            contentPadding = PaddingValues(horizontal = 10.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.QrCodeScanner,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = strings.btnGymScanner,
              style = MaterialTheme.typography.labelMedium,
              maxLines = 1,
              modifier = Modifier.padding(start = 6.dp),
            )
          }

          Button(
            onClick = onOpenMyQr,
            modifier = Modifier.weight(1f).height(48.dp).testTag("hero_my_qr_button"),
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.inversePrimary.copy(alpha = 0.3f)),
            contentPadding = PaddingValues(horizontal = 10.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.QrCode2,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = strings.btnMyQr,
              style = MaterialTheme.typography.labelMedium,
              maxLines = 1,
              modifier = Modifier.padding(start = 6.dp),
            )
          }
        }
      }
    }
  }
}

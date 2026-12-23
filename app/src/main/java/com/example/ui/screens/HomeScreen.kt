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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CallMade
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.domain.model.MembershipPass
import com.example.domain.model.PassLimitType
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.PhotoOverlayPill
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.WarningBadge
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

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
  onOpenVisits: () -> Unit = {},
  onOpenDiary: () -> Unit = {},
  onOpenProfile: () -> Unit = {},
  onOpenGyms: () -> Unit = {},
) {
  val ext = UGymThemeDefaults.extendedColors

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
      // Greeting + Monthly Visits Streak Pill (Figma 21:2)
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            modifier = Modifier.weight(1f).padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = strings.todayDate,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "${strings.greetingPrefix} ${state.user.firstName}",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Surface(
            modifier =
              Modifier
                .clip(CircleShape)
                .clickable(onClick = onOpenVisits)
                .testTag("home_visits_pill"),
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(1.dp, ext.accentSoftBorder),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.LocalFireDepartment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = "${state.user.totalVisitsCount} ${strings.visitsMonthPillSuffix}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      // Active Membership Passes + Segmented Pill Switcher (Titan | Олимп)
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

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
            if (passes.size > 1) {
              Row(
                modifier =
                  Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .padding(3.dp)
                    .testTag("switch_pass_button"),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                passes.forEachIndexed { idx, pass ->
                  val selected = idx == activeIndex
                  Box(
                    modifier =
                      Modifier
                        .clip(CircleShape)
                        .background(
                          if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        )
                        .clickable {
                          onSelectPass(idx)
                          coroutineScope.launch { pagerState.animateScrollToPage(idx) }
                        }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = pass.shortLabel,
                      style = MaterialTheme.typography.labelSmall,
                      color =
                        if (selected) {
                          MaterialTheme.colorScheme.onPrimary
                        } else {
                          MaterialTheme.colorScheme.onSurfaceVariant
                        },
                      maxLines = 1,
                    )
                  }
                }
              }
            }
          }

          if (passes.isNotEmpty()) {
            HorizontalPager(
              state = pagerState,
              modifier = Modifier.fillMaxWidth().testTag("membership_passes_pager"),
              contentPadding = PaddingValues(horizontal = 16.dp),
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
                    val scale = lerp(0.97f, 1f, 1f - pageOffset)
                    scaleY = scale
                    alpha = lerp(0.88f, 1f, 1f - pageOffset)
                  },
              )
            }
          } else {
            UGymCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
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
                      .background(ext.accentIconBg),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.CardMembership,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp),
                  )
                }
                Text(
                  text = "Нет активных абонементов",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Выберите зал в каталоге и оформите заявку — оплата на кассе зала",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                Button(
                  onClick = onOpenGyms,
                  modifier = Modifier.fillMaxWidth().height(46.dp),
                  shape = RoundedCornerShape(12.dp),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = MaterialTheme.colorScheme.primary,
                      contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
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

      // Quick Action Shortcuts Row (Силовая база | Найти зал) — Figma 21:2
      item {
        val activePlan = state.activeWorkoutPlan ?: state.workoutPlan
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          HomeQuickActionCard(
            icon = Icons.Outlined.PlayArrow,
            title = activePlan.planHeader,
            subtitle = "Сегодня · ${activePlan.exercises.size} упр.",
            onClick = onOpenDiary,
            modifier = Modifier.weight(1f).testTag("home_quick_workout_card"),
          )
          HomeQuickActionCard(
            icon = Icons.Outlined.Explore,
            title = strings.findGymTitle,
            subtitle = "${state.gyms.size} ${strings.gymsNearbySuffix}",
            onClick = onOpenGyms,
            modifier = Modifier.weight(1f).testTag("home_quick_gyms_card"),
          )
        }
      }

      // Upcoming Group Class Booking (Figma 21:2)
      state.upcomingBooking?.let { booking ->
        item {
          Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                    .padding(horizontal = 6.dp, vertical = 6.dp),
              )
            }

            UGymCard(
              modifier = Modifier.fillMaxWidth().testTag("upcoming_booking_card"),
              onClick = { onOpenSchedule(booking.gymId) },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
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
                  verticalArrangement = Arrangement.spacedBy(3.dp),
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
                    SuccessBadge(text = strings.statusBooked)
                  }
                  Text(
                    text = booking.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${booking.trainerName} · ${booking.roomLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      // Pending Membership Request Card (Figma 21:2)
      state.pendingRequest?.let { request ->
        item {
          Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                    verticalArrangement = Arrangement.spacedBy(3.dp),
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
                  Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.AccessTime,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(15.dp),
                    )
                    Text(
                      text = request.paymentNote,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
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
    }
  }
}

@Composable
private fun HomeQuickActionCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = UGymThemeDefaults.extendedColors
  UGymCard(modifier = modifier, onClick = onClick) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Box(
          modifier =
            Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(ext.accentIconBg)
              .border(1.dp, ext.accentSoftBorder, RoundedCornerShape(10.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
        Icon(
          imageVector = Icons.AutoMirrored.Outlined.CallMade,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(16.dp),
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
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
  val cardSurface = MaterialTheme.colorScheme.surfaceContainerLowest
  UGymCard(modifier = modifier.fillMaxWidth()) {
    Column {
      // Hero Photo with Dark Bottom Gradient matching Figma 21:2
      Box(modifier = Modifier.fillMaxWidth().height(128.dp)) {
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
                  colors =
                    listOf(
                      Color.Black.copy(alpha = 0.15f),
                      Color.Black.copy(alpha = 0.50f),
                      cardSurface,
                    ),
                ),
              ),
        )
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .align(Alignment.TopCenter)
              .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SuccessBadge(
            text = pass.statusLabel.ifBlank { strings.statusActive },
            overPhoto = true,
          )
          PhotoOverlayPill(text = pass.validUntilLabel)
        }
        val titleText =
          if (pass.branch.isNotBlank()) "${pass.gymName} · ${pass.branch}" else pass.gymName
        Text(
          text = titleText,
          style = MaterialTheme.typography.headlineMedium,
          color = Color(0xFFE4E6EB),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier =
            Modifier
              .align(Alignment.BottomStart)
              .padding(horizontal = 16.dp, vertical = 10.dp),
        )
      }

      // Pass Stats, Progress Bar & Coral/Dark QR Action Buttons
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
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
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = pass.tariffName,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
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
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = pass.remainingPrimaryValue,
              style = MaterialTheme.typography.displayMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }

        // Remaining Progress Bar (Figma 21:2)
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
                .fillMaxWidth(pass.progressFraction.coerceIn(0.06f, 1f))
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = onOpenScanner,
            modifier = Modifier.weight(1f).height(46.dp).testTag("hero_scanner_button"),
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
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

          OutlinedButton(
            onClick = onOpenMyQr,
            modifier = Modifier.weight(1f).height(46.dp).testTag("hero_my_qr_button"),
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
              ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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

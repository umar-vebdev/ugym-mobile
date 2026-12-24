package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.domain.model.MembershipPass
import com.example.domain.model.PassLimitType
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.LiveStatusDot
import com.example.ui.components.PhotoOverlayPill
import com.example.ui.components.SlidingPillSwitcher
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymPrimaryButton
import com.example.ui.components.UGymSecondaryButton
import com.example.ui.components.WarningBadge
import com.example.ui.components.XThinProgressBar
import com.example.ui.i18n.UGymStrings
import com.example.ui.i18n.formatExercisesCount
import com.example.ui.i18n.formatGymsNearby
import com.example.ui.i18n.formatTodayDate
import com.example.ui.i18n.formatVisitsShortPill
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  state: UGymUiState,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  onRefresh: () -> Unit = {},
  onSelectPass: (Int) -> Unit = {},
  onOpenScanner: () -> Unit,
  onOpenMyQr: () -> Unit,
  onOpenSchedule: (String) -> Unit,
  onOpenReceipts: () -> Unit,
  onOpenVisits: () -> Unit = {},
  onOpenDiary: () -> Unit = {},
  onOpenGyms: () -> Unit = {},
) {
  val ext = UGymThemeDefaults.extendedColors
  val todayLabel = remember(state.language) { formatTodayDate(state.language) }
  val visitsPillText = remember(state.user.totalVisitsCount, state.language) {
    formatVisitsShortPill(state.user.totalVisitsCount, state.language)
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
          top = contentPadding.calculateTopPadding() + 16.dp,
          bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // Greeting + Monthly Visits Streak Pill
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
              text = todayLabel,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = if (state.user.firstName.isNotBlank()) {
                "${strings.greetingPrefix} ${state.user.firstName}"
              } else {
                strings.authWelcome
              },
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Box(
            modifier =
              Modifier
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onOpenVisits)
                .semantics { contentDescription = "$visitsPillText · ${strings.historyButton}" }
                .testTag("home_visits_pill"),
            contentAlignment = Alignment.Center,
          ) {
            Surface(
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
                  text = visitsPillText,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      // Active Membership Passes + Synchronized Pill Switcher
      item {
        val passes = state.passes
        val coroutineScope = rememberCoroutineScope()
        val pagerState =
          rememberPagerState(
            initialPage = state.selectedPassIndex.coerceIn(0, (passes.size - 1).coerceAtLeast(0)),
            pageCount = { passes.size },
          )

        // Sync pager swipes -> ViewModel
        LaunchedEffect(pagerState, passes.size) {
          if (passes.isEmpty()) return@LaunchedEffect
          snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
              if (page in passes.indices) {
                onSelectPass(page)
              }
            }
        }

        // Sync external ViewModel selection (e.g. from QrCheckInScreen) -> pager
        LaunchedEffect(state.selectedPassIndex, passes.size) {
          val target = state.selectedPassIndex.coerceIn(0, (passes.size - 1).coerceAtLeast(0))
          if (passes.isNotEmpty() && pagerState.currentPage != target && !pagerState.isScrollInProgress) {
            pagerState.animateScrollToPage(target)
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
              modifier = Modifier.padding(end = 10.dp),
            )
            if (passes.size == 2) {
              val livePagerPosition = pagerState.currentPage + pagerState.currentPageOffsetFraction
              SlidingPillSwitcher(
                items = passes.map { it.shortLabel },
                selectedIndex = activeIndex,
                pagerPosition = livePagerPosition,
                compact = true,
                modifier = Modifier.testTag("switch_pass_button"),
                onSelect = { idx ->
                  onSelectPass(idx)
                  coroutineScope.launch {
                    pagerState.animateScrollToPage(
                      page = idx,
                      animationSpec =
                        spring(
                          dampingRatio = Spring.DampingRatioNoBouncy,
                          stiffness = Spring.StiffnessMediumLow,
                        ),
                    )
                  }
                },
              )
            }
          }

          if (passes.size > 2) {
            val livePagerPosition = pagerState.currentPage + pagerState.currentPageOffsetFraction
            SlidingPillSwitcher(
              items = passes.map { it.shortLabel },
              selectedIndex = activeIndex,
              pagerPosition = livePagerPosition,
              compact = true,
              modifier = Modifier.padding(horizontal = 16.dp).testTag("switch_pass_button"),
              onSelect = { idx ->
                onSelectPass(idx)
                coroutineScope.launch {
                  pagerState.animateScrollToPage(idx)
                }
              },
            )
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
                  text = strings.noActivePassesTitle,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = strings.noActivePassesDesc,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                UGymPrimaryButton(
                  text = strings.openGymsCatalogBtn,
                  onClick = onOpenGyms,
                  leadingIcon = Icons.Outlined.Explore,
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }
        }
      }

      // Quick Action Shortcuts Row
      item {
        val activePlan = state.activeWorkoutPlan
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          HomeQuickActionCard(
            icon = Icons.Outlined.PlayArrow,
            title = activePlan?.planHeader ?: strings.chooseProgramTitle,
            subtitle =
              if (activePlan != null) {
                "${strings.todayExercisesPrefix} · ${formatExercisesCount(activePlan.exercises.size, state.language)}"
              } else {
                strings.chooseProgramSub
              },
            onClick = onOpenDiary,
            modifier = Modifier.weight(1f).testTag("home_quick_workout_card"),
          )
          HomeQuickActionCard(
            icon = Icons.Outlined.Explore,
            title = strings.findGymTitle,
            subtitle = formatGymsNearby(state.gyms.size, state.language),
            onClick = onOpenGyms,
            modifier = Modifier.weight(1f).testTag("home_quick_gyms_card"),
          )
        }
      }

      // Upcoming Group Class Booking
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
              Box(
                modifier =
                  Modifier
                    .heightIn(min = 48.dp)
                    .testTag("home_schedule_link")
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button) { onOpenSchedule(booking.gymId) }
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = strings.scheduleLink,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }

            UGymCard(
              modifier = Modifier.fillMaxWidth().testTag("upcoming_booking_card"),
              onClick = { onOpenSchedule(booking.gymId) },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                AsyncOrLocalImage(
                  localRes = booking.trainerAvatarRes,
                  remoteUrl = booking.trainerAvatarUrl,
                  contentDescription = booking.trainerName,
                  fallbackInitials = booking.trainerName.take(1).uppercase(),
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
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    if (request.priceTjs > 0) {
                      Text(
                        text = "${request.priceTjs} ${strings.currencyTjs}",
                        style = MonoTextStyles.medium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
  val ext = UGymThemeDefaults.extendedColors
  UGymCard(modifier = modifier.fillMaxWidth()) {
    Column {
      // Hero Photo fading into a high-contrast dark scrim so white text passes WCAG AA (>10:1) in both themes
      Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
        AsyncOrLocalImage(
          localRes = pass.imageRes,
          remoteUrl = pass.imageUrl,
          contentDescription = "",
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
                      Color.Black.copy(alpha = 0.22f),
                      Color(0x990A101D),
                      Color(0xE60A101D),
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
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            LiveStatusDot(color = ext.success)
            SuccessBadge(
              text = pass.statusLabel.ifBlank { strings.statusActive },
              overPhoto = true,
            )
          }
          PhotoOverlayPill(text = pass.validUntilLabel)
        }
        val titleText =
          if (pass.branch.isNotBlank()) "${pass.gymName} · ${pass.branch}" else pass.gymName
        Text(
          text = titleText,
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier =
            Modifier
              .align(Alignment.BottomStart)
              .padding(horizontal = 16.dp, vertical = 12.dp),
        )
      }

      // Pass Stats, Progress Bar & QR Action Buttons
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

        XThinProgressBar(
          progress = pass.progressFraction.coerceIn(0f, 1f),
          fillColor = MaterialTheme.colorScheme.primary,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          UGymPrimaryButton(
            text = strings.btnGymScanner,
            onClick = onOpenScanner,
            leadingIcon = Icons.Outlined.QrCodeScanner,
            modifier = Modifier.weight(1f).testTag("hero_scanner_button"),
          )

          UGymSecondaryButton(
            text = strings.btnMyQr,
            onClick = onOpenMyQr,
            leadingIcon = Icons.Outlined.QrCode2,
            modifier = Modifier.weight(1f).testTag("hero_my_qr_button"),
          )
        }
      }
    }
  }
}

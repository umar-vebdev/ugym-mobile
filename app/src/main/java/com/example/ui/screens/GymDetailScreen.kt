package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.Gym
import com.example.domain.model.GymTariff
import com.example.ui.components.AccentBadge
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.PhotoOverlayPill
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymFormActions
import com.example.ui.components.UGymFormField
import com.example.ui.components.UGymFormSheetHeader
import com.example.ui.components.UGymPopupDialog
import com.example.ui.components.UGymPrimaryButton
import com.example.ui.components.UGymSecondaryButton
import com.example.ui.i18n.LocalUGymStrings
import com.example.ui.i18n.UGymStrings
import com.example.ui.i18n.formatReviewsCount
import com.example.ui.i18n.formatSeatsLeft
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun GymDetailScreen(
  gym: Gym,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  initialTab: Int = 0,
  isAuthenticated: Boolean = true,
  onRequireAuth: () -> Unit = {},
  onOpenRequests: () -> Unit = {},
  onSubmitTariffRequest: (String) -> Unit,
  onBookClass: (String) -> Unit,
  onCancelBooking: (Int) -> Unit = {},
  onSubmitReview: (Int, String?) -> Unit = { _, _ -> },
) {
  val context = LocalContext.current
  val ext = UGymThemeDefaults.extendedColors
  val lang = if (strings.navHome == "Главная") com.example.ui.i18n.AppLanguage.RU else com.example.ui.i18n.AppLanguage.TJ
  var selectedTab by rememberSaveable(gym.id, initialTab) { mutableIntStateOf(initialTab) }

  var tariffToConfirm by remember { mutableStateOf<GymTariff?>(null) }
  var bookingIdToCancel by remember { mutableStateOf<Int?>(null) }
  var showReviewSheet by remember { mutableStateOf(false) }
  var reviewRating by rememberSaveable { mutableIntStateOf(5) }
  var reviewComment by rememberSaveable { mutableStateOf("") }
  var descriptionExpanded by rememberSaveable { mutableStateOf(false) }

  if (tariffToConfirm != null) {
    val tariff = tariffToConfirm!!
    UGymPopupDialog(
      title = strings.confirmRequestTitle,
      description = "${tariff.name} · ${tariff.priceTjs} ${strings.currencyTjs}\n${strings.confirmRequestDesc}",
      category = FeedbackCategory.INFO,
      confirmText = strings.confirmActionBtn,
      cancelText = strings.cancelButton,
      onConfirm = {
        onSubmitTariffRequest(tariff.id)
        tariffToConfirm = null
      },
      onDismiss = { tariffToConfirm = null },
    )
  }

  if (bookingIdToCancel != null) {
    val bId = bookingIdToCancel!!
    UGymPopupDialog(
      title = strings.cancelBookingConfirmTitle,
      category = FeedbackCategory.WARNING,
      confirmText = strings.cancelBookingBtn,
      cancelText = strings.stayBtn,
      onConfirm = {
        onCancelBooking(bId)
        bookingIdToCancel = null
      },
      onDismiss = { bookingIdToCancel = null },
    )
  }

  if (showReviewSheet) {
    ModalBottomSheet(
      onDismissRequest = { showReviewSheet = false },
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        UGymFormSheetHeader(title = strings.leaveReviewBtn, subtitle = gym.name)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = strings.reviewRatingLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (star in 1..5) {
              IconButton(onClick = { reviewRating = star }) {
                Icon(
                  imageVector = if (star <= reviewRating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                  contentDescription = "${strings.ratingDescPrefix} $star",
                  tint = if (star <= reviewRating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(30.dp),
                )
              }
            }
          }
        }
        UGymFormField(
          value = reviewComment,
          onValueChange = { reviewComment = it },
          label = strings.reviewCommentLabel,
          placeholder = strings.reviewCommentHint,
          singleLine = false,
          maxLines = 4,
        )
        UGymFormActions(
          cancelText = strings.cancelButton,
          confirmText = strings.reviewSubmitBtn,
          onCancel = { showReviewSheet = false },
          onConfirm = {
            onSubmitReview(reviewRating, reviewComment.trim().takeIf { it.isNotEmpty() })
            reviewComment = ""
            showReviewSheet = false
          },
        )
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
          start = 16.dp,
          end = 16.dp,
          top = contentPadding.calculateTopPadding() + 14.dp,
          bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Card (clean: only 2 pills over photo to prevent collision)
      item(key = "hero_card") {
        UGymCard(modifier = Modifier.fillMaxWidth()) {
          Column {
            Box(modifier = Modifier.fillMaxWidth().height(204.dp)) {
              AsyncOrLocalImage(
                localRes = gym.imageRes,
                remoteUrl = gym.imageUrl,
                contentDescription = gym.name,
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
                            Color.Black.copy(alpha = 0.25f),
                            Color.Transparent,
                            Color(0xAA0A0C10),
                          ),
                      ),
                    ),
              )
              PhotoOverlayPill(
                text = "${gym.rating} (${gym.reviewsCount})",
                leadingIcon = Icons.Filled.Star,
                iconTint = MaterialTheme.colorScheme.primary,
                modifier =
                  Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .semantics {
                      contentDescription = "${strings.ratingDescPrefix} ${gym.rating}, ${formatReviewsCount(gym.reviewsCount, lang)}"
                    },
              )
              SuccessBadge(
                text = gym.openUntil,
                overPhoto = true,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
              )
            }

            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              // Distance & hours cleanly below the photo
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "${gym.distanceKm} ${strings.distanceFromYouSuffix}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.AccessTime,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = gym.hours,
                    style = MonoTextStyles.small,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              if (!gym.description.isNullOrBlank()) {
                Text(
                  text = gym.description,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = if (descriptionExpanded) Int.MAX_VALUE else 3,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.clickable { descriptionExpanded = !descriptionExpanded },
                )
              }

              if (gym.amenities.isNotEmpty()) {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  gym.amenities.forEach { amenity ->
                    Box(
                      modifier =
                        Modifier
                          .clip(RoundedCornerShape(8.dp))
                          .background(MaterialTheme.colorScheme.surfaceContainerLow)
                          .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                      Text(
                        text = amenity,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                UGymSecondaryButton(
                  text = strings.routeButton,
                  leadingIcon = Icons.Outlined.Directions,
                  iconTint = MaterialTheme.colorScheme.primary,
                  onClick = {
                    val uri =
                      if (gym.latitude != null && gym.longitude != null) {
                        Uri.parse("geo:${gym.latitude},${gym.longitude}?q=${gym.latitude},${gym.longitude}(${Uri.encode(gym.name)})")
                      } else {
                        Uri.parse("geo:0,0?q=${Uri.encode("${gym.name} ${gym.address}")}")
                      }
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                      .onFailure { Toast.makeText(context, strings.openMapError, Toast.LENGTH_SHORT).show() }
                  },
                  modifier = Modifier.weight(1f),
                )

                UGymSecondaryButton(
                  text = strings.shareButton,
                  leadingIcon = Icons.Outlined.Share,
                  iconTint = MaterialTheme.colorScheme.primary,
                  onClick = {
                    val branchPart = if (gym.branch.isNotBlank()) " (${gym.branch})" else ""
                    val shareIntent =
                      Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                          Intent.EXTRA_TEXT,
                          "${gym.name}$branchPart — ${gym.address}, ${gym.hours}",
                        )
                      }
                    runCatching {
                      context.startActivity(Intent.createChooser(shareIntent, strings.shareButton))
                    }.onFailure {
                      Toast.makeText(context, strings.shareError, Toast.LENGTH_SHORT).show()
                    }
                  },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      // Segmented Tabs
      item(key = "tabs") {
        SegmentedTabBar(
          tabs = listOf(strings.tabTariffs, strings.tabSchedule, strings.tabReviews),
          selectedIndex = selectedTab,
          onSelect = { selectedTab = it },
        )
      }

      when (selectedTab) {
        0 -> {
          if (!gym.isDetailLoaded && gym.tariffs.isEmpty()) {
            item(key = "tariffs_loading") { LoadingPlaceholder() }
          } else if (gym.tariffs.isEmpty()) {
            item(key = "tariffs_empty") { EmptyTabCard(text = strings.emptyTariffsText) }
          } else {
            itemsIndexed(items = gym.tariffs, key = { _, t -> "tariff_${t.id}" }) { _, tariff ->
              val cardBorder =
                if (tariff.isPrimary) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.outlineVariant
              UGymCard(modifier = Modifier.fillMaxWidth(), borderColor = cardBorder) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  if (tariff.isPrimary) {
                    AccentBadge(text = strings.popularBadge)
                  }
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
                        text = tariff.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        text = tariff.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Text(
                      text = "${tariff.priceTjs} ${strings.currencyTjs}",
                      style = MonoTextStyles.medium,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }

                  if (!tariff.description.isNullOrBlank()) {
                    Row(
                      verticalAlignment = Alignment.Top,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.Payments,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp).size(16.dp),
                      )
                      Text(
                        text = tariff.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }

                  if (tariff.requested) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                      Button(
                        onClick = onOpenRequests,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("tariff_request_${tariff.id}"),
                        shape = CircleShape,
                        colors =
                          ButtonDefaults.buttonColors(
                            containerColor = ext.successContainer,
                            contentColor = ext.onSuccessContainer,
                          ),
                      ) {
                        Text(
                          text = strings.btnRequestCreated,
                          style = MaterialTheme.typography.labelLarge,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                      TextButton(
                        onClick = onOpenRequests,
                        modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp),
                      ) {
                        Text(text = strings.openInRequestsBtn, color = MaterialTheme.colorScheme.primary)
                      }
                    }
                  } else if (tariff.isPrimary) {
                    UGymPrimaryButton(
                      text = strings.btnSubmitRequest,
                      onClick = {
                        if (isAuthenticated) tariffToConfirm = tariff else onRequireAuth()
                      },
                      modifier = Modifier.fillMaxWidth().testTag("tariff_request_${tariff.id}"),
                    )
                  } else {
                    UGymSecondaryButton(
                      text = strings.btnSubmitRequest,
                      onClick = {
                        if (isAuthenticated) tariffToConfirm = tariff else onRequireAuth()
                      },
                      modifier = Modifier.fillMaxWidth().testTag("tariff_request_${tariff.id}"),
                    )
                  }
                }
              }
            }
          }
        }

        1 -> {
          if (!gym.isDetailLoaded && gym.schedule.isEmpty()) {
            item(key = "schedule_loading") { LoadingPlaceholder() }
          } else if (gym.schedule.isEmpty()) {
            item(key = "schedule_empty") { EmptyTabCard(text = strings.emptyScheduleText) }
          } else {
            itemsIndexed(items = gym.schedule, key = { _, item -> "class_${item.id}" }) { idx, item ->
              val noSpots = item.spotsLeft <= 0 && !item.booked
              Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    modifier = Modifier.weight(1f).padding(end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    AsyncOrLocalImage(
                      localRes = item.trainerAvatarRes,
                      remoteUrl = item.trainerAvatarUrl,
                      contentDescription = "",
                      fallbackInitials = item.title.take(1).uppercase(),
                      modifier =
                        Modifier
                          .size(42.dp)
                          .clip(CircleShape)
                          .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                      Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = "${item.subtitle} · ${formatSeatsLeft(item.spotsLeft, lang)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }

                  when {
                    item.booked && item.backendBookingId != null ->
                      TextButton(
                        onClick = { bookingIdToCancel = item.backendBookingId },
                        modifier = Modifier.heightIn(min = 48.dp),
                      ) {
                        Text(
                          text = strings.cancelBookingBtn,
                          style = MaterialTheme.typography.labelMedium,
                          color = MaterialTheme.colorScheme.error,
                        )
                      }
                    item.booked ->
                      SuccessBadge(text = strings.btnClassBooked)
                    else ->
                      Button(
                        onClick = {
                          if (isAuthenticated) onBookClass(item.id) else onRequireAuth()
                        },
                        enabled = !noSpots,
                        shape = CircleShape,
                        colors =
                          ButtonDefaults.buttonColors(
                            containerColor = ext.ctaContainer,
                            contentColor = ext.onCtaContainer,
                          ),
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                      ) {
                        Text(
                          text = if (noSpots) strings.noSpotsLeftBtn else strings.btnBookClass,
                          style = MaterialTheme.typography.labelMedium,
                        )
                      }
                  }
                }
                if (idx < gym.schedule.lastIndex) {
                  HorizontalDivider(thickness = 0.75.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
              }
            }
          }
        }

        else -> {
          item(key = "reviews_header") {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = formatReviewsCount(gym.reviewsCount, lang),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              UGymSecondaryButton(
                text = strings.leaveReviewBtn,
                leadingIcon = Icons.Outlined.RateReview,
                iconTint = MaterialTheme.colorScheme.primary,
                onClick = {
                  if (isAuthenticated) showReviewSheet = true else onRequireAuth()
                },
              )
            }
          }

          if (!gym.isDetailLoaded && gym.reviews.isEmpty()) {
            item(key = "reviews_loading") { LoadingPlaceholder() }
          } else if (gym.reviews.isEmpty()) {
            item(key = "reviews_empty") { EmptyTabCard(text = strings.emptyReviewsText) }
          } else {
            itemsIndexed(items = gym.reviews, key = { _, r -> "review_${r.id}" }) { idx, review ->
              Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = review.author,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.weight(1f).padding(end = 8.dp),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                      modifier = Modifier.semantics {
                        contentDescription = "${strings.ratingDescPrefix} ${review.rating}"
                      },
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp),
                      )
                      Text(
                        text = "${review.rating} · ${review.dateLabel}",
                        style = MonoTextStyles.small,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                  Text(
                    text = review.comment,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (idx < gym.reviews.lastIndex) {
                  HorizontalDivider(thickness = 0.75.dp, color = MaterialTheme.colorScheme.outlineVariant)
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
private fun LoadingPlaceholder() {
  Box(
    modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
    contentAlignment = Alignment.Center,
  ) {
    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
  }
}

@Composable
private fun EmptyTabCard(text: String) {
  UGymCard(modifier = Modifier.fillMaxWidth()) {
    Box(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

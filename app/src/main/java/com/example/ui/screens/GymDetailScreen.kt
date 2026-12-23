package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.Gym
import com.example.ui.components.AccentBadge
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.PhotoOverlayPill
import com.example.ui.components.DirectionalTabContent
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GymDetailScreen(
  gym: Gym,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  initialTab: Int = 0,
  onBack: () -> Unit,
  onSubmitTariffRequest: (String) -> Unit,
  onBookClass: (String) -> Unit,
) {
  val context = LocalContext.current
  val ext = UGymThemeDefaults.extendedColors
  var selectedTab by rememberSaveable(gym.id, initialTab) { mutableIntStateOf(initialTab) }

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
      // Hero Photo with 4-corner overlay pills + Amenities + Route/Share Card (Figma 21:329)
      item {
        UGymCard(modifier = Modifier.fillMaxWidth()) {
          Column {
            Box(modifier = Modifier.fillMaxWidth().height(184.dp)) {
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
                            Color.Black.copy(alpha = 0.20f),
                            Color.Transparent,
                            Color(0xCC111316),
                          ),
                      ),
                    ),
              )
              // Top-left Rating pill
              PhotoOverlayPill(
                text = "${gym.rating} (${gym.reviewsCount})",
                leadingIcon = Icons.Filled.Star,
                iconTint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
              )
              // Top-right Open status pill
              SuccessBadge(
                text = gym.openUntil,
                overPhoto = true,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
              )
              // Bottom-left Distance pill
              PhotoOverlayPill(
                text = "${gym.distanceKm} км от вас",
                leadingIcon = Icons.Outlined.LocationOn,
                iconTint = MaterialTheme.colorScheme.primary,
                mono = false,
                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
              )
              // Bottom-right Hours pill
              PhotoOverlayPill(
                text = gym.hours,
                modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
              )
            }

            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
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

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                OutlinedButton(
                  onClick = {
                    val uri = Uri.parse("geo:0,0?q=${Uri.encode("${gym.name} ${gym.address} Душанбе")}")
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                  },
                  modifier = Modifier.weight(1f).height(46.dp),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  colors =
                    ButtonDefaults.outlinedButtonColors(
                      containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                      contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Directions,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = strings.routeButton,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(start = 6.dp),
                  )
                }

                OutlinedButton(
                  onClick = {
                    val shareIntent =
                      Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                          Intent.EXTRA_TEXT,
                          "${gym.name} (${gym.branch}) — ${gym.address}, ${gym.hours}",
                        )
                      }
                    runCatching {
                      context.startActivity(Intent.createChooser(shareIntent, strings.shareButton))
                    }
                  },
                  modifier = Modifier.weight(1f).height(46.dp),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  colors =
                    ButtonDefaults.outlinedButtonColors(
                      containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                      contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(17.dp),
                  )
                  Text(
                    text = strings.shareButton,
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

      // Segmented Tabs
      item {
        SegmentedTabBar(
          tabs = listOf(strings.tabTariffs, strings.tabSchedule, strings.tabReviews),
          selectedIndex = selectedTab,
          onSelect = { selectedTab = it },
          useBorderedTrack = true,
        )
      }

      // Active Panel Content
      item {
        DirectionalTabContent(selectedIndex = selectedTab, label = "gym_detail_panel") { tab ->
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (tab) {
              0 ->
                gym.tariffs.forEach { tariff ->
                  val cardBorder =
                    if (tariff.isPrimary) {
                      MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                    } else {
                      MaterialTheme.colorScheme.outlineVariant
                    }
                  UGymCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = cardBorder,
                  ) {
                    Column(
                      modifier = Modifier.padding(16.dp),
                      verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                      if (tariff.isPrimary) {
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.SpaceBetween,
                          verticalAlignment = Alignment.CenterVertically,
                        ) {
                          AccentBadge(text = strings.popularBadge)
                          Text(
                            text = "${tariff.priceTjs} TJS",
                            style = MonoTextStyles.medium,
                            color = MaterialTheme.colorScheme.primary,
                          )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                      } else {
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
                            text = "${tariff.priceTjs} TJS",
                            style = MonoTextStyles.medium,
                            color = MaterialTheme.colorScheme.primary,
                          )
                        }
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

                      if (tariff.isPrimary || tariff.requested) {
                        Button(
                          onClick = { onSubmitTariffRequest(tariff.id) },
                          enabled = !tariff.requested,
                          modifier =
                            Modifier
                              .fillMaxWidth()
                              .height(48.dp)
                              .testTag("tariff_request_${tariff.id}"),
                          shape = RoundedCornerShape(12.dp),
                          colors =
                            if (tariff.requested) {
                              ButtonDefaults.buttonColors(
                                disabledContainerColor = ext.successContainer,
                                disabledContentColor = ext.onSuccessContainer,
                              )
                            } else {
                              ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                              )
                            },
                        ) {
                          Text(
                            text =
                              if (tariff.requested) {
                                strings.btnRequestCreated
                              } else {
                                strings.btnSubmitRequest
                              },
                            style = MaterialTheme.typography.labelLarge,
                          )
                        }
                      } else {
                        OutlinedButton(
                          onClick = { onSubmitTariffRequest(tariff.id) },
                          modifier =
                            Modifier
                              .fillMaxWidth()
                              .height(48.dp)
                              .testTag("tariff_request_${tariff.id}"),
                          shape = RoundedCornerShape(12.dp),
                          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                          colors =
                            ButtonDefaults.outlinedButtonColors(
                              containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                              contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        ) {
                          Text(
                            text = strings.btnSubmitRequest,
                            style = MaterialTheme.typography.labelLarge,
                          )
                        }
                      }
                    }
                  }
                }

              1 ->
                gym.schedule.forEach { item ->
                  UGymCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(16.dp),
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
                          contentDescription = item.title,
                          modifier =
                            Modifier
                              .size(40.dp)
                              .clip(CircleShape)
                              .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                        )
                        Column {
                          Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                          )
                          Text(
                            text = "${item.subtitle} · ${item.spotsLeft} ${strings.seatsLeftSuffix}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }

                      Button(
                        onClick = { onBookClass(item.id) },
                        enabled = !item.booked,
                        shape = RoundedCornerShape(12.dp),
                        colors =
                          if (item.booked) {
                            ButtonDefaults.buttonColors(
                              disabledContainerColor = ext.successContainer,
                              disabledContentColor = ext.onSuccessContainer,
                            )
                          } else {
                            ButtonDefaults.buttonColors(
                              containerColor = MaterialTheme.colorScheme.primary,
                              contentColor = MaterialTheme.colorScheme.onPrimary,
                            )
                          },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                      ) {
                        Text(
                          text = if (item.booked) strings.btnClassBooked else strings.btnBookClass,
                          style = MaterialTheme.typography.labelMedium,
                        )
                      }
                    }
                  }
                }

              else ->
                gym.reviews.forEach { review ->
                  UGymCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                      modifier = Modifier.padding(16.dp),
                      verticalArrangement = Arrangement.spacedBy(8.dp),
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
                        )
                        Text(
                          text = "${review.rating} ★ · ${review.dateLabel}",
                          style = MonoTextStyles.small,
                          color = MaterialTheme.colorScheme.primary,
                        )
                      }
                      Text(
                        text = review.comment,
                        style = MaterialTheme.typography.bodyMedium,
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
}

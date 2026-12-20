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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Schedule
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.Gym
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymCircleIconButton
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
          top = contentPadding.calculateTopPadding() + 12.dp,
          bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // Contextual Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            UGymCircleIconButton(
              icon = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Назад",
              onClick = onBack,
              modifier = Modifier.testTag("gym_detail_back_button"),
            )
            Column {
              Text(
                text = gym.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${gym.branch} · ${gym.address}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          UGymCircleIconButton(
            icon = Icons.Outlined.Call,
            contentDescription = "Позвонить в зал",
            tint = MaterialTheme.colorScheme.primary,
            onClick = {
              val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${gym.phone}"))
              runCatching { context.startActivity(intent) }
            },
          )
        }
      }

      // Hero Photo & Amenities Card
      item {
        UGymCard(modifier = Modifier.fillMaxWidth()) {
          Column {
            AsyncOrLocalImage(
              localRes = gym.imageRes,
              remoteUrl = gym.imageUrl,
              contentDescription = gym.name,
              modifier = Modifier.fillMaxWidth().height(176.dp),
            )
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = UGymThemeDefaults.extendedColors.warning,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = gym.rating.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "(${gym.reviewsCount} ${strings.reviewsSuffix})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                SuccessBadge(text = gym.openUntil)
              }

              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                gym.amenities.forEach { amenity ->
                  Box(
                    modifier =
                      Modifier
                        .clip(CircleShape)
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
                  modifier = Modifier.weight(1f).height(48.dp),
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
                  onClick = {},
                  modifier = Modifier.weight(1f).height(48.dp),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  colors =
                    ButtonDefaults.outlinedButtonColors(
                      containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                      contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = gym.hours,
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
        val ext = UGymThemeDefaults.extendedColors
        AnimatedContent(targetState = selectedTab, label = "gym_detail_panel") { tab ->
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (tab) {
              0 ->
                gym.tariffs.forEach { tariff ->
                  UGymCard(modifier = Modifier.fillMaxWidth()) {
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

                      if (!tariff.description.isNullOrBlank()) {
                        Text(
                          text = tariff.description,
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }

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
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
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

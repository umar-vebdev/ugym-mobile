package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.Gym
import com.example.domain.model.GymFilterTag
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.DirectionalTabContent
import com.example.ui.components.PhotoOverlayPill
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.viewmodel.UGymUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GymsScreen(
  state: UGymUiState,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  onQueryChange: (String) -> Unit,
  onToggleFilter: (GymFilterTag) -> Unit,
  onClearFilters: () -> Unit,
  onToggleMap: () -> Unit,
  onSelectGym: (String) -> Unit,
) {
  val filtered = state.filteredGyms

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
      // Search + Map Toggle Row + Wrapped Filter Chips (Figma 21:176)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedTextField(
              value = state.searchQuery,
              onValueChange = onQueryChange,
              placeholder = {
                Text(
                  text = strings.searchHint,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Outlined.Search,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              },
              trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                  IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                      imageVector = Icons.Outlined.Close,
                      contentDescription = strings.clearFilters,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              textStyle = MaterialTheme.typography.bodyMedium,
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                  unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                  focusedBorderColor = MaterialTheme.colorScheme.primary,
                  unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
              modifier = Modifier.weight(1f).testTag("gyms_search_input"),
            )

            Surface(
              modifier =
                Modifier
                  .height(52.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .clickable(role = Role.Button, onClick = onToggleMap)
                  .testTag("toggle_map_button"),
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceContainerLowest,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector =
                    if (state.showGymsMap) {
                      Icons.AutoMirrored.Outlined.FormatListBulleted
                    } else {
                      Icons.Outlined.Map
                    },
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = if (state.showGymsMap) strings.listButton else strings.mapButton,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            GymFilterChip(
              label = strings.filterNearby,
              selected = state.activeFilters.contains(GymFilterTag.NEARBY),
              onClick = { onToggleFilter(GymFilterTag.NEARBY) },
            )
            GymFilterChip(
              label = strings.filterShower,
              selected = state.activeFilters.contains(GymFilterTag.SHOWER),
              onClick = { onToggleFilter(GymFilterTag.SHOWER) },
            )
            GymFilterChip(
              label = strings.filterParking,
              selected = state.activeFilters.contains(GymFilterTag.PARKING),
              onClick = { onToggleFilter(GymFilterTag.PARKING) },
            )
            GymFilterChip(
              label = strings.filterGroup,
              selected = state.activeFilters.contains(GymFilterTag.GROUP),
              onClick = { onToggleFilter(GymFilterTag.GROUP) },
            )
            GymFilterChip(
              label = strings.filterSauna,
              selected = state.activeFilters.contains(GymFilterTag.SAUNA),
              onClick = { onToggleFilter(GymFilterTag.SAUNA) },
            )
          }
        }
      }

      // Map or List
      item {
        DirectionalTabContent(
          selectedIndex = if (state.showGymsMap) 1 else 0,
          label = "gyms_view_mode",
        ) { mode ->
          if (mode == 1) {
            StylizedClubsMapCard(
              gyms = filtered.ifEmpty { state.gyms },
              onSelectGym = onSelectGym,
            )
          } else if (filtered.isEmpty()) {
            UGymCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Search,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(32.dp),
                )
                Text(
                  text = strings.noGymsFound,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(onClick = onClearFilters) {
                  Text(text = strings.clearFilters, color = MaterialTheme.colorScheme.primary)
                }
              }
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
              filtered.forEach { gym ->
                GymCatalogCard(
                  gym = gym,
                  strings = strings,
                  onClick = { onSelectGym(gym.id) },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun GymFilterChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val bgColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceContainerLowest,
      animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
      label = "gym_filter_bg",
    )
  val borderColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outlineVariant,
      animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
      label = "gym_filter_border",
    )
  val textColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
      label = "gym_filter_text",
    )

  Surface(
    modifier = Modifier.clip(CircleShape).clickable(role = Role.Checkbox, onClick = onClick),
    shape = CircleShape,
    color = bgColor,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Box(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = textColor,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GymCatalogCard(
  gym: Gym,
  strings: UGymStrings,
  onClick: () -> Unit,
) {
  UGymCard(
    modifier = Modifier.fillMaxWidth().testTag("gym_card_${gym.id}"),
    onClick = onClick,
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().height(164.dp)) {
        AsyncOrLocalImage(
          localRes = gym.imageRes,
          remoteUrl = gym.imageUrl,
          contentDescription = "${gym.name} ${gym.branch}",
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
                      Color.Transparent,
                      Color.Transparent,
                      Color(0xCC111316),
                    ),
                ),
              ),
        )
        // Top-left distance pill
        PhotoOverlayPill(
          text = "${gym.distanceKm} км",
          modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
        )
        // Top-right rating pill with coral star
        PhotoOverlayPill(
          text = gym.rating.toString(),
          leadingIcon = Icons.Filled.Star,
          iconTint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
        )
        // Bottom-left open hours green pill
        SuccessBadge(
          text = gym.openUntil,
          overPhoto = true,
          modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
        )
      }

      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
          val titleText =
            if (gym.branch.isNotBlank()) "${gym.name} · ${gym.branch}" else gym.name
          Text(
            text = titleText,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              if (gym.amenitiesShort.isNotBlank()) {
                "${gym.address} · ${gym.amenitiesShort}"
              } else {
                gym.address
              },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        if (gym.amenities.isNotEmpty()) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            gym.amenities.take(3).forEach { amenity ->
              Box(
                modifier =
                  Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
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

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = strings.membershipPriceLabel,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "от ${gym.minPriceTjs} TJS",
              style = MonoTextStyles.medium,
              color = MaterialTheme.colorScheme.primary,
            )
          }

          Button(
            onClick = onClick,
            shape = CircleShape,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
          ) {
            Text(
              text = strings.detailsButton,
              style = MaterialTheme.typography.labelMedium,
            )
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              modifier = Modifier.padding(start = 6.dp).size(15.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StylizedClubsMapCard(
  gyms: List<Gym>,
  onSelectGym: (String) -> Unit,
) {
  val bg = MaterialTheme.colorScheme.surfaceContainerLowest
  val roadColor = MaterialTheme.colorScheme.surfaceContainer
  val riverColor = MaterialTheme.colorScheme.primaryContainer
  val primaryColor = MaterialTheme.colorScheme.primary
  val onPrimaryColor = MaterialTheme.colorScheme.onPrimary

  UGymCard(modifier = Modifier.fillMaxWidth()) {
    Column {
      BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().height(340.dp).background(bg),
      ) {
        val mapW = maxWidth
        val mapH = maxHeight

        Canvas(modifier = Modifier.fillMaxSize()) {
          drawLine(
            color = riverColor,
            start = Offset(size.width * 0.16f, 0f),
            end = Offset(size.width * 0.34f, size.height),
            strokeWidth = 28f,
          )
          drawLine(
            color = roadColor,
            start = Offset(0f, size.height * 0.34f),
            end = Offset(size.width, size.height * 0.42f),
            strokeWidth = 18f,
          )
          drawLine(
            color = roadColor,
            start = Offset(0f, size.height * 0.68f),
            end = Offset(size.width, size.height * 0.56f),
            strokeWidth = 14f,
          )
          drawLine(
            color = roadColor,
            start = Offset(size.width * 0.52f, 0f),
            end = Offset(size.width * 0.48f, size.height),
            strokeWidth = 20f,
          )
          drawLine(
            color = roadColor,
            start = Offset(size.width * 0.78f, 0f),
            end = Offset(size.width * 0.72f, size.height),
            strokeWidth = 12f,
          )
        }

        gyms.forEach { gym ->
          Surface(
            modifier =
              Modifier
                .offset(
                  x = (mapW * gym.mapXFraction) - 62.dp,
                  y = (mapH * gym.mapYFraction) - 24.dp,
                )
                .clip(CircleShape)
                .clickable(role = Role.Button) { onSelectGym(gym.id) },
            shape = CircleShape,
            color = primaryColor,
            shadowElevation = 4.dp,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = onPrimaryColor,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "${gym.name} · ${gym.minPriceTjs}",
                style = MonoTextStyles.small,
                color = onPrimaryColor,
              )
            }
          }
        }
      }

      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        gyms.forEach { gym ->
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onSelectGym(gym.id) }
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = "${gym.name} · ${gym.branch}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${gym.address} · ${gym.distanceKm} км",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = "от ${gym.minPriceTjs} TJS",
              style = MonoTextStyles.medium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }
  }
}

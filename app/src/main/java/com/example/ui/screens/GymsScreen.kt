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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.Gym
import com.example.domain.model.GymFilterTag
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.PhotoOverlayPill
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymFeedbackBanner
import com.example.ui.components.UGymPrimaryButton
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun GymsScreen(
  state: UGymUiState,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  onQueryChange: (String) -> Unit,
  onSubmitSearch: (String) -> Unit = {},
  onRefresh: () -> Unit = {},
  onToggleFilter: (GymFilterTag) -> Unit,
  onClearFilters: () -> Unit,
  onToggleMap: () -> Unit,
  onSelectGym: (String) -> Unit,
) {
  val focusManager = LocalFocusManager.current
  val filtered = state.filteredGyms

  // Debounced server-side search query
  LaunchedEffect(state.searchQuery) {
    if (state.searchQuery.isNotBlank()) {
      delay(350L)
      onSubmitSearch(state.searchQuery)
    }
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
          start = 16.dp,
          end = 16.dp,
          top = contentPadding.calculateTopPadding() + 14.dp,
          bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Search + Map Toggle Row + Wrapped Filter Chips
      item(key = "header_controls") {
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
                      contentDescription = strings.clearSearchQuery,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              },
              singleLine = true,
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
              keyboardActions =
                KeyboardActions(
                  onSearch = {
                    focusManager.clearFocus()
                    onSubmitSearch(state.searchQuery)
                  },
                ),
              shape = CircleShape,
              textStyle = MaterialTheme.typography.bodyMedium,
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = MaterialTheme.colorScheme.surface,
                  unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                  focusedBorderColor = MaterialTheme.colorScheme.primary,
                  unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
              modifier = Modifier.weight(1f).testTag("gyms_search_input"),
            )

            Surface(
              modifier =
                Modifier
                  .height(56.dp)
                  .clip(CircleShape)
                  .clickable(role = Role.Button, onClick = onToggleMap)
                  .testTag("toggle_map_button"),
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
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
                  maxLines = 1,
                )
              }
            }
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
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

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${strings.foundCountPrefix} ${filtered.size}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (state.activeFilters.isNotEmpty() || state.searchQuery.isNotBlank()) {
              TextButton(
                onClick = onClearFilters,
                modifier = Modifier.heightIn(min = 48.dp),
              ) {
                Text(
                  text = if (state.activeFilters.isEmpty()) strings.clearSearchBtn else strings.clearFilters,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }

      if (state.gymsError != null && state.gyms.isEmpty()) {
        item(key = "error_state") {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            UGymFeedbackBanner(
              message = state.gymsError,
              category = FeedbackCategory.ERROR,
            )
            UGymPrimaryButton(
              text = strings.retryButton,
              onClick = onRefresh,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      } else if (filtered.isEmpty() && !state.isLoading) {
        item(key = "empty_state") {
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
              TextButton(
                onClick = onClearFilters,
                modifier = Modifier.heightIn(min = 48.dp),
              ) {
                Text(
                  text = if (state.activeFilters.isEmpty()) strings.clearSearchBtn else strings.clearFilters,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      } else if (state.showGymsMap) {
        item(key = "map_card") {
          StylizedClubsMapCard(
            gyms = filtered,
            strings = strings,
            onSelectGym = onSelectGym,
          )
        }
      } else {
        items(items = filtered, key = { it.id }) { gym ->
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

@Composable
private fun GymFilterChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  val bgColor by
    animateColorAsState(
      targetValue = if (selected) ext.ctaContainer else Color.Transparent,
      animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
      label = "gym_filter_bg",
    )
  val borderColor by
    animateColorAsState(
      targetValue = if (selected) ext.ctaContainer else MaterialTheme.colorScheme.outlineVariant,
      animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
      label = "gym_filter_border",
    )
  val textColor by
    animateColorAsState(
      targetValue = if (selected) ext.onCtaContainer else MaterialTheme.colorScheme.onSurfaceVariant,
      animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
      label = "gym_filter_text",
    )

  Box(
    modifier =
      Modifier
        .heightIn(min = 48.dp)
        .clip(CircleShape)
        .toggleable(
          value = selected,
          role = Role.Checkbox,
          onValueChange = { onClick() },
        ),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = CircleShape,
      color = bgColor,
      border = BorderStroke(0.75.dp, borderColor),
    ) {
      Box(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = textColor,
          maxLines = 1,
        )
      }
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
  val priceText =
    if (gym.minPriceTjs > 0) "${strings.fromPricePrefix} ${gym.minPriceTjs} ${strings.currencyTjs}"
    else strings.priceOnRequest

  UGymCard(
    modifier = Modifier.fillMaxWidth().testTag("gym_card_${gym.id}"),
    onClick = onClick,
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().height(164.dp)) {
        AsyncOrLocalImage(
          localRes = gym.imageRes,
          remoteUrl = gym.imageUrl,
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
                      Color.Transparent,
                      Color.Transparent,
                      Color(0xCC111316),
                    ),
                ),
              ),
        )
        PhotoOverlayPill(
          text = "${gym.distanceKm} ${strings.kmUnit}",
          modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
        )
        PhotoOverlayPill(
          text = gym.rating.toString(),
          leadingIcon = Icons.Filled.Star,
          iconTint = MaterialTheme.colorScheme.primary,
          modifier =
            Modifier
              .align(Alignment.TopEnd)
              .padding(12.dp)
              .semantics { contentDescription = "${strings.ratingDescPrefix} ${gym.rating}" },
        )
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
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
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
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
            if (gym.amenities.size > 3) {
              Box(
                modifier =
                  Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
              ) {
                Text(
                  text = "+${gym.amenities.size - 3}",
                  style = MonoTextStyles.small,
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
          Column(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = strings.membershipPriceLabel,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = priceText,
              style = MonoTextStyles.medium,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          val ext = UGymThemeDefaults.extendedColors
          // Visual CTA inside already-clickable card to avoid duplicate TalkBack focus
          Surface(
            shape = CircleShape,
            color = ext.ctaContainer,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = strings.detailsButton,
                style = MaterialTheme.typography.labelMedium,
                color = ext.onCtaContainer,
              )
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = ext.onCtaContainer,
                modifier = Modifier.padding(start = 6.dp).size(15.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StylizedClubsMapCard(
  gyms: List<Gym>,
  strings: UGymStrings,
  onSelectGym: (String) -> Unit,
) {
  val bg = MaterialTheme.colorScheme.surfaceContainerLowest
  val roadColor = MaterialTheme.colorScheme.surfaceContainer
  val riverColor = MaterialTheme.colorScheme.primaryContainer
  val primaryColor = MaterialTheme.colorScheme.primary
  val onPrimaryColor = MaterialTheme.colorScheme.onPrimary

  UGymCard(modifier = Modifier.fillMaxWidth()) {
    Column {
      UGymFeedbackBanner(
        message = strings.mapApproxBanner,
        category = FeedbackCategory.INFO,
        modifier = Modifier.padding(12.dp),
      )

      BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().height(320.dp).background(bg),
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
          val xDp = ((mapW * gym.mapXFraction) - 68.dp).coerceIn(8.dp, (mapW - 150.dp).coerceAtLeast(8.dp))
          val yDp = ((mapH * gym.mapYFraction) - 24.dp).coerceIn(8.dp, (mapH - 56.dp).coerceAtLeast(8.dp))
          val pinPrice =
            if (gym.minPriceTjs > 0) " · ${gym.minPriceTjs} ${strings.currencyTjs}" else ""
          Box(
            modifier =
              Modifier
                .offset(x = xDp, y = yDp)
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button) { onSelectGym(gym.id) },
            contentAlignment = Alignment.Center,
          ) {
            Surface(
              shape = CircleShape,
              color = primaryColor,
              shadowElevation = 4.dp,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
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
                  text = "${gym.name}$pinPrice",
                  style = MonoTextStyles.small,
                  color = onPrimaryColor,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.widthIn(max = 116.dp),
                )
              }
            }
          }
        }
      }

      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        gyms.forEach { gym ->
          val titleText =
            if (gym.branch.isNotBlank()) "${gym.name} · ${gym.branch}" else gym.name
          val priceText =
            if (gym.minPriceTjs > 0) "${strings.fromPricePrefix} ${gym.minPriceTjs} ${strings.currencyTjs}"
            else strings.priceOnRequest
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button) { onSelectGym(gym.id) }
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text(
                text = titleText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${gym.address} · ${gym.distanceKm} ${strings.kmUnit}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text = priceText,
              style = MonoTextStyles.medium,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

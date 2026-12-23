package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ui.components.DirectionalTabContent
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.WarningBadge
import com.example.ui.components.XThreadRow
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState

@Composable
fun VisitsScreen(
  state: UGymUiState,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  initialTab: Int = 0,
  gymFilterName: String? = null,
  onBack: () -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  var selectedTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }

  val filteredVisits =
    if (gymFilterName.isNullOrBlank()) {
      state.visits
    } else {
      state.visits.filter { it.gymName.contains(gymFilterName, ignoreCase = true) }
    }
  val filteredReceipts =
    if (gymFilterName.isNullOrBlank()) {
      state.receipts
    } else {
      state.receipts.filter { it.title.contains(gymFilterName, ignoreCase = true) }
    }
  val totalPaidTjs = state.receipts.mapNotNull { it.amountTjs }.sum().takeIf { it > 0 } ?: 350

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
      // KPI Summary Row (Figma 21:1036: 9 визитов в дек | 350 TJS оплачено)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          VisitsSummaryKpiCard(
            icon = Icons.AutoMirrored.Outlined.DirectionsRun,
            value = state.user.totalVisitsCount.toString(),
            label = strings.visitsMonthPillSuffix,
            modifier = Modifier.weight(1f),
          )
          VisitsSummaryKpiCard(
            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
            value = "$totalPaidTjs TJS",
            label = strings.paidLabel,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Segmented Tabs
      item {
        SegmentedTabBar(
          tabs = listOf(strings.tabVisits, strings.tabReceipts),
          selectedIndex = selectedTab,
          onSelect = { selectedTab = it },
          useBorderedTrack = true,
        )
      }

      // Tab Content — X Threads timeline for Visits & Receipts
      item {
        DirectionalTabContent(selectedIndex = selectedTab, label = "visits_receipts_switch") { tab ->
          Column {
            if (tab == 0) {
              filteredVisits.forEachIndexed { idx, visit ->
                val nodeColor = if (visit.isCancelled) ext.warning else ext.success
                XThreadRow(
                  isFirst = idx == 0,
                  isLast = idx == filteredVisits.lastIndex,
                  nodeColor = nodeColor,
                  nodeContent = {
                    Box(
                      modifier =
                        Modifier
                          .size(26.dp)
                          .clip(CircleShape)
                          .background(if (visit.isCancelled) ext.warningContainer else ext.successContainer)
                          .border(
                            1.dp,
                            if (visit.isCancelled) ext.warningBorder else ext.successBorder,
                            CircleShape,
                          ),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector = if (visit.isCancelled) Icons.Outlined.Replay else Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = nodeColor,
                        modifier = Modifier.size(14.dp),
                      )
                    }
                  },
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = visit.gymName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                      )
                      if (visit.isCancelled) {
                        WarningBadge(text = strings.statusCancelled)
                      } else {
                        SuccessBadge(text = strings.statusCredited)
                      }
                    }
                    Text(
                      text =
                        if (visit.isCancelled && !visit.note.isNullOrBlank()) {
                          "${visit.timestampLabel} · ${visit.note}"
                        } else {
                          "${visit.timestampLabel} · ${visit.methodLabel}"
                        },
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            } else {
              filteredReceipts.forEachIndexed { idx, receipt ->
                val nodeColor =
                  if (receipt.isPendingRequest) ext.warning else MaterialTheme.colorScheme.primary
                XThreadRow(
                  isFirst = idx == 0,
                  isLast = idx == filteredReceipts.lastIndex,
                  nodeColor = nodeColor,
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = receipt.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                      )
                      when {
                        receipt.isPendingRequest && receipt.badgeText != null ->
                          WarningBadge(text = receipt.badgeText)
                        receipt.amountTjs != null ->
                          Text(
                            text = "${receipt.amountTjs} TJS",
                            style = MonoTextStyles.medium,
                            color = MaterialTheme.colorScheme.primary,
                          )
                      }
                    }
                    Text(
                      text = receipt.subtitle,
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
}

@Composable
private fun VisitsSummaryKpiCard(
  icon: ImageVector,
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  val ext = UGymThemeDefaults.extendedColors
  UGymCard(modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(ext.accentIconBg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(19.dp),
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
          text = value,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = label,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
    }
  }
}

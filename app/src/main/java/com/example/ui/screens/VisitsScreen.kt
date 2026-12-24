package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.WarningBadge
import com.example.ui.components.XThreadRow
import com.example.ui.i18n.UGymStrings
import com.example.ui.i18n.formatVisitsLabel
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitsScreen(
  state: UGymUiState,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  initialTab: Int = 0,
  gymFilterId: String? = null,
  onClearGymFilter: () -> Unit = {},
  onRefresh: () -> Unit = {},
) {
  val ext = UGymThemeDefaults.extendedColors
  var selectedTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }

  val filteredGymName = remember(gymFilterId, state.gyms) {
    gymFilterId?.let { id -> state.gyms.find { it.id == id }?.name }
  }

  val filteredVisits =
    remember(state.visits, gymFilterId, filteredGymName) {
      if (gymFilterId.isNullOrBlank()) state.visits
      else state.visits.filter { v ->
        v.gymId == gymFilterId ||
          (filteredGymName != null && v.gymName.contains(filteredGymName, ignoreCase = true))
      }
    }

  val filteredReceipts =
    remember(state.receipts, gymFilterId, filteredGymName) {
      if (gymFilterId.isNullOrBlank()) state.receipts
      else state.receipts.filter { r ->
        r.gymId == gymFilterId ||
          (filteredGymName != null && r.title.contains(filteredGymName, ignoreCase = true))
      }
    }

  val visitsKpiCount = filteredVisits.count { !it.isCancelled }
  val totalPaidTjs = filteredReceipts.mapNotNull { it.amountTjs }.sum()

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
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Honest KPI Summary Row (computed strictly from filtered lists, NO fake 350 TJS fallback)
      item(key = "kpi_row") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          VisitsSummaryKpiCard(
            icon = Icons.AutoMirrored.Outlined.DirectionsRun,
            value = visitsKpiCount.toString(),
            label = formatVisitsLabel(visitsKpiCount, state.language),
            modifier = Modifier.weight(1f),
          )
          VisitsSummaryKpiCard(
            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
            value = "$totalPaidTjs ${strings.currencyTjs}",
            label = strings.paidLabel,
            modifier = Modifier.weight(1f),
          )
        }
      }

      item(key = "tabs") {
        SegmentedTabBar(
          tabs = listOf(strings.tabVisits, strings.tabReceipts),
          selectedIndex = selectedTab,
          onSelect = { selectedTab = it },
        )
      }

      if (selectedTab == 0) {
        if (filteredVisits.isEmpty()) {
          item(key = "visits_empty") {
            EmptyVisitsCard(
              text = strings.emptyVisitsText,
              showReset = !gymFilterId.isNullOrBlank(),
              resetLabel = strings.showAllGymsBtn,
              onReset = onClearGymFilter,
            )
          }
        } else {
          itemsIndexed(items = filteredVisits, key = { idx, v -> "${v.id}_$idx" }) { idx, visit ->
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
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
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
        }
      } else {
        if (filteredReceipts.isEmpty()) {
          item(key = "receipts_empty") {
            EmptyVisitsCard(
              text = strings.emptyReceiptsText,
              showReset = !gymFilterId.isNullOrBlank(),
              resetLabel = strings.showAllGymsBtn,
              onReset = onClearGymFilter,
            )
          }
        } else {
          itemsIndexed(items = filteredReceipts, key = { idx, r -> "${r.id}_$idx" }) { idx, receipt ->
            val isRefund = !receipt.isPendingRequest && !receipt.badgeText.isNullOrBlank()
            val nodeColor =
              when {
                receipt.isPendingRequest || isRefund -> ext.warning
                else -> MaterialTheme.colorScheme.primary
              }
            XThreadRow(
              isFirst = idx == 0,
              isLast = idx == filteredReceipts.lastIndex,
              nodeColor = nodeColor,
              nodeContent = {
                Box(
                  modifier =
                    Modifier
                      .size(26.dp)
                      .clip(CircleShape)
                      .background(
                        if (receipt.isPendingRequest || isRefund) ext.warningContainer
                        else ext.accentIconBg
                      )
                      .border(
                        1.dp,
                        if (receipt.isPendingRequest || isRefund) ext.warningBorder
                        else ext.accentSoftBorder,
                        CircleShape,
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector =
                      when {
                        receipt.isPendingRequest -> Icons.Outlined.Schedule
                        isRefund -> Icons.Outlined.Replay
                        else -> Icons.AutoMirrored.Outlined.ReceiptLong
                      },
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
                  verticalAlignment = Alignment.Top,
                ) {
                  Text(
                    text = receipt.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (receipt.amountTjs != null) {
                    Text(
                      text = "${receipt.amountTjs} ${strings.currencyTjs}",
                      style = MonoTextStyles.medium,
                      color = if (isRefund) ext.warning else MaterialTheme.colorScheme.primary,
                      maxLines = 1,
                    )
                  }
                }
                if (!receipt.badgeText.isNullOrBlank()) {
                  WarningBadge(text = receipt.badgeText)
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

@Composable
private fun EmptyVisitsCard(
  text: String,
  showReset: Boolean,
  resetLabel: String,
  onReset: () -> Unit,
) {
  UGymCard(modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (showReset) {
        TextButton(
          onClick = onReset,
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(text = resetLabel, color = MaterialTheme.colorScheme.primary)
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
  UGymCard(modifier = modifier.semantics(mergeDescendants = true) {}) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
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
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        Text(
          text = value,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = label,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

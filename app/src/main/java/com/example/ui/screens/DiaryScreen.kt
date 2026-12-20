package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.OneRmPoint
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.HeaderActionPill
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymPopupDialog
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState

@Composable
fun DiaryScreen(
  state: UGymUiState,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  onStartWorkout: () -> Unit,
  onCreatePlan: (String) -> Unit,
) {
  var showNewPlanDialog by remember { mutableStateOf(false) }
  var planDraftName by remember { mutableStateOf(state.workoutPlan.planHeader) }

  if (showNewPlanDialog) {
    UGymPopupDialog(
      title = strings.createPlanTitle,
      category = FeedbackCategory.INFO,
      confirmText = strings.saveButton,
      cancelText = strings.cancelButton,
      iconOverride = Icons.Filled.Add,
      onConfirm = {
        onCreatePlan(planDraftName)
        showNewPlanDialog = false
      },
      onDismiss = { showNewPlanDialog = false },
      content = {
        OutlinedTextField(
          value = planDraftName,
          onValueChange = { planDraftName = it },
          label = { Text(strings.planNameLabel) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("new_plan_name_input"),
        )
      },
    )
  }

  val plan = state.workoutPlan
  val latestOneRm = state.oneRmHistory.lastOrNull()?.valueKg ?: 95
  val firstOneRm = state.oneRmHistory.firstOrNull()?.valueKg ?: 82
  val deltaKg = (latestOneRm - firstOneRm).coerceAtLeast(0)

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
          top = contentPadding.calculateTopPadding() + 16.dp,
          bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
              text = "${strings.diaryPlanPrefix} ${plan.planHeader}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = strings.diaryTitle,
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          HeaderActionPill(
            text = strings.newPlanButton,
            icon = Icons.Filled.Add,
            onClick = {
              planDraftName = plan.planHeader
              showNewPlanDialog = true
            },
            modifier = Modifier.testTag("new_plan_button"),
          )
        }
      }

      // Today's Workout Card
      item {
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
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = strings.nextByPlan,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = plan.sessionTitle,
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = plan.durationEstimate,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = plan.dateLabel,
                style = MonoTextStyles.small,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              plan.exercises.forEach { ex ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = ex.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = ex.targetSummary,
                    style = MonoTextStyles.small,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }

            Button(
              onClick = onStartWorkout,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .padding(top = 4.dp)
                  .height(50.dp)
                  .testTag("start_workout_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = strings.startWorkoutBtn,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(start = 6.dp),
              )
            }
          }
        }
      }

      // 1RM Progress Summary Card with 6-Bar Chart
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.oneRmTitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "+$deltaKg ${strings.kgUnit} за месяц",
              style = MaterialTheme.typography.labelSmall,
              color = UGymThemeDefaults.extendedColors.success,
            )
          }

          UGymCard(modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
              ) {
                Row(
                  verticalAlignment = Alignment.Bottom,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = "$latestOneRm ${strings.kgUnit}",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = strings.epleyFormula,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 5.dp),
                  )
                }
                Text(
                  text = "${strings.bestSetPrefix} 80×6",
                  style = MonoTextStyles.small,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(bottom = 5.dp),
                )
              }

              OneRmBarChart(points = state.oneRmHistory)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OneRmBarChart(points: List<OneRmPoint>) {
  val maxValue = (points.maxOfOrNull { it.valueKg } ?: 100).coerceAtLeast(1)
  val minValue = (points.minOfOrNull { it.valueKg } ?: 0)
  val span = (maxValue - minValue).coerceAtLeast(1)

  Row(
    modifier = Modifier.fillMaxWidth().height(96.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.Bottom,
  ) {
    points.forEach { point ->
      val ratio = (0.48f + 0.52f * ((point.valueKg - minValue).toFloat() / span.toFloat())).coerceIn(0.4f, 1f)
      Column(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .weight(1f),
          contentAlignment = Alignment.BottomCenter,
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .fillMaxHeight(ratio)
                .clip(RoundedCornerShape(6.dp))
                .background(
                  if (point.isLatest) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.secondaryContainer
                  }
                ),
          )
        }
        Text(
          text = point.valueKg.toString(),
          style = MonoTextStyles.small,
          color =
            if (point.isLatest) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
          modifier = Modifier.padding(top = 4.dp),
        )
      }
    }
  }
}

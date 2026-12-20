package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.model.WorkoutExercise
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymCircleIconButton
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState
import com.example.ui.viewmodel.formatNumber
import com.example.ui.viewmodel.formatTimerHhMmSs

@Composable
fun LiveWorkoutScreen(
  state: UGymUiState,
  strings: UGymStrings,
  onBack: () -> Unit,
  onToggleExercise: (String) -> Unit,
  onLogSet: (exerciseId: String, weightKg: Int, reps: Int) -> Unit,
  onFinishWorkout: () -> Unit,
) {
  val plan = state.workoutPlan

  Column(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
  ) {
    // Task Flow Header (Back + Live Timer + Offline Sync Badge)
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
      Column {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .windowInsetsPadding(WindowInsets.statusBars)
              .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            UGymCircleIconButton(
              icon = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Свернуть тренировку",
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              onClick = onBack,
              modifier = Modifier.testTag("live_workout_back_button"),
            )
            Column {
              Text(
                text = plan.sessionTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${formatTimerHhMmSs(state.liveElapsedSeconds)} · ${strings.liveRunning}",
                style = MonoTextStyles.small,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
          SuccessBadge(
            text = strings.syncedLabel,
            leadingIcon = Icons.Outlined.CloudDone,
          )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      }
    }

    // Exercises List
    Box(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        items(plan.exercises, key = { it.id }) { exercise ->
          ExerciseLogCard(
            exercise = exercise,
            expanded = state.expandedExerciseId == exercise.id,
            strings = strings,
            onToggleExpand = { onToggleExercise(exercise.id) },
            onLogSet = { w, r -> onLogSet(exercise.id, w, r) },
          )
        }
      }
    }

    // Fixed Bottom Tonnage & Finish Bar
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
      Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .windowInsetsPadding(WindowInsets.navigationBars)
              .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = strings.tonnageLabel,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "${formatNumber(state.sessionTonnageKg)} ${strings.kgUnit}",
              style = MonoTextStyles.medium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }

          Button(
            onClick = onFinishWorkout,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(48.dp).testTag("finish_workout_button"),
            contentPadding = PaddingValues(horizontal = 20.dp),
          ) {
            Text(
              text = strings.finishWorkoutBtn,
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ExerciseLogCard(
  exercise: WorkoutExercise,
  expanded: Boolean,
  strings: UGymStrings,
  onToggleExpand: () -> Unit,
  onLogSet: (Int, Int) -> Unit,
) {
  var weightText by remember(exercise.id, exercise.completedSets.size) {
    mutableStateOf(
      (exercise.completedSets.lastOrNull()?.weightKg ?: exercise.defaultWeightKg).toString()
    )
  }
  var repsText by remember(exercise.id, exercise.completedSets.size) {
    mutableStateOf(
      (exercise.completedSets.lastOrNull()?.reps ?: exercise.defaultReps).toString()
    )
  }

  UGymCard(modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
          Text(
            text = exercise.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          val prevNote =
            if (exercise.previousOneRmKg != null) {
              " (прошлый 1RM: ${exercise.previousOneRmKg} ${strings.kgUnit})"
            } else {
              " · ${exercise.completedSets.size} / ${exercise.targetSets} подходов"
            }
          Text(
            text =
              if (expanded) {
                "${strings.targetPrefix} ${exercise.targetSummary}$prevNote"
              } else {
                "${exercise.targetSummary}$prevNote"
              },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        if (expanded) {
          Box(
            modifier =
              Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Text(
              text = "${exercise.completedSets.size} / ${exercise.targetSets}",
              style = MonoTextStyles.small,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        } else {
          OutlinedButton(
            onClick = onToggleExpand,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          ) {
            Text(
              text = strings.openButton,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          // Completed sets rows
          exercise.completedSets.forEach { set ->
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .background(MaterialTheme.colorScheme.surfaceContainerLow)
                  .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "#${set.number}",
                style = MonoTextStyles.small,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.18f),
              )
              Text(
                text = "${set.weightKg} ${strings.kgUnit}",
                style = MonoTextStyles.medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(0.34f),
              )
              Text(
                text = "${set.reps} ${strings.repsShort}",
                style = MonoTextStyles.medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(0.34f),
              )
              Box(modifier = Modifier.weight(0.14f), contentAlignment = Alignment.CenterEnd) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = "Выполнено",
                  tint = UGymThemeDefaults.extendedColors.success,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }

          // New Set Input Row
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "#${exercise.completedSets.size + 1}",
              style = MonoTextStyles.small,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(start = 6.dp),
            )
            OutlinedTextField(
              value = weightText,
              onValueChange = { weightText = it.filter { ch -> ch.isDigit() }.take(3) },
              modifier = Modifier.weight(1f).testTag("set_weight_input_${exercise.id}"),
              singleLine = true,
              textStyle = MonoTextStyles.medium,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              shape = RoundedCornerShape(10.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                  unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                  focusedBorderColor = MaterialTheme.colorScheme.primary,
                  unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
            )
            OutlinedTextField(
              value = repsText,
              onValueChange = { repsText = it.filter { ch -> ch.isDigit() }.take(3) },
              modifier = Modifier.weight(1f).testTag("set_reps_input_${exercise.id}"),
              singleLine = true,
              textStyle = MonoTextStyles.medium,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              shape = RoundedCornerShape(10.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                  unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                  focusedBorderColor = MaterialTheme.colorScheme.primary,
                  unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
            )
            Button(
              onClick = {
                val w = weightText.toIntOrNull() ?: exercise.defaultWeightKg
                val r = repsText.toIntOrNull() ?: exercise.defaultReps
                onLogSet(w, r)
              },
              modifier = Modifier.size(48.dp).testTag("log_set_button_${exercise.id}"),
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(0.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Записать подход",
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
    }
  }
}

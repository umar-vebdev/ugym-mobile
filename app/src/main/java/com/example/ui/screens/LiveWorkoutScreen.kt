package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.domain.model.WorkoutExercise
import com.example.ui.components.AccentBadge
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymCircleIconButton
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState
import com.example.ui.viewmodel.formatNumber
import com.example.ui.viewmodel.formatTimerHhMmSs
import com.example.ui.viewmodel.formatTimerMmSs

@Composable
fun LiveWorkoutScreen(
  state: UGymUiState,
  strings: UGymStrings,
  onBack: () -> Unit,
  onToggleExercise: (String) -> Unit,
  onLogSet: (exerciseId: String, weightKg: Int, reps: Int) -> Unit,
  onAddExtraSet: (exerciseId: String) -> Unit = {},
  onToggleRestTimer: () -> Unit = {},
  onAdjustRestTimer: (Int) -> Unit = {},
  onOpenExerciseCatalog: () -> Unit = {},
  onFinishWorkout: () -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  val plan = state.workoutPlan
  val exercises = plan.exercises
  val activeExercise =
    exercises.find { it.id == state.expandedExerciseId } ?: exercises.firstOrNull()
  val upcomingExercises =
    exercises.filter { it.id != activeExercise?.id }

  var previewPhotoExercise by remember { mutableStateOf<WorkoutExercise?>(null) }

  previewPhotoExercise?.let { ex ->
    Dialog(onDismissRequest = { previewPhotoExercise = null }) {
      UGymCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          AsyncOrLocalImage(
            localRes = ex.imageRes,
            remoteUrl = ex.imageUrl,
            contentDescription = ex.name,
            modifier = Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(14.dp)),
          )
          Text(
            text = ex.name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${catalogMuscleLabel(ex.muscleGroup)} · ${ex.targetSummary}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }

  Column(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
  ) {
    // Task Flow Header (Figma 23:1831)
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
      Column {
        Box(
          modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier.weight(1f).padding(end = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              UGymCircleIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Свернуть тренировку",
                onClick = onBack,
                modifier = Modifier.testTag("live_workout_back_button"),
              )
              Column {
                Text(
                  text = plan.sessionTitle,
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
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
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      }
    }

    // Main Content
    Box(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Rest Timer Card (Figma 23:1831)
        item {
          val restFraction =
            if (state.restTimerTotalSeconds > 0) {
              (state.restTimerSecondsLeft.toFloat() / state.restTimerTotalSeconds.toFloat()).coerceIn(0f, 1f)
            } else {
              0f
            }
          UGymCard(modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ext.accentIconBg)
                        .border(1.dp, ext.accentSoftBorder, RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleRestTimer)
                        .testTag("rest_timer_toggle_button"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = if (state.isRestTimerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                      contentDescription = strings.restTimerLabel,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(20.dp),
                    )
                  }

                  Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                      text = strings.restTimerLabel,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = formatTimerMmSs(state.restTimerSecondsLeft),
                      style = MonoTextStyles.medium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  RestAdjustChip(text = "−15с", onClick = { onAdjustRestTimer(-15) })
                  RestAdjustChip(text = "+15с", onClick = { onAdjustRestTimer(15) })
                }
              }

              Box(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainer),
              ) {
                Box(
                  modifier =
                    Modifier
                      .fillMaxHeight()
                      .fillMaxWidth(restFraction)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.primary),
                )
              }
            }
          }
        }

        // Quick Exercise Selector Row (Figma 23:1831)
        if (exercises.isNotEmpty()) {
          item {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              exercises.forEachIndexed { idx, ex ->
                val isSelected = ex.id == activeExercise?.id
                val shortName = ex.name.split(" ").take(2).joinToString(" ")
                Surface(
                  modifier =
                    Modifier
                      .clip(RoundedCornerShape(12.dp))
                      .clickable { onToggleExercise(ex.id) },
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surfaceContainerLowest,
                  border =
                    BorderStroke(
                      1.dp,
                      if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                      else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                  Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
                    Text(
                      text = "${idx + 1}. $shortName",
                      style = MaterialTheme.typography.labelMedium,
                      color =
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                    )
                    Text(
                      text = "${ex.completedSets.size} / ${ex.targetSets}",
                      style = MonoTextStyles.small,
                      color =
                        if (isSelected) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }

        // Focused Active Exercise Card (Figma 23:1831)
        if (activeExercise != null) {
          item(key = "active_${activeExercise.id}") {
            ActiveExerciseFocusCard(
              exercise = activeExercise,
              strings = strings,
              onOpenPhoto = { previewPhotoExercise = activeExercise },
              onLogSet = { w, r -> onLogSet(activeExercise.id, w, r) },
              onAddExtraSet = { onAddExtraSet(activeExercise.id) },
            )
          }
        }

        // Next By Plan Header & Upcoming Exercises (Figma 23:1831)
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.nextByPlan,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier =
                  Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenExerciseCatalog)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("live_open_catalog_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = strings.fromCatalogLink,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Row(
                modifier =
                  Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenExerciseCatalog)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Add,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = strings.customExerciseBtn,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        items(upcomingExercises, key = { "next_${it.id}" }) { ex ->
          UGymCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onToggleExercise(ex.id) },
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(13.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              AsyncOrLocalImage(
                localRes = ex.imageRes,
                remoteUrl = ex.imageUrl,
                contentDescription = ex.name,
                modifier =
                  Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
              )
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = ex.name,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  AccentBadge(text = catalogMuscleLabel(ex.muscleGroup))
                  Text(
                    text = "${ex.completedSets.size}/${ex.targetSets} · ${ex.targetSets} × ${ex.defaultReps}",
                    style = MonoTextStyles.small,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              OutlinedButton(
                onClick = { onToggleExercise(ex.id) },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors =
                  ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                  ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
              ) {
                Text(text = strings.openButton, style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }
    }

    // Fixed Bottom Tonnage & Finish Bar (Figma 23:1831)
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
      Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Box(
          modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = strings.tonnageLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "${state.sessionCompletedSetsCount} из ${state.sessionTotalTargetSetsCount} · ${formatNumber(state.sessionTonnageKg)} ${strings.kgUnit}",
                style = MonoTextStyles.medium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            Button(
              onClick = onFinishWorkout,
              shape = RoundedCornerShape(12.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
              modifier = Modifier.height(44.dp).testTag("finish_workout_button"),
              contentPadding = PaddingValues(horizontal = 20.dp),
            ) {
              Text(
                text = strings.finishShortBtn,
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RestAdjustChip(
  text: String,
  onClick: () -> Unit,
) {
  Surface(
    modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick),
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Text(
      text = text,
      style = MonoTextStyles.small,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
    )
  }
}

@Composable
private fun ActiveExerciseFocusCard(
  exercise: WorkoutExercise,
  strings: UGymStrings,
  onOpenPhoto: () -> Unit,
  onLogSet: (Int, Int) -> Unit,
  onAddExtraSet: () -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  val nextSetNumber = exercise.completedSets.size + 1
  val lastSet = exercise.completedSets.lastOrNull()
  var weightKg by remember(exercise.id, exercise.completedSets.size) {
    mutableIntStateOf(lastSet?.weightKg ?: exercise.defaultWeightKg.coerceAtLeast(20))
  }
  var reps by remember(exercise.id, exercise.completedSets.size) {
    mutableIntStateOf(lastSet?.reps ?: exercise.defaultReps.coerceAtLeast(8))
  }

  UGymCard(
    modifier = Modifier.fillMaxWidth(),
    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.50f),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Exercise Header Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        AsyncOrLocalImage(
          localRes = exercise.imageRes,
          remoteUrl = exercise.imageUrl,
          contentDescription = exercise.name,
          modifier =
            Modifier
              .size(56.dp)
              .clip(RoundedCornerShape(12.dp))
              .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
              .clickable(onClick = onOpenPhoto),
        )

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              AccentBadge(text = catalogMuscleLabel(exercise.muscleGroup))
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Text(
                  text = "${exercise.completedSets.size} / ${exercise.targetSets}",
                  style = MonoTextStyles.small,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                )
              }
            }

            Surface(
              modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onOpenPhoto),
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.PhotoCamera,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = "Фото",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          Text(
            text = exercise.name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${strings.targetPrefix} ${exercise.targetSets} × ${exercise.defaultReps} · ${exercise.defaultWeightKg} ${strings.kgUnit} · отдых ${exercise.restSeconds}с",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Sets Table Column Headers
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Сет", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.16f))
        Text("Пред.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.24f))
        Text("Вес", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.26f))
        Text("Повт.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.20f))
        Text("Факт", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.weight(0.14f))
      }

      // Completed Sets Rows (Green Tint matching Figma 23:1831)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        exercise.completedSets.forEach { set ->
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ext.successContainer)
                .border(1.dp, ext.successBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "#${set.number}",
              style = MonoTextStyles.small,
              color = ext.success,
              modifier = Modifier.weight(0.16f),
            )
            Text(
              text = "${set.weightKg}×${set.reps}",
              style = MonoTextStyles.small,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(0.24f),
            )
            Text(
              text = "${set.weightKg} ${strings.kgUnit}",
              style = MonoTextStyles.medium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(0.26f),
            )
            Text(
              text = set.reps.toString(),
              style = MonoTextStyles.medium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(0.20f),
            )
            Box(modifier = Modifier.weight(0.14f), contentAlignment = Alignment.CenterEnd) {
              Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = "Выполнено",
                tint = ext.success,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      // Active Current Set Logger Box (Coral Border matching Figma 23:1831)
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Подход #$nextSetNumber · сейчас",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Пред: ${lastSet?.weightKg ?: exercise.defaultWeightKg}×${lastSet?.reps ?: exercise.defaultReps}",
            style = MonoTextStyles.small,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          LiveStepperInput(
            label = strings.weightKgLabel,
            value = weightKg,
            onDecrement = { weightKg = (weightKg - 5).coerceAtLeast(0) },
            onIncrement = { weightKg = (weightKg + 5).coerceAtMost(500) },
            modifier = Modifier.weight(1f).testTag("set_weight_input_${exercise.id}"),
          )
          LiveStepperInput(
            label = strings.repsLabel,
            value = reps,
            onDecrement = { reps = (reps - 1).coerceAtLeast(1) },
            onIncrement = { reps = (reps + 1).coerceAtMost(200) },
            modifier = Modifier.weight(1f).testTag("set_reps_input_${exercise.id}"),
          )
        }

        Button(
          onClick = { onLogSet(weightKg, reps) },
          modifier = Modifier.fillMaxWidth().height(46.dp).testTag("log_set_button_${exercise.id}"),
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
          Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Записать подход #$nextSetNumber",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(start = 6.dp),
          )
        }
      }

      // Add Extra Set Button (Figma 23:1831)
      OutlinedButton(
        onClick = onAddExtraSet,
        modifier = Modifier.fillMaxWidth().height(42.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors =
          ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          ),
      ) {
        Icon(
          imageVector = Icons.Filled.Add,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = strings.addSetBtn,
          style = MaterialTheme.typography.labelMedium,
          modifier = Modifier.padding(start = 6.dp),
        )
      }
    }
  }
}

@Composable
private fun LiveStepperInput(
  label: String,
  value: Int,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().height(46.dp).padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onDecrement, modifier = Modifier.size(36.dp)) {
          Icon(
            imageVector = Icons.Filled.Remove,
            contentDescription = "Уменьшить",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(16.dp),
          )
        }
        Text(
          text = value.toString(),
          style = MonoTextStyles.medium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        IconButton(onClick = onIncrement, modifier = Modifier.size(36.dp)) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Увеличить",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

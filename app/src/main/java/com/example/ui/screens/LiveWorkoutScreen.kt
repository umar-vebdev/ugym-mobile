package com.example.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.domain.model.WorkoutExercise
import com.example.domain.model.WorkoutSet
import com.example.domain.model.formatWeightKg
import com.example.ui.components.AccentBadge
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.LiveStatusDot
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymCircleIconButton
import com.example.ui.components.UGymFormActions
import com.example.ui.components.UGymFormSheetHeader
import com.example.ui.components.UGymPopupDialog
import com.example.ui.components.UGymPrimaryButton
import com.example.ui.components.UGymSecondaryButton
import com.example.ui.components.WarningBadge
import com.example.ui.components.XThinProgressBar
import com.example.ui.i18n.UGymStrings
import com.example.ui.i18n.muscleGroupLabel
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState
import com.example.ui.viewmodel.formatNumber
import com.example.ui.viewmodel.formatTimerHhMmSs
import com.example.ui.viewmodel.formatTimerMmSs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveWorkoutScreen(
  state: UGymUiState,
  strings: UGymStrings,
  onBack: () -> Unit,
  onSelectExercise: (String) -> Unit,
  onLogSet: (exerciseId: String, weightGrams: Int, reps: Int) -> Unit,
  onEditSet: (exerciseId: String, setNumber: Int, weightGrams: Int, reps: Int) -> Unit = { _, _, _, _ -> },
  onDeleteSet: (exerciseId: String, setNumber: Int) -> Unit = { _, _ -> },
  onAddExtraSet: (exerciseId: String) -> Unit = {},
  onRemoveExtraSet: (exerciseId: String) -> Unit = {},
  onToggleRestTimer: () -> Unit = {},
  onAdjustRestTimer: (Int) -> Unit = {},
  onOpenExerciseCatalog: (openCustom: Boolean) -> Unit = {},
  onFinishWorkout: (cancel: Boolean) -> Unit,
) {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  val ext = UGymThemeDefaults.extendedColors
  val plan = state.workoutPlan
  val exercises = plan.exercises
  val activeExercise = exercises.find { it.id == state.expandedExerciseId } ?: exercises.firstOrNull()
  val upcomingExercises = exercises.filter { it.id != activeExercise?.id }

  var previewPhotoExercise by remember { mutableStateOf<WorkoutExercise?>(null) }
  var showFinishDialog by remember { mutableStateOf(false) }
  var editingSet by remember { mutableStateOf<Pair<WorkoutExercise, WorkoutSet>?>(null) }

  // Ensure system Back pauses the session properly instead of bypassing onBack
  BackHandler(onBack = onBack)

  // Keep screen awake during live workout
  DisposableEffect(Unit) {
    val window = (context as? Activity)?.window
    window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    onDispose {
      window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
  }

  // Haptic alert when rest timer finishes
  LaunchedEffect(state.restTimerFinishedEvent) {
    if (state.restTimerFinishedEvent > 0L) {
      haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
  }

  if (showFinishDialog) {
    val isEmpty = state.sessionCompletedSetsCount == 0
    UGymPopupDialog(
      title = strings.finishWorkoutConfirmTitle,
      description = "${state.sessionCompletedSetsCount} / ${state.sessionTotalTargetSetsCount} · ${formatNumber(state.sessionTonnageKg)} ${strings.kgUnit}",
      category = if (isEmpty) FeedbackCategory.WARNING else FeedbackCategory.SUCCESS,
      confirmText = if (isEmpty) strings.discardEmptyWorkoutBtn else strings.finishShortBtn,
      cancelText = strings.continueWorkoutBtn,
      onConfirm = {
        showFinishDialog = false
        onFinishWorkout(isEmpty)
      },
      onDismiss = { showFinishDialog = false },
    )
  }

  editingSet?.let { (ex, set) ->
    var draftGrams by remember(ex.id, set.number) { mutableIntStateOf(set.weightGrams) }
    var draftReps by remember(ex.id, set.number) { mutableIntStateOf(set.reps) }
    ModalBottomSheet(
      onDismissRequest = { editingSet = null },
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        UGymFormSheetHeader(title = "${strings.editSetTitle} #${set.number}", subtitle = ex.name)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          LiveWeightStepper(
            label = strings.weightKgLabel,
            weightGrams = draftGrams,
            stepGrams = 2500,
            onChange = { draftGrams = it.coerceIn(0, 500_000) },
            strings = strings,
            modifier = Modifier.weight(1f),
          )
          LiveIntStepper(
            label = strings.repsLabel,
            value = draftReps,
            onDecrement = { draftReps = (draftReps - 1).coerceAtLeast(1) },
            onIncrement = { draftReps = (draftReps + 1).coerceAtMost(200) },
            strings = strings,
            modifier = Modifier.weight(1f),
          )
        }
        UGymFormActions(
          cancelText = strings.cancelButton,
          confirmText = strings.saveButton,
          onCancel = { editingSet = null },
          onConfirm = {
            onEditSet(ex.id, set.number, draftGrams, draftReps)
            editingSet = null
          },
        )
        TextButton(
          onClick = {
            onDeleteSet(ex.id, set.number)
            editingSet = null
          },
          modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = strings.deleteSetBtn,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(start = 6.dp),
          )
        }
      }
    }
  }

  previewPhotoExercise?.let { ex ->
    Dialog(onDismissRequest = { previewPhotoExercise = null }) {
      UGymCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(modifier = Modifier.fillMaxWidth()) {
            AsyncOrLocalImage(
              localRes = ex.imageRes,
              remoteUrl = ex.imageUrl,
              contentDescription = ex.name,
              modifier = Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(14.dp)),
            )
            IconButton(
              onClick = { previewPhotoExercise = null },
              modifier =
                Modifier
                  .align(Alignment.TopEnd)
                  .padding(6.dp)
                  .size(48.dp)
                  .clip(CircleShape)
                  .background(ext.photoOverlayBg),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = strings.closeButton,
                tint = MaterialTheme.colorScheme.onPrimary,
              )
            }
          }
          Text(
            text = ex.name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${muscleGroupLabel(ex.muscleGroup, state.language)} · ${ex.targetSummary}",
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
    // Task Flow Header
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
                .padding(horizontal = 12.dp, vertical = 8.dp),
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
                contentDescription = strings.collapseWorkoutDesc,
                onClick = onBack,
                modifier = Modifier.testTag("live_workout_back_button"),
              )
              Column {
                Text(
                  text = plan.sessionTitle.ifBlank { strings.diaryTitle },
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  LiveStatusDot(color = ext.success)
                  Text(
                    text = "${formatTimerHhMmSs(state.liveElapsedSeconds)} · ${strings.liveRunning}",
                    style = MonoTextStyles.small,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
            when {
              state.workoutSyncError ->
                WarningBadge(text = strings.offlineBadge, leadingIcon = Icons.Outlined.CloudOff)
              state.isSyncingWorkoutSet ->
                AccentBadge(text = strings.syncingBadge, leadingIcon = Icons.Outlined.Sync)
              state.activeWorkoutSessionId != null ->
                SuccessBadge(text = strings.syncedLabel, leadingIcon = Icons.Outlined.CloudDone)
              else ->
                WarningBadge(text = strings.offlineBadge, leadingIcon = Icons.Outlined.CloudOff)
            }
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Rest Timer Card
        item(key = "rest_timer") {
          val restFraction =
            if (state.restTimerTotalSeconds > 0) {
              (state.restTimerSecondsLeft.toFloat() / state.restTimerTotalSeconds.toFloat()).coerceIn(0f, 1f)
            } else {
              0f
            }
          UGymCard(modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ext.accentIconBg)
                        .border(1.dp, ext.accentSoftBorder, RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = onToggleRestTimer)
                        .testTag("rest_timer_toggle_button"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = if (state.isRestTimerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                      contentDescription = if (state.isRestTimerRunning) strings.pauseTimerDesc else strings.startTimerDesc,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(22.dp),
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
                  RestAdjustChip(text = "−15${strings.secShort}", onClick = { onAdjustRestTimer(-15) })
                  RestAdjustChip(text = "+15${strings.secShort}", onClick = { onAdjustRestTimer(15) })
                }
              }

              XThinProgressBar(
                progress = restFraction,
                fillColor = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }

        if (exercises.isEmpty()) {
          item(key = "empty_plan") {
            UGymCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  text = strings.liveEmptyExercises,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                UGymPrimaryButton(
                  text = strings.fromCatalogLink,
                  onClick = { onOpenExerciseCatalog(false) },
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }
        } else {
          // Quick Exercise Selector Row
          item(key = "exercise_selector") {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              exercises.forEachIndexed { idx, ex ->
                val isSelected = ex.id == activeExercise?.id
                Surface(
                  modifier =
                    Modifier
                      .widthIn(max = 160.dp)
                      .heightIn(min = 48.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .semantics { selected = isSelected }
                      .clickable(role = Role.Tab) { onSelectExercise(ex.id) },
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surfaceContainerLowest,
                  border =
                    BorderStroke(
                      1.dp,
                      if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                      else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                  Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
                    Text(
                      text = "${idx + 1}. ${ex.name}",
                      style = MaterialTheme.typography.labelMedium,
                      color =
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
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

          // Focused Active Exercise Card
          if (activeExercise != null) {
            item(key = "active_${activeExercise.id}") {
              ActiveExerciseFocusCard(
                exercise = activeExercise,
                lastResultLabel = activeExercise.backendExerciseId?.let { state.exerciseLastResults[it] },
                language = state.language,
                strings = strings,
                onOpenPhoto = { previewPhotoExercise = activeExercise },
                onLogSet = { g, r ->
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onLogSet(activeExercise.id, g, r)
                },
                onTapCompletedSet = { set -> editingSet = activeExercise to set },
                onAddExtraSet = { onAddExtraSet(activeExercise.id) },
                onRemoveExtraSet = { onRemoveExtraSet(activeExercise.id) },
              )
            }
          }

          // Next By Plan Header & Upcoming Exercises
          item(key = "next_header") {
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
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                TextButton(
                  onClick = { onOpenExerciseCatalog(false) },
                  modifier = Modifier.heightIn(min = 48.dp).testTag("live_open_catalog_button"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = strings.fromCatalogLink,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 4.dp),
                  )
                }
                TextButton(
                  onClick = { onOpenExerciseCatalog(true) },
                  modifier = Modifier.heightIn(min = 48.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp),
                  )
                  Text(
                    text = strings.customExerciseBtn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 2.dp),
                  )
                }
              }
            }
          }

          items(upcomingExercises, key = { "next_${it.id}" }) { ex ->
            UGymCard(
              modifier = Modifier.fillMaxWidth(),
              onClick = { onSelectExercise(ex.id) },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                AsyncOrLocalImage(
                  localRes = ex.imageRes,
                  remoteUrl = ex.imageUrl,
                  contentDescription = "",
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
                    AccentBadge(text = muscleGroupLabel(ex.muscleGroup, state.language))
                    Text(
                      text = "${ex.completedSets.size}/${ex.targetSets} · ${ex.targetSets} × ${ex.defaultReps}",
                      style = MonoTextStyles.small,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                // Visual pill (no duplicate clickable inside clickable card)
                Surface(
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.surfaceContainerLow,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Text(
                    text = strings.openButton,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                  )
                }
              }
            }
          }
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
        Box(
          modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars),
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
            Column(
              modifier = Modifier.weight(1f).padding(end = 12.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = strings.tonnageLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${state.sessionCompletedSetsCount} / ${state.sessionTotalTargetSetsCount} · ${formatNumber(state.sessionTonnageKg)} ${strings.kgUnit}",
                style = MonoTextStyles.medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            UGymPrimaryButton(
              text = strings.finishShortBtn,
              onClick = { showFinishDialog = true },
              modifier = Modifier.testTag("finish_workout_button"),
            )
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
  Box(
    modifier =
      Modifier
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(10.dp))
        .clickable(role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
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
}

@Composable
private fun ActiveExerciseFocusCard(
  exercise: WorkoutExercise,
  lastResultLabel: String?,
  language: com.example.ui.i18n.AppLanguage,
  strings: UGymStrings,
  onOpenPhoto: () -> Unit,
  onLogSet: (weightGrams: Int, reps: Int) -> Unit,
  onTapCompletedSet: (WorkoutSet) -> Unit,
  onAddExtraSet: () -> Unit,
  onRemoveExtraSet: () -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  val nextSetNumber = exercise.completedSets.size + 1
  val lastSet = exercise.completedSets.lastOrNull()

  // Allow 0 kg (bodyweight) and reps down to 1! Keep draft per exercise id.
  var weightGrams by rememberSaveable(exercise.id) {
    mutableIntStateOf(lastSet?.weightGrams ?: exercise.defaultWeightGrams.coerceAtLeast(0))
  }
  var reps by rememberSaveable(exercise.id) {
    mutableIntStateOf(lastSet?.reps ?: exercise.defaultReps.coerceAtLeast(1))
  }
  var stepGrams by rememberSaveable { mutableIntStateOf(2500) }

  UGymCard(
    modifier = Modifier.fillMaxWidth(),
    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.50f),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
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
              modifier = Modifier.weight(1f).padding(end = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              AccentBadge(text = muscleGroupLabel(exercise.muscleGroup, language))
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

            Box(
              modifier =
                Modifier
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable(role = Role.Button, onClick = onOpenPhoto),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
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
                    imageVector = Icons.Outlined.Image,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = strings.photoBtn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }

          Text(
            text = exercise.name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${strings.targetPrefix} ${exercise.targetSets} × ${exercise.defaultReps} · ${formatWeightKg(exercise.defaultWeightGrams)} ${strings.kgUnit} · ${strings.restPrefix} ${exercise.restSeconds}${strings.secShort}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Sets Table Headers
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(strings.colSet, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.14f))
        Text(strings.colPrev, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.28f))
        Text(strings.colWeight, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.26f))
        Text(strings.colReps, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.18f))
        Text(strings.colDone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.weight(0.14f))
      }

      // Completed Sets Rows (clickable to edit/delete!)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        exercise.completedSets.forEach { set ->
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ext.successContainer)
                .border(1.dp, ext.successBorder, RoundedCornerShape(12.dp))
                .clickable(role = Role.Button) { onTapCompletedSet(set) }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "#${set.number}",
              style = MonoTextStyles.small,
              color = ext.onSuccessContainer,
              modifier = Modifier.weight(0.14f),
            )
            Text(
              text = lastResultLabel ?: "—",
              style = MonoTextStyles.small,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(0.28f),
            )
            Text(
              text = "${set.formattedWeight} ${strings.kgUnit}",
              style = MonoTextStyles.medium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(0.26f),
            )
            Text(
              text = set.reps.toString(),
              style = MonoTextStyles.medium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(0.18f),
            )
            Box(modifier = Modifier.weight(0.14f), contentAlignment = Alignment.CenterEnd) {
              Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = strings.setCompletedDesc,
                tint = ext.onSuccessContainer,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      // Active Current Set Logger Box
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
            text = "${strings.setEditPrefix} #$nextSetNumber · ${strings.currentSetSuffix}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          // Step selector for weight increments: 1 / 2.5 / 5 kg
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(1000 to "1", 2500 to "2.5", 5000 to "5").forEach { (g, lbl) ->
              val active = stepGrams == g
              Surface(
                modifier =
                  Modifier
                    .clip(CircleShape)
                    .clickable { stepGrams = g },
                shape = CircleShape,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
              ) {
                Text(
                  text = "±$lbl",
                  style = MonoTextStyles.small,
                  color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
          }
        }

        if (!lastResultLabel.isNullOrBlank()) {
          Text(
            text = "${strings.prevPrefix} $lastResultLabel",
            style = MonoTextStyles.small,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          LiveWeightStepper(
            label = strings.weightKgLabel,
            weightGrams = weightGrams,
            stepGrams = stepGrams,
            onChange = { weightGrams = it.coerceIn(0, 500_000) },
            strings = strings,
            modifier = Modifier.weight(1f).testTag("set_weight_input_${exercise.id}"),
          )
          LiveIntStepper(
            label = strings.repsLabel,
            value = reps,
            onDecrement = { reps = (reps - 1).coerceAtLeast(1) },
            onIncrement = { reps = (reps + 1).coerceAtMost(200) },
            strings = strings,
            modifier = Modifier.weight(1f).testTag("set_reps_input_${exercise.id}"),
          )
        }

        UGymPrimaryButton(
          text = "${strings.logSetBtnPrefix} #$nextSetNumber",
          leadingIcon = Icons.Filled.Check,
          onClick = { onLogSet(weightGrams, reps) },
          height = 52.dp,
          modifier = Modifier.fillMaxWidth().testTag("log_set_button_${exercise.id}"),
        )
      }

      // Add/Remove planned sets
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        UGymSecondaryButton(
          text = strings.addPlanSetBtn,
          leadingIcon = Icons.Filled.Add,
          onClick = onAddExtraSet,
          modifier = Modifier.weight(1f),
        )
        if (exercise.targetSets > exercise.completedSets.size && exercise.targetSets > 1) {
          UGymSecondaryButton(
            text = "−1",
            onClick = onRemoveExtraSet,
            modifier = Modifier.widthIn(min = 64.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun LiveWeightStepper(
  label: String,
  weightGrams: Int,
  stepGrams: Int,
  onChange: (Int) -> Unit,
  strings: UGymStrings,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = { onChange((weightGrams - stepGrams).coerceAtLeast(0)) },
          modifier = Modifier.size(48.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Remove,
            contentDescription = "${strings.decreaseLabel} $label",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
          )
        }
        Text(
          text = formatWeightKg(weightGrams),
          style = MonoTextStyles.medium,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          maxLines = 1,
        )
        IconButton(
          onClick = { onChange((weightGrams + stepGrams).coerceAtMost(500_000)) },
          modifier = Modifier.size(48.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "${strings.increaseLabel} $label",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun LiveIntStepper(
  label: String,
  value: Int,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  strings: UGymStrings,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onDecrement, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.Filled.Remove,
            contentDescription = "${strings.decreaseLabel} $label",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
          )
        }
        Text(
          text = value.toString(),
          style = MonoTextStyles.medium,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          maxLines = 1,
        )
        IconButton(onClick = onIncrement, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "${strings.increaseLabel} $label",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}

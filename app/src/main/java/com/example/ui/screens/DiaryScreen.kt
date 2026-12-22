package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.api.PlanItemInputDto
import com.example.domain.model.WorkoutCalendarState
import com.example.domain.model.WorkoutExercise
import com.example.domain.model.WorkoutPlan
import com.example.ui.components.AccentBadge
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymPopupDialog
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState
import java.util.Calendar

private val WEEK_DAYS = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

private val MUSCLE_GROUPS: List<Pair<String, String>> =
  listOf(
    "chest" to "Грудь",
    "back" to "Спина",
    "legs" to "Ноги",
    "shoulders" to "Плечи",
    "arms" to "Руки",
    "core" to "Пресс",
    "cardio" to "Кардио",
    "full_body" to "Всё тело",
  )

private fun muscleGroupRu(code: String): String =
  MUSCLE_GROUPS.firstOrNull { it.first == code }?.second ?: code

private data class DraftPlanExercise(
  val exerciseId: Int,
  val name: String,
  val muscleGroup: String,
  val targetSets: Int = 3,
  val targetReps: Int = 10,
  val targetWeightKg: Int = 0,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiaryScreen(
  state: UGymUiState,
  strings: UGymStrings,
  contentPadding: PaddingValues,
  openCreatePlanSignal: Int = 0,
  onStartLiveWorkout: () -> Unit = {},
  onOpenExerciseCatalog: () -> Unit = {},
  onCreatePlan: (title: String, scheduleDays: List<String>, items: List<PlanItemInputDto>) -> Unit,
  onEditPlan: (plan: WorkoutPlan, title: String, scheduleDays: List<String>, items: List<PlanItemInputDto>) -> Unit,
  onCreateCustomExercise: (name: String, muscleGroup: String, onCreated: (WorkoutExercise) -> Unit) -> Unit = { _, _, _ -> },
  onActivatePlan: (WorkoutPlan) -> Unit,
  onDeactivatePlan: (WorkoutPlan) -> Unit = {},
  onDeletePlan: (Int) -> Unit,
  onUpsertDiarySet: (exerciseId: String, setNumber: Int, weightKg: Int, reps: Int) -> Unit = { _, _, _, _ -> },
  onAddExtraSet: (exerciseId: String) -> Unit = {},
  onAdjustSets: (exerciseId: String, delta: Int) -> Unit,
  onAdjustReps: (exerciseId: String, delta: Int) -> Unit,
  onSaveTodayWorkout: () -> Unit,
  onLoadCalendar: (month: String?, fromDate: String?, toDate: String?) -> Unit = { _, _, _ -> },
) {
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var expandedOtherPlanId by rememberSaveable { mutableStateOf<String?>(null) }
  var showCreateDialog by remember { mutableStateOf(false) }
  var editingPlan by remember { mutableStateOf<WorkoutPlan?>(null) }
  var deletingPlan by remember { mutableStateOf<WorkoutPlan?>(null) }
  var handledCreateSignal by rememberSaveable { mutableIntStateOf(openCreatePlanSignal) }

  LaunchedEffect(openCreatePlanSignal) {
    if (openCreatePlanSignal > handledCreateSignal) {
      handledCreateSignal = openCreatePlanSignal
      showCreateDialog = true
    }
  }

  if (showCreateDialog) {
    PlanEditorModal(
      title = strings.createPlanTitle,
      initialName = "",
      initialDays = listOf("Пн", "Ср", "Пт"),
      initialExercises = emptyList(),
      availableExercises = state.availableExercises,
      nameLabel = strings.planNameLabel,
      saveButtonText = strings.saveButton,
      onCreateCustomExercise = onCreateCustomExercise,
      onDismiss = { showCreateDialog = false },
      onSave = { name, days, items ->
        onCreatePlan(name, days, items)
        showCreateDialog = false
      },
    )
  }

  editingPlan?.let { targetPlan ->
    val initialDrafts =
      remember(targetPlan) {
        targetPlan.exercises.mapIndexed { idx, ex ->
          DraftPlanExercise(
            exerciseId = ex.backendExerciseId ?: (idx + 1),
            name = ex.name,
            muscleGroup = ex.muscleGroup,
            targetSets = ex.targetSets.coerceIn(1, 20),
            targetReps = ex.defaultReps.coerceIn(1, 200),
            targetWeightKg = ex.defaultWeightKg.coerceAtLeast(0),
          )
        }
      }
    PlanEditorModal(
      title = "Редактировать план",
      initialName = targetPlan.planHeader,
      initialDays = targetPlan.scheduleDays.ifEmpty { listOf("Пн", "Ср", "Пт") },
      initialExercises = initialDrafts,
      availableExercises = state.availableExercises,
      nameLabel = strings.planNameLabel,
      saveButtonText = strings.saveButton,
      onCreateCustomExercise = onCreateCustomExercise,
      onDismiss = { editingPlan = null },
      onSave = { name, days, items ->
        onEditPlan(targetPlan, name, days, items)
        editingPlan = null
      },
    )
  }

  deletingPlan?.let { targetPlan ->
    UGymPopupDialog(
      title = "Удалить план?",
      description = "План «${targetPlan.planHeader}» будет перемещён в архив.",
      category = FeedbackCategory.ERROR,
      confirmText = "Удалить",
      cancelText = strings.cancelButton,
      iconOverride = Icons.Outlined.DeleteOutline,
      onConfirm = {
        targetPlan.backendPlanId?.let(onDeletePlan)
        deletingPlan = null
      },
      onDismiss = { deletingPlan = null },
    )
  }

  val activePlan = state.activeWorkoutPlan
  val otherPlans =
    if (activePlan != null) {
      state.workoutPlans.filter { it.id != activePlan.id }
    } else {
      state.workoutPlans
    }
  val calendarCount = state.workoutCalendar.completedDaysCount
  val ext = UGymThemeDefaults.extendedColors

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
      // Top Controls Row: Segmented Tabs + Coral "+ План" Button (Figma 23:2047)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SegmentedTabBar(
            tabs = listOf("Мои планы", "Календарь · $calendarCount"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
            useBorderedTrack = true,
            modifier = Modifier.weight(1f),
          )

          Button(
            onClick = { showCreateDialog = true },
            shape = CircleShape,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier.height(44.dp).testTag("new_plan_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = strings.newPlanButton,
              style = MaterialTheme.typography.labelMedium,
              modifier = Modifier.padding(start = 4.dp),
            )
          }
        }
      }

      item {
        AnimatedContent(targetState = selectedTab, label = "diary_tab_switch") { tab ->
          if (tab == 0) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
              // Active Plan Card (Figma 23:2047)
              if (activePlan != null) {
                ActiveWorkoutPlanCard(
                  plan = activePlan,
                  strings = strings,
                  onEdit = { editingPlan = activePlan },
                  onStartLiveWorkout = onStartLiveWorkout,
                  onUpsertSet = onUpsertDiarySet,
                  onAddExtraSet = onAddExtraSet,
                  onSaveTodayWorkout = onSaveTodayWorkout,
                )
              } else if (otherPlans.isEmpty()) {
                UGymCard(modifier = Modifier.fillMaxWidth()) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Text(
                      text = "Нет планов тренировок",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "Создайте свой первый план и отмечайте подходы в дневнике",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      textAlign = TextAlign.Center,
                    )
                    Button(
                      onClick = { showCreateDialog = true },
                      shape = RoundedCornerShape(12.dp),
                      colors =
                        ButtonDefaults.buttonColors(
                          containerColor = MaterialTheme.colorScheme.primary,
                          contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                      modifier = Modifier.fillMaxWidth().height(46.dp),
                    ) {
                      Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                      Text(
                        text = strings.newPlanButton,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 6.dp),
                      )
                    }
                  }
                }
              }

              // Exercise Catalog Entry Card (Figma 23:2047)
              UGymCard(
                modifier = Modifier.fillMaxWidth().testTag("open_exercise_catalog_card"),
                onClick = onOpenExerciseCatalog,
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ext.accentIconBg)
                        .border(1.dp, ext.accentSoftBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Text(
                      text = strings.exerciseCatalogTitle,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = strings.exerciseCatalogCardSubtitle,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }

              // Other Plans Section (Figma 23:2047)
              if (otherPlans.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = if (activePlan != null) "Другие планы" else "Мои планы",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = formatPlansCount(otherPlans.size),
                      style = MonoTextStyles.small,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }

                  otherPlans.forEach { other ->
                    val isExpanded = expandedOtherPlanId == other.id
                    OtherPlanCard(
                      plan = other,
                      expanded = isExpanded,
                      onToggleExpand = {
                        expandedOtherPlanId = if (isExpanded) null else other.id
                      },
                      onActivate = {
                        expandedOtherPlanId = null
                        onActivatePlan(other)
                      },
                      onEdit = { editingPlan = other },
                      onDelete = { deletingPlan = other },
                    )
                  }
                }
              }
            }
          } else {
            WorkoutCalendarSection(
              calendar = state.workoutCalendar,
              onLoadCalendar = onLoadCalendar,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ActiveWorkoutPlanCard(
  plan: WorkoutPlan,
  strings: UGymStrings,
  onEdit: () -> Unit,
  onStartLiveWorkout: () -> Unit,
  onUpsertSet: (exerciseId: String, setNumber: Int, weightKg: Int, reps: Int) -> Unit,
  onAddExtraSet: (exerciseId: String) -> Unit,
  onSaveTodayWorkout: () -> Unit,
) {
  val totalTarget = plan.totalTargetSets.coerceAtLeast(1)
  val totalLogged = plan.totalLoggedSetsToday
  val progress = (totalLogged.toFloat() / totalTarget.toFloat()).coerceIn(0f, 1f)
  val ext = UGymThemeDefaults.extendedColors

  // Track which exercise + set number is currently open for inline quick-edit (defaults to 1st exercise's next set!)
  val firstEx = plan.exercises.firstOrNull()
  var editingKey by remember(plan.id) {
    mutableStateOf(
      if (firstEx != null) {
        firstEx.id to (firstEx.completedSets.size + 1).coerceAtMost(firstEx.targetSets.coerceAtLeast(1))
      } else {
        null
      },
    )
  }

  UGymCard(modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header: Active Plan badge + Schedule days + Edit icon
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          AccentBadge(text = "Активный план")
          if (plan.scheduleDays.isNotEmpty()) {
            Text(
              text = plan.scheduleDaysLabel,
              style = MonoTextStyles.small,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
          Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = "Редактировать план",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      // Plan Title
      Text(
        text = plan.planHeader,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      // Daily Progress Bar
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Отметка подходов сегодня",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "$totalLogged / ${plan.totalTargetSets} подх.",
            style = MonoTextStyles.small,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(5.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.surfaceContainer),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
          )
        }
      }

      // Primary Coral CTA: "Начать живую тренировку" (Figma 23:2047)
      Button(
        onClick = onStartLiveWorkout,
        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("start_live_workout_button"),
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
      ) {
        Icon(
          imageVector = Icons.Filled.PlayArrow,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = strings.startLiveWorkoutBtn,
          style = MaterialTheme.typography.labelLarge,
          modifier = Modifier.padding(start = 6.dp),
        )
      }

      // Exercise Blocks with Photo, Set Chips, and Inline Set Editor (Figma 23:2047)
      if (plan.exercises.isEmpty()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "В этом плане ещё нет упражнений",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          TextButton(onClick = onEdit) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(text = "Добавить упражнения", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 6.dp))
          }
        }
      } else {
        plan.exercises.forEachIndexed { idx, exercise ->
          if (idx > 0) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          }
          DiaryExerciseSetChipsBlock(
            exercise = exercise,
            editingSetNumber = if (editingKey?.first == exercise.id) editingKey?.second else null,
            onSelectSetChip = { setNum ->
              editingKey =
                if (editingKey == exercise.id to setNum) null else (exercise.id to setNum)
            },
            onAddSet = { onAddExtraSet(exercise.id) },
            onConfirmSet = { setNum, w, r ->
              onUpsertSet(exercise.id, setNum, w, r)
              val next = setNum + 1
              editingKey = if (next <= exercise.targetSets) (exercise.id to next) else null
            },
          )
        }
      }

      // Secondary Save Marks Button (Figma 23:2047)
      OutlinedButton(
        onClick = onSaveTodayWorkout,
        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("save_diary_workout_button"),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors =
          ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
          ),
      ) {
        Icon(
          imageVector = Icons.Outlined.CheckCircle,
          contentDescription = null,
          tint = ext.success,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = strings.saveMarksBtn,
          style = MaterialTheme.typography.labelLarge,
          modifier = Modifier.padding(start = 8.dp),
        )
      }
    }
  }
}

@Composable
private fun DiaryExerciseSetChipsBlock(
  exercise: WorkoutExercise,
  editingSetNumber: Int?,
  onSelectSetChip: (Int) -> Unit,
  onAddSet: () -> Unit,
  onConfirmSet: (setNumber: Int, weightKg: Int, reps: Int) -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  val setsCount = exercise.targetSets.coerceAtLeast(exercise.completedSets.size).coerceAtLeast(1)
  val completedMap = remember(exercise.completedSets) { exercise.completedSets.associateBy { it.number } }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    // Exercise Header: Thumbnail + Title + Muscle/Summary + 3/4 + Add
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      AsyncOrLocalImage(
        localRes = exercise.imageRes,
        remoteUrl = exercise.imageUrl,
        contentDescription = exercise.name,
        modifier =
          Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
      )

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = exercise.name,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          AccentBadge(text = catalogMuscleLabel(exercise.muscleGroup))
          Text(
            text = exercise.targetSummary,
            style = MonoTextStyles.small,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Text(
            text = "${exercise.completedSets.size}/${exercise.targetSets}",
            style = MonoTextStyles.small,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
          )
        }

        Box(
          modifier =
            Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.surfaceContainerLow)
              .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
              .clickable(onClick = onAddSet),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Добавить подход",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(15.dp),
          )
        }
      }
    }

    // Set Chips Grid (4 per row matching Figma 23:2047)
    val setNumbers = (1..setsCount).toList()
    setNumbers.chunked(4).forEach { rowNums ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        rowNums.forEach { setNum ->
          val doneSet = completedMap[setNum]
          val isEditing = editingSetNumber == setNum
          val bgColor =
            when {
              doneSet != null -> ext.successContainer
              else -> MaterialTheme.colorScheme.surfaceContainerLow
            }
          val borderColor =
            when {
              isEditing -> MaterialTheme.colorScheme.primary
              doneSet != null -> ext.successBorder
              else -> MaterialTheme.colorScheme.outlineVariant
            }
          val labelColor =
            when {
              doneSet != null -> ext.success
              isEditing -> MaterialTheme.colorScheme.onSurface
              else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
          val displayW = doneSet?.weightKg ?: exercise.defaultWeightKg
          val displayR = doneSet?.reps ?: exercise.defaultReps

          Surface(
            modifier =
              Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable { onSelectSetChip(setNum) },
            shape = RoundedCornerShape(10.dp),
            color = bgColor,
            border = BorderStroke(1.dp, borderColor),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = "#$setNum",
                style = MonoTextStyles.small,
                color = labelColor,
              )
              Text(
                text = "${displayW}×${displayR}",
                style = MonoTextStyles.small,
                color = if (doneSet != null) ext.success else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
        repeat(4 - rowNums.size) {
          Box(modifier = Modifier.weight(1f))
        }
      }
    }

    // Inline Quick-Edit Set Box (Figma 23:2047: "Подход #4 · правка" + "✓ Отметить")
    AnimatedVisibility(visible = editingSetNumber != null) {
      val setNum = editingSetNumber ?: return@AnimatedVisibility
      val existing = completedMap[setNum]
      var draftWeight by remember(exercise.id, setNum) {
        mutableIntStateOf(existing?.weightKg ?: exercise.defaultWeightKg.coerceAtLeast(20))
      }
      var draftReps by remember(exercise.id, setNum) {
        mutableIntStateOf(existing?.reps ?: exercise.defaultReps.coerceAtLeast(8))
      }

      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Подход #$setNum · правка",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Surface(
            modifier =
              Modifier
                .clip(CircleShape)
                .clickable { onConfirmSet(setNum, draftWeight, draftReps) },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "Отметить",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          InlineSetStepper(
            valueText = "$draftWeight кг",
            onDecrement = { draftWeight = (draftWeight - 5).coerceAtLeast(0) },
            onIncrement = { draftWeight = (draftWeight + 5).coerceAtMost(500) },
            modifier = Modifier.weight(1f),
          )
          InlineSetStepper(
            valueText = "$draftReps повт.",
            onDecrement = { draftReps = (draftReps - 1).coerceAtLeast(1) },
            onIncrement = { draftReps = (draftReps + 1).coerceAtMost(200) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun InlineSetStepper(
  valueText: String,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().height(40.dp).padding(horizontal = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onDecrement, modifier = Modifier.size(32.dp)) {
        Icon(
          imageVector = Icons.Filled.Remove,
          contentDescription = "Уменьшить",
          tint = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.size(15.dp),
        )
      }
      Text(
        text = valueText,
        style = MonoTextStyles.small,
        color = MaterialTheme.colorScheme.onSurface,
      )
      IconButton(onClick = onIncrement, modifier = Modifier.size(32.dp)) {
        Icon(
          imageVector = Icons.Filled.Add,
          contentDescription = "Увеличить",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(15.dp),
        )
      }
    }
  }
}

@Composable
private fun OtherPlanCard(
  plan: WorkoutPlan,
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  onActivate: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val subtitleParts = buildList {
    if (plan.scheduleDays.isNotEmpty()) add(plan.scheduleDaysLabel)
    add("${plan.exercises.size} упр.")
    add("${plan.totalTargetSets} подх.")
  }

  UGymCard(
    modifier = Modifier.fillMaxWidth(),
    onClick = onToggleExpand,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f).padding(end = 8.dp),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = plan.planHeader,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = subtitleParts.joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
            Icon(
              imageVector = Icons.Outlined.Edit,
              contentDescription = "Редактировать",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = "Удалить",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          if (plan.exercises.isEmpty()) {
            Text(
              text = "Упражнения ещё не добавлены",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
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
                  modifier = Modifier.weight(1f).padding(end = 8.dp),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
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
            onClick = onActivate,
            modifier = Modifier.fillMaxWidth().height(44.dp),
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
          ) {
            Text(
              text = "Сделать активным планом",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}

private val RU_MONTHS =
  listOf(
    "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
    "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь",
  )

private fun formatYmd(year: Int, monthZeroBased: Int, day: Int): String =
  "%04d-%02d-%02d".format(year, monthZeroBased + 1, day)

private fun formatDmyFromYmd(ymd: String): String {
  val parts = ymd.split("-")
  if (parts.size != 3) return ymd
  return "${parts[2]}.${parts[1]}.${parts[0]}"
}

private data class CalendarMonthSpec(
  val year: Int,
  val monthZeroBased: Int,
)

@Composable
private fun WorkoutCalendarSection(
  calendar: WorkoutCalendarState,
  onLoadCalendar: (month: String?, fromDate: String?, toDate: String?) -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  val todayCal = remember { Calendar.getInstance() }
  val todayYear = todayCal.get(Calendar.YEAR)
  val todayMonth = todayCal.get(Calendar.MONTH)
  val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)
  val todayYmd = remember(todayYear, todayMonth, todayDay) {
    formatYmd(todayYear, todayMonth, todayDay)
  }
  val defaultStartYmd = remember(todayYear, todayMonth) {
    formatYmd(todayYear, todayMonth, 1)
  }

  var appliedStart by rememberSaveable { mutableStateOf(defaultStartYmd) }
  var appliedEnd by rememberSaveable { mutableStateOf(todayYmd) }
  var showRangePicker by remember { mutableStateOf(false) }

  if (showRangePicker) {
    DateRangeCalendarModal(
      initialStart = appliedStart,
      initialEnd = appliedEnd,
      todayYmd = todayYmd,
      trainedDates = remember(calendar.days) { calendar.days.map { it.date }.toSet() },
      onDismiss = { showRangePicker = false },
      onApply = { start, end ->
        appliedStart = start
        appliedEnd = end
        showRangePicker = false
        onLoadCalendar(null, start, end)
      },
    )
  }

  val rangeLabel =
    if (appliedStart == appliedEnd) {
      formatDmyFromYmd(appliedStart)
    } else {
      "${formatDmyFromYmd(appliedStart)} - ${formatDmyFromYmd(appliedEnd)}"
    }

  val filteredSessions =
    remember(calendar.sessions, appliedStart, appliedEnd) {
      calendar.sessions.filter { it.date in appliedStart..appliedEnd }
    }

  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    UGymCard(
      modifier = Modifier.fillMaxWidth().testTag("open_calendar_picker_card"),
      onClick = { showRangePicker = true },
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier =
              Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ext.accentIconBg),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.CalendarMonth,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Выбранный период",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = rangeLabel,
              style = MonoTextStyles.medium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Icon(
          imageVector = Icons.Filled.ChevronRight,
          contentDescription = "Выбрать период",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Тренировки за период",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${filteredSessions.size}",
          style = MonoTextStyles.small,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      if (filteredSessions.isEmpty()) {
        UGymCard(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = "За выбранный период тренировок нет",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(20.dp),
          )
        }
      } else {
        filteredSessions.forEach { s ->
          UGymCard(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = s.title,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${formatDmyFromYmd(s.date)} · ${s.setsCount} подх.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (s.volumeKg > 0) {
                Text(
                  text = "${s.volumeKg} кг",
                  style = MonoTextStyles.small,
                  color = MaterialTheme.colorScheme.primary,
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
private fun DateRangeCalendarModal(
  initialStart: String,
  initialEnd: String,
  todayYmd: String,
  trainedDates: Set<String>,
  onDismiss: () -> Unit,
  onApply: (startYmd: String, endYmd: String) -> Unit,
) {
  var startDate by remember { mutableStateOf<String?>(initialStart) }
  var endDate by remember { mutableStateOf<String?>(initialEnd) }

  val months = remember {
    val list = mutableListOf<CalendarMonthSpec>()
    val cal = Calendar.getInstance()
    cal.add(Calendar.MONTH, -11)
    repeat(12) {
      list += CalendarMonthSpec(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
      cal.add(Calendar.MONTH, 1)
    }
    list
  }

  val listState = rememberLazyListState()
  LaunchedEffect(Unit) {
    listState.scrollToItem(months.lastIndex)
  }

  val effectiveStart = startDate
  val effectiveEnd = endDate ?: startDate
  val headerRangeText =
    when {
      effectiveStart != null && effectiveEnd != null && effectiveStart != effectiveEnd ->
        "${formatDmyFromYmd(effectiveStart)} - ${formatDmyFromYmd(effectiveEnd)}"
      effectiveStart != null -> formatDmyFromYmd(effectiveStart)
      else -> "Выберите период"
    }

  fun onTapDate(dateStr: String) {
    if (dateStr > todayYmd) return
    when {
      startDate == null -> {
        startDate = dateStr
        endDate = null
      }
      endDate == null -> {
        val lo = minOf(startDate!!, dateStr)
        val hi = maxOf(startDate!!, dateStr)
        startDate = lo
        endDate = hi
      }
      else -> {
        startDate = dateStr
        endDate = null
      }
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxSize(),
      color = MaterialTheme.colorScheme.surface,
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .windowInsetsPadding(WindowInsets.statusBars)
              .padding(horizontal = 8.dp, vertical = 10.dp),
        ) {
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.CenterStart),
          ) {
            Icon(
              imageVector = Icons.Filled.ChevronLeft,
              contentDescription = "Назад",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          Text(
            text = headerRangeText,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.Center),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
          WEEK_DAYS.forEach { d ->
            Text(
              text = d,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1f),
            )
          }
        }

        LazyColumn(
          state = listState,
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
          items(months, key = { "${it.year}-${it.monthZeroBased}" }) { spec ->
            MonthCalendarBlock(
              spec = spec,
              todayYmd = todayYmd,
              rangeStart = effectiveStart,
              rangeEnd = effectiveEnd,
              trainedDates = trainedDates,
              onTapDate = ::onTapDate,
            )
          }
        }

        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .windowInsetsPadding(WindowInsets.navigationBars)
              .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
          Button(
            onClick = {
              val s = effectiveStart ?: todayYmd
              val e = effectiveEnd ?: s
              onApply(minOf(s, e), maxOf(s, e))
            },
            enabled = effectiveStart != null,
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("apply_calendar_range_button"),
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
          ) {
            Text(text = "Применить", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}

@Composable
private fun MonthCalendarBlock(
  spec: CalendarMonthSpec,
  todayYmd: String,
  rangeStart: String?,
  rangeEnd: String?,
  trainedDates: Set<String>,
  onTapDate: (String) -> Unit,
) {
  val cal = remember(spec.year, spec.monthZeroBased) {
    Calendar.getInstance().apply { set(spec.year, spec.monthZeroBased, 1) }
  }
  val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
  val firstOffset = remember(spec.year, spec.monthZeroBased) {
    val dow = cal.get(Calendar.DAY_OF_WEEK)
    if (dow == Calendar.SUNDAY) 6 else dow - 2
  }
  val totalCells = firstOffset + daysInMonth
  val rows = (totalCells + 6) / 7
  val rangeLo = if (rangeStart != null && rangeEnd != null) minOf(rangeStart, rangeEnd) else rangeStart
  val rangeHi = if (rangeStart != null && rangeEnd != null) maxOf(rangeStart, rangeEnd) else rangeStart
  val hasMultiDayRange = rangeLo != null && rangeHi != null && rangeLo != rangeHi
  val bandColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = "${RU_MONTHS[spec.monthZeroBased]} ${spec.year}",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
    )

    for (row in 0 until rows) {
      Row(
        modifier = Modifier.fillMaxWidth().height(42.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        for (col in 0 until 7) {
          val cellIndex = row * 7 + col
          val dayNum = cellIndex - firstOffset + 1
          if (dayNum !in 1..daysInMonth) {
            Box(modifier = Modifier.weight(1f).fillMaxHeight())
          } else {
            val dateStr = formatYmd(spec.year, spec.monthZeroBased, dayNum)
            val isFuture = dateStr > todayYmd
            val isStart = dateStr == rangeLo
            val isEnd = dateStr == rangeHi
            val isSelectedEdge = isStart || isEnd
            val isInRange = rangeLo != null && rangeHi != null && dateStr in rangeLo..rangeHi
            val isTrained = trainedDates.contains(dateStr)

            val showLeftHalf = hasMultiDayRange && isInRange && !isStart && col > 0
            val showRightHalf = hasMultiDayRange && isInRange && !isEnd && col < 6
            val cellBandShape =
              when {
                isStart || col == 0 -> RoundedCornerShape(topStart = 21.dp, bottomStart = 21.dp)
                isEnd || col == 6 -> RoundedCornerShape(topEnd = 21.dp, bottomEnd = 21.dp)
                else -> RoundedCornerShape(0.dp)
              }

            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .fillMaxHeight()
                  .clickable(enabled = !isFuture) { onTapDate(dateStr) },
              contentAlignment = Alignment.Center,
            ) {
              if (hasMultiDayRange && isInRange) {
                Row(modifier = Modifier.fillMaxWidth().height(38.dp)) {
                  Box(
                    modifier =
                      Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(
                          color = if (showLeftHalf || (!isStart && col == 0)) bandColor else Color.Transparent,
                          shape = if (col == 0 && !isStart) RoundedCornerShape(topStart = 19.dp, bottomStart = 19.dp) else RoundedCornerShape(0.dp),
                        ),
                  )
                  Box(
                    modifier =
                      Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(
                          color = if (showRightHalf || (!isEnd && col == 6)) bandColor else Color.Transparent,
                          shape = if (col == 6 && !isEnd) RoundedCornerShape(topEnd = 19.dp, bottomEnd = 19.dp) else RoundedCornerShape(0.dp),
                        ),
                  )
                }
                if (!isSelectedEdge) {
                  Box(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .clip(cellBandShape)
                        .background(bandColor),
                  )
                }
              }

              if (isSelectedEdge) {
                Box(
                  modifier =
                    Modifier
                      .size(38.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.surface)
                      .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                      .padding(3.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.primary),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = dayNum.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                  )
                }
              } else {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center,
                ) {
                  Text(
                    text = dayNum.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color =
                      when {
                        isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        else -> MaterialTheme.colorScheme.onSurface
                      },
                  )
                  if (isTrained && !isFuture) {
                    Box(
                      modifier =
                        Modifier
                          .padding(top = 1.dp)
                          .size(4.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.primary),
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanEditorModal(
  title: String,
  initialName: String,
  initialDays: List<String>,
  initialExercises: List<DraftPlanExercise>,
  availableExercises: List<WorkoutExercise>,
  nameLabel: String,
  saveButtonText: String,
  onCreateCustomExercise: (name: String, muscleGroup: String, onCreated: (WorkoutExercise) -> Unit) -> Unit,
  onDismiss: () -> Unit,
  onSave: (name: String, scheduleDays: List<String>, items: List<PlanItemInputDto>) -> Unit,
) {
  var name by remember { mutableStateOf(initialName) }
  var selectedDays by remember { mutableStateOf(initialDays) }
  var draftExercises by remember { mutableStateOf(initialExercises) }
  var searchQuery by remember { mutableStateOf("") }
  var showCustomExerciseForm by remember { mutableStateOf(false) }
  var customName by remember { mutableStateOf("") }
  var customMuscleGroup by remember { mutableStateOf("chest") }

  val addedIds = remember(draftExercises) { draftExercises.map { it.exerciseId }.toSet() }
  val filteredCatalog =
    remember(availableExercises, searchQuery) {
      val q = searchQuery.trim().lowercase()
      if (q.isEmpty()) {
        availableExercises
      } else {
        availableExercises.filter { ex ->
          ex.name.lowercase().contains(q) ||
            muscleGroupRu(ex.muscleGroup).lowercase().contains(q)
        }
      }
    }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxSize(),
      color = MaterialTheme.colorScheme.surface,
    ) {
      Column(modifier = Modifier.fillMaxSize().imePadding()) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .windowInsetsPadding(WindowInsets.statusBars)
              .padding(horizontal = 8.dp, vertical = 10.dp),
        ) {
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.CenterStart),
          ) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = "Закрыть",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.Center),
          )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
          item {
            PlanEditorFields(
              name = name,
              onNameChange = { name = it },
              selectedDays = selectedDays,
              onToggleDay = { day ->
                selectedDays =
                  if (selectedDays.contains(day)) selectedDays - day
                  else WEEK_DAYS.filter { it in selectedDays || it == day }
              },
              label = nameLabel,
            )
          }

          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Упражнения в плане",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${draftExercises.size}",
                style = MonoTextStyles.small,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }

          if (draftExercises.isEmpty()) {
            item {
              UGymCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                  text = "Пока нет упражнений. Выберите их из каталога ниже или создайте своё.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                )
              }
            }
          } else {
            items(draftExercises, key = { "draft_${it.exerciseId}" }) { item ->
              DraftExerciseCard(
                item = item,
                onUpdate = { updated ->
                  draftExercises = draftExercises.map { if (it.exerciseId == item.exerciseId) updated else it }
                },
                onRemove = {
                  draftExercises = draftExercises.filterNot { it.exerciseId == item.exerciseId }
                },
              )
            }
          }

          item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Добавить упражнение",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(
                  onClick = { showCustomExerciseForm = !showCustomExerciseForm },
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                  Icon(
                    imageVector = if (showCustomExerciseForm) Icons.Filled.Close else Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = if (showCustomExerciseForm) "Скрыть" else "Создать своё",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(start = 4.dp),
                  )
                }
              }

              AnimatedVisibility(visible = showCustomExerciseForm) {
                UGymCard(modifier = Modifier.fillMaxWidth()) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    OutlinedTextField(
                      value = customName,
                      onValueChange = { customName = it },
                      label = { Text("Название упражнения") },
                      singleLine = true,
                      shape = RoundedCornerShape(12.dp),
                      modifier = Modifier.fillMaxWidth(),
                    )
                    FlowRow(
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                      verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      MUSCLE_GROUPS.forEach { (code, ruLabel) ->
                        val active = customMuscleGroup == code
                        Box(
                          modifier =
                            Modifier
                              .clip(CircleShape)
                              .background(
                                if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerLow,
                              )
                              .border(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                                CircleShape,
                              )
                              .clickable { customMuscleGroup = code }
                              .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                          Text(
                            text = ruLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color =
                              if (active) MaterialTheme.colorScheme.onPrimary
                              else MaterialTheme.colorScheme.onSurface,
                          )
                        }
                      }
                    }
                    Button(
                      onClick = {
                        val trimmed = customName.trim()
                        if (trimmed.isNotEmpty()) {
                          onCreateCustomExercise(trimmed, customMuscleGroup) { created ->
                            val exId = created.backendExerciseId ?: return@onCreateCustomExercise
                            if (draftExercises.none { it.exerciseId == exId }) {
                              draftExercises =
                                draftExercises +
                                  DraftPlanExercise(
                                    exerciseId = exId,
                                    name = created.name,
                                    muscleGroup = created.muscleGroup,
                                  )
                            }
                          }
                          customName = ""
                          showCustomExerciseForm = false
                        }
                      },
                      enabled = customName.trim().isNotEmpty(),
                      shape = RoundedCornerShape(12.dp),
                      colors =
                        ButtonDefaults.buttonColors(
                          containerColor = MaterialTheme.colorScheme.primary,
                          contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                      modifier = Modifier.fillMaxWidth().height(42.dp),
                    ) {
                      Text(text = "Создать и добавить в план", style = MaterialTheme.typography.labelLarge)
                    }
                  }
                }
              }

              OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Поиск упражнения...") },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                },
                trailingIcon = {
                  if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                      Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Очистить",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }

          if (filteredCatalog.isEmpty()) {
            item {
              Text(
                text = "Ничего не найдено. Нажмите «Создать своё», чтобы добавить новое упражнение.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
              )
            }
          } else {
            items(filteredCatalog, key = { "cat_${it.backendExerciseId ?: it.id}" }) { ex ->
              val exId = ex.backendExerciseId
              val isAdded = exId != null && addedIds.contains(exId)
              UGymCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                  if (exId != null) {
                    draftExercises =
                      if (isAdded) {
                        draftExercises.filterNot { it.exerciseId == exId }
                      } else {
                        draftExercises +
                          DraftPlanExercise(
                            exerciseId = exId,
                            name = ex.name,
                            muscleGroup = ex.muscleGroup,
                          )
                      }
                  }
                },
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(
                    modifier = Modifier.weight(1f).padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Text(
                      text = ex.name,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = muscleGroupRu(ex.muscleGroup),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Box(
                    modifier =
                      Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                          if (isAdded) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.primaryContainer,
                        ),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = if (isAdded) Icons.Filled.Check else Icons.Filled.Add,
                      contentDescription = if (isAdded) "Добавлено" else "Добавить",
                      tint =
                        if (isAdded) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                }
              }
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .windowInsetsPadding(WindowInsets.navigationBars)
              .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
          Button(
            onClick = {
              val items =
                draftExercises.mapIndexed { idx, d ->
                  PlanItemInputDto(
                    exerciseId = d.exerciseId,
                    sortOrder = idx,
                    targetSets = d.targetSets.coerceIn(1, 20),
                    targetReps = d.targetReps.coerceIn(1, 200),
                    targetWeightGrams = d.targetWeightKg.coerceAtLeast(0) * 1000,
                  )
                }
              onSave(name.trim(), selectedDays, items)
            },
            enabled = name.trim().isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_plan_modal_button"),
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
          ) {
            Text(text = saveButtonText, style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}

@Composable
private fun DraftExerciseCard(
  item: DraftPlanExercise,
  onUpdate: (DraftPlanExercise) -> Unit,
  onRemove: () -> Unit,
) {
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
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
          Text(
            text = item.name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = muscleGroupRu(item.muscleGroup),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(30.dp)) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Убрать упражнение",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CompactStepper(
          label = "Подх.",
          value = item.targetSets,
          onDecrement = { onUpdate(item.copy(targetSets = (item.targetSets - 1).coerceAtLeast(1))) },
          onIncrement = { onUpdate(item.copy(targetSets = (item.targetSets + 1).coerceAtMost(20))) },
          modifier = Modifier.weight(1f),
        )
        CompactStepper(
          label = "Повт.",
          value = item.targetReps,
          onDecrement = { onUpdate(item.copy(targetReps = (item.targetReps - 1).coerceAtLeast(1))) },
          onIncrement = { onUpdate(item.copy(targetReps = (item.targetReps + 1).coerceAtMost(200))) },
          modifier = Modifier.weight(1f),
        )
        CompactStepper(
          label = "Вес, кг",
          value = item.targetWeightKg,
          onDecrement = { onUpdate(item.copy(targetWeightKg = (item.targetWeightKg - 5).coerceAtLeast(0))) },
          onIncrement = { onUpdate(item.copy(targetWeightKg = (item.targetWeightKg + 5).coerceAtMost(500))) },
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun CompactStepper(
  label: String,
  value: Int,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().height(36.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onDecrement, modifier = Modifier.size(28.dp)) {
          Icon(
            imageVector = Icons.Filled.Remove,
            contentDescription = "Уменьшить",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
          )
        }
        Text(
          text = value.toString(),
          style = MonoTextStyles.small,
          color = MaterialTheme.colorScheme.onSurface,
        )
        IconButton(onClick = onIncrement, modifier = Modifier.size(28.dp)) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Увеличить",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanEditorFields(
  name: String,
  onNameChange: (String) -> Unit,
  selectedDays: List<String>,
  onToggleDay: (String) -> Unit,
  label: String,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OutlinedTextField(
      value = name,
      onValueChange = onNameChange,
      label = { Text(label) },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().testTag("new_plan_name_input"),
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "Дни тренировок",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        WEEK_DAYS.forEach { day ->
          val active = selectedDays.contains(day)
          Box(
            modifier =
              Modifier
                .clip(CircleShape)
                .background(
                  if (active) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.surfaceContainerLow,
                )
                .border(
                  1.dp,
                  if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                  CircleShape,
                )
                .clickable(role = Role.Checkbox) { onToggleDay(day) }
                .padding(horizontal = 11.dp, vertical = 6.dp),
          ) {
            Text(
              text = day,
              style = MaterialTheme.typography.labelSmall,
              color =
                if (active) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}

private fun formatPlansCount(count: Int): String =
  when {
    count % 10 == 1 && count % 100 != 11 -> "$count план"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "$count плана"
    else -> "$count планов"
  }

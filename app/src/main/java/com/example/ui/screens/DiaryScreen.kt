package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.zIndex
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.api.PlanItemInputDto
import com.example.domain.model.WorkoutCalendarSession
import com.example.domain.model.WorkoutCalendarState
import com.example.domain.model.WorkoutExercise
import com.example.domain.model.WorkoutPlan
import com.example.domain.model.WorkoutSessionDetail
import com.example.domain.model.formatWeightKg
import com.example.ui.components.AccentBadge
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.DirectionalTabContent
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.LiveStatusDot
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.SuccessBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymFormActions
import com.example.ui.components.UGymFormField
import com.example.ui.components.UGymFormSection
import com.example.ui.components.UGymFormSheetHeader
import com.example.ui.components.UGymPopupDialog
import com.example.ui.components.UGymPrimaryButton
import com.example.ui.components.XThinProgressBar
import com.example.ui.components.XThreadRow
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState
import java.util.Calendar
import kotlin.math.roundToInt

private val WEEK_DAYS = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

private const val WEIGHT_STEP_GRAMS = 2500
private const val MAX_WEIGHT_GRAMS = 500_000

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
  val targetWeightGrams: Int = 0,
  val imageRes: Int? = null,
  val imageUrl: String? = null,
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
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
  onUpsertDiarySet: (exerciseId: String, setNumber: Int, weightGrams: Int, reps: Int) -> Unit = { _, _, _, _ -> },
  onRemoveDiarySet: (exerciseId: String, setNumber: Int) -> Unit = { _, _ -> },
  onToggleExerciseDone: (exerciseId: String) -> Unit = {},
  onAddExtraSet: (exerciseId: String) -> Unit = {},
  onRemoveExtraSet: (exerciseId: String) -> Unit = {},
  onAdjustSets: (exerciseId: String, delta: Int) -> Unit = { _, _ -> },
  onAdjustReps: (exerciseId: String, delta: Int) -> Unit = { _, _ -> },
  onSaveTodayWorkout: (notes: String?) -> Unit,
  onLoadCalendar: (month: String?, fromDate: String?, toDate: String?) -> Unit = { _, _, _ -> },
  onOpenSessionDetail: (WorkoutCalendarSession) -> Unit = {},
  onDismissSessionDetail: () -> Unit = {},
  onLoadLastResults: () -> Unit = {},
) {
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var expandedOtherPlanId by rememberSaveable { mutableStateOf<String?>(null) }
  var showCreateDialog by remember { mutableStateOf(false) }
  var showCustomExerciseDialog by remember { mutableStateOf(false) }
  var editingPlan by remember { mutableStateOf<WorkoutPlan?>(null) }
  var deletingPlan by remember { mutableStateOf<WorkoutPlan?>(null) }
  var handledCreateSignal by rememberSaveable { mutableIntStateOf(openCreatePlanSignal) }

  val activePlan = state.activeWorkoutPlan

  LaunchedEffect(activePlan?.id) {
    if (activePlan != null) {
      onLoadLastResults()
    }
  }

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
      strings = strings,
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
            targetWeightGrams = ex.defaultWeightGrams.coerceAtLeast(0),
            imageRes = ex.imageRes,
            imageUrl = ex.imageUrl,
          )
        }
      }
    PlanEditorModal(
      title = strings.editPlanTitle,
      initialName = targetPlan.planHeader,
      initialDays = targetPlan.scheduleDays.ifEmpty { listOf("Пн", "Ср", "Пт") },
      initialExercises = initialDrafts,
      availableExercises = state.availableExercises,
      strings = strings,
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
      title = strings.deletePlanConfirmTitle,
      description = "«${targetPlan.planHeader}»",
      category = FeedbackCategory.ERROR,
      confirmText = strings.deletePlanAction,
      cancelText = strings.cancelButton,
      iconOverride = Icons.Outlined.DeleteOutline,
      onConfirm = {
        targetPlan.backendPlanId?.let(onDeletePlan)
        deletingPlan = null
      },
      onDismiss = { deletingPlan = null },
    )
  }

  if (state.isLoadingSessionDetail || state.selectedSessionDetail != null) {
    SessionDetailBottomSheet(
      isLoading = state.isLoadingSessionDetail,
      detail = state.selectedSessionDetail,
      strings = strings,
      onDismiss = onDismissSessionDetail,
    )
  }

  if (showCustomExerciseDialog) {
    QuickCustomExerciseDialog(
      strings = strings,
      onDismiss = { showCustomExerciseDialog = false },
      onCreate = { name, group ->
        onCreateCustomExercise(name, group) { }
        showCustomExerciseDialog = false
      },
    )
  }

  val otherPlans =
    if (activePlan != null) {
      state.workoutPlans.filter { it.id != activePlan.id }
    } else {
      state.workoutPlans
    }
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
      // 1. Weekly Activity Strip Card ("Эта неделя · Месяц" + 7 days + Streak)
      item {
        WeeklyActivityCard(
          calendar = state.workoutCalendar,
          plannedDays = activePlan?.scheduleDays ?: listOf("Пн", "Ср", "Пт"),
          strings = strings,
        )
      }

      // 2. 3-Tab Segmented Bar: Сегодня | Программы | История
      item {
        SegmentedTabBar(
          tabs = listOf(strings.diaryTabToday, strings.diaryTabPrograms, strings.diaryTabHistory),
          selectedIndex = selectedTab,
          onSelect = { selectedTab = it },
          useBorderedTrack = true,
        )
      }

      // 3. Tab Content with ribbon slide animation
      item {
        DirectionalTabContent(selectedIndex = selectedTab, label = "diary_tab_switch") { tab ->
          when (tab) {
            0 ->
              TodayWorkoutTabContent(
                activePlan = activePlan,
                lastResults = state.exerciseLastResults,
                strings = strings,
                onSwitchPlan = { selectedTab = 1 },
                onCreatePlan = { showCreateDialog = true },
                onStartLiveWorkout = onStartLiveWorkout,
                onToggleExerciseDone = onToggleExerciseDone,
                onUpsertSet = onUpsertDiarySet,
                onRemoveSet = onRemoveDiarySet,
                onAddExtraSet = onAddExtraSet,
                onRemoveExtraSet = onRemoveExtraSet,
                onSaveTodayWorkout = onSaveTodayWorkout,
                onOpenExerciseCatalog = onOpenExerciseCatalog,
                onOpenCustomExercise = { showCustomExerciseDialog = true },
              )
            1 ->
              ProgramsTabContent(
                activePlan = activePlan,
                otherPlans = otherPlans,
                expandedOtherPlanId = expandedOtherPlanId,
                strings = strings,
                onToggleExpandOther = { id ->
                  expandedOtherPlanId = if (expandedOtherPlanId == id) null else id
                },
                onCreateNewPlan = { showCreateDialog = true },
                onEditPlan = { editingPlan = it },
                onActivatePlan = { plan ->
                  expandedOtherPlanId = null
                  onActivatePlan(plan)
                  selectedTab = 0
                },
                onDeactivatePlan = onDeactivatePlan,
                onDeletePlan = { deletingPlan = it },
              )
            else ->
              WorkoutCalendarSection(
                calendar = state.workoutCalendar,
                strings = strings,
                onLoadCalendar = onLoadCalendar,
                onOpenSessionDetail = onOpenSessionDetail,
              )
          }
        }
      }
    }
  }
}

@Composable
private fun WeeklyActivityCard(
  calendar: WorkoutCalendarState,
  plannedDays: List<String>,
  strings: UGymStrings,
) {
  val ext = UGymThemeDefaults.extendedColors
  val todayCal = remember { Calendar.getInstance() }
  val monthName = RU_MONTHS[todayCal.get(Calendar.MONTH)]
  val todayYmd = remember {
    formatYmd(
      todayCal.get(Calendar.YEAR),
      todayCal.get(Calendar.MONTH),
      todayCal.get(Calendar.DAY_OF_MONTH),
    )
  }

  val trainedDates = remember(calendar.days) { calendar.days.map { it.date }.toSet() }
  val weekDaysData =
    remember(trainedDates, plannedDays) {
      val cal = Calendar.getInstance()
      val dow = cal.get(Calendar.DAY_OF_WEEK)
      val diffToMonday = if (dow == Calendar.SUNDAY) -6 else Calendar.MONDAY - dow
      cal.add(Calendar.DAY_OF_MONTH, diffToMonday)
      WEEK_DAYS.map { shortName ->
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH)
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val ymd = formatYmd(y, m, d)
        cal.add(Calendar.DAY_OF_MONTH, 1)
        Triple(shortName, d, ymd)
      }
    }

  val completedThisWeek = weekDaysData.count { trainedDates.contains(it.third) }
  val targetThisWeek = plannedDays.size.coerceAtLeast(1)
  val streakWeeks = (calendar.completedDaysCount / targetThisWeek).coerceAtLeast(if (completedThisWeek > 0) 1 else 0)

  UGymCard(modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "${strings.diaryThisWeek} · $monthName",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "$completedThisWeek из $targetThisWeek тренировок",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        if (streakWeeks > 0) {
          Surface(
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(1.dp, ext.accentSoftBorder),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.LocalFireDepartment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "$streakWeeks нед. подряд",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        weekDaysData.forEach { (shortName, dayNum, ymd) ->
          val isToday = ymd == todayYmd
          val isDone = trainedDates.contains(ymd)
          val isPlanned = plannedDays.contains(shortName)
          val borderColor =
            when {
              isToday -> MaterialTheme.colorScheme.primary
              isDone -> ext.successBorder
              else -> Color.Transparent
            }
          val dotColor =
            when {
              isDone -> ext.success
              isToday -> MaterialTheme.colorScheme.primary
              isPlanned && ymd > todayYmd -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
              else -> Color.Transparent
            }

          Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
          ) {
            Column(
              modifier = Modifier.padding(vertical = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = shortName,
                style = MaterialTheme.typography.labelSmall,
                color =
                  when {
                    isToday -> MaterialTheme.colorScheme.primary
                    isDone -> ext.success
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                  },
              )
              Text(
                text = dayNum.toString(),
                style = MonoTextStyles.small,
                color =
                  when {
                    isDone -> ext.success
                    isToday -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                  },
              )
              Box(
                modifier =
                  Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(dotColor),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TodayWorkoutTabContent(
  activePlan: WorkoutPlan?,
  lastResults: Map<Int, String>,
  strings: UGymStrings,
  onSwitchPlan: () -> Unit,
  onCreatePlan: () -> Unit,
  onStartLiveWorkout: () -> Unit,
  onToggleExerciseDone: (exerciseId: String) -> Unit,
  onUpsertSet: (exerciseId: String, setNumber: Int, weightGrams: Int, reps: Int) -> Unit,
  onRemoveSet: (exerciseId: String, setNumber: Int) -> Unit,
  onAddExtraSet: (exerciseId: String) -> Unit,
  onRemoveExtraSet: (exerciseId: String) -> Unit,
  onSaveTodayWorkout: (notes: String?) -> Unit,
  onOpenExerciseCatalog: () -> Unit,
  onOpenCustomExercise: () -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  val todayShort =
    remember {
      val dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
      val idx = if (dow == Calendar.SUNDAY) 6 else dow - 2
      WEEK_DAYS.getOrElse(idx) { "Пн" }
    }

  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    if (activePlan == null) {
      UGymCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = strings.createPlanTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = strings.exerciseCatalogCardSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          UGymPrimaryButton(
            text = strings.newPlanButton,
            leadingIcon = Icons.Filled.Add,
            onClick = onCreatePlan,
            height = 48.dp,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    } else {
      val muscleSummary =
        remember(activePlan.exercises) {
          activePlan.exercises
            .map { catalogMuscleLabel(it.muscleGroup) }
            .distinct()
            .joinToString(" · ")
        }
      val estMinutes = (activePlan.totalTargetSets * 4).coerceAtLeast(15)
      val doneExercisesCount =
        activePlan.exercises.count { ex -> ex.targetSets > 0 && ex.completedSets.size >= ex.targetSets }
      val totalLogged = activePlan.totalLoggedSetsToday

      var expandedExerciseId by remember(activePlan.id) { mutableStateOf<String?>(null) }
      var editingKey by remember(activePlan.id) { mutableStateOf<Pair<String, Int>?>(null) }
      var workoutNote by rememberSaveable(activePlan.id) { mutableStateOf("") }

      // Hero Active Plan Card
      UGymCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1f),
            ) {
              LiveStatusDot(color = MaterialTheme.colorScheme.primary)
              AccentBadge(text = "${strings.diaryTabToday} · $todayShort")
              if (activePlan.scheduleDays.isNotEmpty()) {
                Text(
                  text = activePlan.scheduleDaysLabel,
                  style = MonoTextStyles.small,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Box(
              modifier =
                Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.surfaceContainerLow)
                  .clickable(onClick = onSwitchPlan),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.SwapHoriz,
                contentDescription = strings.diaryTabPrograms,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = activePlan.planHeader,
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (muscleSummary.isNotBlank()) {
              Text(
                text = muscleSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          // 3 Compact Stat Boxes
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            TodayMetricBox(
              label = strings.diaryStatExercises,
              value = activePlan.exercises.size.toString(),
              modifier = Modifier.weight(1f),
            )
            TodayMetricBox(
              label = strings.diaryStatSets,
              value = activePlan.totalTargetSets.toString(),
              modifier = Modifier.weight(1f),
            )
            TodayMetricBox(
              label = strings.diaryStatTime,
              value = "~$estMinutes ${strings.diaryMinShort}",
              modifier = Modifier.weight(1f),
            )
          }

          // Precision completion progress bar
          val completionFraction =
            if (activePlan.exercises.isNotEmpty()) {
              doneExercisesCount.toFloat() / activePlan.exercises.size.toFloat()
            } else {
              0f
            }
          XThinProgressBar(
            progress = completionFraction,
            fillColor = if (completionFraction >= 1f) ext.success else MaterialTheme.colorScheme.primary,
          )

          // Primary CTA Button (X Monochrome Pill)
          UGymPrimaryButton(
            text = strings.startWorkoutBtn,
            leadingIcon = Icons.Filled.PlayArrow,
            onClick = onStartLiveWorkout,
            height = 48.dp,
            modifier = Modifier.fillMaxWidth().testTag("start_live_workout_button"),
          )
        }
      }

      // Section: "Состав тренировки" + "1 / 3 готово"
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.diaryWorkoutsComposition,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        SuccessBadge(text = "$doneExercisesCount / ${activePlan.exercises.size} ${strings.diaryDoneWord}")
      }

      // Signature #2: X Threads exercise list with haptic 1-tap check node + tap-to-expand sets
      val haptic = LocalHapticFeedback.current
      Column {
        activePlan.exercises.forEachIndexed { idx, exercise ->
          val isExpanded = expandedExerciseId == exercise.id
          val isDoneAll = exercise.targetSets > 0 && exercise.completedSets.size >= exercise.targetSets
          val lastResultLabel = exercise.backendExerciseId?.let { lastResults[it] }

          XThreadRow(
            isFirst = idx == 0,
            isLast = idx == activePlan.exercises.lastIndex,
            nodeColor = if (isDoneAll) ext.success else MaterialTheme.colorScheme.outlineVariant,
            nodeContent = {
              Box(
                modifier =
                  Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (isDoneAll) ext.successContainer else MaterialTheme.colorScheme.surface)
                    .border(
                      width = 1.5.dp,
                      color = if (isDoneAll) ext.success else MaterialTheme.colorScheme.outline,
                      shape = CircleShape,
                    )
                    .clickable {
                      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                      onToggleExerciseDone(exercise.id)
                    },
                contentAlignment = Alignment.Center,
              ) {
                if (isDoneAll) {
                  Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = ext.success,
                    modifier = Modifier.size(16.dp),
                  )
                } else {
                  Text(
                    text = "${idx + 1}",
                    style = MonoTextStyles.small,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            },
          ) {
            UGymCard(
              modifier = Modifier.fillMaxWidth(),
              borderColor = if (isDoneAll) ext.successBorder else null,
              onClick = {
                expandedExerciseId = if (isExpanded) null else exercise.id
                if (!isExpanded) {
                  val nextSet = (exercise.completedSets.size + 1).coerceAtMost(exercise.targetSets.coerceAtLeast(1))
                  editingKey = exercise.id to nextSet
                } else if (editingKey?.first == exercise.id) {
                  editingKey = null
                }
              },
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  AsyncOrLocalImage(
                    localRes = exercise.imageRes,
                    remoteUrl = exercise.imageUrl,
                    contentDescription = exercise.name,
                    modifier =
                      Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(10.dp)),
                  )

                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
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
                    Text(
                      text = exercise.name,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    if (!lastResultLabel.isNullOrBlank()) {
                      Text(
                        text = "${strings.lastTimePrefix} $lastResultLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                      )
                    }
                  }
                }

                AnimatedVisibility(visible = isExpanded) {
                  DiaryExerciseSetChipsBlock(
                    exercise = exercise,
                    expanded = true,
                    showHeader = false,
                    lastResultLabel = null,
                    strings = strings,
                    editingSetNumber = if (editingKey?.first == exercise.id) editingKey?.second else null,
                    onToggleExpand = {},
                    onSelectSetChip = { setNum ->
                      editingKey =
                        if (editingKey == exercise.id to setNum) null else (exercise.id to setNum)
                    },
                    onAddSet = { onAddExtraSet(exercise.id) },
                    onRemoveSetCount = { onRemoveExtraSet(exercise.id) },
                    onConfirmSet = { setNum, weightGrams, reps ->
                      onUpsertSet(exercise.id, setNum, weightGrams, reps)
                      val next = setNum + 1
                      editingKey = if (next <= exercise.targetSets) (exercise.id to next) else null
                    },
                    onResetSet = { setNum -> onRemoveSet(exercise.id, setNum) },
                  )
                }
              }
            }
          }
        }
      }

      // Save bar appears cleanly whenever sets are marked today
      AnimatedVisibility(visible = totalLogged > 0) {
        UGymCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            UGymFormField(
              value = workoutNote,
              onValueChange = { workoutNote = it },
              placeholder = strings.workoutNoteHint,
            )
            OutlinedButton(
              onClick = {
                val noteToSend = workoutNote.trim().takeIf { it.isNotEmpty() }
                onSaveTodayWorkout(noteToSend)
                workoutNote = ""
              },
              modifier = Modifier.fillMaxWidth().height(46.dp).testTag("save_diary_workout_button"),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, ext.successBorder),
              colors =
                ButtonDefaults.outlinedButtonColors(
                  containerColor = Color.Transparent,
                  contentColor = ext.success,
                ),
            ) {
              Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = ext.success,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "${strings.saveMarksBtn} ($totalLogged)",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(start = 8.dp),
              )
            }
          }
        }
      }
    }

    // Bottom 2-Column Bento Quick Action Cards: Справочник | Своё упражнение
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      UGymCard(
        modifier = Modifier.weight(1f).testTag("open_exercise_catalog_card"),
        onClick = onOpenExerciseCatalog,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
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
              imageVector = Icons.AutoMirrored.Outlined.MenuBook,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = strings.diaryCatalogShortTitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
            Text(
              text = strings.diaryCatalogShortSub,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      UGymCard(
        modifier = Modifier.weight(1f).testTag("quick_custom_exercise_card"),
        onClick = onOpenCustomExercise,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.AddAPhoto,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = strings.diaryCustomShortTitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = strings.diaryCustomShortSub,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TodayMetricBox(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
      Text(
        text = value,
        style = MonoTextStyles.medium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun ProgramsTabContent(
  activePlan: WorkoutPlan?,
  otherPlans: List<WorkoutPlan>,
  expandedOtherPlanId: String?,
  strings: UGymStrings,
  onToggleExpandOther: (String) -> Unit,
  onCreateNewPlan: () -> Unit,
  onEditPlan: (WorkoutPlan) -> Unit,
  onActivatePlan: (WorkoutPlan) -> Unit,
  onDeactivatePlan: (WorkoutPlan) -> Unit,
  onDeletePlan: (WorkoutPlan) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    Button(
      onClick = onCreateNewPlan,
      shape = RoundedCornerShape(14.dp),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("new_plan_button"),
    ) {
      Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
      Text(
        text = strings.createPlanTitle,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(start = 6.dp),
      )
    }

    if (activePlan != null) {
      UGymCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AccentBadge(text = strings.activePlanBadge)
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(onClick = { onEditPlan(activePlan) }, modifier = Modifier.size(34.dp)) {
                Icon(
                  imageVector = Icons.Outlined.Edit,
                  contentDescription = strings.editPlanTitle,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
              if (activePlan.backendPlanId != null) {
                IconButton(onClick = { onDeletePlan(activePlan) }, modifier = Modifier.size(34.dp)) {
                  Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = strings.deletePlanAction,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
          Text(
            text = activePlan.planHeader,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              listOfNotNull(
                activePlan.scheduleDaysLabel.takeIf { it.isNotBlank() },
                "${activePlan.exercises.size} ${strings.exercisesShort}",
                "${activePlan.totalTargetSets} ${strings.setsShort}",
              ).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          TextButton(
            onClick = { onDeactivatePlan(activePlan) },
            contentPadding = PaddingValues(0.dp),
          ) {
            Text(
              text = strings.deactivatePlanAction,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    if (otherPlans.isNotEmpty()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (activePlan != null) strings.otherPlansTitle else strings.diaryTabPrograms,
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
        OtherPlanCard(
          plan = other,
          expanded = expandedOtherPlanId == other.id,
          strings = strings,
          onToggleExpand = { onToggleExpandOther(other.id) },
          onActivate = { onActivatePlan(other) },
          onEdit = { onEditPlan(other) },
          onDelete = { onDeletePlan(other) },
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun QuickCustomExerciseDialog(
  strings: UGymStrings,
  onDismiss: () -> Unit,
  onCreate: (name: String, muscleGroup: String) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var muscle by remember { mutableStateOf("chest") }
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .imePadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      UGymFormSheetHeader(
        title = strings.diaryCustomShortTitle,
        subtitle = "Добавьте своё упражнение в личный справочник",
      )
      UGymFormField(
        value = name,
        onValueChange = { name = it },
        label = "Название упражнения",
        placeholder = "Например: Тяга гантели в наклоне",
      )
      UGymFormSection(title = "Группа мышц") {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          MUSCLE_GROUPS.forEach { (code, ruLabel) ->
            MuscleFilterChip(
              label = ruLabel,
              selected = muscle == code,
              onClick = { muscle = code },
            )
          }
        }
      }
      UGymFormActions(
        cancelText = strings.cancelButton,
        confirmText = strings.saveButton,
        confirmEnabled = name.trim().isNotEmpty(),
        onCancel = onDismiss,
        onConfirm = { onCreate(name.trim(), muscle) },
      )
    }
  }
}

@Composable
private fun ActiveWorkoutPlanCard(
  plan: WorkoutPlan,
  lastResults: Map<Int, String>,
  strings: UGymStrings,
  onEdit: () -> Unit,
  onDeactivate: () -> Unit,
  onDelete: () -> Unit,
  onStartLiveWorkout: () -> Unit,
  onUpsertSet: (exerciseId: String, setNumber: Int, weightGrams: Int, reps: Int) -> Unit,
  onRemoveSet: (exerciseId: String, setNumber: Int) -> Unit,
  onAddExtraSet: (exerciseId: String) -> Unit,
  onRemoveExtraSet: (exerciseId: String) -> Unit,
  onSaveTodayWorkout: (notes: String?) -> Unit,
) {
  val totalTarget = plan.totalTargetSets.coerceAtLeast(1)
  val totalLogged = plan.totalLoggedSetsToday
  val progress = (totalLogged.toFloat() / totalTarget.toFloat()).coerceIn(0f, 1f)
  val ext = UGymThemeDefaults.extendedColors

  val firstEx = plan.exercises.firstOrNull()
  // Accordion: keep 1st exercise expanded by default (or all if <= 2 exercises) to avoid a long wall
  var expandedExerciseIds by remember(plan.id) {
    mutableStateOf(
      if (plan.exercises.size <= 2) {
        plan.exercises.map { it.id }.toSet()
      } else {
        setOfNotNull(firstEx?.id)
      },
    )
  }
  var editingKey by remember(plan.id) {
    mutableStateOf(
      if (firstEx != null) {
        firstEx.id to (firstEx.completedSets.size + 1).coerceAtMost(firstEx.targetSets.coerceAtLeast(1))
      } else {
        null
      },
    )
  }
  var showMenu by remember { mutableStateOf(false) }
  var workoutNote by rememberSaveable(plan.id) { mutableStateOf("") }

  UGymCard(modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header: Active Plan badge + Schedule days + Edit & Overflow Menu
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
          AccentBadge(text = strings.activePlanBadge)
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

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
            Icon(
              imageVector = Icons.Outlined.Edit,
              contentDescription = strings.editPlanTitle,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
          Box {
            IconButton(onClick = { showMenu = true }, modifier = Modifier.size(32.dp)) {
              Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
            DropdownMenu(
              expanded = showMenu,
              onDismissRequest = { showMenu = false },
            ) {
              DropdownMenuItem(
                text = { Text(strings.editPlanTitle) },
                onClick = {
                  showMenu = false
                  onEdit()
                },
              )
              DropdownMenuItem(
                text = { Text(strings.deactivatePlanAction) },
                onClick = {
                  showMenu = false
                  onDeactivate()
                },
              )
              if (plan.backendPlanId != null) {
                DropdownMenuItem(
                  text = {
                    Text(
                      text = strings.deletePlanAction,
                      color = MaterialTheme.colorScheme.error,
                    )
                  },
                  onClick = {
                    showMenu = false
                    onDelete()
                  },
                )
              }
            }
          }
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
            text = strings.todayProgressLabel,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "$totalLogged / ${plan.totalTargetSets} ${strings.setsShort}",
            style = MonoTextStyles.small,
            color = if (totalLogged >= plan.totalTargetSets && totalLogged > 0) ext.success else MaterialTheme.colorScheme.primary,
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
                .background(
                  if (totalLogged >= plan.totalTargetSets && totalLogged > 0) ext.success
                  else MaterialTheme.colorScheme.primary,
                ),
          )
        }
      }

      // Primary Coral CTA: Start Live Workout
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

      // Collapsible Exercise Blocks
      if (plan.exercises.isEmpty()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = strings.planExercisesHeader,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          TextButton(onClick = onEdit) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(
              text = strings.addExerciseHeader,
              style = MaterialTheme.typography.labelLarge,
              modifier = Modifier.padding(start = 6.dp),
            )
          }
        }
      } else {
        plan.exercises.forEachIndexed { idx, exercise ->
          if (idx > 0) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          }
          val isExpanded = expandedExerciseIds.contains(exercise.id)
          val lastResultLabel = exercise.backendExerciseId?.let { lastResults[it] }
          DiaryExerciseSetChipsBlock(
            exercise = exercise,
            expanded = isExpanded,
            lastResultLabel = lastResultLabel,
            strings = strings,
            editingSetNumber = if (editingKey?.first == exercise.id) editingKey?.second else null,
            onToggleExpand = {
              expandedExerciseIds =
                if (isExpanded) {
                  if (editingKey?.first == exercise.id) editingKey = null
                  expandedExerciseIds - exercise.id
                } else {
                  expandedExerciseIds + exercise.id
                }
            },
            onSelectSetChip = { setNum ->
              if (!isExpanded) expandedExerciseIds = expandedExerciseIds + exercise.id
              editingKey =
                if (editingKey == exercise.id to setNum) null else (exercise.id to setNum)
            },
            onAddSet = { onAddExtraSet(exercise.id) },
            onRemoveSetCount = { onRemoveExtraSet(exercise.id) },
            onConfirmSet = { setNum, weightGrams, reps ->
              onUpsertSet(exercise.id, setNum, weightGrams, reps)
              val next = setNum + 1
              editingKey = if (next <= exercise.targetSets) (exercise.id to next) else null
            },
            onResetSet = { setNum ->
              onRemoveSet(exercise.id, setNum)
            },
          )
        }
      }

      // Optional Note + Clear Unsaved Save Section
      AnimatedVisibility(visible = totalLogged > 0) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier =
                Modifier
                  .size(7.dp)
                  .clip(CircleShape)
                  .background(ext.warning),
            )
            Text(
              text = "${strings.unsavedMarksHint} · $totalLogged ${strings.setsShort}",
              style = MaterialTheme.typography.labelSmall,
              color = ext.warning,
            )
          }
          OutlinedTextField(
            value = workoutNote,
            onValueChange = { workoutNote = it },
            placeholder = {
              Text(
                text = strings.workoutNoteHint,
                style = MaterialTheme.typography.bodySmall,
              )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      val hasMarks = totalLogged > 0
      OutlinedButton(
        onClick = {
          val noteToSend = workoutNote.trim().takeIf { it.isNotEmpty() }
          onSaveTodayWorkout(noteToSend)
          workoutNote = ""
        },
        enabled = hasMarks,
        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("save_diary_workout_button"),
        shape = RoundedCornerShape(12.dp),
        border =
          BorderStroke(
            width = 1.dp,
            color = if (hasMarks) ext.successBorder else MaterialTheme.colorScheme.outlineVariant,
          ),
        colors =
          ButtonDefaults.outlinedButtonColors(
            containerColor = if (hasMarks) ext.successContainer else MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = if (hasMarks) ext.success else MaterialTheme.colorScheme.onSurfaceVariant,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f),
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
          ),
      ) {
        Icon(
          imageVector = Icons.Outlined.CheckCircle,
          contentDescription = null,
          tint = if (hasMarks) ext.success else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = if (hasMarks) "${strings.saveMarksBtn} ($totalLogged)" else strings.saveMarksBtn,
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
  expanded: Boolean,
  showHeader: Boolean = true,
  lastResultLabel: String?,
  strings: UGymStrings,
  editingSetNumber: Int?,
  onToggleExpand: () -> Unit,
  onSelectSetChip: (Int) -> Unit,
  onAddSet: () -> Unit,
  onRemoveSetCount: () -> Unit,
  onConfirmSet: (setNumber: Int, weightGrams: Int, reps: Int) -> Unit,
  onResetSet: (setNumber: Int) -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  val setsCount = exercise.targetSets.coerceAtLeast(exercise.completedSets.size).coerceAtLeast(1)
  val completedMap = remember(exercise.completedSets) { exercise.completedSets.associateBy { it.number } }
  val isDoneAll = exercise.completedSets.size >= exercise.targetSets && exercise.targetSets > 0

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    if (showHeader) {
    // Clickable Exercise Header (tap to expand/collapse)
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .clickable(onClick = onToggleExpand)
          .padding(vertical = 2.dp),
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
            .border(
              1.dp,
              if (isDoneAll) ext.successBorder else MaterialTheme.colorScheme.outlineVariant,
              RoundedCornerShape(10.dp),
            ),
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
        if (!lastResultLabel.isNullOrBlank()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.History,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(12.dp),
            )
            Text(
              text = "${strings.lastTimePrefix} $lastResultLabel",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = Color.Transparent,
          border =
            BorderStroke(
              1.dp,
              if (isDoneAll) ext.successBorder else MaterialTheme.colorScheme.outlineVariant,
            ),
        ) {
          Text(
            text = "${exercise.completedSets.size}/${exercise.targetSets}",
            style = MonoTextStyles.small,
            color = if (isDoneAll) ext.success else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
          )
        }

        Icon(
          imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
          contentDescription = if (expanded) strings.hideButton else strings.openButton,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
      }
    }
    }

    AnimatedVisibility(visible = expanded) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Set count controls (- / +) + Set Chips Grid (4 per row)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier =
                Modifier
                  .size(26.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.surfaceContainerLow)
                  .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                  .clickable(enabled = exercise.targetSets > 1, onClick = onRemoveSetCount),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.Remove,
                contentDescription = null,
                tint =
                  if (exercise.targetSets > 1) MaterialTheme.colorScheme.onSurfaceVariant
                  else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.size(14.dp),
              )
            }
            Text(
              text = "${exercise.targetSets} ${strings.setsShort}",
              style = MonoTextStyles.small,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Box(
              modifier =
                Modifier
                  .size(26.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.surfaceContainerLow)
                  .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                  .clickable(onClick = onAddSet),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = strings.addSetBtn,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
              )
            }
          }
        }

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
              val displayWeightGrams = doneSet?.weightGrams ?: exercise.defaultWeightGrams
              val displayR = doneSet?.reps ?: exercise.defaultReps
              val chipValueText =
                if (displayWeightGrams > 0) {
                  "${formatWeightKg(displayWeightGrams)}×$displayR"
                } else {
                  "×$displayR"
                }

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
                    text = chipValueText,
                    style = MonoTextStyles.small,
                    color = if (doneSet != null) ext.success else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                  )
                }
              }
            }
            repeat(4 - rowNums.size) {
              Box(modifier = Modifier.weight(1f))
            }
          }
        }

        // Inline Quick-Edit Set Box with ±2.5 kg stepper, direct keyboard input & reset button
        AnimatedVisibility(visible = editingSetNumber != null) {
          val setNum = editingSetNumber ?: return@AnimatedVisibility
          val existing = completedMap[setNum]
          var draftWeightGrams by remember(exercise.id, setNum) {
            mutableIntStateOf((existing?.weightGrams ?: exercise.defaultWeightGrams).coerceAtLeast(0))
          }
          var draftReps by remember(exercise.id, setNum) {
            mutableIntStateOf((existing?.reps ?: exercise.defaultReps).coerceAtLeast(1))
          }

          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                  1.dp,
                  MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                  RoundedCornerShape(12.dp),
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${strings.setEditPrefix} #$setNum",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                if (existing != null) {
                  Surface(
                    modifier =
                      Modifier
                        .clip(CircleShape)
                        .clickable { onResetSet(setNum) },
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  ) {
                    Text(
                      text = strings.resetSetBtn,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                  }
                }
                Surface(
                  modifier =
                    Modifier
                      .clip(CircleShape)
                      .clickable { onConfirmSet(setNum, draftWeightGrams, draftReps) },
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
                      text = strings.markSetBtn,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onPrimary,
                    )
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              EditableWeightStepper(
                weightGrams = draftWeightGrams,
                unitLabel = strings.kgUnit,
                onWeightGramsChange = { draftWeightGrams = it.coerceIn(0, MAX_WEIGHT_GRAMS) },
                modifier = Modifier.weight(1f),
              )
              EditableIntStepper(
                value = draftReps,
                unitLabel = strings.repsShort,
                min = 1,
                max = 200,
                onValueChange = { draftReps = it },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EditableWeightStepper(
  weightGrams: Int,
  unitLabel: String,
  onWeightGramsChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  var text by remember(weightGrams) { mutableStateOf(formatWeightKg(weightGrams)) }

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
      IconButton(
        onClick = {
          focusManager.clearFocus()
          onWeightGramsChange((weightGrams - WEIGHT_STEP_GRAMS).coerceAtLeast(0))
        },
        modifier = Modifier.size(32.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Remove,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.size(15.dp),
        )
      }

      Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        BasicTextField(
          value = text,
          onValueChange = { raw ->
            val cleaned = raw.replace(',', '.').filter { it.isDigit() || it == '.' }
            if (cleaned.count { it == '.' } <= 1 && cleaned.length <= 6) {
              text = cleaned
              val parsed = cleaned.toDoubleOrNull()
              if (parsed != null) {
                onWeightGramsChange((parsed * 1000.0).roundToInt().coerceIn(0, MAX_WEIGHT_GRAMS))
              } else if (cleaned.isEmpty()) {
                onWeightGramsChange(0)
              }
            }
          },
          singleLine = true,
          textStyle =
            MonoTextStyles.small.copy(
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.End,
            ),
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Decimal,
              imeAction = ImeAction.Done,
            ),
          keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
          modifier = Modifier.widthIn(min = 24.dp, max = 52.dp),
        )
        Text(
          text = " $unitLabel",
          style = MonoTextStyles.small,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      IconButton(
        onClick = {
          focusManager.clearFocus()
          onWeightGramsChange((weightGrams + WEIGHT_STEP_GRAMS).coerceAtMost(MAX_WEIGHT_GRAMS))
        },
        modifier = Modifier.size(32.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Add,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(15.dp),
        )
      }
    }
  }
}

@Composable
private fun EditableIntStepper(
  value: Int,
  unitLabel: String,
  min: Int,
  max: Int,
  onValueChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  var text by remember(value) { mutableStateOf(value.toString()) }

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
      IconButton(
        onClick = {
          focusManager.clearFocus()
          onValueChange((value - 1).coerceAtLeast(min))
        },
        modifier = Modifier.size(32.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Remove,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.size(15.dp),
        )
      }

      Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        BasicTextField(
          value = text,
          onValueChange = { raw ->
            val cleaned = raw.filter { it.isDigit() }
            if (cleaned.length <= 3) {
              text = cleaned
              cleaned.toIntOrNull()?.let { parsed ->
                onValueChange(parsed.coerceIn(min, max))
              }
            }
          },
          singleLine = true,
          textStyle =
            MonoTextStyles.small.copy(
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.End,
            ),
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Number,
              imeAction = ImeAction.Done,
            ),
          keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
          modifier = Modifier.widthIn(min = 20.dp, max = 38.dp),
        )
        if (unitLabel.isNotBlank()) {
          Text(
            text = " $unitLabel",
            style = MonoTextStyles.small,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      IconButton(
        onClick = {
          focusManager.clearFocus()
          onValueChange((value + 1).coerceAtMost(max))
        },
        modifier = Modifier.size(32.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Add,
          contentDescription = null,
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
  strings: UGymStrings,
  onToggleExpand: () -> Unit,
  onActivate: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val subtitleParts = buildList {
    if (plan.scheduleDays.isNotEmpty()) add(plan.scheduleDaysLabel)
    add("${plan.exercises.size} ${strings.exercisesShort}")
    add("${plan.totalTargetSets} ${strings.setsShort}")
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
              contentDescription = strings.editPlanTitle,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = strings.deletePlanAction,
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
              text = strings.planExercisesHeader,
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
              text = strings.makeActivePlanBtn,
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
  strings: UGymStrings,
  onLoadCalendar: (month: String?, fromDate: String?, toDate: String?) -> Unit,
  onOpenSessionDetail: (WorkoutCalendarSession) -> Unit,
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
      applyButtonText = strings.calendarApplyBtn,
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
              text = strings.calendarPeriodLabel,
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
          contentDescription = null,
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
          text = strings.calendarWorkoutsTitle,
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
            text = strings.calendarEmptyPeriod,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(20.dp),
          )
        }
      } else {
        filteredSessions.forEach { s ->
          UGymCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onOpenSessionDetail(s) },
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                  text = s.title,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${formatDmyFromYmd(s.date)} · ${s.setsCount} ${strings.setsShort}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                if (s.volumeKg > 0) {
                  Text(
                    text = "${s.volumeKg} ${strings.kgUnit}",
                    style = MonoTextStyles.small,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
                Icon(
                  imageVector = Icons.Filled.ChevronRight,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionDetailBottomSheet(
  isLoading: Boolean,
  detail: WorkoutSessionDetail?,
  strings: UGymStrings,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (isLoading && detail == null) {
        Box(
          modifier = Modifier.fillMaxWidth().height(140.dp),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
      } else if (detail != null) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = detail.title.ifBlank { strings.sessionDetailTitle },
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = detail.dateLabel,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "· ${detail.totalSets} ${strings.setsShort}",
              style = MonoTextStyles.small,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (detail.totalVolumeKg > 0) {
              Text(
                text = "· ${detail.totalVolumeKg} ${strings.kgUnit}",
                style = MonoTextStyles.small,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }

        if (!detail.notes.isNullOrBlank()) {
          UGymCard(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = detail.notes,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(12.dp),
            )
          }
        }

        if (detail.exercises.isEmpty()) {
          UGymCard(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = strings.sessionNoDetails,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(14.dp),
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().height((detail.exercises.size * 116).coerceAtMost(380).dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(detail.exercises, key = { it.exerciseId }) { group ->
              UGymCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = group.exerciseName,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.weight(1f).padding(end = 8.dp),
                    )
                    AccentBadge(text = catalogMuscleLabel(group.muscleGroup))
                  }
                  group.sets.forEach { set ->
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = "#${set.number}",
                        style = MonoTextStyles.small,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                      Text(
                        text =
                          if (set.weightGrams > 0) {
                            "${set.formattedWeight} ${strings.kgUnit} × ${set.reps} ${strings.repsShort}"
                          } else {
                            "${set.reps} ${strings.repsShort}"
                          },
                        style = MonoTextStyles.small,
                        color = MaterialTheme.colorScheme.onSurface,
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
}

@Composable
private fun DateRangeCalendarModal(
  initialStart: String,
  initialEnd: String,
  todayYmd: String,
  trainedDates: Set<String>,
  applyButtonText: String,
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
            Text(text = applyButtonText, style = MaterialTheme.typography.labelLarge)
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
  strings: UGymStrings,
  onCreateCustomExercise: (name: String, muscleGroup: String, onCreated: (WorkoutExercise) -> Unit) -> Unit,
  onDismiss: () -> Unit,
  onSave: (name: String, scheduleDays: List<String>, items: List<PlanItemInputDto>) -> Unit,
) {
  var name by remember { mutableStateOf(initialName) }
  var selectedDays by remember { mutableStateOf(initialDays) }
  var draftExercises by remember { mutableStateOf(initialExercises) }
  var searchQuery by remember { mutableStateOf("") }
  var selectedMuscleFilter by remember { mutableStateOf<String?>(null) }
  var showCustomExerciseForm by remember { mutableStateOf(false) }
  var customName by remember { mutableStateOf("") }
  var customMuscleGroup by remember { mutableStateOf("chest") }

  val listState = rememberLazyListState()
  val haptic = LocalHapticFeedback.current
  val density = LocalDensity.current
  var draggingExerciseId by remember { mutableStateOf<Int?>(null) }
  var dragOffsetY by remember { mutableFloatStateOf(0f) }
  val itemHeights = remember { mutableStateMapOf<Int, Int>() }
  val latestDrafts by rememberUpdatedState(draftExercises)

  val addedIds = remember(draftExercises) { draftExercises.map { it.exerciseId }.toSet() }
  val filteredCatalog =
    remember(availableExercises, searchQuery, selectedMuscleFilter) {
      val q = searchQuery.trim().lowercase()
      availableExercises.filter { ex ->
        val matchesMuscle = selectedMuscleFilter == null || ex.muscleGroup == selectedMuscleFilter
        val matchesQuery =
          q.isEmpty() ||
            ex.name.lowercase().contains(q) ||
            muscleGroupRu(ex.muscleGroup).lowercase().contains(q)
        matchesMuscle && matchesQuery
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
              contentDescription = strings.closeButton,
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
          state = listState,
          userScrollEnabled = draggingExerciseId == null,
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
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
              label = strings.planNameLabel,
              daysLabel = strings.trainingDaysLabel,
            )
          }

          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = strings.planExercisesHeader,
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
                  text = strings.searchExerciseHint,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                )
              }
            }
          } else {
            item(key = "draft_exercises_group") {
              val spacingDp = 12.dp
              val spacingPx = with(density) { spacingDp.toPx() }
              Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacingDp),
              ) {
                draftExercises.forEach { item ->
                  androidx.compose.runtime.key(item.exerciseId) {
                    val isDragging = draggingExerciseId == item.exerciseId
                    val itemModifier =
                      Modifier
                        .onSizeChanged { sz -> itemHeights[item.exerciseId] = sz.height }
                        .zIndex(if (isDragging) 1f else 0f)
                        .graphicsLayer {
                          if (isDragging) {
                            translationY = dragOffsetY
                            scaleX = 1.02f
                            scaleY = 1.02f
                            shadowElevation = 14f
                          }
                        }
                        .pointerInput(item.exerciseId) {
                          detectDragGesturesAfterLongPress(
                            onDragStart = {
                              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                              draggingExerciseId = item.exerciseId
                              dragOffsetY = 0f
                            },
                            onDrag = { change, dragAmount ->
                              change.consume()
                              val currentList = latestDrafts
                              val fromIdx = currentList.indexOfFirst { it.exerciseId == item.exerciseId }
                              if (fromIdx == -1) return@detectDragGesturesAfterLongPress

                              val heights = currentList.map { (itemHeights[it.exerciseId] ?: 160).toFloat() }
                              val tops = FloatArray(currentList.size)
                              var acc = 0f
                              for (i in currentList.indices) {
                                tops[i] = acc
                                acc += heights[i] + spacingPx
                              }
                              val totalBottom = (acc - spacingPx).coerceAtLeast(0f)
                              val minOffset = -tops[fromIdx]
                              val maxOffset = totalBottom - (tops[fromIdx] + heights[fromIdx])
                              dragOffsetY = (dragOffsetY + dragAmount.y).coerceIn(minOffset, maxOffset)

                              val draggedCenter = tops[fromIdx] + heights[fromIdx] / 2f + dragOffsetY
                              when {
                                fromIdx > 0 && draggedCenter < tops[fromIdx - 1] + heights[fromIdx - 1] * 0.55f -> {
                                  val prevHeight = heights[fromIdx - 1]
                                  val mutable = currentList.toMutableList()
                                  val moved = mutable.removeAt(fromIdx)
                                  mutable.add(fromIdx - 1, moved)
                                  draftExercises = mutable
                                  dragOffsetY = (dragOffsetY + prevHeight + spacingPx).coerceIn(-tops[fromIdx - 1], maxOffset)
                                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                fromIdx < currentList.lastIndex && draggedCenter > tops[fromIdx + 1] + heights[fromIdx + 1] * 0.45f -> {
                                  val nextHeight = heights[fromIdx + 1]
                                  val mutable = currentList.toMutableList()
                                  val moved = mutable.removeAt(fromIdx)
                                  mutable.add(fromIdx + 1, moved)
                                  draftExercises = mutable
                                  dragOffsetY = (dragOffsetY - nextHeight - spacingPx).coerceIn(minOffset, maxOffset)
                                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                              }
                            },
                            onDragEnd = {
                              draggingExerciseId = null
                              dragOffsetY = 0f
                            },
                            onDragCancel = {
                              draggingExerciseId = null
                              dragOffsetY = 0f
                            },
                          )
                        }

                    DraftExerciseCard(
                      item = item,
                      strings = strings,
                      isDragging = isDragging,
                      modifier = itemModifier,
                      onUpdate = { updated ->
                        draftExercises = draftExercises.map { if (it.exerciseId == item.exerciseId) updated else it }
                      },
                      onRemove = {
                        draftExercises = draftExercises.filterNot { it.exerciseId == item.exerciseId }
                      },
                    )
                  }
                }
              }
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
                  text = strings.addExerciseHeader,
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
                    text = if (showCustomExerciseForm) strings.hideButton else strings.createCustomExerciseBtn,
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
                    UGymFormField(
                      value = customName,
                      onValueChange = { customName = it },
                      label = "Название упражнения",
                      placeholder = "Например: Разводка гантелей",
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
                                    imageRes = created.imageRes,
                                    imageUrl = created.imageUrl,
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
                      Text(text = strings.confirmAddToPlanBtn, style = MaterialTheme.typography.labelLarge)
                    }
                  }
                }
              }

              OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                  Text(
                    text = strings.searchExerciseHint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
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
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
              )

              // Muscle Group Filter Chips
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                MuscleFilterChip(
                  label = strings.allMusclesChip,
                  selected = selectedMuscleFilter == null,
                  onClick = { selectedMuscleFilter = null },
                )
                MUSCLE_GROUPS.forEach { (code, ruLabel) ->
                  MuscleFilterChip(
                    label = ruLabel,
                    selected = selectedMuscleFilter == code,
                    onClick = {
                      selectedMuscleFilter = if (selectedMuscleFilter == code) null else code
                    },
                  )
                }
              }
            }
          }

          if (filteredCatalog.isEmpty()) {
            item {
              Text(
                text = strings.noGymsFound,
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
              val repsPart = ex.repsLabel ?: ex.defaultReps.toString()
              val metaLine =
                listOfNotNull(
                  ex.equipment?.takeIf { it.isNotBlank() },
                  "${ex.targetSets}×$repsPart",
                ).joinToString(" · ")
              UGymCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor =
                  if (isAdded) MaterialTheme.colorScheme.primary.copy(alpha = 0.50f)
                  else MaterialTheme.colorScheme.outlineVariant,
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
                            targetSets = ex.targetSets.coerceIn(1, 20),
                            targetReps = ex.defaultReps.coerceIn(1, 200),
                            targetWeightGrams = ex.defaultWeightGrams.coerceAtLeast(0),
                            imageRes = ex.imageRes,
                            imageUrl = ex.imageUrl,
                          )
                      }
                  }
                },
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  AsyncOrLocalImage(
                    localRes = ex.imageRes,
                    remoteUrl = ex.imageUrl,
                    contentDescription = ex.name,
                    modifier =
                      Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                  )
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                  ) {
                    Text(
                      text = ex.name,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      AccentBadge(text = catalogMuscleLabel(ex.muscleGroup))
                      if (metaLine.isNotBlank()) {
                        Text(
                          text = metaLine,
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }
                  }
                  Box(
                    modifier =
                      Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                          if (isAdded) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.surfaceContainerLow,
                        )
                        .border(
                          1.dp,
                          if (isAdded) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.outlineVariant,
                          CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = if (isAdded) Icons.Filled.Check else Icons.Filled.Add,
                      contentDescription = null,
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
                    targetWeightGrams = d.targetWeightGrams.coerceAtLeast(0),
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
            Text(text = strings.saveButton, style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}

@Composable
private fun MuscleFilterChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val bgColor by
    animateColorAsState(
      targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
      animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
      label = "muscle_chip_bg",
    )
  val borderColor by
    animateColorAsState(
      targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
      animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
      label = "muscle_chip_border",
    )
  val textColor by
    animateColorAsState(
      targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
      animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
      label = "muscle_chip_text",
    )

  Surface(
    modifier = Modifier.clip(CircleShape).clickable(onClick = onClick),
    shape = CircleShape,
    color = bgColor,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = textColor,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    )
  }
}

@Composable
private fun DraftExerciseCard(
  item: DraftPlanExercise,
  strings: UGymStrings,
  isDragging: Boolean,
  modifier: Modifier = Modifier,
  onUpdate: (DraftPlanExercise) -> Unit,
  onRemove: () -> Unit,
) {
  val borderColor by
    animateColorAsState(
      targetValue = if (isDragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
      animationSpec = tween(durationMillis = 160),
      label = "draft_card_border",
    )

  UGymCard(
    modifier = modifier.fillMaxWidth(),
    borderColor = borderColor,
  ) {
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
          modifier = Modifier.weight(1f).padding(end = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.DragIndicator,
            contentDescription = null,
            tint = if (isDragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
          if (item.imageRes != null || !item.imageUrl.isNullOrBlank()) {
            AsyncOrLocalImage(
              localRes = item.imageRes,
              remoteUrl = item.imageUrl,
              contentDescription = item.name,
              modifier =
                Modifier
                  .size(42.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = strings.setsShort,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          EditableIntStepper(
            value = item.targetSets,
            unitLabel = "",
            min = 1,
            max = 20,
            onValueChange = { onUpdate(item.copy(targetSets = it)) },
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = strings.repsShort,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          EditableIntStepper(
            value = item.targetReps,
            unitLabel = "",
            min = 1,
            max = 200,
            onValueChange = { onUpdate(item.copy(targetReps = it)) },
          )
        }
        Column(modifier = Modifier.weight(1.25f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = strings.weightKgLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          EditableWeightStepper(
            weightGrams = item.targetWeightGrams,
            unitLabel = "",
            onWeightGramsChange = { onUpdate(item.copy(targetWeightGrams = it)) },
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
  daysLabel: String,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    UGymFormField(
      value = name,
      onValueChange = onNameChange,
      label = label,
      placeholder = "Например: Силовая база",
      fieldModifier = Modifier.testTag("new_plan_name_input"),
    )
    UGymFormSection(title = daysLabel) {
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
                .clickable(role = Role.Checkbox) { onToggleDay(day) }
                .padding(horizontal = 12.dp, vertical = 7.dp),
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

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.WorkoutExercise
import com.example.ui.components.AccentBadge
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.HeaderActionPill
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymCircleIconButton
import com.example.ui.components.UGymFormActions
import com.example.ui.components.UGymFormField
import com.example.ui.components.UGymFormSection
import com.example.ui.components.UGymFormSheetHeader
import com.example.ui.components.UGymPopupDialog
import com.example.ui.components.UGymPrimaryButton
import com.example.ui.components.UGymSecondaryButton
import com.example.ui.i18n.UGymStrings
import com.example.ui.i18n.formatExercisesCount
import com.example.ui.i18n.muscleGroupLabel
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState

private val CATALOG_MUSCLE_CODES =
  listOf("all", "chest", "back", "legs", "shoulders", "arms", "core", "cardio", "full_body")

internal fun catalogMuscleLabel(code: String): String =
  muscleGroupLabel(code, com.example.ui.i18n.AppLanguage.RU)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ExerciseCatalogScreen(
  state: UGymUiState,
  strings: UGymStrings,
  openCustomInitially: Boolean = false,
  onBack: () -> Unit,
  onCreateCustomExercise: (name: String, muscleGroup: String, equipment: String, onCreated: (WorkoutExercise) -> Unit) -> Unit,
  onAddSelectedToPlan: (List<WorkoutExercise>) -> Unit,
) {
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val activePlanIds =
    remember(state.activeWorkoutPlan) {
      state.activeWorkoutPlan?.exercises?.map { it.id }?.toSet().orEmpty()
    }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedGroup by rememberSaveable { mutableStateOf("all") }
  var selectedIds by rememberSaveable(
    stateSaver = listSaver(save = { it.toList() }, restore = { it.toSet() }),
  ) {
    mutableStateOf(emptySet<String>())
  }
  var showCustomDialog by rememberSaveable { mutableStateOf(openCustomInitially) }
  var showDiscardConfirm by remember { mutableStateOf(false) }

  var customName by rememberSaveable { mutableStateOf("") }
  var customMuscle by rememberSaveable { mutableStateOf("chest") }
  var customEquipment by rememberSaveable { mutableStateOf("") }
  var isCreatingCustom by remember { mutableStateOf(false) }

  LaunchedEffect(openCustomInitially) {
    if (openCustomInitially) showCustomDialog = true
  }

  fun requestBack() {
    if (selectedIds.isNotEmpty()) showDiscardConfirm = true else onBack()
  }

  BackHandler(enabled = selectedIds.isNotEmpty()) {
    showDiscardConfirm = true
  }

  if (showDiscardConfirm) {
    UGymPopupDialog(
      title = strings.discardChangesTitle,
      description = strings.discardChangesDesc,
      category = FeedbackCategory.WARNING,
      confirmText = strings.leaveBtn,
      cancelText = strings.stayBtn,
      onConfirm = {
        showDiscardConfirm = false
        onBack()
      },
      onDismiss = { showDiscardConfirm = false },
    )
  }

  if (showCustomDialog) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { if (!isCreatingCustom) showCustomDialog = false },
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
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        UGymFormSheetHeader(
          title = strings.createCustomExerciseTitle,
          subtitle = strings.quickAddSubtitle,
        )

        UGymFormField(
          value = customName,
          onValueChange = { customName = it },
          label = strings.customExerciseNameLabel,
          placeholder = strings.customExerciseNameHint,
          leadingIcon = Icons.Outlined.FitnessCenter,
          imeAction = ImeAction.Next,
          keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
          fieldModifier = Modifier.testTag("custom_exercise_name_input"),
        )
        UGymFormField(
          value = customEquipment,
          onValueChange = { customEquipment = it },
          label = strings.customExerciseEquipmentLabel,
          placeholder = strings.customExerciseEquipmentHint,
          imeAction = ImeAction.Done,
          keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        )

        UGymFormSection(title = strings.customExerciseMuscleLabel) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CATALOG_MUSCLE_CODES.drop(1).forEach { code ->
              val active = customMuscle == code
              Box(
                modifier =
                  Modifier
                    .heightIn(min = 40.dp)
                    .clip(CircleShape)
                    .background(
                      if (active) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.surfaceContainerLow,
                    )
                    .semantics { selected = active }
                    .clickable(role = Role.RadioButton) { customMuscle = code }
                    .padding(horizontal = 13.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = muscleGroupLabel(code, state.language),
                  style = MaterialTheme.typography.labelSmall,
                  color =
                    if (active) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        UGymFormActions(
          cancelText = strings.cancelButton,
          confirmText = strings.saveButton,
          confirmEnabled = customName.trim().isNotEmpty(),
          isConfirmLoading = isCreatingCustom,
          onCancel = { showCustomDialog = false },
          onConfirm = {
            val clean = customName.trim()
            if (clean.isNotEmpty()) {
              isCreatingCustom = true
              onCreateCustomExercise(clean, customMuscle, customEquipment.trim().ifEmpty { strings.customBadge }) { created ->
                isCreatingCustom = false
                selectedIds = selectedIds + created.id
                customName = ""
                customEquipment = ""
                showCustomDialog = false
              }
            }
          },
        )
      }
    }
  }

  val filteredExercises =
    remember(state.availableExercises, searchQuery, selectedGroup, state.language) {
      val q = searchQuery.trim().lowercase()
      state.availableExercises.filter { ex ->
        val matchesGroup =
          selectedGroup == "all" || ex.muscleGroup.equals(selectedGroup, ignoreCase = true)
        val matchesQuery =
          q.isEmpty() ||
            ex.name.lowercase().contains(q) ||
            muscleGroupLabel(ex.muscleGroup, state.language).lowercase().contains(q) ||
            (ex.equipment?.lowercase()?.contains(q) == true)
        matchesGroup && matchesQuery
      }
    }

  val selectedExercises =
    remember(state.availableExercises, selectedIds) {
      state.availableExercises.filter { it.id in selectedIds }
    }

  Column(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).imePadding(),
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
                contentDescription = strings.backContentDescription,
                onClick = { requestBack() },
                modifier = Modifier.testTag("catalog_back_button"),
              )
              Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                  text = strings.exerciseCatalogTitle,
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = strings.exerciseCatalogSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            HeaderActionPill(
              text = strings.customExerciseBtn,
              icon = Icons.Filled.Add,
              onClick = { showCustomDialog = true },
              accentOutlined = true,
              modifier = Modifier.testTag("catalog_custom_exercise_button"),
            )
          }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      }
    }

    // Main Scrollable Catalog Content
    Box(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item(key = "search_bar") {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
              Text(
                text = strings.searchExerciseHint,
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
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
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
                  keyboardController?.hide()
                  focusManager.clearFocus()
                },
              ),
            shape = RoundedCornerShape(16.dp),
            textStyle = MaterialTheme.typography.bodyMedium,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier = Modifier.fillMaxWidth().testTag("catalog_search_input"),
          )
        }

        item(key = "filter_chips") {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CATALOG_MUSCLE_CODES.forEach { code ->
              val active = selectedGroup == code
              Box(
                modifier =
                  Modifier
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .semantics { selected = active }
                    .clickable(role = Role.Tab) { selectedGroup = code },
                contentAlignment = Alignment.Center,
              ) {
                Surface(
                  shape = CircleShape,
                  color =
                    if (active) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceContainerLowest,
                  border =
                    if (active) null
                    else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Text(
                    text = muscleGroupLabel(code, state.language),
                    style = MaterialTheme.typography.labelSmall,
                    color =
                      if (active) MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                  )
                }
              }
            }
          }
        }

        item(key = "status_row") {
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${strings.foundCountPrefix} ${filteredExercises.size}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = strings.tapToSelectHint,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        if (filteredExercises.isEmpty()) {
          item(key = "empty_catalog") {
            UGymCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Search,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(32.dp),
                )
                Text(
                  text = strings.noExercisesFound,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.Center,
                )
                if (searchQuery.isNotBlank()) {
                  UGymPrimaryButton(
                    text = "${strings.createWithQueryPrefix} «${searchQuery.trim()}»",
                    leadingIcon = Icons.Filled.Add,
                    onClick = {
                      customName = searchQuery.trim()
                      showCustomDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
                TextButton(
                  onClick = {
                    searchQuery = ""
                    selectedGroup = "all"
                  },
                  modifier = Modifier.heightIn(min = 48.dp),
                ) {
                  Text(text = strings.clearFilters, color = MaterialTheme.colorScheme.primary)
                }
              }
            }
          }
        } else {
          items(filteredExercises, key = { it.id }) { exercise ->
            val isSelected = exercise.id in selectedIds
            val alreadyInPlan = exercise.id in activePlanIds
            ExerciseCatalogCard(
              exercise = exercise,
              selected = isSelected,
              alreadyInPlan = alreadyInPlan,
              language = state.language,
              strings = strings,
              onToggle = {
                if (!alreadyInPlan) {
                  selectedIds =
                    if (isSelected) selectedIds - exercise.id else selectedIds + exercise.id
                }
              },
            )
          }
        }
      }
    }

    // Fixed Bottom Selection Bar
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
                text = strings.selectedForPlanLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = formatExercisesCount(selectedExercises.size, state.language),
                style = MonoTextStyles.medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            UGymPrimaryButton(
              text = strings.confirmAddToPlanBtn,
              enabled = selectedExercises.isNotEmpty(),
              onClick = {
                onAddSelectedToPlan(selectedExercises)
                onBack()
              },
              modifier = Modifier.testTag("catalog_confirm_add_button"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ExerciseCatalogCard(
  exercise: WorkoutExercise,
  selected: Boolean,
  alreadyInPlan: Boolean,
  language: com.example.ui.i18n.AppLanguage,
  strings: UGymStrings,
  onToggle: () -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  val borderColor =
    when {
      selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
      alreadyInPlan -> ext.successBorder
      else -> MaterialTheme.colorScheme.outlineVariant
    }
  val repsPart = exercise.repsLabel ?: exercise.defaultReps.toString()
  val metaLine =
    listOfNotNull(
      exercise.equipment?.takeIf { it.isNotBlank() },
      "${exercise.targetSets}×$repsPart",
    ).joinToString(" · ")

  UGymCard(
    modifier =
      Modifier
        .fillMaxWidth()
        .testTag("catalog_ex_${exercise.id}")
        .toggleable(
          value = selected,
          enabled = !alreadyInPlan,
          role = Role.Checkbox,
          onValueChange = { onToggle() },
        ),
    borderColor = borderColor,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(13.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AsyncOrLocalImage(
        localRes = exercise.imageRes,
        remoteUrl = exercise.imageUrl,
        contentDescription = "",
        modifier =
          Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
      )

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = exercise.name,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          AccentBadge(text = muscleGroupLabel(exercise.muscleGroup, language))
          if (metaLine.isNotBlank()) {
            Text(
              text = metaLine,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color =
          when {
            alreadyInPlan -> ext.successContainer
            selected -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.surfaceContainerLow
          },
        border =
          BorderStroke(
            1.dp,
            when {
              alreadyInPlan -> ext.successBorder
              selected -> MaterialTheme.colorScheme.primary
              else -> MaterialTheme.colorScheme.outlineVariant
            },
          ),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = if (selected || alreadyInPlan) Icons.Filled.Check else Icons.Filled.Add,
            contentDescription = null,
            tint =
              when {
                alreadyInPlan -> ext.onSuccessContainer
                selected -> MaterialTheme.colorScheme.onPrimary
                else -> MaterialTheme.colorScheme.onSurface
              },
            modifier = Modifier.size(15.dp),
          )
          Text(
            text =
              when {
                alreadyInPlan -> strings.alreadyInPlanBadge
                selected -> strings.selectedBtn
                else -> strings.addToPlanBtn
              },
            style = MaterialTheme.typography.labelSmall,
            color =
              when {
                alreadyInPlan -> ext.onSuccessContainer
                selected -> MaterialTheme.colorScheme.onPrimary
                else -> MaterialTheme.colorScheme.onSurface
              },
          )
        }
      }
    }
  }
}

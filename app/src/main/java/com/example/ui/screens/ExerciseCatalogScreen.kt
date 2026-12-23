package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.ui.i18n.UGymStrings
import com.example.ui.theme.MonoTextStyles
import com.example.ui.theme.UGymThemeDefaults
import com.example.ui.viewmodel.UGymUiState

private val CATALOG_FILTER_CHIPS: List<Pair<String, String>> =
  listOf(
    "all" to "Все",
    "chest" to "Грудь",
    "back" to "Спина",
    "legs" to "Ноги",
    "shoulders" to "Плечи",
    "arms" to "Руки",
    "core" to "Пресс",
  )

internal fun catalogMuscleLabel(code: String): String =
  when (code.lowercase()) {
    "chest" -> "Грудь"
    "back" -> "Спина"
    "legs" -> "Ноги"
    "shoulders" -> "Плечи"
    "arms" -> "Руки"
    "core", "abs" -> "Пресс"
    "cardio" -> "Кардио"
    "full_body" -> "Всё тело"
    else -> code
  }

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ExerciseCatalogScreen(
  state: UGymUiState,
  strings: UGymStrings,
  onBack: () -> Unit,
  onCreateCustomExercise: (name: String, muscleGroup: String, equipment: String) -> Unit,
  onAddSelectedToPlan: (List<WorkoutExercise>) -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  val activePlanIds =
    remember(state.activeWorkoutPlan, state.workoutPlan) {
      (state.activeWorkoutPlan ?: state.workoutPlan).exercises.map { it.id }.toSet()
    }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedGroup by rememberSaveable { mutableStateOf("all") }
  var selectedIds by remember {
    mutableStateOf(
      activePlanIds.take(2).toSet().ifEmpty { setOf("ex_bench", "ex_pulldown") },
    )
  }
  var showCustomDialog by remember { mutableStateOf(false) }
  var customName by remember { mutableStateOf("") }
  var customMuscle by remember { mutableStateOf("chest") }
  var customEquipment by remember { mutableStateOf("Штанга") }

  if (showCustomDialog) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showCustomDialog = false },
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
          title = "Своё упражнение",
          subtitle = "Добавьте упражнение в справочник — его сразу можно выбрать в план",
        )

        UGymFormSection(title = "Основные параметры") {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            UGymFormField(
              value = customName,
              onValueChange = { customName = it },
              label = "Название упражнения",
              placeholder = "Например: Жим гантелей под углом",
              leadingIcon = Icons.Outlined.FitnessCenter,
              fieldModifier = Modifier.testTag("custom_exercise_name_input"),
            )
            UGymFormField(
              value = customEquipment,
              onValueChange = { customEquipment = it },
              label = "Оборудование",
              placeholder = "Штанга, гантели, тренажёр...",
            )
          }
        }

        UGymFormSection(title = "Группа мышц") {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CATALOG_FILTER_CHIPS.drop(1).forEach { (code, label) ->
              val active = customMuscle == code
              Box(
                modifier =
                  Modifier
                    .clip(CircleShape)
                    .background(
                      if (active) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.surfaceContainerLow,
                    )
                    .clickable { customMuscle = code }
                    .padding(horizontal = 13.dp, vertical = 7.dp),
              ) {
                Text(
                  text = label,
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
          onCancel = { showCustomDialog = false },
          onConfirm = {
            val clean = customName.trim()
            if (clean.isNotEmpty()) {
              onCreateCustomExercise(clean, customMuscle, customEquipment.trim().ifEmpty { "Своё" })
              customName = ""
              showCustomDialog = false
            }
          },
        )
      }
    }
  }

  val filteredExercises =
    remember(state.availableExercises, searchQuery, selectedGroup) {
      val q = searchQuery.trim().lowercase()
      state.availableExercises.filter { ex ->
        val matchesGroup =
          selectedGroup == "all" || ex.muscleGroup.equals(selectedGroup, ignoreCase = true)
        val matchesQuery =
          q.isEmpty() ||
            ex.name.lowercase().contains(q) ||
            catalogMuscleLabel(ex.muscleGroup).lowercase().contains(q) ||
            (ex.equipment?.lowercase()?.contains(q) == true)
        matchesGroup && matchesQuery
      }
    }

  val selectedExercises =
    remember(state.availableExercises, selectedIds) {
      state.availableExercises.filter { it.id in selectedIds }
    }

  Column(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
  ) {
    // Task Flow Header (Figma 23:2333)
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
                contentDescription = "Назад в дневник",
                onClick = onBack,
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
        // Search Input
        item {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
              Text(
                text = strings.searchExerciseHint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                    contentDescription = "Очистить",
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            },
            singleLine = true,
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

        // Muscle Group Filter Tabs
        item {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CATALOG_FILTER_CHIPS.forEach { (code, label) ->
              val active = selectedGroup == code
              Surface(
                modifier =
                  Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Tab) { selectedGroup = code },
                shape = CircleShape,
                color =
                  if (active) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.surfaceContainerLowest
                  },
                border =
                  if (active) {
                    null
                  } else {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                  },
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelSmall,
                  color =
                    if (active) {
                      MaterialTheme.colorScheme.onPrimary
                    } else {
                      MaterialTheme.colorScheme.onSurfaceVariant
                    },
                  modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                )
              }
            }
          }
        }

        // Found Count & Selection Hint
        item {
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Найдено: ${filteredExercises.size}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "Нажмите, чтобы выбрать",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // Exercise Cards (Figma 23:2333)
        items(filteredExercises, key = { it.id }) { exercise ->
          val isSelected = exercise.id in selectedIds
          ExerciseCatalogCard(
            exercise = exercise,
            selected = isSelected,
            strings = strings,
            onToggle = {
              selectedIds =
                if (isSelected) selectedIds - exercise.id else selectedIds + exercise.id
            },
          )
        }
      }
    }

    // Fixed Bottom Selection Bar (Figma 23:2333)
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
                text = strings.selectedForPlanLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = formatExercisesCount(selectedExercises.size),
                style = MonoTextStyles.medium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            Button(
              onClick = {
                onAddSelectedToPlan(selectedExercises)
                onBack()
              },
              enabled = selectedExercises.isNotEmpty(),
              shape = RoundedCornerShape(12.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
              contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
              modifier = Modifier.height(44.dp).testTag("catalog_confirm_add_button"),
            ) {
              Text(
                text = strings.confirmAddToPlanBtn,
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
private fun ExerciseCatalogCard(
  exercise: WorkoutExercise,
  selected: Boolean,
  strings: UGymStrings,
  onToggle: () -> Unit,
) {
  val ext = UGymThemeDefaults.extendedColors
  val borderColor =
    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.50f)
    else MaterialTheme.colorScheme.outlineVariant
  val repsPart = exercise.repsLabel ?: exercise.defaultReps.toString()
  val metaLine =
    listOfNotNull(
      exercise.equipment?.takeIf { it.isNotBlank() },
      "${exercise.targetSets}×$repsPart",
    ).joinToString(" · ")

  UGymCard(
    modifier = Modifier.fillMaxWidth().testTag("catalog_ex_${exercise.id}"),
    borderColor = borderColor,
    onClick = onToggle,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(13.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AsyncOrLocalImage(
        localRes = exercise.imageRes,
        remoteUrl = exercise.imageUrl,
        contentDescription = exercise.name,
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
          AccentBadge(text = catalogMuscleLabel(exercise.muscleGroup))
          Text(
            text = metaLine,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Surface(
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onToggle),
        shape = RoundedCornerShape(12.dp),
        color =
          if (selected) ext.successContainer
          else MaterialTheme.colorScheme.surfaceContainerLow,
        border =
          BorderStroke(
            1.dp,
            if (selected) ext.successBorder else MaterialTheme.colorScheme.outlineVariant,
          ),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = if (selected) Icons.Filled.Check else Icons.Filled.Add,
            contentDescription = null,
            tint =
              if (selected) ext.success
              else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = if (selected) strings.selectedBtn else strings.addToPlanBtn,
            style = MaterialTheme.typography.labelSmall,
            color =
              if (selected) ext.success
              else MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

private fun formatExercisesCount(count: Int): String =
  when {
    count % 10 == 1 && count % 100 != 11 -> "$count упражнение"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "$count упражнения"
    else -> "$count упражнений"
  }


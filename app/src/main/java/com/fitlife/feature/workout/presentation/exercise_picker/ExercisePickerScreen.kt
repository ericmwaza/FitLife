package com.fitlife.feature.workout.presentation.exercise_picker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow

data class ExercisePickerItem(
    val id: Long,
    val name: String,
    val muscleGroup: String,
    val equipment: String
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExercisePickerScreen(
    onExerciseSelected: (Long) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedMuscleGroup by remember { mutableStateOf<String?>(null) }

    val muscleGroups = listOf("CHEST", "BACK", "LEGS", "SHOULDERS", "ARMS", "CORE", "CARDIO")

    val exercises = remember {
        listOf(
            ExercisePickerItem(1, "Bench Press", "CHEST", "BARBELL"),
            ExercisePickerItem(2, "Incline Dumbbell Press", "CHEST", "DUMBBELL"),
            ExercisePickerItem(3, "Push-ups", "CHEST", "BODYWEIGHT"),
            ExercisePickerItem(6, "Deadlift", "BACK", "BARBELL"),
            ExercisePickerItem(7, "Pull-ups", "BACK", "BODYWEIGHT"),
            ExercisePickerItem(8, "Barbell Rows", "BACK", "BARBELL"),
            ExercisePickerItem(11, "Squats", "LEGS", "BARBELL"),
            ExercisePickerItem(12, "Leg Press", "LEGS", "MACHINE"),
            ExercisePickerItem(18, "Overhead Press", "SHOULDERS", "BARBELL"),
            ExercisePickerItem(23, "Barbell Curl", "ARMS", "BARBELL"),
            ExercisePickerItem(29, "Plank", "CORE", "BODYWEIGHT"),
            ExercisePickerItem(34, "Treadmill Running", "CARDIO", "MACHINE")
        )
    }

    val filteredExercises = exercises.filter { exercise ->
        val matchesSearch = searchQuery.isBlank() ||
                exercise.name.contains(searchQuery, ignoreCase = true)
        val matchesMuscle = selectedMuscleGroup == null ||
                exercise.muscleGroup == selectedMuscleGroup
        matchesSearch && matchesMuscle
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Exercise") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Search exercises...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            // Muscle group filters
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                muscleGroups.forEach { group ->
                    FilterChip(
                        selected = selectedMuscleGroup == group,
                        onClick = {
                            selectedMuscleGroup = if (selectedMuscleGroup == group) null else group
                        },
                        label = { Text(group.lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredExercises) { exercise ->
                    ExercisePickerCard(
                        exercise = exercise,
                        onClick = { onExerciseSelected(exercise.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExercisePickerCard(
    exercise: ExercisePickerItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${exercise.muscleGroup} • ${exercise.equipment}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

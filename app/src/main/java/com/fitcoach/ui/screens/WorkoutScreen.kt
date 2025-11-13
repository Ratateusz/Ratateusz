package com.fitcoach.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fitcoach.data.ExerciseCategory
import com.fitcoach.viewmodel.WorkoutViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel,
    onNavigateToFeedback: () -> Unit
) {
    val currentSession by viewModel.currentSession.collectAsState()
    val currentSets by viewModel.currentSets.collectAsState()
    val unreadFeedback by viewModel.unreadFeedback.collectAsState()

    var showStartDialog by remember { mutableStateOf(false) }
    var showAddSetDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FitCoach AI") },
                actions = {
                    if (unreadFeedback.isNotEmpty()) {
                        Badge(
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Text("${unreadFeedback.size}")
                        }
                    }
                    IconButton(onClick = onNavigateToFeedback) {
                        Icon(Icons.Default.Notifications, "AI Feedback")
                    }
                }
            )
        },
        floatingActionButton = {
            if (currentSession == null) {
                ExtendedFloatingActionButton(
                    onClick = { showStartDialog = true },
                    icon = { Icon(Icons.Default.Add, "Rozpocznij trening") },
                    text = { Text("Nowy trening") }
                )
            } else {
                ExtendedFloatingActionButton(
                    onClick = { showAddSetDialog = true },
                    icon = { Icon(Icons.Default.Add, "Dodaj serię") },
                    text = { Text("Dodaj serię") }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (currentSession == null) {
                EmptyWorkoutView()
            } else {
                ActiveWorkoutView(
                    session = currentSession!!,
                    sets = currentSets,
                    onFinishWorkout = {
                        viewModel.finishWorkout()
                    },
                    onRemoveSet = { index ->
                        viewModel.removeSet(index)
                    }
                )
            }
        }
    }

    if (showStartDialog) {
        StartWorkoutDialog(
            onDismiss = { showStartDialog = false },
            onConfirm = { workoutName ->
                viewModel.startNewWorkout(workoutName)
                showStartDialog = false
            }
        )
    }

    if (showAddSetDialog) {
        AddSetDialog(
            onDismiss = { showAddSetDialog = false },
            onConfirm = { exercise, category, reps, weight ->
                viewModel.addSet(exercise, category, reps, weight)
                showAddSetDialog = false
            }
        )
    }
}

@Composable
fun EmptyWorkoutView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.FitnessCenter,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Rozpocznij swój trening",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Kliknij '+' aby dodać nowy trening",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ActiveWorkoutView(
    session: com.fitcoach.data.WorkoutSession,
    sets: List<com.fitcoach.viewmodel.WorkoutSetInput>,
    onFinishWorkout: () -> Unit,
    onRemoveSet: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = session.name,
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Serie: ${sets.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (sets.isEmpty()) {
            Text(
                text = "Dodaj pierwszą serię",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(sets) { index, set ->
                    SetItemCard(
                        set = set,
                        onRemove = { onRemoveSet(index) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onFinishWorkout,
            modifier = Modifier.fillMaxWidth(),
            enabled = sets.isNotEmpty()
        ) {
            Icon(Icons.Default.Check, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Zakończ trening")
        }
    }
}

@Composable
fun SetItemCard(
    set: com.fitcoach.viewmodel.WorkoutSetInput,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = set.exerciseName,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Seria ${set.setNumber} • ${set.reps} powtórzeń • ${set.weight} kg",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, "Usuń")
            }
        }
    }
}

@Composable
fun StartWorkoutDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var workoutName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nowy trening") },
        text = {
            OutlinedTextField(
                value = workoutName,
                onValueChange = { workoutName = it },
                label = { Text("Nazwa treningu") },
                placeholder = { Text("np. Trening klatki piersiowej") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (workoutName.isNotBlank()) {
                        onConfirm(workoutName)
                    }
                },
                enabled = workoutName.isNotBlank()
            ) {
                Text("Rozpocznij")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSetDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, ExerciseCategory, Int, Double) -> Unit
) {
    var exerciseName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ExerciseCategory.CHEST) }
    var reps by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var expandedCategory by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dodaj serię") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = exerciseName,
                    onValueChange = { exerciseName = it },
                    label = { Text("Nazwa ćwiczenia") },
                    placeholder = { Text("np. Wyciskanie na ławce płaskiej") },
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = expandedCategory,
                    onExpandedChange = { expandedCategory = it }
                ) {
                    OutlinedTextField(
                        value = getCategoryDisplayName(category),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategoria") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expandedCategory,
                        onDismissRequest = { expandedCategory = false }
                    ) {
                        ExerciseCategory.values().forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(getCategoryDisplayName(cat)) },
                                onClick = {
                                    category = cat
                                    expandedCategory = false
                                }
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = reps,
                        onValueChange = { if (it.all { char -> char.isDigit() }) reps = it },
                        label = { Text("Powtórzenia") },
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = weight,
                        onValueChange = {
                            if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*$"))) {
                                weight = it
                            }
                        },
                        label = { Text("Ciężar (kg)") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val repsInt = reps.toIntOrNull() ?: 0
                    val weightDouble = weight.toDoubleOrNull() ?: 0.0
                    if (exerciseName.isNotBlank() && repsInt > 0 && weightDouble > 0) {
                        onConfirm(exerciseName, category, repsInt, weightDouble)
                    }
                },
                enabled = exerciseName.isNotBlank() &&
                         reps.toIntOrNull() != null &&
                         weight.toDoubleOrNull() != null
            ) {
                Text("Dodaj")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        }
    )
}

fun getCategoryDisplayName(category: ExerciseCategory): String {
    return when (category) {
        ExerciseCategory.CHEST -> "Klatka piersiowa"
        ExerciseCategory.BACK -> "Plecy"
        ExerciseCategory.LEGS -> "Nogi"
        ExerciseCategory.SHOULDERS -> "Barki"
        ExerciseCategory.ARMS -> "Ramiona"
        ExerciseCategory.CORE -> "Brzuch"
        ExerciseCategory.CARDIO -> "Cardio"
    }
}

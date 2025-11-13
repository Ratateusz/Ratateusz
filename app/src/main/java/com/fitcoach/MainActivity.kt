package com.fitcoach

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitcoach.ai.AICoach
import com.fitcoach.data.FitCoachDatabase
import com.fitcoach.data.FitCoachRepository
import com.fitcoach.ui.screens.FeedbackScreen
import com.fitcoach.ui.screens.WorkoutScreen
import com.fitcoach.ui.theme.FitCoachTheme
import com.fitcoach.viewmodel.ViewModelFactory
import com.fitcoach.viewmodel.WorkoutViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicjalizacja bazy danych i repository
        val database = FitCoachDatabase.getDatabase(applicationContext)
        val repository = FitCoachRepository(database.fitCoachDao())
        val aiCoach = AICoach(repository)
        val viewModelFactory = ViewModelFactory(repository, aiCoach)

        setContent {
            FitCoachTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val workoutViewModel: WorkoutViewModel = viewModel(factory = viewModelFactory)
                    FitCoachApp(workoutViewModel)
                }
            }
        }
    }
}

@Composable
fun FitCoachApp(viewModel: WorkoutViewModel) {
    var currentScreen by remember { mutableStateOf(Screen.Workout) }

    when (currentScreen) {
        Screen.Workout -> {
            WorkoutScreen(
                viewModel = viewModel,
                onNavigateToFeedback = {
                    currentScreen = Screen.Feedback
                }
            )
        }
        Screen.Feedback -> {
            FeedbackScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    currentScreen = Screen.Workout
                }
            )
        }
    }
}

enum class Screen {
    Workout,
    Feedback
}

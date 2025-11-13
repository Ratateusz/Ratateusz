package com.fitcoach.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitcoach.ai.AICoach
import com.fitcoach.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WorkoutViewModel(
    private val repository: FitCoachRepository,
    private val aiCoach: AICoach
) : ViewModel() {

    private val _currentSession = MutableStateFlow<WorkoutSession?>(null)
    val currentSession: StateFlow<WorkoutSession?> = _currentSession.asStateFlow()

    private val _currentSets = MutableStateFlow<List<WorkoutSetInput>>(emptyList())
    val currentSets: StateFlow<List<WorkoutSetInput>> = _currentSets.asStateFlow()

    val allSessions: StateFlow<List<WorkoutSession>> = repository.getAllSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFeedback: StateFlow<List<AIFeedback>> = repository.getAllFeedback()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadFeedback: StateFlow<List<AIFeedback>> = repository.getUnreadFeedback()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun startNewWorkout(name: String) {
        viewModelScope.launch {
            val session = WorkoutSession(name = name)
            val sessionId = repository.insertSession(session)
            _currentSession.value = session.copy(id = sessionId)
            _currentSets.value = emptyList()
        }
    }

    fun addSet(
        exerciseName: String,
        category: ExerciseCategory,
        reps: Int,
        weight: Double
    ) {
        val currentList = _currentSets.value.toMutableList()
        val setNumber = currentList.count { it.exerciseName == exerciseName } + 1

        currentList.add(
            WorkoutSetInput(
                exerciseName = exerciseName,
                category = category,
                setNumber = setNumber,
                reps = reps,
                weight = weight
            )
        )
        _currentSets.value = currentList
    }

    fun removeSet(index: Int) {
        val currentList = _currentSets.value.toMutableList()
        if (index in currentList.indices) {
            currentList.removeAt(index)
            _currentSets.value = currentList
        }
    }

    fun finishWorkout() {
        viewModelScope.launch {
            val session = _currentSession.value ?: return@launch
            val sets = _currentSets.value

            // Zapisz wszystkie serie do bazy
            val workoutSets = sets.map { input ->
                WorkoutSet(
                    sessionId = session.id,
                    exerciseName = input.exerciseName,
                    exerciseCategory = input.category,
                    setNumber = input.setNumber,
                    reps = input.reps,
                    weight = input.weight
                )
            }

            repository.insertWorkoutSets(workoutSets)

            // Uruchom analizę AI
            aiCoach.analyzeAllExercisesAndGenerateFeedback()

            // Wyczyść obecną sesję
            _currentSession.value = null
            _currentSets.value = emptyList()
        }
    }

    fun markFeedbackAsRead(feedbackId: Long) {
        viewModelScope.launch {
            repository.markFeedbackAsRead(feedbackId)
        }
    }

    fun runAIAnalysis() {
        viewModelScope.launch {
            aiCoach.analyzeAllExercisesAndGenerateFeedback()
        }
    }
}

data class WorkoutSetInput(
    val exerciseName: String,
    val category: ExerciseCategory,
    val setNumber: Int,
    val reps: Int,
    val weight: Double
)

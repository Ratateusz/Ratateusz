package com.fitcoach.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fitcoach.ai.AICoach
import com.fitcoach.data.FitCoachRepository

class ViewModelFactory(
    private val repository: FitCoachRepository,
    private val aiCoach: AICoach
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WorkoutViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WorkoutViewModel(repository, aiCoach) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

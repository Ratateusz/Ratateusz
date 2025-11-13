package com.fitcoach.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_feedback")
data class AIFeedback(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val exerciseName: String,
    val category: ExerciseCategory,
    val feedbackType: FeedbackType,
    val severity: FeedbackSeverity,
    val message: String,
    val recommendations: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

enum class FeedbackType {
    STRENGTH_DECLINE,
    VOLUME_DECLINE,
    STAGNATION,
    OVERTRAINING,
    IMBALANCE,
    POSITIVE_PROGRESS
}

enum class FeedbackSeverity {
    INFO,
    WARNING,
    CRITICAL
}

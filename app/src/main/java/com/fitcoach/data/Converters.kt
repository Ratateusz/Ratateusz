package com.fitcoach.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromExerciseCategory(value: ExerciseCategory): String {
        return value.name
    }

    @TypeConverter
    fun toExerciseCategory(value: String): ExerciseCategory {
        return ExerciseCategory.valueOf(value)
    }

    @TypeConverter
    fun fromFeedbackType(value: FeedbackType): String {
        return value.name
    }

    @TypeConverter
    fun toFeedbackType(value: String): FeedbackType {
        return FeedbackType.valueOf(value)
    }

    @TypeConverter
    fun fromFeedbackSeverity(value: FeedbackSeverity): String {
        return value.name
    }

    @TypeConverter
    fun toFeedbackSeverity(value: String): FeedbackSeverity {
        return FeedbackSeverity.valueOf(value)
    }
}

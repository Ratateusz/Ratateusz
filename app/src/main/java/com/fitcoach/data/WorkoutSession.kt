package com.fitcoach.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_sessions")
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val date: Long = System.currentTimeMillis(),
    val duration: Int = 0, // minutes
    val notes: String = ""
)

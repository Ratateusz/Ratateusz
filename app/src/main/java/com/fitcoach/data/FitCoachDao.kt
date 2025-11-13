package com.fitcoach.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FitCoachDao {
    // Workout Sessions
    @Insert
    suspend fun insertSession(session: WorkoutSession): Long

    @Query("SELECT * FROM workout_sessions ORDER BY date DESC")
    fun getAllSessions(): Flow<List<WorkoutSession>>

    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
    suspend fun getSession(sessionId: Long): WorkoutSession?

    @Delete
    suspend fun deleteSession(session: WorkoutSession)

    // Workout Sets
    @Insert
    suspend fun insertWorkoutSet(workoutSet: WorkoutSet)

    @Insert
    suspend fun insertWorkoutSets(workoutSets: List<WorkoutSet>)

    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY timestamp")
    fun getSetsForSession(sessionId: Long): Flow<List<WorkoutSet>>

    @Query("SELECT * FROM workout_sets WHERE exerciseName = :exerciseName ORDER BY timestamp DESC")
    fun getSetsForExercise(exerciseName: String): Flow<List<WorkoutSet>>

    @Query("""
        SELECT * FROM workout_sets
        WHERE exerciseName = :exerciseName
        AND timestamp >= :startTime
        ORDER BY timestamp DESC
    """)
    suspend fun getSetsForExerciseInPeriod(exerciseName: String, startTime: Long): List<WorkoutSet>

    @Query("SELECT DISTINCT exerciseName FROM workout_sets ORDER BY exerciseName")
    fun getAllExerciseNames(): Flow<List<String>>

    @Query("""
        SELECT * FROM workout_sets
        WHERE exerciseName = :exerciseName
        ORDER BY timestamp DESC
        LIMIT :limit
    """)
    suspend fun getRecentSetsForExercise(exerciseName: String, limit: Int): List<WorkoutSet>

    // AI Feedback
    @Insert
    suspend fun insertFeedback(feedback: AIFeedback)

    @Query("SELECT * FROM ai_feedback ORDER BY timestamp DESC")
    fun getAllFeedback(): Flow<List<AIFeedback>>

    @Query("SELECT * FROM ai_feedback WHERE isRead = 0 ORDER BY timestamp DESC")
    fun getUnreadFeedback(): Flow<List<AIFeedback>>

    @Query("UPDATE ai_feedback SET isRead = 1 WHERE id = :feedbackId")
    suspend fun markFeedbackAsRead(feedbackId: Long)

    @Query("DELETE FROM ai_feedback WHERE timestamp < :cutoffTime")
    suspend fun deleteOldFeedback(cutoffTime: Long)

    // Analytics queries
    @Query("""
        SELECT AVG(weight) FROM workout_sets
        WHERE exerciseName = :exerciseName
        AND timestamp >= :startTime
    """)
    suspend fun getAverageWeightForExercise(exerciseName: String, startTime: Long): Double?

    @Query("""
        SELECT MAX(weight) FROM workout_sets
        WHERE exerciseName = :exerciseName
        AND timestamp >= :startTime
    """)
    suspend fun getMaxWeightForExercise(exerciseName: String, startTime: Long): Double?

    @Query("""
        SELECT COUNT(*) FROM workout_sessions
        WHERE date >= :startTime
    """)
    suspend fun getWorkoutCountInPeriod(startTime: Long): Int
}

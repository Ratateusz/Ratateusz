package com.fitcoach.data

import kotlinx.coroutines.flow.Flow

class FitCoachRepository(private val dao: FitCoachDao) {

    // Sessions
    fun getAllSessions(): Flow<List<WorkoutSession>> = dao.getAllSessions()

    suspend fun insertSession(session: WorkoutSession): Long {
        return dao.insertSession(session)
    }

    suspend fun deleteSession(session: WorkoutSession) {
        dao.deleteSession(session)
    }

    // Sets
    fun getSetsForSession(sessionId: Long): Flow<List<WorkoutSet>> =
        dao.getSetsForSession(sessionId)

    fun getSetsForExercise(exerciseName: String): Flow<List<WorkoutSet>> =
        dao.getSetsForExercise(exerciseName)

    suspend fun insertWorkoutSet(workoutSet: WorkoutSet) {
        dao.insertWorkoutSet(workoutSet)
    }

    suspend fun insertWorkoutSets(workoutSets: List<WorkoutSet>) {
        dao.insertWorkoutSets(workoutSets)
    }

    fun getAllExerciseNames(): Flow<List<String>> = dao.getAllExerciseNames()

    suspend fun getRecentSetsForExercise(exerciseName: String, limit: Int): List<WorkoutSet> =
        dao.getRecentSetsForExercise(exerciseName, limit)

    suspend fun getSetsForExerciseInPeriod(exerciseName: String, startTime: Long): List<WorkoutSet> =
        dao.getSetsForExerciseInPeriod(exerciseName, startTime)

    // Feedback
    fun getAllFeedback(): Flow<List<AIFeedback>> = dao.getAllFeedback()

    fun getUnreadFeedback(): Flow<List<AIFeedback>> = dao.getUnreadFeedback()

    suspend fun insertFeedback(feedback: AIFeedback) {
        dao.insertFeedback(feedback)
    }

    suspend fun markFeedbackAsRead(feedbackId: Long) {
        dao.markFeedbackAsRead(feedbackId)
    }

    // Analytics
    suspend fun getAverageWeightForExercise(exerciseName: String, startTime: Long): Double? =
        dao.getAverageWeightForExercise(exerciseName, startTime)

    suspend fun getMaxWeightForExercise(exerciseName: String, startTime: Long): Double? =
        dao.getMaxWeightForExercise(exerciseName, startTime)

    suspend fun getWorkoutCountInPeriod(startTime: Long): Int =
        dao.getWorkoutCountInPeriod(startTime)
}

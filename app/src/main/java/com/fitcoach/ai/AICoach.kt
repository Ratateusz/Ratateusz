package com.fitcoach.ai

import com.fitcoach.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import kotlin.math.abs

/**
 * AI Coach - Główny komponent analizujący postępy użytkownika
 * i generujący personalizowany feedback oraz rekomendacje.
 */
class AICoach(private val repository: FitCoachRepository) {

    companion object {
        private const val ANALYSIS_PERIOD_DAYS = 30
        private const val STRENGTH_DECLINE_THRESHOLD = 0.10 // 10% spadek
        private const val STAGNATION_WEEKS = 3
        private const val MIN_SETS_FOR_ANALYSIS = 6
    }

    /**
     * Główna metoda analizująca wszystkie ćwiczenia i generująca feedback
     */
    suspend fun analyzeAllExercisesAndGenerateFeedback() = withContext(Dispatchers.Default) {
        val exerciseNames = getAllExerciseNames()

        exerciseNames.forEach { exerciseName ->
            val feedback = analyzeExercise(exerciseName)
            feedback?.let { repository.insertFeedback(it) }
        }
    }

    /**
     * Analizuje konkretne ćwiczenie
     */
    suspend fun analyzeExercise(exerciseName: String): AIFeedback? = withContext(Dispatchers.Default) {
        val recentSets = repository.getRecentSetsForExercise(exerciseName, 20)

        if (recentSets.size < MIN_SETS_FOR_ANALYSIS) {
            return@withContext null
        }

        // Podziel dane na dwa okresy: stary i nowy
        val midpoint = recentSets.size / 2
        val oldSets = recentSets.subList(midpoint, recentSets.size)
        val newSets = recentSets.subList(0, midpoint)

        // Analiza spadku siły
        val strengthDeclineFeedback = analyzeStrengthDecline(exerciseName, oldSets, newSets)
        if (strengthDeclineFeedback != null) return@withContext strengthDeclineFeedback

        // Analiza stagnacji
        val stagnationFeedback = analyzeStagnation(exerciseName, recentSets)
        if (stagnationFeedback != null) return@withContext stagnationFeedback

        // Analiza pozytywnego progresu
        val progressFeedback = analyzeProgress(exerciseName, oldSets, newSets)
        if (progressFeedback != null) return@withContext progressFeedback

        null
    }

    /**
     * Wykrywa spadek siły w ćwiczeniu
     */
    private fun analyzeStrengthDecline(
        exerciseName: String,
        oldSets: List<WorkoutSet>,
        newSets: List<WorkoutSet>
    ): AIFeedback? {
        val oldAvgWeight = oldSets.map { it.weight }.average()
        val newAvgWeight = newSets.map { it.weight }.average()

        val decline = (oldAvgWeight - newAvgWeight) / oldAvgWeight

        if (decline > STRENGTH_DECLINE_THRESHOLD) {
            val percentDecline = (decline * 100).toInt()

            val message = """
                Wykryto spadek siły w ćwiczeniu "$exerciseName"!

                📉 Twoja średnia waga spadła o $percentDecline% (z ${oldAvgWeight.format()} kg do ${newAvgWeight.format()} kg)

                To może być sygnał, że coś wymaga uwagi.
            """.trimIndent()

            val recommendations = generateStrengthDeclineRecommendations(
                exerciseName,
                decline,
                oldSets,
                newSets
            )

            return AIFeedback(
                exerciseName = exerciseName,
                category = newSets.firstOrNull()?.exerciseCategory ?: ExerciseCategory.CHEST,
                feedbackType = FeedbackType.STRENGTH_DECLINE,
                severity = if (decline > 0.20) FeedbackSeverity.CRITICAL else FeedbackSeverity.WARNING,
                message = message,
                recommendations = recommendations
            )
        }

        return null
    }

    /**
     * Generuje rekomendacje dla spadku siły
     */
    private fun generateStrengthDeclineRecommendations(
        exerciseName: String,
        decline: Double,
        oldSets: List<WorkoutSet>,
        newSets: List<WorkoutSet>
    ): String {
        val recommendations = mutableListOf<String>()

        // Analiza volumenu (serie × powtórzenia)
        val oldVolume = oldSets.sumOf { it.reps }
        val newVolume = newSets.sumOf { it.reps }

        if (newVolume < oldVolume) {
            recommendations.add("🔸 Zwiększ wolumen treningu - wykonuj więcej serii i powtórzeń")
        }

        // Analiza częstotliwości
        val daysBetweenWorkouts = calculateAverageDaysBetween(newSets)
        if (daysBetweenWorkouts > 7) {
            recommendations.add("🔸 Zwiększ częstotliwość - trenuj to ćwiczenie częściej (optymalnie 2-3x w tygodniu)")
        }

        // Ogólne rekomendacje
        recommendations.add("🔸 Sprawdź technikę wykonania - słaba forma może ograniczać rozwój")
        recommendations.add("🔸 Upewnij się, żejesz wystarczającą ilość białka (1.6-2.2g/kg masy ciała)")
        recommendations.add("🔸 Zadbaj o regenerację - śpij minimum 7-8 godzin")

        if (decline > 0.15) {
            recommendations.add("🔸 Rozważ deload (tydzień lżejszego treningu) - możesz być przetrenowany")
            recommendations.add("🔸 Sprawdź poziom stresu i ogólną kondycję - mogą wpływać na wyniki")
        }

        // Specyficzne rekomendacje dla różnych ćwiczeń
        val exerciseSpecific = getExerciseSpecificRecommendations(exerciseName)
        recommendations.addAll(exerciseSpecific)

        return recommendations.joinToString("\n")
    }

    /**
     * Rekomendacje specyficzne dla konkretnych ćwiczeń
     */
    private fun getExerciseSpecificRecommendations(exerciseName: String): List<String> {
        val lower = exerciseName.lowercase()

        return when {
            "wyciskanie" in lower && ("ławce" in lower || "klat" in lower) -> listOf(
                "💡 Dodatkowe wskazówki dla wyciskania:",
                "   • Wzmocnij tricepsy (dipy, wyciskanie wąskim chwytem)",
                "   • Popracuj nad siłą barków (OHP, wiosłowanie)",
                "   • Sprawdź pozycję łopatek - powinny być ściągnięte",
                "   • Rozważ różne kąty ławki (płaska, skośna)"
            )
            "martwy" in lower || "deadlift" in lower -> listOf(
                "💡 Dodatkowe wskazówki dla martwego ciągu:",
                "   • Wzmocnij chwyt (farmers walks, hangs)",
                "   • Popracuj nad core (plank, hollow holds)",
                "   • Rozważ użycie pasów jeśli chwyt zawodzi",
                "   • Sprawdź pozycję bioder przy starcie"
            )
            "przysiad" in lower || "squat" in lower -> listOf(
                "💡 Dodatkowe wskazówki dla przysiadu:",
                "   • Wzmocnij czworogłowy (leg extensions, lunges)",
                "   • Popracuj nad mobilnością kostek i bioder",
                "   • Sprawdź pozycję kolana - nie powinny schodzić się do środka",
                "   • Dodaj goblet squats dla techniki"
            )
            "ohp" in lower || "barki" in lower || "ramiona" in lower -> listOf(
                "💡 Dodatkowe wskazówki dla barków:",
                "   • Wzmocnij rotatory (face pulls, external rotations)",
                "   • Dodaj wyciskanie hantlami dla stabilizacji",
                "   • Popracuj nad mobilnością klatki piersiowej",
                "   • Uważaj na ból - barki są delikatne"
            )
            else -> listOf(
                "💡 Ogólne wskazówki:",
                "   • Filmuj swoje serie aby sprawdzić technikę",
                "   • Rozważ konsultację z trenerem personalnym",
                "   • Dodaj ćwiczenia pomocnicze dla tej grupy mięśniowej"
            )
        }
    }

    /**
     * Wykrywa stagnację (brak postępu)
     */
    private fun analyzeStagnation(exerciseName: String, recentSets: List<WorkoutSet>): AIFeedback? {
        if (recentSets.size < 10) return null

        val weights = recentSets.takeLast(10).map { it.weight }
        val avgWeight = weights.average()
        val variation = weights.maxOrNull()!! - weights.minOrNull()!!

        // Jeśli wariancja jest bardzo mała (mniej niż 5%), to stagnacja
        if (variation / avgWeight < 0.05) {
            val message = """
                Brak postępu w ćwiczeniu "$exerciseName"

                📊 Twoje wyniki pozostają na podobnym poziomie od dłuższego czasu (${avgWeight.format()} kg)

                Czas wprowadzić zmiany aby przebić plateau!
            """.trimIndent()

            val recommendations = """
                🔸 Zmień zakres powtórzeń (np. z 8-12 na 4-6 lub 15-20)
                🔸 Dodaj zaawansowane techniki:
                   • Drop sety
                   • Rest-pause
                   • Slow negatives
                🔸 Zmień wariant ćwiczenia (inny chwyt, kąt, maszyna)
                🔸 Zwiększ częstotliwość treningu tej partii
                🔸 Upewnij się, że progresywnie zwiększasz obciążenie co tydzień
            """.trimIndent()

            return AIFeedback(
                exerciseName = exerciseName,
                category = recentSets.firstOrNull()?.exerciseCategory ?: ExerciseCategory.CHEST,
                feedbackType = FeedbackType.STAGNATION,
                severity = FeedbackSeverity.WARNING,
                message = message,
                recommendations = recommendations
            )
        }

        return null
    }

    /**
     * Wykrywa pozytywny progres
     */
    private fun analyzeProgress(
        exerciseName: String,
        oldSets: List<WorkoutSet>,
        newSets: List<WorkoutSet>
    ): AIFeedback? {
        val oldAvgWeight = oldSets.map { it.weight }.average()
        val newAvgWeight = newSets.map { it.weight }.average()

        val improvement = (newAvgWeight - oldAvgWeight) / oldAvgWeight

        if (improvement > 0.10) { // 10% wzrost
            val percentImprovement = (improvement * 100).toInt()

            val message = """
                Świetny progres w "$exerciseName"!

                📈 Twoja siła wzrosła o $percentImprovement% (z ${oldAvgWeight.format()} kg do ${newAvgWeight.format()} kg)

                Tak trzymaj! Kontynuuj to co robisz.
            """.trimIndent()

            val recommendations = """
                ✅ Świetna robota! Oto co możesz dalej robić:

                🔸 Kontynuuj obecny schemat treningowy
                🔸 Staraj się zwiększać obciążenie o 2.5-5kg co tydzień
                🔸 Zachowaj obecną dietę i regenerację
                🔸 Nie zmieniaj zbyt wiele - skoro działa, kontynuuj
                🔸 Monitoruj czy technika pozostaje dobra przy wyższych ciężarach
            """.trimIndent()

            return AIFeedback(
                exerciseName = exerciseName,
                category = newSets.firstOrNull()?.exerciseCategory ?: ExerciseCategory.CHEST,
                feedbackType = FeedbackType.POSITIVE_PROGRESS,
                severity = FeedbackSeverity.INFO,
                message = message,
                recommendations = recommendations
            )
        }

        return null
    }

    /**
     * Oblicza średnią liczbę dni między treningami
     */
    private fun calculateAverageDaysBetween(sets: List<WorkoutSet>): Double {
        if (sets.size < 2) return 0.0

        val sortedByTime = sets.sortedBy { it.timestamp }
        val differences = mutableListOf<Long>()

        for (i in 1 until sortedByTime.size) {
            val diff = sortedByTime[i].timestamp - sortedByTime[i - 1].timestamp
            differences.add(diff)
        }

        val avgMillis = differences.average()
        return TimeUnit.MILLISECONDS.toDays(avgMillis.toLong()).toDouble()
    }

    /**
     * Pobiera wszystkie nazwy ćwiczeń
     */
    private suspend fun getAllExerciseNames(): List<String> {
        var names = listOf<String>()
        repository.getAllExerciseNames().collect { names = it }
        return names
    }

    /**
     * Rozszerzenie dla formatowania liczb
     */
    private fun Double.format(): String = "%.1f".format(this)
}

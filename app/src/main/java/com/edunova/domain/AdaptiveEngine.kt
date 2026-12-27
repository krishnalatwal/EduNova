package com.edunova.domain

/**
 * Adaptive difficulty — honest naming: this is a transparent rules engine
 * over the student's real quiz performance, not a machine-learning model.
 * (The 2025 student version claimed an on-device TFLite model that was
 * never trained or shipped; the revival does not repeat that claim.)
 */
enum class Difficulty { BEGINNER, INTERMEDIATE, ADVANCED }

object AdaptiveEngine {

    /**
     * Recommended difficulty from recent quiz scores (0.0–1.0).
     * No history -> BEGINNER. Strong average -> step up, weak -> step down.
     */
    fun recommendedDifficulty(recentScores: List<Double>): Difficulty {
        if (recentScores.isEmpty()) return Difficulty.BEGINNER
        val avg = recentScores.takeLast(5).average()
        return when {
            avg >= 0.85 -> Difficulty.ADVANCED
            avg >= 0.55 -> Difficulty.INTERMEDIATE
            else -> Difficulty.BEGINNER
        }
    }

    /** Mastery of one subject: mean of best quiz scores, 0.0–1.0. */
    fun mastery(bestScores: List<Double>): Double =
        if (bestScores.isEmpty()) 0.0 else bestScores.average().coerceIn(0.0, 1.0)

    fun masteryLabel(mastery: Double): String = when {
        mastery >= 0.85 -> "Strong"
        mastery >= 0.6 -> "Getting there"
        mastery > 0.0 -> "Keep practising"
        else -> "Not started"
    }

    /**
     * Pick the next lesson id: prefer the first incomplete lesson at the
     * recommended difficulty in the student's grade; fall back to the first
     * incomplete lesson of any difficulty; null when everything is done.
     */
    fun nextLessonId(
        lessons: List<LessonInfo>,
        completedIds: Set<Long>,
        recommended: Difficulty
    ): Long? {
        val incomplete = lessons.filter { it.id !in completedIds }.sortedBy { it.order }
        return incomplete.firstOrNull { it.difficulty == recommended }?.id
            ?: incomplete.firstOrNull()?.id
    }

    data class LessonInfo(val id: Long, val difficulty: Difficulty, val order: Int)
}

package com.edunova.domain

/** Quiz scoring — pure logic, unit-tested. */
object QuizEngine {

    data class Result(
        val correct: Int,
        val total: Int,
        val scoreFraction: Double,
        val xpEarned: Int,
        val isPerfect: Boolean
    )

    /**
     * @param correctIndices correct option index per question, in order
     * @param answers chosen option index per question; -1 or missing = unanswered (wrong)
     */
    fun score(correctIndices: List<Int>, answers: List<Int>): Result {
        require(correctIndices.isNotEmpty()) { "Quiz has no questions" }
        val correct = correctIndices.indices.count { i ->
            answers.getOrElse(i) { -1 } == correctIndices[i]
        }
        val total = correctIndices.size
        return Result(
            correct = correct,
            total = total,
            scoreFraction = correct.toDouble() / total,
            xpEarned = Gamification.xpForQuiz(correct, total),
            isPerfect = correct == total
        )
    }

    fun gradeLabel(scoreFraction: Double): String = when {
        scoreFraction >= 1.0 -> "Perfect! Outstanding."
        scoreFraction >= 0.8 -> "Excellent work!"
        scoreFraction >= 0.6 -> "Good — review the explanations below."
        scoreFraction >= 0.4 -> "Keep going — re-read the lesson and retry."
        else -> "Tough one. Re-read the lesson slowly, then try again."
    }
}

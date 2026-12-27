package com.edunova.domain

/**
 * XP, levels, streaks and badges — wired to real events only
 * (lesson completed, quiz scored). Pure functions, unit-tested.
 */
object Gamification {

    const val XP_LESSON_COMPLETE = 20
    const val XP_QUIZ_PERFECT_BONUS = 15

    /** XP for a quiz: 5 per correct answer, +15 bonus for a perfect score. */
    fun xpForQuiz(correct: Int, total: Int): Int {
        require(total > 0 && correct in 0..total) { "Invalid quiz result" }
        return correct * 5 + if (correct == total) XP_QUIZ_PERFECT_BONUS else 0
    }

    /** Level thresholds: level n needs 100 * n * (n-1) / 2 XP (triangular). */
    fun levelForXp(xp: Int): Int {
        var level = 1
        while (xp >= xpForLevel(level + 1)) level++
        return level
    }

    fun xpForLevel(level: Int): Int {
        require(level >= 1)
        return 100 * level * (level - 1) / 2
    }

    /** Progress 0.0–1.0 within the current level. */
    fun levelProgress(xp: Int): Double {
        val level = levelForXp(xp)
        val floor = xpForLevel(level)
        val ceiling = xpForLevel(level + 1)
        return ((xp - floor).toDouble() / (ceiling - floor)).coerceIn(0.0, 1.0)
    }

    /**
     * New streak after studying on [todayEpochDay].
     * Same day: unchanged. Yesterday: +1. Older/never: restart at 1.
     */
    fun updatedStreak(currentStreak: Int, lastStudyEpochDay: Long, todayEpochDay: Long): Int = when {
        lastStudyEpochDay == todayEpochDay -> maxOf(currentStreak, 1)
        lastStudyEpochDay == todayEpochDay - 1 -> currentStreak + 1
        else -> 1
    }

    enum class Badge(val title: String, val description: String) {
        FIRST_LESSON("First Steps", "Complete your first lesson"),
        FIVE_LESSONS("Bookworm", "Complete 5 lessons"),
        TEN_LESSONS("Scholar", "Complete 10 lessons"),
        PERFECT_QUIZ("Perfect Score", "Score 100% on a quiz"),
        STREAK_3("On Fire", "Study 3 days in a row"),
        STREAK_7("Unstoppable", "Study 7 days in a row"),
        XP_500("Rising Star", "Earn 500 XP")
    }

    fun earnedBadges(
        completedLessons: Int,
        hasPerfectQuiz: Boolean,
        streak: Int,
        xp: Int
    ): Set<Badge> {
        val badges = mutableSetOf<Badge>()
        if (completedLessons >= 1) badges += Badge.FIRST_LESSON
        if (completedLessons >= 5) badges += Badge.FIVE_LESSONS
        if (completedLessons >= 10) badges += Badge.TEN_LESSONS
        if (hasPerfectQuiz) badges += Badge.PERFECT_QUIZ
        if (streak >= 3) badges += Badge.STREAK_3
        if (streak >= 7) badges += Badge.STREAK_7
        if (xp >= 500) badges += Badge.XP_500
        return badges
    }
}

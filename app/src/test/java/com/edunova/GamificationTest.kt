package com.edunova

import com.edunova.domain.Gamification
import com.edunova.domain.QuizEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GamificationTest {

    @Test
    fun `quiz xp is five per correct plus perfect bonus`() {
        assertEquals(15, Gamification.xpForQuiz(3, 4))
        assertEquals(35, Gamification.xpForQuiz(4, 4)) // 20 + 15 bonus
        assertEquals(0, Gamification.xpForQuiz(0, 4))
    }

    @Test
    fun `levels follow triangular thresholds`() {
        assertEquals(1, Gamification.levelForXp(0))
        assertEquals(1, Gamification.levelForXp(99))
        assertEquals(2, Gamification.levelForXp(100))
        assertEquals(3, Gamification.levelForXp(300))
        assertEquals(0.5, Gamification.levelProgress(200), 0.001)
    }

    @Test
    fun `streak increments on consecutive days and resets after a gap`() {
        assertEquals(1, Gamification.updatedStreak(0, 0, 100))
        assertEquals(4, Gamification.updatedStreak(3, 99, 100))
        assertEquals(4, Gamification.updatedStreak(4, 100, 100))
        assertEquals(1, Gamification.updatedStreak(9, 90, 100))
    }

    @Test
    fun `badges unlock at thresholds`() {
        val none = Gamification.earnedBadges(0, false, 0, 0)
        assertTrue(none.isEmpty())
        val many = Gamification.earnedBadges(10, true, 7, 500)
        assertEquals(Gamification.Badge.entries.size, many.size)
    }

    @Test
    fun `quiz scoring counts unanswered as wrong`() {
        val result = QuizEngine.score(listOf(1, 2, 0, 3), listOf(1, 2, -1))
        assertEquals(2, result.correct)
        assertEquals(4, result.total)
        assertEquals(0.5, result.scoreFraction, 0.001)
        assertEquals(10, result.xpEarned)
    }

    @Test
    fun `perfect quiz flagged`() {
        val result = QuizEngine.score(listOf(0, 1), listOf(0, 1))
        assertTrue(result.isPerfect)
        assertEquals(25, result.xpEarned) // 10 + 15 bonus
    }
}

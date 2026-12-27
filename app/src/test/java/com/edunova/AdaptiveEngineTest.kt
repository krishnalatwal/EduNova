package com.edunova

import com.edunova.domain.AdaptiveEngine
import com.edunova.domain.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdaptiveEngineTest {

    @Test
    fun `no history recommends beginner`() {
        assertEquals(Difficulty.BEGINNER, AdaptiveEngine.recommendedDifficulty(emptyList()))
    }

    @Test
    fun `strong recent scores recommend advanced`() {
        assertEquals(
            Difficulty.ADVANCED,
            AdaptiveEngine.recommendedDifficulty(listOf(0.9, 1.0, 0.85))
        )
    }

    @Test
    fun `mid scores recommend intermediate, weak beginner`() {
        assertEquals(
            Difficulty.INTERMEDIATE,
            AdaptiveEngine.recommendedDifficulty(listOf(0.6, 0.7))
        )
        assertEquals(
            Difficulty.BEGINNER,
            AdaptiveEngine.recommendedDifficulty(listOf(0.2, 0.4))
        )
    }

    @Test
    fun `only last five scores count`() {
        val scores = listOf(0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 1.0, 1.0, 1.0, 1.0)
        assertEquals(Difficulty.ADVANCED, AdaptiveEngine.recommendedDifficulty(scores))
    }

    @Test
    fun `mastery averages best scores`() {
        assertEquals(0.0, AdaptiveEngine.mastery(emptyList()), 0.001)
        assertEquals(0.75, AdaptiveEngine.mastery(listOf(0.5, 1.0)), 0.001)
    }

    @Test
    fun `next lesson prefers recommended difficulty then falls back`() {
        val lessons = listOf(
            AdaptiveEngine.LessonInfo(1, Difficulty.BEGINNER, 1),
            AdaptiveEngine.LessonInfo(2, Difficulty.ADVANCED, 2),
            AdaptiveEngine.LessonInfo(3, Difficulty.BEGINNER, 3)
        )
        assertEquals(2L, AdaptiveEngine.nextLessonId(lessons, emptySet(), Difficulty.ADVANCED))
        assertEquals(1L, AdaptiveEngine.nextLessonId(lessons, setOf(2L), Difficulty.ADVANCED))
        assertNull(AdaptiveEngine.nextLessonId(lessons, setOf(1L, 2L, 3L), Difficulty.BEGINNER))
    }
}

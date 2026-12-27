package com.edunova.data

import com.edunova.domain.Gamification
import com.edunova.domain.QuizEngine
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/**
 * Single repository over Room. XP/streak/badge updates happen here, tied to
 * real events (lesson completed once, quiz attempted), never from the UI.
 */
class EduNovaRepository(private val db: EduNovaDatabase) {

    fun observeStudent(): Flow<StudentEntity?> = db.studentDao().observe()
    fun observeLessons(): Flow<List<LessonEntity>> = db.lessonDao().observeLessons()
    fun observeProgress(): Flow<List<ProgressEntity>> = db.progressDao().observeAll()
    fun observeBookmarks(): Flow<List<BookmarkEntity>> = db.bookmarkDao().observeAll()

    suspend fun createProfile(name: String, grade: Int, language: String): StudentEntity {
        val student = StudentEntity(
            name = name.trim().ifBlank { "Student" },
            grade = grade.coerceIn(1, 12),
            language = language
        )
        db.studentDao().upsert(student)
        return student
    }

    suspend fun updateProfile(name: String, grade: Int, language: String) {
        val current = db.studentDao().get() ?: return
        db.studentDao().update(
            current.copy(
                name = name.trim().ifBlank { current.name },
                grade = grade.coerceIn(1, 12),
                language = language
            )
        )
    }

    suspend fun questionsFor(lessonId: Long): List<QuizQuestionEntity> =
        db.lessonDao().questionsFor(lessonId)

    /** Mark a lesson complete. XP is awarded only the first time. */
    suspend fun completeLesson(lessonId: Long) {
        val existing = db.progressDao().byLesson(lessonId)
        if (existing?.completed == true) {
            touchStreak()
            return
        }
        db.progressDao().upsert(
            (existing ?: ProgressEntity(lessonId)).copy(completed = true)
        )
        awardXp(Gamification.XP_LESSON_COMPLETE, perfectQuiz = false)
    }

    /**
     * Score a quiz attempt, persist best score/attempts, award XP.
     * XP is awarded on every attempt (practice counts), perfect flag sticks.
     */
    suspend fun submitQuiz(lessonId: Long, answers: List<Int>): QuizEngine.Result {
        val questions = db.lessonDao().questionsFor(lessonId)
        val result = QuizEngine.score(questions.map { it.correctIndex }, answers)
        val existing = db.progressDao().byLesson(lessonId)
        db.progressDao().upsert(
            ProgressEntity(
                lessonId = lessonId,
                completed = existing?.completed == true || result.scoreFraction >= 0.6,
                bestScoreFraction = maxOf(existing?.bestScoreFraction ?: 0.0, result.scoreFraction),
                attempts = (existing?.attempts ?: 0) + 1,
                lastAttemptMillis = System.currentTimeMillis()
            )
        )
        awardXp(result.xpEarned, perfectQuiz = result.isPerfect)
        return result
    }

    private suspend fun awardXp(xp: Int, perfectQuiz: Boolean) {
        val student = db.studentDao().get() ?: return
        val today = LocalDate.now().toEpochDay()
        db.studentDao().update(
            student.copy(
                xp = student.xp + xp,
                streak = Gamification.updatedStreak(student.streak, student.lastStudyEpochDay, today),
                lastStudyEpochDay = today,
                hasPerfectQuiz = student.hasPerfectQuiz || perfectQuiz
            )
        )
    }

    private suspend fun touchStreak() {
        val student = db.studentDao().get() ?: return
        val today = LocalDate.now().toEpochDay()
        if (student.lastStudyEpochDay != today) {
            db.studentDao().update(
                student.copy(
                    streak = Gamification.updatedStreak(student.streak, student.lastStudyEpochDay, today),
                    lastStudyEpochDay = today
                )
            )
        }
    }

    suspend fun toggleBookmark(lessonId: Long, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) db.bookmarkDao().delete(lessonId)
        else db.bookmarkDao().insert(BookmarkEntity(lessonId))
    }

    /** Full reset: profile, progress, bookmarks. Lesson pack is re-seeded. */
    suspend fun resetAll() {
        db.progressDao().deleteAll()
        db.bookmarkDao().deleteAll()
        db.studentDao().get()?.let {
            db.studentDao().update(
                it.copy(xp = 0, streak = 0, lastStudyEpochDay = 0, hasPerfectQuiz = false)
            )
        }
    }
}

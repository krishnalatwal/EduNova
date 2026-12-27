package com.edunova.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: Long = 1, // single local profile
    val name: String,
    val grade: Int,
    val language: String = "en", // "en" or "hi" (summary language)
    val xp: Int = 0,
    val streak: Int = 0,
    val lastStudyEpochDay: Long = 0,
    val hasPerfectQuiz: Boolean = false
)

@Entity(tableName = "lessons", indices = [Index("grade"), Index("subject")])
data class LessonEntity(
    @PrimaryKey val id: Long,
    val grade: Int,
    val subject: String,
    val title: String,
    val summary: String,
    /** Hindi summary — bilingual support without a translation service. */
    val summaryHi: String,
    val content: String,
    val difficulty: String, // BEGINNER / INTERMEDIATE / ADVANCED
    val durationMinutes: Int,
    val sortOrder: Int
)

@Entity(tableName = "quiz_questions", indices = [Index("lessonId")])
data class QuizQuestionEntity(
    @PrimaryKey val id: Long,
    val lessonId: Long,
    val question: String,
    /** Options joined by "||" — simple, seed-only data, no converter needed. */
    val optionsJoined: String,
    val correctIndex: Int,
    val explanation: String
) {
    val options: List<String> get() = optionsJoined.split("||")
}

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val lessonId: Long,
    val createdMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "progress")
data class ProgressEntity(
    @PrimaryKey val lessonId: Long,
    val completed: Boolean = false,
    val bestScoreFraction: Double = 0.0,
    val attempts: Int = 0,
    val lastAttemptMillis: Long = 0
)

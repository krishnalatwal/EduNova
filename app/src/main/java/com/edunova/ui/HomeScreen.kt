package com.edunova.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edunova.data.LessonEntity
import com.edunova.domain.AdaptiveEngine
import com.edunova.domain.Difficulty
import com.edunova.domain.Gamification

@Composable
fun HomeScreen(
    viewModel: EduNovaViewModel,
    modifier: Modifier = Modifier,
    onLesson: (LessonEntity) -> Unit,
    onRevision: () -> Unit,
    onLeaderboard: () -> Unit
) {
    val student by viewModel.student.collectAsState()
    val lessons by viewModel.lessons.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()

    val completedIds = progress.filter { it.completed }.map { it.lessonId }.toSet()
    val recentScores = progress
        .filter { it.attempts > 0 }
        .sortedBy { it.lastAttemptMillis }
        .map { it.bestScoreFraction }
    val recommended = AdaptiveEngine.recommendedDifficulty(recentScores)
    val gradeLessons = lessons.filter { it.grade == (student?.grade ?: 6) }
        .ifEmpty { lessons }
    val nextId = AdaptiveEngine.nextLessonId(
        gradeLessons.map {
            AdaptiveEngine.LessonInfo(
                it.id,
                runCatching { Difficulty.valueOf(it.difficulty) }.getOrDefault(Difficulty.BEGINNER),
                it.sortOrder
            )
        },
        completedIds,
        recommended
    )
    val nextLesson = lessons.firstOrNull { it.id == nextId }
    val bookmarkedLessons = lessons.filter { lesson -> bookmarks.any { it.lessonId == lesson.id } }
    val level = Gamification.levelForXp(student?.xp ?: 0)

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text(
            "Namaste, ${student?.name ?: "Student"} 👋",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Class ${student?.grade} · ${lessons.size} lessons on this device · works offline",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Level $level", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "${student?.xp ?: 0} XP · 🔥 ${student?.streak ?: 0}-day streak",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        "${completedIds.size}/${lessons.size}\nlessons",
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { Gamification.levelProgress(student?.xp ?: 0).toFloat() },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Next level at ${Gamification.xpForLevel(level + 1)} XP",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Continue learning", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            "Recommended level for you: ${recommended.name.lowercase().replaceFirstChar { it.uppercase() }} " +
                "(based on your quiz scores)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        if (nextLesson != null) {
            LessonCard(
                lesson = nextLesson,
                completed = nextLesson.id in completedIds,
                bookmarked = bookmarks.any { it.lessonId == nextLesson.id },
                language = student?.language ?: "en",
                onClick = { onLesson(nextLesson) },
                onBookmark = {
                    viewModel.toggleBookmark(
                        nextLesson.id,
                        bookmarks.any { it.lessonId == nextLesson.id }
                    )
                }
            )
        } else {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("🎉 All lessons for your class are complete!", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Revise with flashcards or explore other classes in Lessons.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onRevision, modifier = Modifier.weight(1f)) { Text("Revision cards") }
            OutlinedButton(onClick = onLeaderboard, modifier = Modifier.weight(1f)) { Text("Leaderboard") }
        }

        if (bookmarkedLessons.isNotEmpty()) {
            Spacer(Modifier.height(20.dp))
            Text("Bookmarked", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            bookmarkedLessons.forEach { lesson ->
                LessonCard(
                    lesson = lesson,
                    completed = lesson.id in completedIds,
                    bookmarked = true,
                    language = student?.language ?: "en",
                    onClick = { onLesson(lesson) },
                    onBookmark = { viewModel.toggleBookmark(lesson.id, true) }
                )
                Spacer(Modifier.height(8.dp))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun LessonCard(
    lesson: LessonEntity,
    completed: Boolean,
    bookmarked: Boolean,
    language: String,
    onClick: () -> Unit,
    onBookmark: () -> Unit
) {
    Card(Modifier.fillMaxWidth().clickable { onClick() }) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${lesson.subject} · Class ${lesson.grade} · ${lesson.durationMinutes} min",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    if (bookmarked) "🔖" else "🤍",
                    modifier = Modifier.clickable { onBookmark() }.padding(4.dp)
                )
            }
            Text(
                (if (completed) "✅ " else "") + lesson.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (language == "hi") lesson.summaryHi else lesson.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                lesson.difficulty.lowercase().replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

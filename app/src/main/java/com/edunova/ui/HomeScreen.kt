package com.edunova.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
    val xp = student?.xp ?: 0
    val level = Gamification.levelForXp(xp)
    val badges = Gamification.earnedBadges(
        completedLessons = completedIds.size,
        hasPerfectQuiz = student?.hasPerfectQuiz == true,
        streak = student?.streak ?: 0,
        xp = xp
    )

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(20.dp))

        // Greeting header.
        Row(
            Modifier.fillMaxWidth().fadeSlideIn(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarDisc(student?.name ?: "Student", size = 54.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Namaste, ${student?.name ?: "Student"}",
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "Class ${student?.grade} · ${lessons.size} lessons on this device",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StreakPill(student?.streak ?: 0)
        }

        Spacer(Modifier.height(20.dp))

        // Level hero: indigo gradient, XP ring, streak, lesson count.
        ChunkySurface(
            modifier = Modifier.fillMaxWidth().fadeSlideIn(60),
            container = EduNovaColors.Indigo,
            radius = 32.dp,
            shadowOffset = 6.dp
        ) {
            Box {
                Box(
                    Modifier
                        .matchParentSize()
                        .background(
                            Brush.linearGradient(
                                listOf(EduNovaColors.Indigo, EduNovaColors.Violet)
                            )
                        )
                )
                DecorativeBackdrop(Modifier.matchParentSize(), tint = EduNovaColors.Amber)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    XpRing(
                        progress = Gamification.levelProgress(xp).toFloat(),
                        size = 104.dp
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "$level",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White
                            )
                            Text(
                                "LEVEL",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AnimatedCounter(
                                value = xp,
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                                suffix = " XP"
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StreakFlame(size = 20.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "${student?.streak ?: 0}-day streak",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${completedIds.size} of ${lessons.size} lessons complete",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Spacer(Modifier.height(10.dp))
                        ChunkyProgressBar(
                            progress = Gamification.levelProgress(xp).toFloat(),
                            color = EduNovaColors.Amber,
                            trackColor = Color.White.copy(alpha = 0.28f),
                            height = 14.dp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Next level at ${Gamification.xpForLevel(level + 1)} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        SectionHeader(
            title = "Continue learning",
            subtitle = "Recommended level: " +
                recommended.name.lowercase().replaceFirstChar { it.uppercase() } +
                " (based on your quiz scores)",
            modifier = Modifier.fadeSlideIn(120)
        )
        Spacer(Modifier.height(12.dp))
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
                },
                modifier = Modifier.fadeSlideIn(160),
                featured = true
            )
        } else {
            ChunkySurface(
                modifier = Modifier.fillMaxWidth().fadeSlideIn(160),
                container = MaterialTheme.colorScheme.surface,
                radius = 28.dp,
                contentPadding = PaddingValues(8.dp)
            ) {
                EmptyState(
                    kind = EmptyArtKind.DONE,
                    title = "All lessons for your class are complete",
                    message = "Revise with flashcards or explore other classes in Lessons."
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(
            Modifier.fillMaxWidth().fadeSlideIn(200),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChunkyButton(
                text = "Revision cards",
                onClick = onRevision,
                modifier = Modifier.weight(1f),
                container = EduNovaColors.Amber,
                contentColor = EduNovaColors.Ink,
                icon = Icons.Filled.Layers
            )
            ChunkySecondaryButton(
                text = "Leaderboard",
                onClick = onLeaderboard,
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.EmojiEvents
            )
        }

        Spacer(Modifier.height(26.dp))
        SectionHeader(
            title = "Your badges",
            subtitle = "${badges.size} of ${Gamification.Badge.entries.size} earned",
            modifier = Modifier.fadeSlideIn(240)
        )
        Spacer(Modifier.height(12.dp))
        ChunkySurface(
            modifier = Modifier.fillMaxWidth().fadeSlideIn(280),
            container = MaterialTheme.colorScheme.surface,
            radius = 28.dp,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp)
        ) {
            BadgeShelf(badges)
        }

        if (bookmarkedLessons.isNotEmpty()) {
            Spacer(Modifier.height(26.dp))
            SectionHeader(title = "Bookmarked", modifier = Modifier.fadeSlideIn(320))
            Spacer(Modifier.height(12.dp))
            bookmarkedLessons.forEach { lesson ->
                LessonCard(
                    lesson = lesson,
                    completed = lesson.id in completedIds,
                    bookmarked = true,
                    language = student?.language ?: "en",
                    onClick = { onLesson(lesson) },
                    onBookmark = { viewModel.toggleBookmark(lesson.id, true) }
                )
                Spacer(Modifier.height(14.dp))
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}

/**
 * Subject-coloured lesson card: Canvas art panel, meta pills, difficulty
 * pill, bookmark disc and a completed check. Shared by Home and Lessons.
 */
@Composable
fun LessonCard(
    lesson: LessonEntity,
    completed: Boolean,
    bookmarked: Boolean,
    language: String,
    onClick: () -> Unit,
    onBookmark: () -> Unit,
    modifier: Modifier = Modifier,
    featured: Boolean = false
) {
    val style = subjectStyle(lesson.subject)
    val (difficultyInk, difficultyBg) = difficultyColors(lesson.difficulty)
    ChunkySurface(
        modifier = modifier.fillMaxWidth(),
        container = MaterialTheme.colorScheme.surface,
        radius = 28.dp,
        shadowOffset = if (featured) 6.dp else 5.dp,
        onClick = onClick,
        contentDescription = "${lesson.subject} lesson: ${lesson.title}" +
            if (completed) ", completed" else ""
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max)) {
            // Art panel.
            Box(
                Modifier
                    .width(if (featured) 118.dp else 104.dp)
                    .fillMaxHeight()
                    .heightIn(min = if (featured) 168.dp else 148.dp)
                    .background(style.container)
            ) {
                DecorativeBackdrop(Modifier.matchParentSize(), tint = style.accent)
                SubjectArt(
                    lesson.subject,
                    Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                )
                if (completed) {
                    Box(
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .size(30.dp)
                            .background(EduNovaColors.Green, CircleShape)
                            .border(2.dp, chunkyBorderColor(), CircleShape)
                            .semantics { contentDescription = "Completed" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            // Text column.
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PillTag(
                        text = lesson.subject,
                        container = style.container,
                        contentColor = if (isSystemInDarkTheme()) style.accent else style.deep,
                        icon = style.icon
                    )
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onBookmark)
                            .semantics {
                                contentDescription =
                                    if (bookmarked) "Remove bookmark" else "Bookmark lesson"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = null,
                            tint = if (bookmarked) EduNovaColors.AmberDeep
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    lesson.title,
                    style = if (featured) MaterialTheme.typography.titleLarge
                    else MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    if (language == "hi") lesson.summaryHi else lesson.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PillTag(
                        text = "Class ${lesson.grade}",
                        container = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        icon = Icons.Filled.School
                    )
                    PillTag(
                        text = "${lesson.durationMinutes} min",
                        container = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        icon = Icons.Filled.Schedule
                    )
                    PillTag(
                        text = lesson.difficulty.lowercase()
                            .replaceFirstChar { it.uppercase() },
                        container = difficultyBg,
                        contentColor = difficultyInk,
                        icon = Icons.Filled.TrendingUp
                    )
                }
            }
        }
    }
}

package com.edunova.ui

import android.speech.tts.TextToSpeech
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.edunova.data.LessonEntity
import java.util.Locale

@Composable
fun LessonsScreen(
    viewModel: EduNovaViewModel,
    modifier: Modifier = Modifier,
    onLesson: (LessonEntity) -> Unit
) {
    val student by viewModel.student.collectAsState()
    val lessons by viewModel.lessons.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    var query by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf<String?>(null) }
    var grade by remember { mutableStateOf<Int?>(null) }
    var bookmarksOnly by remember { mutableStateOf(false) }

    val completedIds = progress.filter { it.completed }.map { it.lessonId }.toSet()
    val subjects = lessons.map { it.subject }.distinct()
    val grades = lessons.map { it.grade }.distinct().sorted()

    val filtered = lessons.filter { lesson ->
        val q = query.trim().lowercase()
        (q.isEmpty() || lesson.title.lowercase().contains(q) ||
            lesson.subject.lowercase().contains(q) || lesson.summary.lowercase().contains(q)) &&
            (subject == null || lesson.subject == subject) &&
            (grade == null || lesson.grade == grade) &&
            (!bookmarksOnly || bookmarks.any { it.lessonId == lesson.id })
    }

    Column(modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Lessons", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Downloaded pack · ${lessons.size} lessons · no internet needed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            PillTag(
                text = "${completedIds.size}/${lessons.size} done",
                container = if (isSystemInDarkTheme()) Color(0xFF0E3A28) else Color(0xFFDDF3E6),
                contentColor = if (isSystemInDarkTheme()) Color(0xFF7BD8AE) else EduNovaColors.GreenDeep,
                icon = Icons.Filled.CheckCircle
            )
        }
        Spacer(Modifier.height(16.dp))
        EduNovaTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Search lessons",
            leadingIcon = Icons.Filled.Search
        )
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChunkyChip(
                label = "All subjects",
                selected = subject == null,
                onClick = { subject = null }
            )
            subjects.forEach { s ->
                val style = subjectStyle(s)
                ChunkyChip(
                    label = s,
                    selected = subject == s,
                    onClick = { subject = if (subject == s) null else s },
                    selectedContainer = style.deep,
                    dotColor = style.accent
                )
            }
            ChunkyChip(
                label = "Bookmarked",
                selected = bookmarksOnly,
                onClick = { bookmarksOnly = !bookmarksOnly },
                selectedContainer = EduNovaColors.AmberDeep,
                icon = Icons.Filled.Bookmark
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChunkyChip(
                label = "All classes",
                selected = grade == null,
                onClick = { grade = null },
                selectedContainer = EduNovaColors.Teal
            )
            grades.forEach { g ->
                ChunkyChip(
                    label = "Class $g",
                    selected = grade == g,
                    onClick = { grade = if (grade == g) null else g },
                    selectedContainer = EduNovaColors.Teal
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        if (filtered.isEmpty()) {
            ChunkySurface(
                modifier = Modifier.fillMaxWidth(),
                container = MaterialTheme.colorScheme.surface,
                radius = 28.dp,
                contentPadding = PaddingValues(8.dp)
            ) {
                EmptyState(
                    kind = EmptyArtKind.SEARCH,
                    title = "No lessons match",
                    message = "Try a different search, or clear the filters to see the whole pack.",
                    actionLabel = "Clear filters",
                    onAction = {
                        query = ""
                        subject = null
                        grade = null
                        bookmarksOnly = false
                    }
                )
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            items(filtered, key = { it.id }) { lesson ->
                LessonCard(
                    lesson = lesson,
                    completed = lesson.id in completedIds,
                    bookmarked = bookmarks.any { it.lessonId == lesson.id },
                    language = student?.language ?: "en",
                    onClick = { onLesson(lesson) },
                    onBookmark = {
                        viewModel.toggleBookmark(
                            lesson.id,
                            bookmarks.any { it.lessonId == lesson.id }
                        )
                    },
                    modifier = Modifier.animateItem()
                )
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun LessonDetailScreen(
    viewModel: EduNovaViewModel,
    lesson: LessonEntity,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onQuiz: () -> Unit
) {
    val student by viewModel.student.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    val context = LocalContext.current
    val lessonProgress = progress.firstOrNull { it.lessonId == lesson.id }
    val bookmarked = bookmarks.any { it.lessonId == lesson.id }
    var speaking by remember { mutableStateOf(false) }
    val style = subjectStyle(lesson.subject)
    val (difficultyInk, difficultyBg) = difficultyColors(lesson.difficulty)

    // Language is (re)set right before speaking, once the engine is ready.
    val tts = remember { TextToSpeech(context) { } }
    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    Column(modifier.fillMaxSize()) {
        ChunkyTopBar(title = lesson.subject, onBack = onBack) {
            ChunkyIconButton(
                icon = if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                contentDescription = if (bookmarked) "Remove bookmark" else "Bookmark lesson",
                onClick = { viewModel.toggleBookmark(lesson.id, bookmarked) },
                container = if (bookmarked) Color(0xFFFDEBC8)
                else MaterialTheme.colorScheme.surface,
                tint = if (bookmarked) EduNovaColors.AmberDeep
                else MaterialTheme.colorScheme.onSurface
            )
        }
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            // Subject hero band with the big illustration.
            ChunkySurface(
                modifier = Modifier.fillMaxWidth().fadeSlideIn(),
                container = style.container,
                radius = 32.dp,
                shadowOffset = 6.dp
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(style.container, style.accent.copy(alpha = 0.35f))
                                )
                            )
                    )
                    DecorativeBackdrop(Modifier.matchParentSize(), tint = style.accent)
                    SubjectArt(
                        lesson.subject,
                        Modifier
                            .size(190.dp)
                            .align(Alignment.Center)
                            .padding(18.dp)
                    )
                    PillTag(
                        text = lesson.subject,
                        container = MaterialTheme.colorScheme.surface,
                        contentColor = if (isSystemInDarkTheme()) style.accent else style.deep,
                        icon = style.icon,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                    )
                    if (lessonProgress?.completed == true) {
                        Row(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(14.dp)
                                .background(EduNovaColors.Green, RoundedCornerShape(50))
                                .border(2.dp, chunkyBorderColor(), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "Completed",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                lesson.title,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.fadeSlideIn(60)
            )
            Spacer(Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fadeSlideIn(100)
            ) {
                PillTag(
                    text = "Class ${lesson.grade}",
                    container = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    icon = Icons.Filled.School
                )
                PillTag(
                    text = lesson.difficulty.lowercase()
                        .replaceFirstChar { it.uppercase() },
                    container = difficultyBg,
                    contentColor = difficultyInk,
                    icon = Icons.Filled.TrendingUp
                )
                PillTag(
                    text = "${lesson.durationMinutes} min",
                    container = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    icon = Icons.Filled.Schedule
                )
            }

            Spacer(Modifier.height(18.dp))
            // Summary card in the subject tint.
            ChunkySurface(
                modifier = Modifier.fillMaxWidth().fadeSlideIn(140),
                container = style.container,
                radius = 26.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column {
                    Text(
                        "In short",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSystemInDarkTheme()) style.accent else style.deep
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (student?.language == "hi") lesson.summaryHi else lesson.summary,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (student?.language == "hi") {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            lesson.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            ChunkyButton(
                text = if (speaking) "Stop listening" else "Listen to this lesson",
                onClick = {
                    if (speaking) {
                        tts.stop()
                        speaking = false
                    } else {
                        tts.language = if (student?.language == "hi") Locale("hi", "IN")
                        else Locale("en", "IN")
                        val toRead = lesson.title + ". " +
                            (if (student?.language == "hi") lesson.summaryHi else lesson.summary) +
                            ". " + lesson.content
                        tts.speak(toRead, TextToSpeech.QUEUE_FLUSH, null, "lesson-${lesson.id}")
                        speaking = true
                    }
                },
                modifier = Modifier.fillMaxWidth().fadeSlideIn(180),
                container = EduNovaColors.Amber,
                contentColor = EduNovaColors.Ink,
                icon = if (speaking) Icons.Filled.Stop else Icons.Filled.Headphones
            )
            if (speaking) {
                Spacer(Modifier.height(12.dp))
                EqualizerBars(
                    color = style.accent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                )
            }

            Spacer(Modifier.height(20.dp))
            ChunkySurface(
                modifier = Modifier.fillMaxWidth().fadeSlideIn(220),
                container = MaterialTheme.colorScheme.surface,
                radius = 28.dp,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column {
                    lesson.content.split("\n\n").forEachIndexed { index, paragraph ->
                        if (index > 0) Spacer(Modifier.height(14.dp))
                        Text(
                            paragraph.trim(),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            if (lessonProgress != null && lessonProgress.attempts > 0) {
                Spacer(Modifier.height(16.dp))
                ChunkySurface(
                    modifier = Modifier.fillMaxWidth(),
                    container = MaterialTheme.colorScheme.surface,
                    radius = 26.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconDisc(
                            icon = Icons.Filled.WorkspacePremium,
                            container = Color(0xFFFDEBC8),
                            tint = EduNovaColors.AmberDeep,
                            size = 52.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Your best quiz score",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "${lessonProgress.attempts} attempt(s) so far",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "${(lessonProgress.bestScoreFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = EduNovaColors.GreenDeep
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    ChunkyProgressBar(
                        progress = lessonProgress.bestScoreFraction.toFloat(),
                        color = EduNovaColors.Green
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            if (lessonProgress?.completed != true) {
                ChunkySecondaryButton(
                    text = "Mark lesson complete (+20 XP)",
                    onClick = { viewModel.completeLesson(lesson.id) },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Filled.CheckCircle
                )
                Spacer(Modifier.height(12.dp))
            }
            ChunkyButton(
                text = "Take the quiz",
                onClick = onQuiz,
                modifier = Modifier.fillMaxWidth(),
                container = EduNovaColors.Coral,
                icon = Icons.Filled.Quiz
            )
            Spacer(Modifier.height(30.dp))
        }
    }
}

/** Animated equalizer shown while text-to-speech is reading aloud. */
@Composable
private fun EqualizerBars(color: Color, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "equalizer")
    val phases = listOf(0, 140, 280, 90, 210, 40, 320, 170)
    val heights = phases.mapIndexed { index, delay ->
        transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 480, delayMillis = delay),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eq$index"
        )
    }
    Canvas(modifier.clearAndSetSemantics { }) {
        val bars = heights.size
        val slot = size.width / bars
        val barWidth = slot * 0.45f
        heights.forEachIndexed { index, animated ->
            val barHeight = (size.height * animated.value).coerceAtLeast(6.dp.toPx())
            val x = slot * index + (slot - barWidth) / 2f
            val y = (size.height - barHeight) / 2f
            drawRoundRect(
                color = if (index % 2 == 0) color else EduNovaColors.Amber,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

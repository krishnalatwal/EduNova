package com.edunova.ui

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        Text("Lessons", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Downloaded pack · ${lessons.size} lessons · no internet needed",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("Search lessons") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = subject == null, onClick = { subject = null }, label = { Text("All subjects") })
            subjects.forEach { s ->
                FilterChip(
                    selected = subject == s,
                    onClick = { subject = if (subject == s) null else s },
                    label = { Text(s) }
                )
            }
            FilterChip(
                selected = bookmarksOnly,
                onClick = { bookmarksOnly = !bookmarksOnly },
                label = { Text("🔖 Bookmarked") }
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = grade == null, onClick = { grade = null }, label = { Text("All classes") })
            grades.forEach { g ->
                FilterChip(
                    selected = grade == g,
                    onClick = { grade = if (grade == g) null else g },
                    label = { Text("Class $g") }
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Text(
                "No lessons match. Try clearing search or filters.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 24.dp)
            )
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                    }
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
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

    // Language is (re)set right before speaking, once the engine is ready.
    val tts = remember { TextToSpeech(context) { } }
    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    Column(modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(lesson.subject, fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(onClick = { viewModel.toggleBookmark(lesson.id, bookmarked) }) {
                    Text(if (bookmarked) "🔖" else "🤍")
                }
            }
        )
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Text(lesson.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "Class ${lesson.grade} · ${lesson.difficulty.lowercase().replaceFirstChar { it.uppercase() }} · ${lesson.durationMinutes} min",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        if (student?.language == "hi") lesson.summaryHi else lesson.summary,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    if (student?.language == "hi") {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            lesson.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        if (speaking) {
                            tts.stop()
                            speaking = false
                        } else {
                            tts.language = if (student?.language == "hi") Locale("hi", "IN") else Locale("en", "IN")
                            val toRead = lesson.title + ". " +
                                (if (student?.language == "hi") lesson.summaryHi else lesson.summary) +
                                ". " + lesson.content
                            tts.speak(toRead, TextToSpeech.QUEUE_FLUSH, null, "lesson-${lesson.id}")
                            speaking = true
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(if (speaking) "⏹ Stop listening" else "🎙️ Listen") }
            }
            Spacer(Modifier.height(16.dp))
            lesson.content.split("\n\n").forEach { paragraph ->
                Text(
                    paragraph.trim(),
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(12.dp))
            }

            if (lessonProgress != null && lessonProgress.attempts > 0) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Your best quiz score", fontWeight = FontWeight.SemiBold)
                        Text(
                            "${(lessonProgress.bestScoreFraction * 100).toInt()}% · ${lessonProgress.attempts} attempt(s)",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            if (lessonProgress?.completed != true) {
                OutlinedButton(
                    onClick = { viewModel.completeLesson(lesson.id) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Mark lesson complete (+20 XP)") }
                Spacer(Modifier.height(8.dp))
            }
            Button(
                onClick = onQuiz,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Take the quiz") }
            Spacer(Modifier.height(24.dp))
        }
    }
}

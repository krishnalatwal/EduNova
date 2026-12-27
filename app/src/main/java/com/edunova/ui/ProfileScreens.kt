package com.edunova.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.edunova.data.QuizQuestionEntity

@Composable
fun ProfileScreen(
    viewModel: EduNovaViewModel,
    modifier: Modifier = Modifier,
    onHelp: () -> Unit,
    onParent: () -> Unit
) {
    val student by viewModel.student.collectAsState()
    val hasKey by viewModel.hasApiKey.collectAsState()
    var name by remember(student?.id) { mutableStateOf(student?.name ?: "") }
    var grade by remember(student?.id) { mutableIntStateOf(student?.grade ?: 6) }
    var language by remember(student?.id) { mutableStateOf(student?.language ?: "en") }
    var apiKey by remember { mutableStateOf("") }
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("Profile & settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name, onValueChange = { name = it },
            label = { Text("Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Text("Class", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (5..10).forEach { g ->
                FilterChip(
                    selected = grade == g,
                    onClick = { grade = g },
                    label = { Text("Class $g") }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Summary language", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = language == "en", onClick = { language = "en" }, label = { Text("English") })
            FilterChip(selected = language == "hi", onClick = { language = "hi" }, label = { Text("हिन्दी") })
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { viewModel.updateProfile(name, grade, language) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save profile") }

        Spacer(Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))
        Text("Online tutor (optional)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(
            if (hasKey) "A Groq API key is saved securely on this device. The tutor can answer open-ended questions."
            else "EduNova works fully offline. To unlock open-ended tutor answers, paste your own free Groq API key (console.groq.com). It is encrypted on this device and never shared.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = apiKey, onValueChange = { apiKey = it },
            label = { Text("Groq API key") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    viewModel.saveApiKey(apiKey)
                    apiKey = ""
                },
                enabled = apiKey.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) { Text("Save key") }
            if (hasKey) {
                OutlinedButton(
                    onClick = { viewModel.saveApiKey("") },
                    modifier = Modifier.weight(1f)
                ) { Text("Remove key") }
            }
        }

        Spacer(Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onParent, modifier = Modifier.fillMaxWidth()) { Text("Parent / teacher view") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onHelp, modifier = Modifier.fillMaxWidth()) { Text("Help & FAQ") }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Reset progress", color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "EduNova 2.0.0 · Student project revived to production, 2026.\n" +
                "Offline-first. No account, no ads, no tracking.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset progress?") },
            text = { Text("XP, streaks, badges, bookmarks and quiz history will be cleared. Lessons stay downloaded.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetAll()
                    confirmReset = false
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevisionScreen(
    viewModel: EduNovaViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val lessons by viewModel.lessons.collectAsState()
    val progress by viewModel.progress.collectAsState()
    var cards by remember { mutableStateOf<List<Pair<String, QuizQuestionEntity>>>(emptyList()) }
    var index by remember { mutableIntStateOf(0) }
    var revealed by remember { mutableStateOf(false) }

    // Revision deck: questions from attempted/completed lessons first,
    // otherwise the whole pack. Shuffled once per visit.
    LaunchedEffect(lessons, progress) {
        if (lessons.isEmpty() || cards.isNotEmpty()) return@LaunchedEffect
        val attemptedIds = progress.filter { it.attempts > 0 || it.completed }
            .map { it.lessonId }.toSet()
        val source = lessons.filter { it.id in attemptedIds }.ifEmpty { lessons }
        val loaded = mutableListOf<Pair<String, QuizQuestionEntity>>()
        source.forEach { lesson ->
            viewModel.loadQuestions(lesson.id) { questions ->
                loaded += questions.map { lesson.title to it }
                cards = loaded.shuffled()
            }
        }
    }

    Column(modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Revision cards", fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )
        Column(Modifier.padding(16.dp)) {
            if (cards.isEmpty()) {
                Text(
                    "Loading revision cards…",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val (lessonTitle, card) = cards[index % cards.size]
                Text(
                    "Card ${(index % cards.size) + 1} of ${cards.size} · $lessonTitle",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Card(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp)
                        .clickable { revealed = !revealed }
                ) {
                    Column(
                        Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            card.question,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(20.dp))
                        if (revealed) {
                            Text(
                                "Answer: ${card.options[card.correctIndex]}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                card.explanation,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                "Tap card to reveal the answer",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            index = (index - 1 + cards.size) % cards.size
                            revealed = false
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Previous") }
                    Button(
                        onClick = {
                            index = (index + 1) % cards.size
                            revealed = false
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Next card") }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    val faqs = listOf(
        "Does EduNova need internet?" to
            "No. Lessons, quizzes, revision, progress and the offline tutor all work without internet. Only the optional online tutor uses network, and only with your own API key.",
        "How do I earn XP?" to
            "Complete a lesson (+20 XP, first time) and take quizzes (+5 XP per correct answer, +15 bonus for a perfect score). XP raises your level and unlocks badges.",
        "How does the streak work?" to
            "Study on consecutive days — complete a lesson or take a quiz each day. Miss a day and the streak restarts.",
        "What is the recommended level?" to
            "EduNova looks at your recent quiz scores and suggests Beginner, Intermediate or Advanced lessons. It is a simple, transparent rule — not a hidden AI model.",
        "How do I listen to a lesson?" to
            "Open a lesson and tap Listen. Your phone reads it aloud in English or Hindi (summary language from your profile).",
        "What is the Groq API key for?" to
            "Optional. Without it, the tutor answers from your downloaded lessons. With your own free key from console.groq.com, the tutor can answer open-ended questions. The key is encrypted on your device.",
        "Where is my data stored?" to
            "Only on this phone, in the app's local database. Nothing is uploaded, tracked or shared.",
        "Can parents see progress?" to
            "Yes — Progress → Parent view shows completion, scores, streaks, strongest and weakest subjects, generated on-device."
    )

    Column(modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Help & FAQ", fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            faqs.forEach { (question, answer) ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(question, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(answer, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

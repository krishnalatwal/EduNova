package com.edunova.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.edunova.data.QuizQuestionEntity
import com.edunova.domain.Gamification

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
    val xp = student?.xp ?: 0
    val level = Gamification.levelForXp(xp)

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        Text("Profile & settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(18.dp))

        // Profile hero.
        ChunkySurface(
            modifier = Modifier.fillMaxWidth().fadeSlideIn(),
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
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AvatarDisc(student?.name ?: "Student", size = 84.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        student?.name ?: "Student",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        "Class ${student?.grade} · " +
                            if (student?.language == "hi") "हिन्दी summaries"
                            else "English summaries",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HeroPill(Icons.Filled.Bolt, "$xp XP")
                        HeroPill(Icons.Filled.School, "Level $level")
                        Row(
                            Modifier
                                .background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
                                .border(1.5.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StreakFlame(size = 18.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "${student?.streak ?: 0} days",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(title = "Edit profile")
        Spacer(Modifier.height(12.dp))
        ChunkySurface(
            modifier = Modifier.fillMaxWidth(),
            container = MaterialTheme.colorScheme.surface,
            radius = 28.dp,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column {
                EduNovaTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Name",
                    leadingIcon = Icons.Filled.Person
                )
                Spacer(Modifier.height(16.dp))
                Text("Class", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    (5..10).forEach { g ->
                        ChunkyChip(
                            label = "Class $g",
                            selected = grade == g,
                            onClick = { grade = g }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Summary language", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ChunkyChip(
                        label = "English",
                        selected = language == "en",
                        onClick = { language = "en" },
                        selectedContainer = EduNovaColors.Teal,
                        icon = Icons.Filled.Translate
                    )
                    ChunkyChip(
                        label = "हिन्दी",
                        selected = language == "hi",
                        onClick = { language = "hi" },
                        selectedContainer = EduNovaColors.AmberDeep,
                        icon = Icons.Filled.Translate
                    )
                }
                Spacer(Modifier.height(18.dp))
                ChunkyButton(
                    text = "Save profile",
                    onClick = { viewModel.updateProfile(name, grade, language) },
                    modifier = Modifier.fillMaxWidth(),
                    container = EduNovaColors.Indigo,
                    icon = Icons.Filled.CheckCircle
                )
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(
            title = "Online tutor (optional)",
            subtitle = if (hasKey) {
                "A Groq API key is saved securely on this device. " +
                    "The tutor can answer open-ended questions."
            } else {
                "EduNova works fully offline. To unlock open-ended tutor answers, " +
                    "paste your own free Groq API key (console.groq.com). " +
                    "It is encrypted on this device and never shared."
            }
        )
        Spacer(Modifier.height(12.dp))
        ChunkySurface(
            modifier = Modifier.fillMaxWidth(),
            container = MaterialTheme.colorScheme.surface,
            radius = 28.dp,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconDisc(
                        icon = Icons.Filled.SmartToy,
                        container = if (isSystemInDarkTheme()) Color(0xFF2A2560)
                        else Color(0xFFE4E1FF),
                        tint = EduNovaColors.Indigo,
                        size = 48.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (hasKey) "Online tutor is on" else "Offline tutor is active",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            if (hasKey) "Answers grounded in your lessons, plus open-ended help."
                            else "Answers come from your downloaded lessons.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    PillTag(
                        text = if (hasKey) "Online" else "Offline",
                        container = if (hasKey) {
                            if (isSystemInDarkTheme()) Color(0xFF0E3A28) else Color(0xFFDDF3E6)
                        } else {
                            if (isSystemInDarkTheme()) Color(0xFF4A3408) else Color(0xFFFDEBC8)
                        },
                        contentColor = if (hasKey) {
                            if (isSystemInDarkTheme()) Color(0xFF7BD8AE) else EduNovaColors.GreenDeep
                        } else {
                            if (isSystemInDarkTheme()) EduNovaColors.Amber else EduNovaColors.AmberDeep
                        },
                        icon = if (hasKey) Icons.Filled.Wifi else Icons.Filled.WifiOff
                    )
                }
                Spacer(Modifier.height(16.dp))
                EduNovaTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = "Groq API key",
                    leadingIcon = Icons.Filled.Key,
                    isPassword = true
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChunkyButton(
                        text = "Save key",
                        onClick = {
                            viewModel.saveApiKey(apiKey)
                            apiKey = ""
                        },
                        modifier = Modifier.weight(1f),
                        container = EduNovaColors.Teal,
                        icon = Icons.Filled.VpnKey,
                        enabled = apiKey.isNotBlank()
                    )
                    if (hasKey) {
                        ChunkySecondaryButton(
                            text = "Remove key",
                            onClick = { viewModel.saveApiKey("") },
                            modifier = Modifier.weight(1f),
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        "Encrypted with Android Keystore. Never leaves this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        ChunkySurface(
            modifier = Modifier.fillMaxWidth(),
            container = MaterialTheme.colorScheme.surface,
            radius = 28.dp,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Column {
                SettingsRow(
                    icon = Icons.Filled.Groups,
                    accent = EduNovaColors.Teal,
                    title = "Parent / teacher view",
                    subtitle = "Completion, scores and subject snapshot",
                    onClick = onParent
                )
                SettingsRow(
                    icon = Icons.Filled.Help,
                    accent = EduNovaColors.Indigo,
                    title = "Help & FAQ",
                    subtitle = "XP, streaks, offline mode and privacy",
                    onClick = onHelp
                )
            }
        }

        Spacer(Modifier.height(22.dp))
        ChunkySurface(
            modifier = Modifier.fillMaxWidth(),
            container = if (isSystemInDarkTheme()) Color(0xFF3A1A14) else Color(0xFFFFE4DE),
            radius = 28.dp,
            borderColor = EduNovaColors.CoralDeep,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column {
                Text(
                    "Danger zone",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isSystemInDarkTheme()) Color(0xFFFFC9BE) else EduNovaColors.CoralDeep
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Resetting clears XP, streaks, badges, bookmarks and quiz " +
                        "history. Lessons stay downloaded.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                ChunkyButton(
                    text = "Reset progress",
                    onClick = { confirmReset = true },
                    modifier = Modifier.fillMaxWidth(),
                    container = EduNovaColors.Coral,
                    icon = Icons.Filled.DeleteOutline
                )
            }
        }

        Spacer(Modifier.height(22.dp))
        Text(
            "EduNova 2.0.0 · Student project revived to production, 2026.\n" +
                "Offline-first. No account, no ads, no tracking.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(30.dp))
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Reset progress?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    "XP, streaks, badges, bookmarks and quiz history will be " +
                        "cleared. Lessons stay downloaded."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetAll()
                    confirmReset = false
                }) {
                    Text(
                        "Reset",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun HeroPill(icon: ImageVector, text: String) {
    Row(
        Modifier
            .background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
            .border(1.5.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, color = Color.White)
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = title }
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconDisc(icon, accent.copy(alpha = 0.16f), accent, size = 50.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private val flashcardPalette = listOf(
    EduNovaColors.Indigo, EduNovaColors.Teal, EduNovaColors.Coral,
    EduNovaColors.AmberDeep, EduNovaColors.Violet, EduNovaColors.Sky
)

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
        ChunkyTopBar(title = "Revision cards", onBack = onBack) {
            if (cards.isNotEmpty()) {
                PillTag(
                    text = "${(index % cards.size) + 1} / ${cards.size}",
                    container = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            if (cards.isEmpty()) {
                ChunkySurface(
                    modifier = Modifier.fillMaxWidth(),
                    container = MaterialTheme.colorScheme.surface,
                    radius = 28.dp,
                    contentPadding = PaddingValues(8.dp)
                ) {
                    EmptyState(
                        kind = EmptyArtKind.CARDS,
                        title = "Shuffling your cards…",
                        message = "Revision cards are built from your lesson quizzes."
                    )
                }
            } else {
                val (lessonTitle, card) = cards[index % cards.size]
                val accent = flashcardPalette[(index % cards.size) % flashcardPalette.size]
                SegmentedProgress(
                    total = cards.size.coerceAtMost(24),
                    completed = ((index % cards.size) + 1)
                        .coerceAtMost(cards.size.coerceAtMost(24)),
                    color = accent
                )
                Spacer(Modifier.height(18.dp))

                // 3D flip card.
                val rotation by animateFloatAsState(
                    targetValue = if (revealed) 180f else 0f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 190f),
                    label = "cardFlip"
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 330.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 14f * density
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                        }
                ) {
                    if (rotation <= 90f) {
                        FlashcardFace(
                            accent = accent,
                            lessonTitle = lessonTitle,
                            headline = card.question,
                            body = null,
                            hint = "Tap card to reveal the answer",
                            isAnswer = false,
                            onClick = { revealed = true }
                        )
                    } else {
                        Box(
                            Modifier.graphicsLayer { rotationY = 180f }
                        ) {
                            FlashcardFace(
                                accent = EduNovaColors.Green,
                                lessonTitle = lessonTitle,
                                headline = card.options[card.correctIndex],
                                body = card.explanation,
                                hint = "Tap card to see the question again",
                                isAnswer = true,
                                onClick = { revealed = false }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChunkySecondaryButton(
                        text = "Previous",
                        onClick = {
                            index = (index - 1 + cards.size) % cards.size
                            revealed = false
                        },
                        modifier = Modifier.weight(1f),
                        icon = Icons.AutoMirrored.Filled.ArrowBack
                    )
                    ChunkyButton(
                        text = "Next card",
                        onClick = {
                            index = (index + 1) % cards.size
                            revealed = false
                        },
                        modifier = Modifier.weight(1f),
                        container = EduNovaColors.Indigo,
                        trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "Cards come from lessons you have attempted first, " +
                        "then the whole pack.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun FlashcardFace(
    accent: Color,
    lessonTitle: String,
    headline: String,
    body: String?,
    hint: String,
    isAnswer: Boolean,
    onClick: () -> Unit
) {
    ChunkySurface(
        modifier = Modifier.fillMaxWidth(),
        container = MaterialTheme.colorScheme.surface,
        radius = 32.dp,
        shadowOffset = 7.dp,
        onClick = onClick,
        contentDescription = (if (isAnswer) "Answer: " else "Question: ") +
            headline + ". " + hint
    ) {
        Box {
            DecorativeBackdrop(Modifier.matchParentSize(), tint = accent)
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 330.dp)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                PillTag(
                    text = lessonTitle,
                    container = accent.copy(alpha = 0.16f),
                    contentColor = if (isSystemInDarkTheme()) {
                        MaterialTheme.colorScheme.onSurface
                    } else accent
                )
                Spacer(Modifier.height(18.dp))
                if (isAnswer) {
                    IconDisc(
                        icon = Icons.Filled.CheckCircle,
                        container = EduNovaColors.Green,
                        tint = Color.White,
                        size = 54.dp
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "Answer",
                        style = MaterialTheme.typography.labelLarge,
                        color = EduNovaColors.GreenDeep
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Text(
                    headline,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                if (body != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Flip,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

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
            "Yes — Progress, then Parent view shows completion, scores, streaks, strongest and weakest subjects, generated on-device."
    )
    val faqIcons = listOf(
        Icons.Filled.WifiOff, Icons.Filled.Bolt, Icons.Filled.CalendarMonth,
        Icons.Filled.TrendingUp, Icons.Filled.Headphones, Icons.Filled.Key,
        Icons.Filled.Lock, Icons.Filled.Groups
    )
    var expandedIndex by remember { mutableIntStateOf(0) }

    Column(modifier.fillMaxSize()) {
        ChunkyTopBar(title = "Help & FAQ", onBack = onBack)
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChunkySurface(
                modifier = Modifier.fillMaxWidth(),
                container = MaterialTheme.colorScheme.primaryContainer,
                radius = 28.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(64.dp)
                            .background(MaterialTheme.colorScheme.surface, CircleShape)
                            .border(2.dp, chunkyBorderColor(), CircleShape)
                            .padding(9.dp)
                    ) {
                        BotArt(Modifier.fillMaxSize())
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Questions? Start here.",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "Tap a question to expand the answer.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            faqs.forEachIndexed { index, (question, answer) ->
                val expanded = expandedIndex == index
                ChunkySurface(
                    modifier = Modifier.fillMaxWidth(),
                    container = MaterialTheme.colorScheme.surface,
                    radius = 24.dp,
                    shadowOffset = 4.dp,
                    onClick = { expandedIndex = if (expanded) -1 else index },
                    contentDescription = question +
                        if (expanded) ", expanded" else ", tap to expand"
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconDisc(
                                icon = faqIcons[index % faqIcons.size],
                                container = flashcardPalette[index % flashcardPalette.size]
                                    .copy(alpha = 0.16f),
                                tint = flashcardPalette[index % flashcardPalette.size],
                                size = 44.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                question,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                if (expanded) Icons.Filled.ExpandLess
                                else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AnimatedVisibility(
                            visible = expanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    answer,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}


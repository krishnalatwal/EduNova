package com.edunova.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.edunova.data.LessonEntity
import com.edunova.data.QuizQuestionEntity
import com.edunova.domain.QuizEngine
import kotlin.math.roundToInt

/**
 * Quiz with immediate answer feedback: tapping an option reveals the
 * correct answer (green pop / red shake + explanation) before moving on.
 * Scoring is unchanged — answers are collected exactly as before and
 * submitted through the ViewModel on the last question.
 */
@Composable
fun QuizScreen(
    viewModel: EduNovaViewModel,
    lesson: LessonEntity,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    var questions by remember { mutableStateOf<List<QuizQuestionEntity>?>(null) }
    val answers = remember { mutableStateListOf<Int>() }
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var revealed by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<QuizEngine.Result?>(null) }
    val style = subjectStyle(lesson.subject)

    LaunchedEffect(lesson.id) {
        viewModel.loadQuestions(lesson.id) { questions = it }
    }

    Column(modifier.fillMaxSize()) {
        ChunkyTopBar(title = "Quiz · ${lesson.subject}", onBack = onBack) {
            PillTag(
                text = lesson.title,
                container = style.container,
                contentColor = if (isSystemInDarkTheme()) style.accent else style.deep,
                icon = style.icon
            )
        }
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                val qs = questions
                when {
                    qs == null -> {
                        Spacer(Modifier.height(60.dp))
                        Column(
                            Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = EduNovaColors.Indigo)
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "Loading questions…",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    qs.isEmpty() -> {
                        ChunkySurface(
                            modifier = Modifier.fillMaxWidth(),
                            container = MaterialTheme.colorScheme.surface,
                            radius = 28.dp,
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            EmptyState(
                                kind = EmptyArtKind.CARDS,
                                title = "No quiz for this lesson yet",
                                message = "Head back and keep reading — the quiz pack is growing.",
                                actionLabel = "Back to lesson",
                                onAction = onBack
                            )
                        }
                    }
                    result != null -> QuizResult(
                        result = result!!,
                        questions = qs,
                        answers = answers,
                        onDone = onDone,
                        onBack = onBack
                    )
                    else -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Question ${index + 1} of ${qs.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            PillTag(
                                text = "+5 XP each",
                                container = if (isSystemInDarkTheme()) Color(0xFF4A3408)
                                else Color(0xFFFDEBC8),
                                contentColor = if (isSystemInDarkTheme()) EduNovaColors.Amber
                                else EduNovaColors.AmberDeep,
                                icon = Icons.Filled.Bolt
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        SegmentedProgress(
                            total = qs.size,
                            completed = index + if (revealed) 1 else 0,
                            color = style.accent
                        )
                        Spacer(Modifier.height(20.dp))

                        AnimatedContent(
                            targetState = index,
                            transitionSpec = {
                                (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { -it / 3 } + fadeOut())
                            },
                            label = "quizQuestion"
                        ) { questionIndex ->
                            val question = qs[questionIndex]
                            Column {
                                ChunkySurface(
                                    modifier = Modifier.fillMaxWidth(),
                                    container = style.container,
                                    radius = 28.dp,
                                    shadowOffset = 6.dp,
                                    contentPadding = PaddingValues(20.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        SubjectArt(
                                            lesson.subject,
                                            Modifier.size(64.dp)
                                        )
                                        Spacer(Modifier.width(14.dp))
                                        Text(
                                            question.question,
                                            style = MaterialTheme.typography.titleLarge,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(18.dp))
                                question.options.forEachIndexed { optionIndex, option ->
                                    AnswerOption(
                                        letter = 'A' + optionIndex,
                                        text = option,
                                        state = when {
                                            !revealed && selected == optionIndex ->
                                                OptionState.SELECTED
                                            revealed && optionIndex == question.correctIndex ->
                                                OptionState.CORRECT
                                            revealed && selected == optionIndex ->
                                                OptionState.WRONG
                                            revealed -> OptionState.DIMMED
                                            else -> OptionState.IDLE
                                        },
                                        accent = style.accent,
                                        onClick = {
                                            if (!revealed) {
                                                selected = optionIndex
                                                revealed = true
                                            }
                                        }
                                    )
                                    Spacer(Modifier.height(12.dp))
                                }

                                if (revealed) {
                                    val wasCorrect = selected == question.correctIndex
                                    ChunkySurface(
                                        modifier = Modifier.fillMaxWidth().fadeSlideIn(),
                                        container = if (wasCorrect) {
                                            if (isSystemInDarkTheme()) Color(0xFF0E3A28)
                                            else Color(0xFFDDF3E6)
                                        } else {
                                            if (isSystemInDarkTheme()) Color(0xFF4A211A)
                                            else Color(0xFFFFE4DE)
                                        },
                                        radius = 24.dp,
                                        contentPadding = PaddingValues(16.dp)
                                    ) {
                                        Row {
                                            IconDisc(
                                                icon = if (wasCorrect) Icons.Filled.Check
                                                else Icons.Filled.Lightbulb,
                                                container = if (wasCorrect) EduNovaColors.Green
                                                else EduNovaColors.Coral,
                                                tint = Color.White,
                                                size = 42.dp
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text(
                                                    if (wasCorrect) "Correct! Well done."
                                                    else "Not quite — here is why.",
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    question.explanation,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(16.dp))
                                }

                                ChunkyButton(
                                    text = when {
                                        !revealed -> "Pick an answer"
                                        index < qs.lastIndex -> "Next question"
                                        else -> "Finish quiz"
                                    },
                                    onClick = {
                                        if (answers.size == index) answers.add(selected)
                                        else answers[index] = selected
                                        selected = -1
                                        revealed = false
                                        if (index < qs.lastIndex) {
                                            index++
                                        } else {
                                            viewModel.submitQuiz(
                                                lesson.id,
                                                answers.toList()
                                            ) { result = it }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    container = EduNovaColors.Coral,
                                    trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                                    enabled = revealed
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(30.dp))
            }
            result?.let { r ->
                CelebrationOverlay(
                    modifier = Modifier.fillMaxSize(),
                    playKey = r
                )
            }
        }
    }
}

private enum class OptionState { IDLE, SELECTED, CORRECT, WRONG, DIMMED }

@Composable
private fun AnswerOption(
    letter: Char,
    text: String,
    state: OptionState,
    accent: Color,
    onClick: () -> Unit
) {
    val dark = isSystemInDarkTheme()
    val container = when (state) {
        OptionState.CORRECT -> if (dark) Color(0xFF14532D) else Color(0xFFC9F0DA)
        OptionState.WRONG -> if (dark) Color(0xFF5C2418) else Color(0xFFFFD9D2)
        OptionState.SELECTED -> if (dark) Color(0xFF322463) else Color(0xFFE4E1FF)
        else -> MaterialTheme.colorScheme.surface
    }
    val border = when (state) {
        OptionState.CORRECT -> EduNovaColors.GreenDeep
        OptionState.WRONG -> EduNovaColors.CoralDeep
        OptionState.SELECTED -> EduNovaColors.Indigo
        else -> chunkyBorderColor()
    }
    val letterBg = when (state) {
        OptionState.CORRECT -> EduNovaColors.Green
        OptionState.WRONG -> EduNovaColors.Coral
        OptionState.SELECTED -> EduNovaColors.Indigo
        else -> accent.copy(alpha = 0.18f)
    }
    val letterFg = when (state) {
        OptionState.CORRECT, OptionState.WRONG, OptionState.SELECTED -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }

    // Shake on wrong, pop on correct.
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state) {
        when (state) {
            OptionState.WRONG -> shake.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 420
                    0f at 0
                    -14f at 60
                    12f at 130
                    -9f at 200
                    7f at 270
                    -4f at 340
                    0f at 420
                }
            )
            else -> shake.snapTo(0f)
        }
    }
    val scale = springFloat(
        target = if (state == OptionState.CORRECT) 1.03f else 1f,
        label = "optionPop"
    )

    ChunkySurface(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(shake.value.roundToInt(), 0) }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (state == OptionState.DIMMED) 0.55f else 1f
            },
        container = container,
        radius = 22.dp,
        borderColor = border,
        borderWidth = if (state == OptionState.IDLE || state == OptionState.DIMMED) 2.dp else 3.dp,
        shadowOffset = 4.dp,
        onClick = onClick,
        contentDescription = "Option $letter: $text" + when (state) {
            OptionState.CORRECT -> ", correct answer"
            OptionState.WRONG -> ", your answer, incorrect"
            else -> ""
        }
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .background(letterBg, CircleShape)
                    .border(2.dp, chunkyBorderColor(), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                when (state) {
                    OptionState.CORRECT -> Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    OptionState.WRONG -> Icon(
                        Icons.Filled.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    else -> Text(
                        "$letter",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = letterFg
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (state == OptionState.CORRECT) FontWeight.Bold
                else FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuizResult(
    result: QuizEngine.Result,
    questions: List<QuizQuestionEntity>,
    answers: List<Int>,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        ChunkySurface(
            modifier = Modifier.fillMaxWidth().fadeSlideIn(),
            container = MaterialTheme.colorScheme.surface,
            radius = 32.dp,
            shadowOffset = 6.dp,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                XpRing(
                    progress = result.scoreFraction.toFloat(),
                    size = 140.dp,
                    strokeWidth = 15.dp,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${result.correct}/${result.total}",
                            style = MaterialTheme.typography.displaySmall
                        )
                        Text(
                            "correct",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    QuizEngine.gradeLabel(result.scoreFraction),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier
                        .background(
                            if (isSystemInDarkTheme()) Color(0xFF4A3408) else Color(0xFFFDEBC8),
                            RoundedCornerShape(50)
                        )
                        .border(2.dp, chunkyBorderColor(), RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .semantics { contentDescription = "${result.xpEarned} XP earned" },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = EduNovaColors.AmberDeep,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    AnimatedCounter(
                        value = result.xpEarned,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isSystemInDarkTheme()) EduNovaColors.Amber
                        else EduNovaColors.AmberDeep,
                        prefix = "+",
                        suffix = " XP earned"
                    )
                }
                if (result.isPerfect) {
                    Spacer(Modifier.height(12.dp))
                    PillTag(
                        text = "Perfect score badge unlocked",
                        container = if (isSystemInDarkTheme()) Color(0xFF0E3A28)
                        else Color(0xFFDDF3E6),
                        contentColor = if (isSystemInDarkTheme()) Color(0xFF7BD8AE)
                        else EduNovaColors.GreenDeep,
                        icon = Icons.Filled.Check
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(title = "Review your answers")
        Spacer(Modifier.height(12.dp))
        questions.forEachIndexed { i, question ->
            val chosen = answers.getOrElse(i) { -1 }
            val correct = chosen == question.correctIndex
            ChunkySurface(
                modifier = Modifier.fillMaxWidth(),
                container = if (correct) {
                    if (isSystemInDarkTheme()) Color(0xFF0E3A28) else Color(0xFFDDF3E6)
                } else {
                    if (isSystemInDarkTheme()) Color(0xFF4A211A) else Color(0xFFFFE4DE)
                },
                radius = 24.dp,
                shadowOffset = 4.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row {
                    IconDisc(
                        icon = if (correct) Icons.Filled.Check else Icons.Filled.Close,
                        container = if (correct) EduNovaColors.Green else EduNovaColors.Coral,
                        tint = Color.White,
                        size = 40.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(question.question, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        if (!correct && chosen in question.options.indices) {
                            Text(
                                "Your answer: ${question.options[chosen]}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "Correct: ${question.options[question.correctIndex]}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            question.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(8.dp))
        ChunkyButton(
            text = "See my progress",
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
            container = EduNovaColors.Indigo,
            icon = Icons.Filled.TrendingUp
        )
        Spacer(Modifier.height(12.dp))
        ChunkySecondaryButton(
            text = "Back to lesson",
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            icon = Icons.Filled.MenuBook
        )
    }
}

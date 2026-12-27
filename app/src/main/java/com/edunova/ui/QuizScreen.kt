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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edunova.data.LessonEntity
import com.edunova.data.QuizQuestionEntity
import com.edunova.domain.QuizEngine

@OptIn(ExperimentalMaterial3Api::class)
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
    var result by remember { mutableStateOf<QuizEngine.Result?>(null) }

    LaunchedEffect(lesson.id) {
        viewModel.loadQuestions(lesson.id) { questions = it }
    }

    Column(modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Quiz · ${lesson.title}", fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            val qs = questions
            when {
                qs == null -> Text("Loading questions…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                qs.isEmpty() -> Text(
                    "No quiz for this lesson yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                result != null -> {
                    val r = result!!
                    Text(
                        "${r.correct}/${r.total}",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(QuizEngine.gradeLabel(r.scoreFraction), style = MaterialTheme.typography.titleMedium)
                    Text(
                        "+${r.xpEarned} XP earned",
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(20.dp))
                    qs.forEachIndexed { i, question ->
                        val chosen = answers.getOrElse(i) { -1 }
                        val correct = chosen == question.correctIndex
                        Card(
                            Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (correct) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    (if (correct) "✅ " else "❌ ") + question.question,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (!correct && chosen in question.options.indices) {
                                    Text("Your answer: ${question.options[chosen]}")
                                }
                                Text("Correct: ${question.options[question.correctIndex]}")
                                Text(
                                    question.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onDone, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                        Text("See my progress")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text("Back to lesson")
                    }
                }
                else -> {
                    val question = qs[index]
                    Text(
                        "Question ${index + 1} of ${qs.size}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (index + 1).toFloat() / qs.size },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        question.question,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(16.dp))
                    question.options.forEachIndexed { optionIndex, option ->
                        val isSelected = selected == optionIndex
                        Card(
                            Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clickable { selected = optionIndex },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(Modifier.padding(16.dp)) {
                                Text(
                                    "${'A' + optionIndex}.  ",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(option, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (answers.size == index) answers.add(selected) else answers[index] = selected
                            selected = -1
                            if (index < qs.lastIndex) {
                                index++
                            } else {
                                viewModel.submitQuiz(lesson.id, answers.toList()) { result = it }
                            }
                        },
                        enabled = selected >= 0,
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(if (index < qs.lastIndex) "Next question" else "Finish quiz")
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

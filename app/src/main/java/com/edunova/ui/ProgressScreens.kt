package com.edunova.ui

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edunova.domain.AdaptiveEngine
import com.edunova.domain.Gamification

@Composable
fun ProgressScreen(
    viewModel: EduNovaViewModel,
    modifier: Modifier = Modifier,
    onParent: () -> Unit,
    onLeaderboard: () -> Unit
) {
    val student by viewModel.student.collectAsState()
    val lessons by viewModel.lessons.collectAsState()
    val progress by viewModel.progress.collectAsState()

    val completed = progress.count { it.completed }
    val badges = Gamification.earnedBadges(
        completedLessons = completed,
        hasPerfectQuiz = student?.hasPerfectQuiz == true,
        streak = student?.streak ?: 0,
        xp = student?.xp ?: 0
    )

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("My progress", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("XP", "${student?.xp ?: 0}", Modifier.weight(1f))
            StatCard("Level", "${Gamification.levelForXp(student?.xp ?: 0)}", Modifier.weight(1f))
            StatCard("Streak", "🔥 ${student?.streak ?: 0}", Modifier.weight(1f))
            StatCard("Lessons", "$completed/${lessons.size}", Modifier.weight(1f))
        }

        Spacer(Modifier.height(20.dp))
        Text("Subject mastery", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        lessons.map { it.subject }.distinct().forEach { subject ->
            val subjectLessons = lessons.filter { it.subject == subject }
            val scores = subjectLessons.mapNotNull { lesson ->
                progress.firstOrNull { it.lessonId == lesson.id && it.attempts > 0 }?.bestScoreFraction
            }
            val mastery = AdaptiveEngine.mastery(scores)
            Card(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Row {
                        Text(subject, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(
                            "${(mastery * 100).toInt()}% · ${AdaptiveEngine.masteryLabel(mastery)}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { mastery.toFloat() },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "${scores.size}/${subjectLessons.size} quizzes attempted",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("Badges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Gamification.Badge.entries.forEach { badge ->
            val earned = badge in badges
            Card(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (earned) "🏅" else "🔒", fontSize = 24.sp)
                    Spacer(Modifier.height(0.dp))
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(
                            badge.title,
                            fontWeight = FontWeight.SemiBold,
                            color = if (earned) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            badge.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onParent, modifier = Modifier.weight(1f)) { Text("Parent view") }
            OutlinedButton(onClick = onLeaderboard, modifier = Modifier.weight(1f)) { Text("Leaderboard") }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(
            Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentScreen(
    viewModel: EduNovaViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val student by viewModel.student.collectAsState()
    val lessons by viewModel.lessons.collectAsState()
    val progress by viewModel.progress.collectAsState()

    val completed = progress.filter { it.completed }
    val attempted = progress.filter { it.attempts > 0 }
    val avgBest = if (attempted.isEmpty()) 0.0 else attempted.map { it.bestScoreFraction }.average()
    val weakest = lessons.map { it.subject }.distinct()
        .map { subject ->
            val scores = lessons.filter { it.subject == subject }.mapNotNull { lesson ->
                progress.firstOrNull { it.lessonId == lesson.id && it.attempts > 0 }?.bestScoreFraction
            }
            subject to AdaptiveEngine.mastery(scores)
        }
        .filter { it.second > 0.0 }
        .minByOrNull { it.second }
    val strongest = lessons.map { it.subject }.distinct()
        .map { subject ->
            val scores = lessons.filter { it.subject == subject }.mapNotNull { lesson ->
                progress.firstOrNull { it.lessonId == lesson.id && it.attempts > 0 }?.bestScoreFraction
            }
            subject to AdaptiveEngine.mastery(scores)
        }
        .maxByOrNull { it.second }

    Column(modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Parent / teacher view", fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text(
                "How ${student?.name ?: "your child"} (Class ${student?.grade}) is doing",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    ParentRow("Lessons completed", "${completed.size} of ${lessons.size}")
                    ParentRow("Quizzes attempted", "${attempted.size}")
                    ParentRow("Average best score", "${(avgBest * 100).toInt()}%")
                    ParentRow("Current streak", "${student?.streak ?: 0} day(s)")
                    ParentRow("Total XP / Level", "${student?.xp ?: 0} XP · Level ${Gamification.levelForXp(student?.xp ?: 0)}")
                    strongest?.let { ParentRow("Strongest subject", "${it.first} (${(it.second * 100).toInt()}%)") }
                    weakest?.let { ParentRow("Needs practice", "${it.first} (${(it.second * 100).toInt()}%)") }
                }
            }
            Spacer(Modifier.height(16.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("How to help at home", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text("• Ask your child to explain one lesson aloud — teaching is the best revision.")
                    Text("• Short daily sessions beat long weekly ones; protect the streak.")
                    Text("• Celebrate badges and level-ups, not just marks.")
                    Text("• The app works fully offline; no data leaves this phone.")
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "This view is generated from on-device progress only. " +
                    "Nothing is uploaded or shared.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ParentRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    viewModel: EduNovaViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val student by viewModel.student.collectAsState()
    // Local, clearly-labelled demo classmates so the board feels alive offline.
    // A real leaderboard needs accounts + a backend (Supabase phase).
    val demoPeers = listOf(
        "Aarav" to 640, "Priya" to 580, "Kabir" to 470, "Ananya" to 390,
        "Rohan" to 310, "Sneha" to 240, "Vikram" to 160
    )
    val board = (demoPeers + ((student?.name ?: "You") to (student?.xp ?: 0)))
        .sortedByDescending { it.second }

    Column(modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Leaderboard", fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text(
                "Class leaderboard (demo classmates on this device — " +
                    "earn XP from lessons and quizzes to climb).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            board.forEachIndexed { index, (name, xp) ->
                val isYou = name == (student?.name ?: "You") && xp == (student?.xp ?: 0)
                Card(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            when (index) {
                                0 -> "🥇"
                                1 -> "🥈"
                                2 -> "🥉"
                                else -> "${index + 1}."
                            },
                            fontSize = 20.sp
                        )
                        Text(
                            if (isYou) "$name (you)" else name,
                            fontWeight = if (isYou) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f).padding(start = 12.dp)
                        )
                        Text("$xp XP", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

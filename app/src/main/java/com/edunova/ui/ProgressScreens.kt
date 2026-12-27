package com.edunova.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
    val xp = student?.xp ?: 0
    val level = Gamification.levelForXp(xp)
    val badges = Gamification.earnedBadges(
        completedLessons = completed,
        hasPerfectQuiz = student?.hasPerfectQuiz == true,
        streak = student?.streak ?: 0,
        xp = xp
    )
    val subjectMastery = lessons.map { it.subject }.distinct().map { subject ->
        val subjectLessons = lessons.filter { it.subject == subject }
        val scores = subjectLessons.mapNotNull { lesson ->
            progress.firstOrNull { it.lessonId == lesson.id && it.attempts > 0 }?.bestScoreFraction
        }
        Triple(subject, AdaptiveEngine.mastery(scores), scores.size to subjectLessons.size)
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        Text("My progress", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Every lesson and quiz moves these numbers.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))

        // Level hero (matches Home, with the full stat row beneath).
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
                        AnimatedCounter(
                            value = xp,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            suffix = " XP"
                        )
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
                        Spacer(Modifier.height(10.dp))
                        ChunkyProgressBar(
                            progress = Gamification.levelProgress(xp).toFloat(),
                            color = EduNovaColors.Amber,
                            trackColor = Color.White.copy(alpha = 0.28f),
                            height = 14.dp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${Gamification.xpForLevel(level + 1) - xp} XP to level ${level + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth().fadeSlideIn(60),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatTile(
                label = "Total XP",
                value = "$xp",
                icon = Icons.Filled.Bolt,
                container = Color(0xFFFDEBC8),
                tint = EduNovaColors.AmberDeep,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "Streak days",
                value = "${student?.streak ?: 0}",
                icon = Icons.Filled.CalendarMonth,
                container = Color(0xFFFFE4DE),
                tint = EduNovaColors.CoralDeep,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "Lessons done",
                value = "$completed/${lessons.size}",
                icon = Icons.Filled.MenuBook,
                container = Color(0xFFD8F3EC),
                tint = EduNovaColors.TealDeep,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "Badges",
                value = "${badges.size}/${Gamification.Badge.entries.size}",
                icon = Icons.Filled.EmojiEvents,
                container = Color(0xFFE4E1FF),
                tint = EduNovaColors.IndigoDeep,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(26.dp))
        SectionHeader(
            title = "Subject mastery",
            subtitle = "Average of your best quiz score in each subject. " +
                "The dashed line is your overall average.",
            modifier = Modifier.fadeSlideIn(120)
        )
        Spacer(Modifier.height(12.dp))
        ChunkySurface(
            modifier = Modifier.fillMaxWidth().fadeSlideIn(160),
            container = MaterialTheme.colorScheme.surface,
            radius = 28.dp,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
        ) {
            ProgressChart(
                entries = subjectMastery.map { (subject, mastery, _) ->
                    ChartEntry(subject, mastery.toFloat(), subjectStyle(subject).accent)
                }
            )
        }

        Spacer(Modifier.height(16.dp))
        subjectMastery.forEach { (subject, mastery, counts) ->
            val style = subjectStyle(subject)
            ChunkySurface(
                modifier = Modifier.fillMaxWidth(),
                container = MaterialTheme.colorScheme.surface,
                radius = 24.dp,
                shadowOffset = 4.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(56.dp)
                            .background(style.container, RoundedCornerShape(16.dp))
                            .border(2.dp, chunkyBorderColor(), RoundedCornerShape(16.dp))
                            .padding(7.dp)
                    ) {
                        SubjectArt(subject, Modifier.fillMaxSize())
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                subject,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                "${(mastery * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSystemInDarkTheme()) style.accent else style.deep
                            )
                        }
                        Spacer(Modifier.height(7.dp))
                        ChunkyProgressBar(
                            progress = mastery.toFloat(),
                            color = style.accent,
                            height = 13.dp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${AdaptiveEngine.masteryLabel(mastery)} · " +
                                "${counts.first}/${counts.second} quizzes attempted",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(14.dp))
        SectionHeader(
            title = "Badge shelf",
            subtitle = "${badges.size} of ${Gamification.Badge.entries.size} earned — " +
                "locked badges show what to aim for next."
        )
        Spacer(Modifier.height(12.dp))
        ChunkySurface(
            modifier = Modifier.fillMaxWidth(),
            container = MaterialTheme.colorScheme.surface,
            radius = 28.dp,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Column {
                BadgeShelf(badges)
                Spacer(Modifier.height(14.dp))
                Gamification.Badge.entries.forEach { badge ->
                    val earned = badge in badges
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconDisc(
                            icon = badgeIcon(badge),
                            container = if (earned) badgeColor(badge)
                            else MaterialTheme.colorScheme.surfaceVariant,
                            tint = if (earned) Color.White
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            size = 38.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                badge.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (earned) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                badge.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (earned) {
                            PillTag(
                                text = "Earned",
                                container = if (isSystemInDarkTheme()) Color(0xFF0E3A28)
                                else Color(0xFFDDF3E6),
                                contentColor = if (isSystemInDarkTheme()) Color(0xFF7BD8AE)
                                else EduNovaColors.GreenDeep
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChunkyButton(
                text = "Parent view",
                onClick = onParent,
                modifier = Modifier.weight(1f),
                container = EduNovaColors.Teal,
                icon = Icons.Filled.Groups
            )
            ChunkySecondaryButton(
                text = "Leaderboard",
                onClick = onLeaderboard,
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.EmojiEvents
            )
        }
        Spacer(Modifier.height(30.dp))
    }
}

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
    val subjectMastery = lessons.map { it.subject }.distinct()
        .map { subject ->
            val scores = lessons.filter { it.subject == subject }.mapNotNull { lesson ->
                progress.firstOrNull { it.lessonId == lesson.id && it.attempts > 0 }?.bestScoreFraction
            }
            subject to AdaptiveEngine.mastery(scores)
        }
    val weakest = subjectMastery.filter { it.second > 0.0 }.minByOrNull { it.second }
    val strongest = subjectMastery.maxByOrNull { it.second }

    Column(modifier.fillMaxSize()) {
        ChunkyTopBar(title = "Parent / teacher view", onBack = onBack)
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            // Student hero.
            ChunkySurface(
                modifier = Modifier.fillMaxWidth().fadeSlideIn(),
                container = EduNovaColors.Teal,
                radius = 32.dp,
                shadowOffset = 6.dp
            ) {
                Box {
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(EduNovaColors.Teal, EduNovaColors.Sky)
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
                        AvatarDisc(student?.name ?: "Student", size = 64.dp)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "How ${student?.name ?: "your child"} is doing",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                "Class ${student?.grade} · Level " +
                                    "${Gamification.levelForXp(student?.xp ?: 0)} · " +
                                    "${student?.xp ?: 0} XP",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        StreakPill(student?.streak ?: 0)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    label = "Lessons done",
                    value = "${completed.size}/${lessons.size}",
                    icon = Icons.Filled.MenuBook,
                    container = Color(0xFFD8F3EC),
                    tint = EduNovaColors.TealDeep,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Quizzes tried",
                    value = "${attempted.size}",
                    icon = Icons.Filled.Star,
                    container = Color(0xFFFDEBC8),
                    tint = EduNovaColors.AmberDeep,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Avg best score",
                    value = "${(avgBest * 100).toInt()}%",
                    icon = Icons.Filled.TrendingUp,
                    container = Color(0xFFE4E1FF),
                    tint = EduNovaColors.IndigoDeep,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader(title = "Subject snapshot")
            Spacer(Modifier.height(12.dp))
            strongest?.let { (subject, mastery) ->
                SubjectSnapshotCard(
                    heading = "Strongest subject",
                    subject = subject,
                    mastery = mastery
                )
                Spacer(Modifier.height(12.dp))
            }
            weakest?.let { (subject, mastery) ->
                SubjectSnapshotCard(
                    heading = "Needs practice",
                    subject = subject,
                    mastery = mastery
                )
                Spacer(Modifier.height(12.dp))
            }
            ChunkySurface(
                modifier = Modifier.fillMaxWidth(),
                container = MaterialTheme.colorScheme.surface,
                radius = 26.dp,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Column {
                    ParentRow("Lessons completed", "${completed.size} of ${lessons.size}")
                    ParentRow("Quizzes attempted", "${attempted.size}")
                    ParentRow("Average best score", "${(avgBest * 100).toInt()}%")
                    ParentRow("Current streak", "${student?.streak ?: 0} day(s)")
                    ParentRow(
                        "Total XP / Level",
                        "${student?.xp ?: 0} XP · Level ${Gamification.levelForXp(student?.xp ?: 0)}"
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader(title = "How to help at home")
            Spacer(Modifier.height(12.dp))
            ChunkySurface(
                modifier = Modifier.fillMaxWidth(),
                container = MaterialTheme.colorScheme.surface,
                radius = 28.dp,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Column {
                    HelpRow(
                        Icons.Filled.RecordVoiceOver, EduNovaColors.Indigo,
                        "Ask your child to explain one lesson aloud — teaching is the best revision."
                    )
                    HelpRow(
                        Icons.Filled.CalendarMonth, EduNovaColors.Coral,
                        "Short daily sessions beat long weekly ones; protect the streak."
                    )
                    HelpRow(
                        Icons.Filled.EmojiEvents, EduNovaColors.AmberDeep,
                        "Celebrate badges and level-ups, not just marks."
                    )
                    HelpRow(
                        Icons.Filled.WifiOff, EduNovaColors.Teal,
                        "The app works fully offline; no data leaves this phone."
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    "Generated from on-device progress only. Nothing is uploaded or shared.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun SubjectSnapshotCard(heading: String, subject: String, mastery: Double) {
    val style = subjectStyle(subject)
    ChunkySurface(
        modifier = Modifier.fillMaxWidth(),
        container = style.container,
        radius = 26.dp,
        shadowOffset = 4.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(64.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
                    .border(2.dp, chunkyBorderColor(), RoundedCornerShape(18.dp))
                    .padding(8.dp)
            ) {
                SubjectArt(subject, Modifier.fillMaxSize())
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    heading,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSystemInDarkTheme()) style.accent else style.deep
                )
                Text(subject, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(7.dp))
                ChunkyProgressBar(
                    progress = mastery.toFloat(),
                    color = style.accent,
                    height = 13.dp
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                "${(mastery * 100).toInt()}%",
                style = MaterialTheme.typography.headlineSmall,
                color = if (isSystemInDarkTheme()) style.accent else style.deep
            )
        }
    }
}

@Composable
private fun ParentRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HelpRow(icon: ImageVector, accent: Color, text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconDisc(icon, accent.copy(alpha = 0.16f), accent, size = 46.dp)
        Spacer(Modifier.width(14.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}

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
    val myName = student?.name ?: "You"
    val myXp = student?.xp ?: 0
    fun isYou(entry: Pair<String, Int>) = entry.first == myName && entry.second == myXp

    Column(modifier.fillMaxSize()) {
        ChunkyTopBar(title = "Leaderboard", onBack = onBack)
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Text(
                "Class leaderboard (demo classmates on this device — " +
                    "earn XP from lessons and quizzes to climb).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))

            // Podium: 2nd, 1st (crowned, tallest), 3rd.
            if (board.size >= 3) {
                ChunkySurface(
                    modifier = Modifier.fillMaxWidth().fadeSlideIn(),
                    container = MaterialTheme.colorScheme.surface,
                    radius = 32.dp,
                    shadowOffset = 6.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    Box {
                        DecorativeBackdrop(Modifier.matchParentSize())
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            PodiumColumn(
                                entry = board[1], rank = 2, isYou = isYou(board[1]),
                                medal = EduNovaColors.Silver, podiumHeight = 74.dp,
                                modifier = Modifier.weight(1f)
                            )
                            PodiumColumn(
                                entry = board[0], rank = 1, isYou = isYou(board[0]),
                                medal = EduNovaColors.Gold, podiumHeight = 104.dp,
                                modifier = Modifier.weight(1f)
                            )
                            PodiumColumn(
                                entry = board[2], rank = 3, isYou = isYou(board[2]),
                                medal = EduNovaColors.Bronze, podiumHeight = 56.dp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            SectionHeader(title = "All learners")
            Spacer(Modifier.height(12.dp))
            board.forEachIndexed { index, entry ->
                val you = isYou(entry)
                ChunkySurface(
                    modifier = Modifier.fillMaxWidth(),
                    container = if (you) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                    radius = 22.dp,
                    borderColor = if (you) EduNovaColors.Indigo else chunkyBorderColor(),
                    borderWidth = if (you) 3.dp else 2.dp,
                    shadowOffset = 4.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .background(
                                    when (index) {
                                        0 -> EduNovaColors.Gold
                                        1 -> EduNovaColors.Silver
                                        2 -> EduNovaColors.Bronze
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    CircleShape
                                )
                                .border(2.dp, chunkyBorderColor(), CircleShape)
                                .semantics { contentDescription = "Rank ${index + 1}" },
                            contentAlignment = Alignment.Center
                        ) {
                            if (index < 3) {
                                Icon(
                                    Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    "${index + 1}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        AvatarDisc(entry.first, size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                entry.first,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (you) FontWeight.Bold else FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "Level ${Gamification.levelForXp(entry.second)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (you) {
                            PillTag(
                                text = "You",
                                container = EduNovaColors.Indigo,
                                contentColor = Color.White
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        BoltPill(entry.second)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PodiumColumn(
    entry: Pair<String, Int>,
    rank: Int,
    isYou: Boolean,
    medal: Color,
    podiumHeight: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.semantics {
            contentDescription = "Rank $rank: ${entry.first}, ${entry.second} XP" +
                if (isYou) ", that's you" else ""
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (rank == 1) {
            CrownArt(Modifier.size(width = 54.dp, height = 40.dp))
            Spacer(Modifier.height(2.dp))
        }
        Box(contentAlignment = Alignment.BottomEnd) {
            AvatarDisc(entry.first, size = if (rank == 1) 72.dp else 60.dp)
            Box(
                Modifier
                    .offset(x = 4.dp, y = 4.dp)
                    .size(28.dp)
                    .background(medal, CircleShape)
                    .border(2.dp, chunkyBorderColor(), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "$rank",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            if (isYou) "${entry.first} (you)" else entry.first,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        BoltPill(entry.second)
        Spacer(Modifier.height(12.dp))
        // Podium block.
        Box(
            Modifier
                .fillMaxWidth()
                .height(podiumHeight)
                .background(
                    Brush.verticalGradient(listOf(medal, medal.copy(alpha = 0.72f))),
                    RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
                )
                .border(
                    2.dp,
                    chunkyBorderColor(),
                    RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            Text(
                "$rank",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

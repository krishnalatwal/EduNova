package com.edunova.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(viewModel: EduNovaViewModel) {
    var name by remember { mutableStateOf("") }
    var grade by remember { mutableIntStateOf(6) }
    var language by remember { mutableStateOf("en") }
    var error by remember { mutableStateOf<String?>(null) }

    Box(Modifier.fillMaxSize()) {
        DecorativeBackdrop(Modifier.fillMaxSize())
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            // Hero card: bouncing book Lottie over an indigo gradient,
            // subject orbs along the bottom edge.
            ChunkySurface(
                modifier = Modifier.fillMaxWidth().fadeSlideIn(),
                container = EduNovaColors.Indigo,
                radius = 36.dp,
                shadowOffset = 7.dp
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
                            .padding(top = 10.dp, bottom = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BouncingBook(Modifier.size(168.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("Maths", "Science", "English", "Social Science").forEach { subject ->
                                val style = subjectStyle(subject)
                                Box(
                                    Modifier
                                        .size(52.dp)
                                        .background(style.container, RoundedCornerShape(16.dp))
                                        .padding(6.dp)
                                ) {
                                    SubjectArt(subject, Modifier.fillMaxSize())
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(26.dp))
            Text(
                "EduNova",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fadeSlideIn(60)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Your offline tutor. Lessons, quizzes and progress that work " +
                    "even without internet — made for students everywhere.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fadeSlideIn(100)
            )

            Spacer(Modifier.height(20.dp))
            ChunkySurface(
                modifier = Modifier.fillMaxWidth().fadeSlideIn(140),
                container = MaterialTheme.colorScheme.surface,
                radius = 28.dp,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Column {
                    FeatureRow(
                        Icons.Filled.MenuBook,
                        EduNovaColors.Indigo,
                        "Lessons for Classes 6-8, stored on your phone"
                    )
                    FeatureRow(
                        Icons.Filled.EmojiEvents,
                        EduNovaColors.AmberDeep,
                        "XP, streaks and badges for every quiz"
                    )
                    FeatureRow(
                        Icons.Filled.Headphones,
                        EduNovaColors.Teal,
                        "Listen to lessons read aloud"
                    )
                    FeatureRow(
                        Icons.Filled.SmartToy,
                        EduNovaColors.Coral,
                        "Ask the tutor — offline, or online with your own free key"
                    )
                }
            }

            Spacer(Modifier.height(26.dp))
            Text(
                "Let's set up your profile",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fadeSlideIn(180)
            )
            Spacer(Modifier.height(14.dp))
            EduNovaTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (it.isNotBlank()) error = null
                },
                label = "Your name",
                placeholder = "e.g. Aarav",
                leadingIcon = Icons.Filled.Person,
                modifier = Modifier.fadeSlideIn(200)
            )
            Spacer(Modifier.height(18.dp))
            Text("Your class", style = MaterialTheme.typography.titleMedium)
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
            Spacer(Modifier.height(18.dp))
            Text("Summary language", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ChunkyChip(
                    label = "English",
                    selected = language == "en",
                    onClick = { language = "en" },
                    selectedContainer = EduNovaColors.Teal
                )
                ChunkyChip(
                    label = "हिन्दी",
                    selected = language == "hi",
                    onClick = { language = "hi" },
                    selectedContainer = EduNovaColors.AmberDeep
                )
            }

            error?.let {
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
            ChunkyButton(
                text = "Start learning",
                onClick = {
                    if (name.isBlank()) error = "Please enter your name"
                    else viewModel.createProfile(name, grade, language)
                },
                modifier = Modifier.fillMaxWidth(),
                container = EduNovaColors.Coral,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
            )
            Spacer(Modifier.height(16.dp))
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
                    "No account, no internet, no cost. Your progress stays on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, accent: Color, text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconDisc(
            icon = icon,
            container = accent.copy(alpha = 0.16f),
            tint = accent,
            size = 46.dp
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
    }
}

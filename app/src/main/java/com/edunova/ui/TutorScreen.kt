package com.edunova.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp

@Composable
fun TutorScreen(viewModel: EduNovaViewModel, modifier: Modifier = Modifier) {
    val chat by viewModel.chat.collectAsState()
    val busy by viewModel.chatBusy.collectAsState()
    val hasKey by viewModel.hasApiKey.collectAsState()
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(chat.size, busy) {
        val target = chat.size + if (busy) 1 else 0
        if (target > 0) listState.animateScrollToItem(target - 1)
    }

    Column(modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(58.dp)
                    .background(
                        if (isSystemInDarkTheme()) Color(0xFF2A2560) else Color(0xFFE4E1FF),
                        RoundedCornerShape(20.dp)
                    )
                    .border(2.dp, chunkyBorderColor(), RoundedCornerShape(20.dp))
                    .padding(8.dp)
            ) {
                BotArt(Modifier.fillMaxSize())
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Ask the tutor", style = MaterialTheme.typography.headlineMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(9.dp)
                            .background(
                                if (hasKey) EduNovaColors.Green else EduNovaColors.Amber,
                                CircleShape
                            )
                            .border(1.5.dp, chunkyBorderColor(), CircleShape)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        if (hasKey) "Online tutor · your Groq key"
                        else "Offline tutor · answers from your lessons",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
        if (!hasKey) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Add a free Groq key in Profile for open-ended questions.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(16.dp))

        if (chat.isEmpty()) {
            ChunkySurface(
                modifier = Modifier.fillMaxWidth().fadeSlideIn(),
                container = MaterialTheme.colorScheme.surface,
                radius = 32.dp,
                shadowOffset = 6.dp,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BotArt(Modifier.size(150.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Hi! I am your tutor.",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Ask me anything from your lessons — fractions, " +
                            "photosynthesis, history and more.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Lightbulb,
                    contentDescription = null,
                    tint = EduNovaColors.AmberDeep,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Try asking", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    "Explain fractions",
                    "What is photosynthesis?",
                    "How do integers work?",
                    "Tell me about the Mughals"
                ).forEach { suggestion ->
                    ChunkyChip(
                        label = suggestion,
                        selected = false,
                        onClick = { viewModel.askTutor(suggestion) },
                        icon = Icons.Filled.Lightbulb
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(chat) { _, message ->
                ChatBubble(message)
            }
            if (busy) {
                item { TypingBubble() }
            }
            item { Spacer(Modifier.height(4.dp)) }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EduNovaTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = "Ask a question…",
                modifier = Modifier.weight(1f)
            )
            ChunkySurface(
                container = if (input.isNotBlank() && !busy) EduNovaColors.Coral
                else if (isSystemInDarkTheme()) Color(0xFF3A3352) else Color(0xFFD9CFBB),
                radius = 20.dp,
                shadowOffset = 4.dp,
                onClick = if (input.isNotBlank() && !busy) {
                    {
                        viewModel.askTutor(input)
                        input = ""
                    }
                } else null,
                contentDescription = "Send question"
            ) {
                Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!message.fromUser) {
            Box(
                Modifier
                    .size(40.dp)
                    .background(
                        if (isSystemInDarkTheme()) Color(0xFF2A2560) else Color(0xFFE4E1FF),
                        CircleShape
                    )
                    .border(2.dp, chunkyBorderColor(), CircleShape)
                    .padding(6.dp)
            ) {
                BotArt(Modifier.fillMaxSize())
            }
            Spacer(Modifier.width(9.dp))
        }
        ChunkySurface(
            modifier = Modifier.fillMaxWidth(0.82f),
            contentAlignment = if (message.fromUser) Alignment.TopEnd else Alignment.TopStart,
            container = if (message.fromUser) EduNovaColors.Indigo
            else MaterialTheme.colorScheme.surface,
            radius = 24.dp,
            shadowOffset = 4.dp,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp)
        ) {
            Column {
                Text(
                    if (message.fromUser) "You" else "Tutor",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (message.fromUser) Color.White.copy(alpha = 0.85f)
                    else EduNovaColors.Indigo
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.fromUser) Color.White
                    else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun TypingBubble() {
    val transition = rememberInfiniteTransition(label = "typing")
    val dots = listOf(0, 160, 320).mapIndexed { index, delay ->
        transition.animateFloat(
            initialValue = 0f,
            targetValue = -9f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 420, delayMillis = delay),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dot$index"
        )
    }
    Row(verticalAlignment = Alignment.Bottom) {
        Box(
            Modifier
                .size(40.dp)
                .background(
                    if (isSystemInDarkTheme()) Color(0xFF2A2560) else Color(0xFFE4E1FF),
                    CircleShape
                )
                .border(2.dp, chunkyBorderColor(), CircleShape)
                .padding(6.dp)
        ) {
            BotArt(Modifier.fillMaxSize())
        }
        Spacer(Modifier.width(9.dp))
        ChunkySurface(
            container = MaterialTheme.colorScheme.surface,
            radius = 24.dp,
            shadowOffset = 4.dp,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                Modifier.semantics { contentDescription = "Tutor is thinking" },
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                dots.forEach { animated ->
                    Box(
                        Modifier
                            .size(11.dp)
                            .offset(y = animated.value.dp)
                            .graphicsLayer { alpha = 0.55f + (-animated.value / 9f) * 0.45f }
                            .background(EduNovaColors.Indigo, CircleShape)
                    )
                }
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Filled.SmartToy,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

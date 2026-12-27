package com.edunova

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edunova.data.LessonEntity
import com.edunova.ui.ChunkySurface
import com.edunova.ui.EduNovaColors
import com.edunova.ui.EduNovaTheme
import com.edunova.ui.EduNovaViewModel
import com.edunova.ui.HelpScreen
import com.edunova.ui.HomeScreen
import com.edunova.ui.LeaderboardScreen
import com.edunova.ui.LessonDetailScreen
import com.edunova.ui.LessonsScreen
import com.edunova.ui.OnboardingScreen
import com.edunova.ui.ParentScreen
import com.edunova.ui.ProfileScreen
import com.edunova.ui.ProgressScreen
import com.edunova.ui.QuizScreen
import com.edunova.ui.RevisionScreen
import com.edunova.ui.TutorScreen
import com.edunova.ui.chunkyBorderColor

/** Simple explicit navigation state — every route visible here. */
sealed class Route {
    data object Home : Route()
    data object Lessons : Route()
    data object Tutor : Route()
    data object Progress : Route()
    data object Profile : Route()
    data object Revision : Route()
    data object Parent : Route()
    data object Leaderboard : Route()
    data object Help : Route()
    data class LessonDetail(val lesson: LessonEntity) : Route()
    data class Quiz(val lesson: LessonEntity) : Route()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EduNovaTheme {
                EduNovaApp()
            }
        }
    }
}

private data class NavItem(val route: Route, val label: String, val icon: ImageVector)

@Composable
fun EduNovaApp(viewModel: EduNovaViewModel = viewModel()) {
    val student by viewModel.student.collectAsState()
    val lessons by viewModel.lessons.collectAsState()
    val message by viewModel.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var route by remember { mutableStateOf<Route>(Route.Home) }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    // First launch: onboarding + profile setup. Lessons seed in background.
    if (student == null) {
        OnboardingScreen(viewModel)
        return
    }

    val showBottomBar = route is Route.Home || route is Route.Lessons ||
        route is Route.Tutor || route is Route.Progress || route is Route.Profile

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(snackbar) { data ->
                Snackbar(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(20.dp),
                    containerColor = EduNovaColors.Ink,
                    contentColor = EduNovaColors.Cream
                ) {
                    Text(
                        data.visuals.message,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                ChunkyBottomBar(route = route, onRoute = { route = it })
            }
        }
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (val current = route) {
            is Route.Home -> HomeScreen(
                viewModel = viewModel,
                modifier = modifier,
                onLesson = { route = Route.LessonDetail(it) },
                onRevision = { route = Route.Revision },
                onLeaderboard = { route = Route.Leaderboard }
            )
            is Route.Lessons -> LessonsScreen(
                viewModel = viewModel,
                modifier = modifier,
                onLesson = { route = Route.LessonDetail(it) }
            )
            is Route.Tutor -> TutorScreen(viewModel, modifier)
            is Route.Progress -> ProgressScreen(
                viewModel = viewModel,
                modifier = modifier,
                onParent = { route = Route.Parent },
                onLeaderboard = { route = Route.Leaderboard }
            )
            is Route.Profile -> ProfileScreen(
                viewModel = viewModel,
                modifier = modifier,
                onHelp = { route = Route.Help },
                onParent = { route = Route.Parent }
            )
            is Route.Revision -> RevisionScreen(
                viewModel = viewModel,
                modifier = modifier,
                onBack = { route = Route.Home }
            )
            is Route.Parent -> ParentScreen(
                viewModel = viewModel,
                modifier = modifier,
                onBack = { route = Route.Progress }
            )
            is Route.Leaderboard -> LeaderboardScreen(
                viewModel = viewModel,
                modifier = modifier,
                onBack = { route = Route.Home }
            )
            is Route.Help -> HelpScreen(
                modifier = modifier,
                onBack = { route = Route.Profile }
            )
            is Route.LessonDetail -> {
                // Re-resolve from live list so progress/bookmark state stays fresh.
                val lesson = lessons.firstOrNull { it.id == current.lesson.id } ?: current.lesson
                LessonDetailScreen(
                    viewModel = viewModel,
                    lesson = lesson,
                    modifier = modifier,
                    onBack = { route = Route.Lessons },
                    onQuiz = { route = Route.Quiz(lesson) }
                )
            }
            is Route.Quiz -> QuizScreen(
                viewModel = viewModel,
                lesson = current.lesson,
                modifier = modifier,
                onBack = { route = Route.LessonDetail(current.lesson) },
                onDone = { route = Route.Progress }
            )
        }
    }
}

/**
 * Floating chunky bottom navigation: cream pill, thick ink border, hard
 * shadow; the selected tab fills indigo and its icon pops with a spring.
 */
@Composable
private fun ChunkyBottomBar(route: Route, onRoute: (Route) -> Unit) {
    val items = listOf(
        NavItem(Route.Home, "Home", Icons.Filled.Home),
        NavItem(Route.Lessons, "Lessons", Icons.Filled.MenuBook),
        NavItem(Route.Tutor, "Tutor", Icons.Filled.SmartToy),
        NavItem(Route.Progress, "Progress", Icons.Filled.BarChart),
        NavItem(Route.Profile, "Profile", Icons.Filled.Person)
    )
    Box(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        ChunkySurface(
            modifier = Modifier.fillMaxWidth(),
            container = MaterialTheme.colorScheme.surface,
            radius = 28.dp,
            shadowOffset = 5.dp
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                items.forEach { item ->
                    val selected = route == item.route
                    val container by animateColorAsState(
                        targetValue = if (selected) EduNovaColors.Indigo else Color.Transparent,
                        label = "navPill"
                    )
                    val content by animateColorAsState(
                        targetValue = if (selected) Color.White
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "navContent"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.18f else 1f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 320f),
                        label = "navIcon"
                    )
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(container, RoundedCornerShape(20.dp))
                            .then(
                                if (selected) Modifier.border(
                                    2.dp, chunkyBorderColor(), RoundedCornerShape(20.dp)
                                ) else Modifier
                            )
                            .selectable(
                                selected = selected,
                                role = Role.Tab,
                                onClick = { onRoute(item.route) }
                            )
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = item.label,
                            tint = content,
                            modifier = Modifier
                                .size(25.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = content,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

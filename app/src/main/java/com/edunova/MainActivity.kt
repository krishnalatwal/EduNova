package com.edunova

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edunova.data.LessonEntity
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
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = route is Route.Home,
                        onClick = { route = Route.Home },
                        icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = route is Route.Lessons,
                        onClick = { route = Route.Lessons },
                        icon = { Icon(Icons.Filled.MenuBook, contentDescription = "Lessons") },
                        label = { Text("Lessons") }
                    )
                    NavigationBarItem(
                        selected = route is Route.Tutor,
                        onClick = { route = Route.Tutor },
                        icon = { Icon(Icons.Filled.SmartToy, contentDescription = "Tutor") },
                        label = { Text("Tutor") }
                    )
                    NavigationBarItem(
                        selected = route is Route.Progress,
                        onClick = { route = Route.Progress },
                        icon = { Icon(Icons.Filled.BarChart, contentDescription = "Progress") },
                        label = { Text("Progress") }
                    )
                    NavigationBarItem(
                        selected = route is Route.Profile,
                        onClick = { route = Route.Profile },
                        icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
                        label = { Text("Profile") }
                    )
                }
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

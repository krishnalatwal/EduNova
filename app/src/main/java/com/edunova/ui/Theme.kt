package com.edunova.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Warm paper + indigo + marigold: friendly for students, calm for parents.
private val Indigo = Color(0xFF3730A3)
private val IndigoDark = Color(0xFF23205E)
private val Marigold = Color(0xFFF59E0B)
private val Paper = Color(0xFFFBF7EE)
private val Ink = Color(0xFF211D33)

private val LightColors = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E0F5),
    onPrimaryContainer = IndigoDark,
    secondary = Marigold,
    onSecondary = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF0EAD9),
    onSurfaceVariant = Color(0xFF554E6B)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB3B0F0),
    onPrimary = IndigoDark,
    primaryContainer = IndigoDark,
    onPrimaryContainer = Color(0xFFE0E0F5),
    secondary = Marigold,
    onSecondary = Ink,
    background = Color(0xFF14121F),
    onBackground = Color(0xFFE8E4F5),
    surface = Color(0xFF1D1A2E),
    onSurface = Color(0xFFE8E4F5),
    surfaceVariant = Color(0xFF2A2640),
    onSurfaceVariant = Color(0xFFC2BCD9)
)

@Composable
fun EduNovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}

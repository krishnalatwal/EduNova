package com.edunova.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edunova.R

/**
 * EduNova design system — "warm chunky learning".
 *
 * Palette: warm cream paper, deep plum ink, indigo primary, coral and
 * amber accents. Shapes are chunky (20-36dp radii) with thick ink borders
 * and hard offset shadows (see DesignComponents). Typography: Fredoka for
 * display/headlines (rounded, friendly, premium) and Nunito for body,
 * both downloadable Google Fonts with automatic platform-font fallback
 * when Play services cannot serve them (offline first launch included).
 */
object EduNovaColors {
    val Ink = Color(0xFF2B2140)
    val InkSoft = Color(0xFF554A73)
    val Cream = Color(0xFFFFF6E9)
    val CreamDeep = Color(0xFFF7EBD7)
    val Paper = Color(0xFFFFFDF8)

    val Indigo = Color(0xFF4F46E5)
    val IndigoDeep = Color(0xFF3730A3)
    val Violet = Color(0xFF7C5CFC)
    val Coral = Color(0xFFF4503C)
    val CoralBright = Color(0xFFFF6B57)
    val CoralDeep = Color(0xFFC93A28)
    val Amber = Color(0xFFFFB020)
    val AmberDeep = Color(0xFFD97706)
    val Teal = Color(0xFF0E9594)
    val TealDeep = Color(0xFF0B7372)
    val Green = Color(0xFF1E9E6A)
    val GreenDeep = Color(0xFF14714B)
    val Sky = Color(0xFF1D8AC2)
    val SkyDeep = Color(0xFF14648D)
    val Pink = Color(0xFFEC5F9E)
    val Gold = Color(0xFFF5A623)
    val Silver = Color(0xFF9AA3B2)
    val Bronze = Color(0xFFC47B4A)

    // Warm-dark variant: plum night, never grey-black.
    val NightBg = Color(0xFF1B1626)
    val NightSurface = Color(0xFF28203C)
    val NightSurfaceHigh = Color(0xFF342A4E)
    val NightBorder = Color(0xFF100C1A)
    val NightInk = Color(0xFFF7F0E1)
    val NightMuted = Color(0xFFC0B4D6)
}

private val LightColors = lightColorScheme(
    primary = EduNovaColors.Indigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE4E1FF),
    onPrimaryContainer = EduNovaColors.IndigoDeep,
    inversePrimary = Color(0xFFC7C2FF),
    secondary = EduNovaColors.Coral,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE1DB),
    onSecondaryContainer = Color(0xFF7C2415),
    tertiary = EduNovaColors.AmberDeep,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFDEBC8),
    onTertiaryContainer = Color(0xFF6B4303),
    background = EduNovaColors.Cream,
    onBackground = EduNovaColors.Ink,
    surface = EduNovaColors.Paper,
    onSurface = EduNovaColors.Ink,
    surfaceVariant = EduNovaColors.CreamDeep,
    onSurfaceVariant = EduNovaColors.InkSoft,
    surfaceTint = EduNovaColors.Indigo,
    inverseSurface = EduNovaColors.Ink,
    inverseOnSurface = EduNovaColors.Cream,
    error = Color(0xFFD93A2B),
    onError = Color.White,
    errorContainer = Color(0xFFFDE3DE),
    onErrorContainer = Color(0xFF7C1D12),
    outline = Color(0xFFD8C9AC),
    outlineVariant = Color(0xFFE9DCC2),
    scrim = EduNovaColors.Ink,
    surfaceBright = Color(0xFFFFFBF2),
    surfaceDim = Color(0xFFF3E6CF),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFF9EE),
    surfaceContainer = Color(0xFFFBF0DA),
    surfaceContainerHigh = Color(0xFFF7E8CC),
    surfaceContainerHighest = Color(0xFFF1DFBA)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8F8AFF),
    onPrimary = Color(0xFF1D1860),
    primaryContainer = Color(0xFF3730A3),
    onPrimaryContainer = Color(0xFFE4E1FF),
    inversePrimary = EduNovaColors.Indigo,
    secondary = EduNovaColors.CoralBright,
    onSecondary = Color(0xFF4A1308),
    secondaryContainer = Color(0xFF7C2415),
    onSecondaryContainer = Color(0xFFFFE1DB),
    tertiary = EduNovaColors.Amber,
    onTertiary = Color(0xFF4A2E00),
    tertiaryContainer = Color(0xFF6B4303),
    onTertiaryContainer = Color(0xFFFDEBC8),
    background = EduNovaColors.NightBg,
    onBackground = EduNovaColors.NightInk,
    surface = EduNovaColors.NightSurface,
    onSurface = EduNovaColors.NightInk,
    surfaceVariant = EduNovaColors.NightSurfaceHigh,
    onSurfaceVariant = EduNovaColors.NightMuted,
    surfaceTint = Color(0xFF8F8AFF),
    inverseSurface = EduNovaColors.Cream,
    inverseOnSurface = EduNovaColors.Ink,
    error = Color(0xFFFF8A7A),
    onError = Color(0xFF4A1308),
    errorContainer = Color(0xFF7C2415),
    onErrorContainer = Color(0xFFFFE1DB),
    outline = Color(0xFF5A4E7E),
    outlineVariant = Color(0xFF42365E),
    scrim = Color(0xFF0B0814),
    surfaceBright = Color(0xFF3A2F56),
    surfaceDim = Color(0xFF171221),
    surfaceContainerLowest = Color(0xFF14101F),
    surfaceContainerLow = Color(0xFF211A33),
    surfaceContainer = Color(0xFF28203C),
    surfaceContainerHigh = Color(0xFF32284A),
    surfaceContainerHighest = Color(0xFF3D3159)
)

/** Chunky radii used across the app (20-36dp). */
val EduNovaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@OptIn(ExperimentalTextApi::class)
private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

/** Fredoka — rounded display face for headlines, numbers and buttons. */
@OptIn(ExperimentalTextApi::class)
val DisplayFontFamily = FontFamily(
    Font(googleFont = GoogleFont("Fredoka"), fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Fredoka"), fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("Fredoka"), fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = GoogleFont("Fredoka"), fontProvider = googleFontProvider, weight = FontWeight.Bold)
)

/** Nunito — warm, highly legible body face. */
@OptIn(ExperimentalTextApi::class)
val BodyFontFamily = FontFamily(
    Font(googleFont = GoogleFont("Nunito"), fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Nunito"), fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("Nunito"), fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = GoogleFont("Nunito"), fontProvider = googleFontProvider, weight = FontWeight.Bold),
    Font(googleFont = GoogleFont("Nunito"), fontProvider = googleFontProvider, weight = FontWeight.ExtraBold)
)

private fun display(size: Int, line: Int, weight: FontWeight = FontWeight.SemiBold) = TextStyle(
    fontFamily = DisplayFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = 0.2.sp
)

private fun body(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = BodyFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp
)

val EduNovaTypography = Typography(
    displayLarge = display(44, 50, FontWeight.Bold),
    displayMedium = display(36, 42, FontWeight.Bold),
    displaySmall = display(30, 36, FontWeight.Bold),
    headlineLarge = display(28, 34),
    headlineMedium = display(24, 30),
    headlineSmall = display(21, 27),
    titleLarge = display(20, 26),
    titleMedium = display(17, 23),
    titleSmall = display(15, 20, FontWeight.Medium),
    bodyLarge = body(17, 26),
    bodyMedium = body(15, 23),
    bodySmall = body(13, 19),
    labelLarge = body(15, 20, FontWeight.Bold),
    labelMedium = body(13, 18, FontWeight.Bold),
    labelSmall = body(11, 15, FontWeight.Bold)
)

@Composable
fun EduNovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = EduNovaTypography,
        shapes = EduNovaShapes,
        content = content
    )
}

/** Ink border colour that stays chunky in both themes. */
@Composable
fun chunkyBorderColor(): Color =
    if (isSystemInDarkTheme()) EduNovaColors.NightBorder else EduNovaColors.Ink

/** Hard offset-shadow colour paired with [chunkyBorderColor]. */
@Composable
fun chunkyShadowColor(): Color =
    if (isSystemInDarkTheme()) EduNovaColors.NightBorder else EduNovaColors.Ink

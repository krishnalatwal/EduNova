package com.edunova.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Subject identity: one saturated accent + tinted container + a hand-drawn
 * Canvas illustration per subject. Fully offline — no network images, no
 * emoji. Unknown subjects fall back to the indigo "general" style.
 */
data class SubjectStyle(
    val accent: Color,
    val deep: Color,
    val container: Color,
    val icon: ImageVector
)

@Composable
fun subjectStyle(subject: String): SubjectStyle {
    val dark = isSystemInDarkTheme()
    return when (subject.lowercase()) {
        "maths", "math", "mathematics" -> SubjectStyle(
            accent = EduNovaColors.Violet,
            deep = Color(0xFF5B3DF0),
            container = if (dark) Color(0xFF322463) else Color(0xFFE9E4FF),
            icon = Icons.Filled.Calculate
        )
        "science" -> SubjectStyle(
            accent = EduNovaColors.Teal,
            deep = EduNovaColors.TealDeep,
            container = if (dark) Color(0xFF0E3A3A) else Color(0xFFD8F3EC),
            icon = Icons.Filled.Science
        )
        "english" -> SubjectStyle(
            accent = EduNovaColors.CoralBright,
            deep = EduNovaColors.CoralDeep,
            container = if (dark) Color(0xFF4A211A) else Color(0xFFFFE4DE),
            icon = Icons.Filled.AutoStories
        )
        "hindi" -> SubjectStyle(
            accent = EduNovaColors.Amber,
            deep = EduNovaColors.AmberDeep,
            container = if (dark) Color(0xFF4A3408) else Color(0xFFFDEBC8),
            icon = Icons.Filled.Translate
        )
        "social science", "social", "history", "geography" -> SubjectStyle(
            accent = EduNovaColors.Sky,
            deep = EduNovaColors.SkyDeep,
            container = if (dark) Color(0xFF12384D) else Color(0xFFDDF1FA),
            icon = Icons.Filled.Public
        )
        else -> SubjectStyle(
            accent = EduNovaColors.Indigo,
            deep = EduNovaColors.IndigoDeep,
            container = if (dark) Color(0xFF2A2560) else Color(0xFFE4E1FF),
            icon = Icons.Filled.School
        )
    }
}

/** Difficulty pill colours: green / amber / coral, always with a text label. */
@Composable
fun difficultyColors(difficulty: String): Pair<Color, Color> {
    val dark = isSystemInDarkTheme()
    return when (difficulty.uppercase()) {
        "ADVANCED" -> EduNovaColors.Coral to if (dark) Color(0xFF4A211A) else Color(0xFFFFE4DE)
        "INTERMEDIATE" -> EduNovaColors.AmberDeep to if (dark) Color(0xFF4A3408) else Color(0xFFFDEBC8)
        else -> EduNovaColors.GreenDeep to if (dark) Color(0xFF0E3A28) else Color(0xFFDDF3E6)
    }
}

/**
 * The subject illustration. Decorative only — semantics are cleared; the
 * subject name is always present as real text next to it.
 */
@Composable
fun SubjectArt(subject: String, modifier: Modifier = Modifier) {
    val style = subjectStyle(subject)
    Box(modifier.clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            when (subject.lowercase()) {
                "maths", "math", "mathematics" -> drawMathsArt(style)
                "science" -> drawScienceArt(style)
                "english" -> drawEnglishArt(style)
                "hindi" -> drawHindiArt(style)
                "social science", "social", "history", "geography" -> drawGlobeArt(style)
                else -> drawGeneralArt(style)
            }
        }
        // Letterforms are real text (crisper than paths, still not emoji).
        when (subject.lowercase()) {
            "english" -> Text(
                "Aa",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                color = style.deep
            )
            "hindi" -> Text(
                "अ",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                color = style.deep
            )
        }
    }
}

private fun DrawScope.u(fraction: Float): Float = min(size.width, size.height) * fraction
private fun DrawScope.pt(x: Float, y: Float) = Offset(size.width * x, size.height * y)

private fun DrawScope.sparkle(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        quadraticBezierTo(center.x, center.y, center.x + r, center.y)
        quadraticBezierTo(center.x, center.y, center.x, center.y + r)
        quadraticBezierTo(center.x, center.y, center.x - r, center.y)
        quadraticBezierTo(center.x, center.y, center.x, center.y - r)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawMathsArt(style: SubjectStyle) {
    // Fraction pie (3/4 filled) — the first Maths lesson, drawn.
    val center = pt(0.38f, 0.52f)
    val r = u(0.30f)
    drawCircle(Color.White.copy(alpha = 0.65f), r, center)
    drawArc(
        color = style.accent, startAngle = -90f, sweepAngle = 270f, useCenter = true,
        topLeft = Offset(center.x - r, center.y - r), size = Size(r * 2, r * 2)
    )
    drawCircle(style.deep, r, center, style = Stroke(width = u(0.035f)))
    drawLine(style.deep, center, Offset(center.x, center.y - r), u(0.03f), StrokeCap.Round)
    drawLine(style.deep, center, Offset(center.x - r, center.y), u(0.03f), StrokeCap.Round)
    // Triangle + square + plus, chunky outline style.
    val tri = Path().apply {
        moveTo(size.width * 0.74f, size.height * 0.22f)
        lineTo(size.width * 0.90f, size.height * 0.52f)
        lineTo(size.width * 0.58f, size.height * 0.52f)
        close()
    }
    drawPath(tri, EduNovaColors.Amber)
    drawPath(tri, style.deep, style = Stroke(width = u(0.035f)))
    rotate(12f, pt(0.76f, 0.78f)) {
        drawRoundRect(
            color = EduNovaColors.CoralBright,
            topLeft = pt(0.64f, 0.66f),
            size = Size(u(0.24f), u(0.24f)),
            cornerRadius = CornerRadius(u(0.05f))
        )
    }
    val plusC = pt(0.16f, 0.18f)
    val arm = u(0.09f)
    drawLine(style.deep, Offset(plusC.x - arm, plusC.y), Offset(plusC.x + arm, plusC.y), u(0.05f), StrokeCap.Round)
    drawLine(style.deep, Offset(plusC.x, plusC.y - arm), Offset(plusC.x, plusC.y + arm), u(0.05f), StrokeCap.Round)
    sparkle(pt(0.92f, 0.14f), u(0.07f), EduNovaColors.Amber)
}

private fun DrawScope.drawScienceArt(style: SubjectStyle) {
    // Erlenmeyer flask with bubbling liquid.
    val flask = Path().apply {
        moveTo(size.width * 0.42f, size.height * 0.16f)
        lineTo(size.width * 0.58f, size.height * 0.16f)
        lineTo(size.width * 0.58f, size.height * 0.38f)
        lineTo(size.width * 0.78f, size.height * 0.78f)
        quadraticBezierTo(size.width * 0.80f, size.height * 0.88f, size.width * 0.70f, size.height * 0.88f)
        lineTo(size.width * 0.30f, size.height * 0.88f)
        quadraticBezierTo(size.width * 0.20f, size.height * 0.88f, size.width * 0.22f, size.height * 0.78f)
        lineTo(size.width * 0.42f, size.height * 0.38f)
        close()
    }
    drawPath(flask, Color.White.copy(alpha = 0.75f))
    val liquid = Path().apply {
        moveTo(size.width * 0.335f, size.height * 0.60f)
        quadraticBezierTo(size.width * 0.50f, size.height * 0.52f, size.width * 0.665f, size.height * 0.60f)
        lineTo(size.width * 0.755f, size.height * 0.78f)
        quadraticBezierTo(size.width * 0.765f, size.height * 0.855f, size.width * 0.69f, size.height * 0.855f)
        lineTo(size.width * 0.31f, size.height * 0.855f)
        quadraticBezierTo(size.width * 0.235f, size.height * 0.855f, size.width * 0.245f, size.height * 0.78f)
        close()
    }
    drawPath(liquid, style.accent)
    drawPath(flask, style.deep, style = Stroke(width = u(0.035f)))
    drawRoundRect(
        color = style.deep,
        topLeft = pt(0.40f, 0.115f),
        size = Size(size.width * 0.20f, u(0.07f)),
        cornerRadius = CornerRadius(u(0.03f))
    )
    // Bubbles rising from the liquid + escaping the neck.
    listOf(
        Triple(0.42f, 0.74f, 0.045f), Triple(0.55f, 0.68f, 0.06f),
        Triple(0.48f, 0.80f, 0.035f), Triple(0.50f, 0.30f, 0.04f),
        Triple(0.56f, 0.22f, 0.028f)
    ).forEach { (x, y, r) ->
        drawCircle(Color.White.copy(alpha = 0.85f), u(r), pt(x, y))
    }
    // Atom orbits top-left.
    val atom = pt(0.18f, 0.24f)
    drawCircle(EduNovaColors.Amber, u(0.05f), atom)
    for (angle in listOf(0f, 60f, 120f)) {
        rotate(angle, atom) {
            drawOval(
                color = style.deep,
                topLeft = Offset(atom.x - u(0.15f), atom.y - u(0.055f)),
                size = Size(u(0.30f), u(0.11f)),
                style = Stroke(width = u(0.025f))
            )
        }
    }
    sparkle(pt(0.86f, 0.20f), u(0.07f), EduNovaColors.Amber)
    drawCircle(EduNovaColors.CoralBright, u(0.04f), pt(0.86f, 0.62f))
}

private fun DrawScope.drawEnglishArt(style: SubjectStyle) {
    // Open book; the "Aa" letterform is overlaid as text by SubjectArt.
    val left = Path().apply {
        moveTo(size.width * 0.50f, size.height * 0.30f)
        quadraticBezierTo(size.width * 0.34f, size.height * 0.18f, size.width * 0.16f, size.height * 0.24f)
        lineTo(size.width * 0.16f, size.height * 0.76f)
        quadraticBezierTo(size.width * 0.34f, size.height * 0.70f, size.width * 0.50f, size.height * 0.82f)
        close()
    }
    val right = Path().apply {
        moveTo(size.width * 0.50f, size.height * 0.30f)
        quadraticBezierTo(size.width * 0.66f, size.height * 0.18f, size.width * 0.84f, size.height * 0.24f)
        lineTo(size.width * 0.84f, size.height * 0.76f)
        quadraticBezierTo(size.width * 0.66f, size.height * 0.70f, size.width * 0.50f, size.height * 0.82f)
        close()
    }
    drawPath(left, Color.White.copy(alpha = 0.9f))
    drawPath(right, Color.White.copy(alpha = 0.75f))
    drawPath(left, style.deep, style = Stroke(width = u(0.032f)))
    drawPath(right, style.deep, style = Stroke(width = u(0.032f)))
    drawLine(style.deep, pt(0.50f, 0.30f), pt(0.50f, 0.82f), u(0.03f), StrokeCap.Round)
    // Text lines on the pages.
    listOf(0.52f, 0.62f).forEach { y ->
        drawLine(
            style.accent.copy(alpha = 0.55f), pt(0.23f, y), pt(0.42f, y - 0.03f),
            u(0.035f), StrokeCap.Round
        )
        drawLine(
            style.accent.copy(alpha = 0.55f), pt(0.58f, y - 0.03f), pt(0.77f, y),
            u(0.035f), StrokeCap.Round
        )
    }
    // Speech bubble with dots.
    drawRoundRect(
        color = style.accent,
        topLeft = pt(0.62f, 0.04f),
        size = Size(size.width * 0.30f, size.height * 0.17f),
        cornerRadius = CornerRadius(u(0.08f))
    )
    val tail = Path().apply {
        moveTo(size.width * 0.68f, size.height * 0.20f)
        lineTo(size.width * 0.64f, size.height * 0.30f)
        lineTo(size.width * 0.78f, size.height * 0.21f)
        close()
    }
    drawPath(tail, style.accent)
    listOf(0.70f, 0.77f, 0.84f).forEach { x ->
        drawCircle(Color.White, u(0.028f), pt(x, 0.125f))
    }
    sparkle(pt(0.12f, 0.14f), u(0.06f), EduNovaColors.Amber)
}

private fun DrawScope.drawHindiArt(style: SubjectStyle) {
    // Diya lamp with a warm flame; the Devanagari letter is overlaid as text.
    val bowl = Path().apply {
        moveTo(size.width * 0.22f, size.height * 0.62f)
        quadraticBezierTo(size.width * 0.50f, size.height * 0.92f, size.width * 0.78f, size.height * 0.62f)
        quadraticBezierTo(size.width * 0.50f, size.height * 0.72f, size.width * 0.22f, size.height * 0.62f)
        close()
    }
    drawPath(bowl, EduNovaColors.Coral)
    drawPath(bowl, style.deep, style = Stroke(width = u(0.032f)))
    drawOval(
        color = style.accent,
        topLeft = pt(0.30f, 0.56f),
        size = Size(size.width * 0.40f, size.height * 0.13f)
    )
    // Flame.
    val flame = Path().apply {
        moveTo(size.width * 0.50f, size.height * 0.16f)
        cubicTo(
            size.width * 0.60f, size.height * 0.34f,
            size.width * 0.60f, size.height * 0.46f,
            size.width * 0.50f, size.height * 0.56f
        )
        cubicTo(
            size.width * 0.40f, size.height * 0.46f,
            size.width * 0.40f, size.height * 0.34f,
            size.width * 0.50f, size.height * 0.16f
        )
        close()
    }
    drawPath(flame, EduNovaColors.Amber)
    val inner = Path().apply {
        moveTo(size.width * 0.50f, size.height * 0.32f)
        cubicTo(
            size.width * 0.555f, size.height * 0.42f,
            size.width * 0.555f, size.height * 0.50f,
            size.width * 0.50f, size.height * 0.555f
        )
        cubicTo(
            size.width * 0.445f, size.height * 0.50f,
            size.width * 0.445f, size.height * 0.42f,
            size.width * 0.50f, size.height * 0.32f
        )
        close()
    }
    drawPath(inner, Color(0xFFFFE9B8))
    // Lotus petals at the base.
    listOf(-0.20f, 0f, 0.20f).forEach { dx ->
        val petal = Path().apply {
            moveTo(size.width * (0.50f + dx), size.height * 0.98f)
            quadraticBezierTo(
                size.width * (0.42f + dx), size.height * 0.86f,
                size.width * (0.50f + dx), size.height * 0.80f
            )
            quadraticBezierTo(
                size.width * (0.58f + dx), size.height * 0.86f,
                size.width * (0.50f + dx), size.height * 0.98f
            )
            close()
        }
        drawPath(petal, EduNovaColors.Pink.copy(alpha = 0.85f))
    }
    sparkle(pt(0.16f, 0.20f), u(0.06f), EduNovaColors.Amber)
    sparkle(pt(0.86f, 0.30f), u(0.05f), EduNovaColors.CoralBright)
}

private fun DrawScope.drawGlobeArt(style: SubjectStyle) {
    val center = pt(0.46f, 0.48f)
    val r = u(0.34f)
    drawCircle(style.accent, r, center)
    // Continents as soft blobs.
    drawCircle(EduNovaColors.Green, u(0.13f), pt(0.36f, 0.36f))
    drawCircle(EduNovaColors.Green, u(0.09f), pt(0.56f, 0.58f))
    drawCircle(EduNovaColors.Green, u(0.07f), pt(0.60f, 0.32f))
    drawCircle(EduNovaColors.Green, u(0.06f), pt(0.30f, 0.62f))
    // Meridians + equator.
    drawOval(
        color = Color.White.copy(alpha = 0.65f),
        topLeft = Offset(center.x - r * 0.45f, center.y - r),
        size = Size(r * 0.9f, r * 2),
        style = Stroke(width = u(0.025f))
    )
    drawLine(
        Color.White.copy(alpha = 0.65f),
        Offset(center.x - r, center.y), Offset(center.x + r, center.y),
        u(0.025f), StrokeCap.Round
    )
    drawCircle(style.deep, r, center, style = Stroke(width = u(0.035f)))
    // Stand.
    drawLine(style.deep, pt(0.46f, 0.84f), pt(0.46f, 0.92f), u(0.045f), StrokeCap.Round)
    drawLine(style.deep, pt(0.32f, 0.94f), pt(0.60f, 0.94f), u(0.045f), StrokeCap.Round)
    // Location pin.
    val pin = pt(0.80f, 0.26f)
    drawCircle(EduNovaColors.Coral, u(0.11f), pin)
    val tip = Path().apply {
        moveTo(pin.x - u(0.075f), pin.y + u(0.07f))
        lineTo(pin.x, pin.y + u(0.20f))
        lineTo(pin.x + u(0.075f), pin.y + u(0.07f))
        close()
    }
    drawPath(tip, EduNovaColors.Coral)
    drawCircle(Color.White, u(0.045f), pin)
    sparkle(pt(0.14f, 0.16f), u(0.06f), EduNovaColors.Amber)
}

private fun DrawScope.drawGeneralArt(style: SubjectStyle) {
    // Rocket + star for any future subject.
    val body = Path().apply {
        moveTo(size.width * 0.50f, size.height * 0.10f)
        cubicTo(
            size.width * 0.66f, size.height * 0.28f,
            size.width * 0.68f, size.height * 0.52f,
            size.width * 0.62f, size.height * 0.70f
        )
        lineTo(size.width * 0.38f, size.height * 0.70f)
        cubicTo(
            size.width * 0.32f, size.height * 0.52f,
            size.width * 0.34f, size.height * 0.28f,
            size.width * 0.50f, size.height * 0.10f
        )
        close()
    }
    drawPath(body, Color.White.copy(alpha = 0.9f))
    drawPath(body, style.deep, style = Stroke(width = u(0.032f)))
    drawCircle(style.accent, u(0.10f), pt(0.50f, 0.40f))
    drawCircle(style.deep, u(0.10f), pt(0.50f, 0.40f), style = Stroke(width = u(0.03f)))
    listOf(-1f, 1f).forEach { side ->
        val fin = Path().apply {
            moveTo(size.width * (0.50f + side * 0.12f), size.height * 0.56f)
            quadraticBezierTo(
                size.width * (0.50f + side * 0.28f), size.height * 0.66f,
                size.width * (0.50f + side * 0.24f), size.height * 0.80f
            )
            lineTo(size.width * (0.50f + side * 0.12f), size.height * 0.72f)
            close()
        }
        drawPath(fin, EduNovaColors.CoralBright)
    }
    val flame = Path().apply {
        moveTo(size.width * 0.42f, size.height * 0.72f)
        quadraticBezierTo(size.width * 0.50f, size.height * 0.98f, size.width * 0.58f, size.height * 0.72f)
        close()
    }
    drawPath(flame, EduNovaColors.Amber)
    sparkle(pt(0.16f, 0.20f), u(0.07f), EduNovaColors.Amber)
    sparkle(pt(0.86f, 0.30f), u(0.05f), style.accent)
}

/** Friendly tutor robot face, drawn — used in the tutor empty state. */
@Composable
fun BotArt(modifier: Modifier = Modifier) {
    Canvas(modifier.clearAndSetSemantics { }) {
        val ink = EduNovaColors.Ink
        // Antenna.
        drawLine(ink, pt(0.50f, 0.20f), pt(0.50f, 0.08f), u(0.035f), StrokeCap.Round)
        drawCircle(EduNovaColors.Amber, u(0.055f), pt(0.50f, 0.07f))
        drawCircle(ink, u(0.055f), pt(0.50f, 0.07f), style = Stroke(width = u(0.028f)))
        // Ears.
        drawRoundRect(EduNovaColors.CoralBright, pt(0.10f, 0.42f), Size(u(0.09f), u(0.20f)), CornerRadius(u(0.04f)))
        drawRoundRect(EduNovaColors.CoralBright, pt(0.81f, 0.42f), Size(u(0.09f), u(0.20f)), CornerRadius(u(0.04f)))
        // Head.
        drawRoundRect(
            color = EduNovaColors.Indigo,
            topLeft = pt(0.18f, 0.20f),
            size = Size(size.width * 0.64f, size.height * 0.58f),
            cornerRadius = CornerRadius(u(0.16f))
        )
        drawRoundRect(
            color = ink,
            topLeft = pt(0.18f, 0.20f),
            size = Size(size.width * 0.64f, size.height * 0.58f),
            cornerRadius = CornerRadius(u(0.16f)),
            style = Stroke(width = u(0.035f))
        )
        // Face screen.
        drawRoundRect(
            color = Color(0xFFFFF6E9),
            topLeft = pt(0.26f, 0.30f),
            size = Size(size.width * 0.48f, size.height * 0.38f),
            cornerRadius = CornerRadius(u(0.12f))
        )
        // Eyes + smile + cheeks.
        drawCircle(ink, u(0.045f), pt(0.40f, 0.46f))
        drawCircle(ink, u(0.045f), pt(0.60f, 0.46f))
        drawCircle(Color.White, u(0.016f), pt(0.415f, 0.445f))
        drawCircle(Color.White, u(0.016f), pt(0.615f, 0.445f))
        drawArc(
            color = ink, startAngle = 20f, sweepAngle = 140f, useCenter = false,
            topLeft = pt(0.42f, 0.48f), size = Size(size.width * 0.16f, size.height * 0.14f),
            style = Stroke(width = u(0.035f), cap = StrokeCap.Round)
        )
        drawCircle(EduNovaColors.CoralBright.copy(alpha = 0.55f), u(0.04f), pt(0.33f, 0.56f))
        drawCircle(EduNovaColors.CoralBright.copy(alpha = 0.55f), u(0.04f), pt(0.67f, 0.56f))
        sparkle(pt(0.90f, 0.14f), u(0.06f), EduNovaColors.Amber)
        sparkle(pt(0.08f, 0.86f), u(0.05f), EduNovaColors.Teal)
    }
}

/** Gold crown for the leaderboard winner, drawn (no crown in Material icons). */
@Composable
fun CrownArt(modifier: Modifier = Modifier) {
    Canvas(modifier.clearAndSetSemantics { }) {
        val crown = Path().apply {
            moveTo(size.width * 0.06f, size.height * 0.82f)
            lineTo(size.width * 0.06f, size.height * 0.34f)
            lineTo(size.width * 0.30f, size.height * 0.58f)
            lineTo(size.width * 0.50f, size.height * 0.18f)
            lineTo(size.width * 0.70f, size.height * 0.58f)
            lineTo(size.width * 0.94f, size.height * 0.34f)
            lineTo(size.width * 0.94f, size.height * 0.82f)
            close()
        }
        drawPath(crown, EduNovaColors.Amber)
        drawPath(crown, EduNovaColors.AmberDeep, style = Stroke(width = u(0.05f)))
        drawCircle(EduNovaColors.Coral, u(0.09f), pt(0.50f, 0.66f))
        drawCircle(EduNovaColors.Teal, u(0.07f), pt(0.24f, 0.70f))
        drawCircle(EduNovaColors.Indigo, u(0.07f), pt(0.76f, 0.70f))
        listOf(0.06f, 0.50f, 0.94f).forEachIndexed { i, x ->
            val y = if (i == 1) 0.14f else 0.30f
            drawCircle(EduNovaColors.Amber, u(0.08f), pt(x, y))
            drawCircle(EduNovaColors.AmberDeep, u(0.08f), pt(x, y), style = Stroke(width = u(0.04f)))
        }
    }
}

/** Soft decorative blobs + sparkles behind hero areas. */
@Composable
fun DecorativeBackdrop(modifier: Modifier = Modifier, tint: Color = EduNovaColors.Amber) {
    Canvas(modifier.clearAndSetSemantics { }) {
        drawCircle(tint.copy(alpha = 0.16f), size.minDimension * 0.42f, Offset(size.width * 0.92f, size.height * 0.05f))
        drawCircle(EduNovaColors.CoralBright.copy(alpha = 0.12f), size.minDimension * 0.30f, Offset(size.width * 0.04f, size.height * 0.92f))
        drawCircle(EduNovaColors.Teal.copy(alpha = 0.12f), size.minDimension * 0.18f, Offset(size.width * 0.16f, size.height * 0.10f))
        val r = size.minDimension * 0.035f
        sparkle(Offset(size.width * 0.82f, size.height * 0.34f), r, tint.copy(alpha = 0.7f))
        sparkle(Offset(size.width * 0.10f, size.height * 0.48f), r * 0.8f, EduNovaColors.CoralBright.copy(alpha = 0.6f))
        // Dot grid, bottom-right.
        for (row in 0..2) for (col in 0..3) {
            drawCircle(
                EduNovaColors.Ink.copy(alpha = 0.10f), size.minDimension * 0.012f,
                Offset(size.width * (0.78f + col * 0.055f), size.height * (0.72f + row * 0.09f))
            )
        }
        // A few confetti dashes.
        for ((x, y, angle) in listOf(Triple(0.24f, 0.24f, 30f), Triple(0.68f, 0.14f, -24f), Triple(0.40f, 0.86f, 18f))) {
            rotate(angle, Offset(size.width * x, size.height * y)) {
                drawRoundRect(
                    color = EduNovaColors.Indigo.copy(alpha = 0.35f),
                    topLeft = Offset(size.width * x - size.minDimension * 0.035f, size.height * y - size.minDimension * 0.010f),
                    size = Size(size.minDimension * 0.07f, size.minDimension * 0.02f),
                    cornerRadius = CornerRadius(size.minDimension * 0.01f)
                )
            }
        }
        // Orbit ring accent.
        val c = Offset(size.width * 0.90f, size.height * 0.78f)
        drawCircle(EduNovaColors.Indigo.copy(alpha = 0.20f), size.minDimension * 0.09f, c, style = Stroke(width = size.minDimension * 0.014f))
        val a = PI / 4
        drawCircle(
            EduNovaColors.CoralBright,
            size.minDimension * 0.022f,
            Offset(c.x + (size.minDimension * 0.09f * cos(a)).toFloat(), c.y - (size.minDimension * 0.09f * sin(a)).toFloat())
        )
    }
}

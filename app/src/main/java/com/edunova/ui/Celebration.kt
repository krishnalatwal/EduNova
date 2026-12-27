package com.edunova.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import kotlin.math.sin
import kotlin.random.Random

/**
 * Celebration layer: hand-authored Lottie star-burst (assets/lottie)
 * plus a Canvas confetti rain underneath. If the Lottie asset ever fails
 * to parse on a device, the confetti still carries the moment — the
 * celebration never depends on a single mechanism.
 */
@Composable
fun CelebrationOverlay(modifier: Modifier = Modifier, playKey: Any = Unit) {
    Box(modifier.clearAndSetSemantics { }) {
        ConfettiRain(playKey = playKey, modifier = Modifier.fillMaxSize())
        val composition by rememberLottieComposition(
            LottieCompositionSpec.Asset("lottie/celebration.json")
        )
        val progress by animateLottieCompositionAsState(
            composition = composition,
            iterations = 1,
            restartOnPlay = true
        )
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.fillMaxSize()
        )
    }
}

/** Looping bouncing-book Lottie for onboarding / empty states. */
@Composable
fun BouncingBook(modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.Asset("lottie/bouncing_book.json")
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )
    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier.clearAndSetSemantics { }
    )
}

private data class ConfettiPiece(
    val xFraction: Float,
    val delay: Float,
    val speed: Float,
    val swayPhase: Float,
    val size: Float,
    val color: Color,
    val rotationSpeed: Float,
    val round: Boolean
)

@Composable
fun ConfettiRain(modifier: Modifier = Modifier, playKey: Any = Unit) {
    val pieces = remember {
        val random = Random(20261227)
        val colors = listOf(
            EduNovaColors.Indigo, EduNovaColors.CoralBright, EduNovaColors.Amber,
            EduNovaColors.Teal, EduNovaColors.Violet, EduNovaColors.Pink,
            EduNovaColors.Green
        )
        List(90) {
            ConfettiPiece(
                xFraction = random.nextFloat(),
                delay = random.nextFloat() * 0.35f,
                speed = 0.75f + random.nextFloat() * 0.55f,
                swayPhase = random.nextFloat() * 6.28f,
                size = 7f + random.nextFloat() * 9f,
                color = colors[random.nextInt(colors.size)],
                rotationSpeed = (random.nextFloat() - 0.5f) * 720f,
                round = random.nextBoolean()
            )
        }
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(playKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 2600))
    }
    Canvas(modifier.clearAndSetSemantics { }) {
        val t = progress.value
        if (t <= 0f || t >= 1f) return@Canvas
        pieces.forEach { piece ->
            val local = ((t - piece.delay) / (1f - piece.delay)).coerceIn(0f, 1f)
            if (local <= 0f) return@forEach
            val fall = local * piece.speed
            val y = -30f + fall * (size.height + 60f)
            val sway = sin(local * 9f + piece.swayPhase) * 26f
            val x = piece.xFraction * size.width + sway
            val alpha = when {
                local < 0.08f -> local / 0.08f
                local > 0.82f -> (1f - local) / 0.18f
                else -> 1f
            }.coerceIn(0f, 1f)
            val color = piece.color.copy(alpha = alpha)
            if (piece.round) {
                drawCircle(color, piece.size * 0.42f, Offset(x, y))
            } else {
                rotate(local * piece.rotationSpeed, Offset(x, y)) {
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x - piece.size / 2f, y - piece.size * 0.30f),
                        size = Size(piece.size, piece.size * 0.60f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
            }
        }
    }
}

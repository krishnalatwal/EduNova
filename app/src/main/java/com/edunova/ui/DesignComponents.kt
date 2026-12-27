package com.edunova.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edunova.domain.Gamification
import kotlinx.coroutines.delay

/**
 * Reusable chunky components: thick ink borders, hard offset shadows and
 * a physical press (the face travels down into its shadow). Every
 * interactive element keeps a 48dp+ touch target and a real label.
 */

@Composable
fun Modifier.fadeSlideIn(delayMillis: Int = 0): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        progress.animateTo(1f, tween(durationMillis = 420))
    }
    return this.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 28f
    }
}

@Composable
fun ChunkySurface(
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surface,
    radius: Dp = 28.dp,
    borderColor: Color = chunkyBorderColor(),
    borderWidth: Dp = 2.dp,
    shadowColor: Color = chunkyShadowColor(),
    shadowOffset: Dp = 5.dp,
    onClick: (() -> Unit)? = null,
    contentDescription: String? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shift by animateDpAsState(
        targetValue = if (pressed && onClick != null) shadowOffset - 1.dp else 0.dp,
        animationSpec = tween(90),
        label = "chunkyPress"
    )
    val density = LocalDensity.current
    val shape = RoundedCornerShape(radius)
    Box(modifier.padding(bottom = shadowOffset), contentAlignment = contentAlignment) {
        Box(
            Modifier
                .offset(y = shift)
                .drawBehind {
                    val dy = with(density) { (shadowOffset - shift).toPx() }
                    val r = with(density) { radius.toPx() }
                    drawRoundRect(
                        color = shadowColor,
                        topLeft = Offset(0f, dy),
                        size = size,
                        cornerRadius = CornerRadius(r, r)
                    )
                }
                .background(container, shape)
                .border(borderWidth, borderColor, shape)
                .clip(shape)
                .then(
                    if (onClick != null) Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick
                    ) else Modifier
                )
                .then(
                    if (contentDescription != null) Modifier.semantics {
                        this.contentDescription = contentDescription
                    } else Modifier
                )
                .padding(contentPadding)
        ) { content() }
    }
}

@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = EduNovaColors.Indigo,
    contentColor: Color = Color.White,
    shadowColor: Color = chunkyShadowColor(),
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val dark = isSystemInDarkTheme()
    val bg = if (enabled) container else if (dark) Color(0xFF3A3352) else Color(0xFFD9CFBB)
    val fg = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant
    ChunkySurface(
        modifier = modifier,
        container = bg,
        radius = 20.dp,
        shadowColor = shadowColor,
        onClick = if (enabled) onClick else null,
        contentDescription = text
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text,
                style = MaterialTheme.typography.titleMedium,
                color = fg,
                textAlign = TextAlign.Center
            )
            if (trailingIcon != null) {
                Spacer(Modifier.width(10.dp))
                Icon(trailingIcon, contentDescription = null, tint = fg, modifier = Modifier.size(22.dp))
            }
        }
    }
}

/** White/cream secondary action that still reads as a physical button. */
@Composable
fun ChunkySecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true
) {
    ChunkyButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        container = MaterialTheme.colorScheme.surface,
        contentColor = contentColor,
        icon = icon,
        enabled = enabled
    )
}

@Composable
fun ChunkyChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedContainer: Color = EduNovaColors.Indigo,
    selectedContent: Color = Color.White,
    icon: ImageVector? = null,
    dotColor: Color? = null
) {
    val container = if (selected) selectedContainer else MaterialTheme.colorScheme.surface
    val content = if (selected) selectedContent else MaterialTheme.colorScheme.onSurface
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier
            .padding(bottom = 3.dp)
            .drawBehind {
                drawRoundRect(
                    color = if (selected) EduNovaColors.Ink else Color.Transparent,
                    topLeft = Offset(0f, 3.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
            }
            .background(container, shape)
            .border(2.dp, chunkyBorderColor(), shape)
            .clip(shape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (dotColor != null) {
                Box(
                    Modifier
                        .size(10.dp)
                        .background(dotColor, CircleShape)
                        .border(1.5.dp, chunkyBorderColor(), CircleShape)
                )
                Spacer(Modifier.width(8.dp))
            }
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(7.dp))
            }
            Text(label, style = MaterialTheme.typography.labelLarge, color = content, maxLines = 1)
        }
    }
}

@Composable
fun PillTag(
    text: String,
    container: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Row(
        modifier
            .background(container, RoundedCornerShape(50))
            .border(1.5.dp, chunkyBorderColor(), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IconDisc(
    icon: ImageVector,
    container: Color,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    contentDescription: String? = null
) {
    Box(
        modifier
            .size(size)
            .background(container, CircleShape)
            .border(2.dp, chunkyBorderColor(), CircleShape)
            .then(
                if (contentDescription != null) Modifier.semantics {
                    this.contentDescription = contentDescription
                } else Modifier.clearAndSetSemantics { }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.52f))
    }
}

private val avatarPalette = listOf(
    EduNovaColors.Indigo, EduNovaColors.Coral, EduNovaColors.Teal,
    EduNovaColors.AmberDeep, EduNovaColors.Sky, EduNovaColors.Pink,
    EduNovaColors.Green, EduNovaColors.Violet
)

fun avatarColor(name: String): Color =
    avatarPalette[(name.hashCode() and Int.MAX_VALUE) % avatarPalette.size]

@Composable
fun AvatarDisc(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    container: Color = avatarColor(name)
) {
    Box(
        modifier
            .size(size)
            .background(container, CircleShape)
            .border(2.dp, chunkyBorderColor(), CircleShape)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.trim().firstOrNull()?.uppercase() ?: "S",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.42f).sp,
            color = Color.White
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        if (subtitle != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Chunky top bar: disc back button, Fredoka title, optional actions. */
@Composable
fun ChunkyTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {}
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ChunkySurface(
            container = MaterialTheme.colorScheme.surface,
            radius = 16.dp,
            shadowOffset = 3.dp,
            onClick = onBack,
            contentDescription = "Back"
        ) {
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        actions()
    }
}

@Composable
fun ChunkyIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surface,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    ChunkySurface(
        modifier = modifier,
        container = container,
        radius = 16.dp,
        shadowOffset = 3.dp,
        onClick = onClick,
        contentDescription = contentDescription
    ) {
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint)
        }
    }
}

/** Animated XP / level ring with a gradient sweep. */
@Composable
fun XpRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 104.dp,
    strokeWidth: Dp = 12.dp,
    trackColor: Color = Color.White.copy(alpha = 0.25f),
    content: @Composable () -> Unit
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 900),
        label = "xpRing"
    )
    Box(
        modifier
            .size(size)
            .progressSemantics(animated)
            .semantics { contentDescription = "Level progress ${(animated * 100).toInt()} percent" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = -90f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (animated > 0.003f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(EduNovaColors.Amber, EduNovaColors.CoralBright, EduNovaColors.Amber)
                    ),
                    startAngle = -90f, sweepAngle = 360f * animated, useCenter = false,
                    topLeft = Offset(inset, inset), size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        content()
    }
}

/** Canvas flame with a gentle flicker; pair with a streak count. */
@Composable
fun StreakFlame(modifier: Modifier = Modifier, size: Dp = 30.dp) {
    val transition = rememberInfiniteTransition(label = "flame")
    val flicker by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "flameScale"
    )
    Canvas(
        modifier
            .size(size)
            .clearAndSetSemantics { }
            .graphicsLayer {
                scaleX = flicker
                scaleY = 2f - flicker
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        val outer = Path().apply {
            moveTo(w * 0.50f, 0f)
            cubicTo(w * 0.72f, h * 0.30f, w * 0.92f, h * 0.48f, w * 0.92f, h * 0.70f)
            cubicTo(w * 0.92f, h * 0.90f, w * 0.72f, h, w * 0.50f, h)
            cubicTo(w * 0.28f, h, w * 0.08f, h * 0.90f, w * 0.08f, h * 0.70f)
            cubicTo(w * 0.08f, h * 0.52f, w * 0.24f, h * 0.40f, w * 0.34f, h * 0.26f)
            cubicTo(w * 0.38f, h * 0.40f, w * 0.44f, h * 0.46f, w * 0.50f, h * 0.48f)
            cubicTo(w * 0.50f, h * 0.32f, w * 0.50f, h * 0.16f, w * 0.50f, 0f)
            close()
        }
        drawPath(outer, EduNovaColors.Coral)
        val inner = Path().apply {
            moveTo(w * 0.50f, h * 0.42f)
            cubicTo(w * 0.66f, h * 0.58f, w * 0.72f, h * 0.70f, w * 0.72f, h * 0.80f)
            cubicTo(w * 0.72f, h * 0.94f, w * 0.62f, h, w * 0.50f, h)
            cubicTo(w * 0.38f, h, w * 0.28f, h * 0.94f, w * 0.28f, h * 0.80f)
            cubicTo(w * 0.28f, h * 0.66f, w * 0.40f, h * 0.54f, w * 0.50f, h * 0.42f)
            close()
        }
        drawPath(inner, EduNovaColors.Amber)
        drawCircle(Color(0xFFFFE9B8), w * 0.11f, Offset(w * 0.50f, h * 0.84f))
    }
}

@Composable
fun StreakPill(streak: Int, modifier: Modifier = Modifier) {
    Row(
        modifier
            .background(
                if (isSystemInDarkTheme()) Color(0xFF4A211A) else Color(0xFFFFE4DE),
                RoundedCornerShape(50)
            )
            .border(2.dp, chunkyBorderColor(), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .semantics { contentDescription = "$streak day streak" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        StreakFlame(size = 20.dp)
        Spacer(Modifier.width(7.dp))
        Text(
            "$streak day${if (streak == 1) "" else "s"}",
            style = MaterialTheme.typography.labelLarge,
            color = if (isSystemInDarkTheme()) Color(0xFFFFC9BE) else EduNovaColors.CoralDeep
        )
    }
}

@Composable
fun ChunkyProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = EduNovaColors.Indigo,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: Dp = 16.dp
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700),
        label = "progressBar"
    )
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .progressSemantics(animated)
            .background(trackColor, RoundedCornerShape(50))
            .border(2.dp, chunkyBorderColor(), RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
    ) {
        if (animated > 0.01f) {
            Box(
                Modifier
                    .fillMaxWidth(animated)
                    .height(height)
                    .background(
                        Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.75f))),
                        RoundedCornerShape(50)
                    )
            )
        }
        // Gloss line for the chunky, tactile feel.
        Box(
            Modifier
                .fillMaxWidth()
                .height(height * 0.38f)
                .padding(horizontal = 4.dp)
                .background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
        )
    }
}

/** One segment per quiz question / flashcard; filled = answered. */
@Composable
fun SegmentedProgress(
    total: Int,
    completed: Int,
    modifier: Modifier = Modifier,
    color: Color = EduNovaColors.Indigo
) {
    Row(
        modifier
            .fillMaxWidth()
            .progressSemantics(if (total == 0) 0f else completed.toFloat() / total),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(total.coerceAtLeast(1)) { index ->
            val filled = index < completed
            val animated by animateFloatAsState(
                targetValue = if (filled) 1f else 0f,
                animationSpec = tween(350),
                label = "segment"
            )
            Box(
                Modifier
                    .weight(1f)
                    .height(14.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50))
                    .border(2.dp, chunkyBorderColor(), RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
            ) {
                if (animated > 0.01f) {
                    Box(
                        Modifier
                            .fillMaxWidth(animated)
                            .height(14.dp)
                            .background(color, RoundedCornerShape(50))
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedCounter(
    value: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    prefix: String = "",
    suffix: String = ""
) {
    val animated by animateIntAsState(
        targetValue = value,
        animationSpec = tween(durationMillis = 800),
        label = "counter"
    )
    Text("$prefix$animated$suffix", modifier = modifier, style = style, color = color)
}

fun badgeIcon(badge: Gamification.Badge): ImageVector = when (badge) {
    Gamification.Badge.FIRST_LESSON -> Icons.Filled.Flag
    Gamification.Badge.FIVE_LESSONS -> Icons.Filled.MenuBook
    Gamification.Badge.TEN_LESSONS -> Icons.Filled.School
    Gamification.Badge.PERFECT_QUIZ -> Icons.Filled.WorkspacePremium
    Gamification.Badge.STREAK_3 -> Icons.Filled.LocalFireDepartment
    Gamification.Badge.STREAK_7 -> Icons.Filled.Whatshot
    Gamification.Badge.XP_500 -> Icons.Filled.RocketLaunch
}

fun badgeColor(badge: Gamification.Badge): Color = when (badge) {
    Gamification.Badge.FIRST_LESSON -> EduNovaColors.Green
    Gamification.Badge.FIVE_LESSONS -> EduNovaColors.Indigo
    Gamification.Badge.TEN_LESSONS -> EduNovaColors.Violet
    Gamification.Badge.PERFECT_QUIZ -> EduNovaColors.Gold
    Gamification.Badge.STREAK_3 -> EduNovaColors.Coral
    Gamification.Badge.STREAK_7 -> EduNovaColors.CoralDeep
    Gamification.Badge.XP_500 -> EduNovaColors.Sky
}

/** Medal with ribbon tails; locked badges are muted with a lock disc. */
@Composable
fun BadgeMedal(
    badge: Gamification.Badge,
    earned: Boolean,
    modifier: Modifier = Modifier
) {
    val dark = isSystemInDarkTheme()
    val accent = badgeColor(badge)
    Column(
        modifier.semantics {
            contentDescription = "${badge.title}: ${badge.description}. " +
                if (earned) "Earned." else "Locked."
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Ribbon tails behind the medal.
            Row(Modifier.offset(y = 26.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .size(width = 16.dp, height = 30.dp)
                        .graphicsLayer { rotationZ = 14f }
                        .background(
                            if (earned) accent.copy(alpha = 0.75f)
                            else if (dark) Color(0xFF3A3352) else Color(0xFFD9CFBB),
                            RoundedCornerShape(4.dp)
                        )
                        .border(1.5.dp, chunkyBorderColor(), RoundedCornerShape(4.dp))
                )
                Box(
                    Modifier
                        .size(width = 16.dp, height = 30.dp)
                        .graphicsLayer { rotationZ = -14f }
                        .background(
                            if (earned) accent.copy(alpha = 0.55f)
                            else if (dark) Color(0xFF3A3352) else Color(0xFFD9CFBB),
                            RoundedCornerShape(4.dp)
                        )
                        .border(1.5.dp, chunkyBorderColor(), RoundedCornerShape(4.dp))
                )
            }
            Box(
                Modifier
                    .size(64.dp)
                    .background(
                        if (earned) accent
                        else if (dark) Color(0xFF3A3352) else Color(0xFFE7DCC4),
                        CircleShape
                    )
                    .border(2.5.dp, chunkyBorderColor(), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(50.dp)
                        .border(
                            2.dp,
                            if (earned) Color.White.copy(alpha = 0.65f)
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        badgeIcon(badge),
                        contentDescription = null,
                        tint = if (earned) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            if (!earned) {
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(24.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .border(2.dp, chunkyBorderColor(), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            badge.title,
            style = MaterialTheme.typography.labelMedium,
            color = if (earned) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

/** Shelf of every badge: earned in colour, locked muted. */
@Composable
fun BadgeShelf(earned: Set<Gamification.Badge>, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Gamification.Badge.entries.chunked(4).forEach { rowBadges ->
            Row(Modifier.fillMaxWidth()) {
                rowBadges.forEach { badge ->
                    BadgeMedal(badge, badge in earned, Modifier.weight(1f))
                }
                repeat(4 - rowBadges.size) { Spacer(Modifier.weight(1f)) }
            }
            // Shelf plank under each row.
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(
                        if (isSystemInDarkTheme()) Color(0xFF4A3A28) else Color(0xFFD9A05B),
                        RoundedCornerShape(50)
                    )
                    .border(1.5.dp, chunkyBorderColor(), RoundedCornerShape(50))
            )
        }
    }
}

data class ChartEntry(val label: String, val value: Float, val color: Color)

/** Animated Canvas bar chart (subject mastery), with dashed average line. */
@Composable
fun ProgressChart(entries: List<ChartEntry>, modifier: Modifier = Modifier) {
    if (entries.isEmpty()) return
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(entries) {
        reveal.snapTo(0f)
        reveal.animateTo(1f, tween(durationMillis = 800))
    }
    val gridColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
    val average = entries.map { it.value }.average().toFloat()
    Column(modifier) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(150.dp)
                .semantics {
                    contentDescription = entries.joinToString(", ") {
                        "${it.label} ${(it.value * 100).toInt()} percent"
                    }
                }
        ) {
            val slot = size.width / entries.size
            val barWidth = slot * 0.52f
            val topPad = 14.dp.toPx()
            val chartHeight = size.height - topPad - 6.dp.toPx()
            // Grid lines at 25/50/75/100%.
            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { fraction ->
                val y = topPad + chartHeight * (1f - fraction)
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1.5.dp.toPx())
            }
            entries.forEachIndexed { index, entry ->
                val barHeight = (chartHeight * entry.value.coerceIn(0f, 1f) * reveal.value)
                    .coerceAtLeast(6.dp.toPx())
                val x = slot * index + (slot - barWidth) / 2f
                val y = topPad + chartHeight - barHeight
                drawRoundRect(
                    color = entry.color,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.22f),
                    topLeft = Offset(x + 4.dp.toPx(), y + 4.dp.toPx()),
                    size = Size(barWidth * 0.34f, (barHeight - 8.dp.toPx()).coerceAtLeast(0f)),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawCircle(entry.color, 5.dp.toPx(), Offset(x + barWidth / 2f, y))
            }
            // Dashed average line.
            if (average > 0f) {
                val y = topPad + chartHeight * (1f - average)
                drawLine(
                    color = EduNovaColors.Coral,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                )
            }
            // Baseline.
            drawLine(
                color = gridColor,
                start = Offset(0f, topPad + chartHeight),
                end = Offset(size.width, topPad + chartHeight),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth()) {
            entries.forEach { entry ->
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        entry.label.substringBefore(" "),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${(entry.value * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

enum class EmptyArtKind { SEARCH, DONE, CARDS }

/** Drawn empty-state illustration (book + magnifier / star / cards). */
@Composable
fun EmptyStateArt(kind: EmptyArtKind, modifier: Modifier = Modifier) {
    Canvas(modifier.size(150.dp).clearAndSetSemantics { }) {
        val w = size.width
        val h = size.height
        fun p(x: Float, y: Float) = Offset(w * x, h * y)
        // Ground blob.
        drawOval(
            color = EduNovaColors.Amber.copy(alpha = 0.25f),
            topLeft = p(0.08f, 0.78f),
            size = Size(w * 0.84f, h * 0.16f)
        )
        when (kind) {
            EmptyArtKind.SEARCH -> {
                // Book.
                drawRoundRect(EduNovaColors.Indigo, p(0.14f, 0.28f), Size(w * 0.52f, h * 0.52f), CornerRadius(w * 0.06f))
                drawRoundRect(Color.White, p(0.22f, 0.34f), Size(w * 0.38f, h * 0.40f), CornerRadius(w * 0.04f))
                listOf(0.46f, 0.56f, 0.66f).forEach { y ->
                    drawLine(
                        EduNovaColors.Indigo.copy(alpha = 0.45f), p(0.28f, y), p(0.54f, y),
                        w * 0.035f, StrokeCap.Round
                    )
                }
                // Magnifier.
                drawCircle(Color.White.copy(alpha = 0.55f), w * 0.20f, p(0.68f, 0.58f))
                drawCircle(EduNovaColors.Coral, w * 0.20f, p(0.68f, 0.58f), style = Stroke(width = w * 0.055f))
                drawLine(EduNovaColors.CoralDeep, p(0.82f, 0.72f), p(0.94f, 0.86f), w * 0.07f, StrokeCap.Round)
            }
            EmptyArtKind.DONE -> {
                // Trophy cup.
                val cup = Path().apply {
                    moveTo(w * 0.28f, h * 0.18f)
                    lineTo(w * 0.72f, h * 0.18f)
                    cubicTo(w * 0.72f, h * 0.46f, w * 0.62f, h * 0.58f, w * 0.50f, h * 0.58f)
                    cubicTo(w * 0.38f, h * 0.58f, w * 0.28f, h * 0.46f, w * 0.28f, h * 0.18f)
                    close()
                }
                drawPath(cup, EduNovaColors.Amber)
                drawPath(cup, EduNovaColors.AmberDeep, style = Stroke(width = w * 0.03f))
                drawArc(
                    EduNovaColors.AmberDeep, 90f, 180f, false,
                    p(0.14f, 0.20f), Size(w * 0.22f, h * 0.26f), style = Stroke(width = w * 0.04f)
                )
                drawArc(
                    EduNovaColors.AmberDeep, -90f, 180f, false,
                    p(0.64f, 0.20f), Size(w * 0.22f, h * 0.26f), style = Stroke(width = w * 0.04f)
                )
                drawLine(EduNovaColors.AmberDeep, p(0.50f, 0.58f), p(0.50f, 0.72f), w * 0.06f, StrokeCap.Round)
                drawRoundRect(EduNovaColors.Indigo, p(0.34f, 0.72f), Size(w * 0.32f, h * 0.09f), CornerRadius(w * 0.03f))
                drawCircle(Color.White.copy(alpha = 0.85f), w * 0.07f, p(0.50f, 0.36f))
            }
            EmptyArtKind.CARDS -> {
                // Fanned flashcards.
                listOf(-16f to EduNovaColors.Teal, 0f to EduNovaColors.Amber, 16f to EduNovaColors.CoralBright)
                    .forEach { (angle, color) ->
                        rotate(angle, p(0.50f, 0.85f)) {
                            drawRoundRect(color, p(0.32f, 0.22f), Size(w * 0.36f, h * 0.56f), CornerRadius(w * 0.06f))
                            drawRoundRect(
                                Color.White.copy(alpha = 0.9f), p(0.38f, 0.30f),
                                Size(w * 0.24f, h * 0.10f), CornerRadius(w * 0.03f)
                            )
                        }
                    }
            }
        }
    }
}

@Composable
fun EmptyState(
    kind: EmptyArtKind,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        EmptyStateArt(kind)
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            ChunkyButton(actionLabel, onAction, container = EduNovaColors.Coral)
        }
    }
}

/** Chunky text field used for search, name, chat and API key inputs. */
@Composable
fun EduNovaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    isPassword: Boolean = false,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = label?.let { { Text(it, fontWeight = FontWeight.Bold) } },
        placeholder = placeholder?.let { { Text(it) } },
        leadingIcon = leadingIcon?.let {
            { Icon(it, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        },
        singleLine = singleLine,
        enabled = enabled,
        visualTransformation = if (isPassword) PasswordVisualTransformation()
        else VisualTransformation.None,
        shape = RoundedCornerShape(20.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedBorderColor = EduNovaColors.Indigo,
            unfocusedBorderColor = chunkyBorderColor(),
            focusedLabelColor = EduNovaColors.Indigo,
            cursorColor = EduNovaColors.Indigo
        ),
        textStyle = MaterialTheme.typography.bodyLarge
    )
}

/** Small stat tile: icon disc + animated value + label. */
@Composable
fun StatTile(
    label: String,
    value: String,
    icon: ImageVector,
    container: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    ChunkySurface(
        modifier = modifier,
        container = MaterialTheme.colorScheme.surface,
        radius = 22.dp,
        shadowOffset = 4.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp)
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconDisc(icon, container, tint, size = 40.dp)
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, maxLines = 1)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun BoltPill(xp: Int, modifier: Modifier = Modifier) {
    PillTag(
        text = "$xp XP",
        container = if (isSystemInDarkTheme()) Color(0xFF4A3408) else Color(0xFFFDEBC8),
        contentColor = if (isSystemInDarkTheme()) EduNovaColors.Amber else EduNovaColors.AmberDeep,
        modifier = modifier,
        icon = Icons.Filled.Bolt
    )
}

@Composable
fun springFloat(target: Float, label: String): Float {
    val value by animateFloatAsState(
        targetValue = target,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 260f),
        label = label
    )
    return value
}

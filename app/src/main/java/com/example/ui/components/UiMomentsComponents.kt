package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ZedBrandCrimson
import com.example.ui.theme.ZedBrandCrimsonGlow
import com.example.ui.theme.ZedBrandLegibleGreen
import com.example.ui.theme.ZedTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * UI Moments — Swipe to Confirm
 * Inspired by https://github.com/guanmo-ai/ui-moments (Swipe to Confirm).
 *
 * Tactile horizontal swipe track with spring-return physics, progressive glowing fill,
 * shimmering directional chevrons, and tap-to-confirm accessibility fallback.
 */
@Composable
fun UiMomentsSwipeToConfirm(
    label: String = "Slide to update",
    confirmedLabel: String = "Starting...",
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = ZedTheme.colors.accentPrimary,
    successColor: Color = ZedBrandLegibleGreen
) {
    val colors = ZedTheme.colors
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val trackHeight = 46.dp
    val knobSize = 38.dp
    val trackPadding = 4.dp

    val dragOffsetPx = remember { Animatable(0f) }
    var isConfirmed by remember { mutableStateOf(false) }

    val shimmerTransition = rememberInfiniteTransition(label = "swipe_chevron_shimmer")
    val shimmerPhase by shimmerTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "swipe_chevron_phase"
    )

    val knobBounce by animateFloatAsState(
        targetValue = if (isConfirmed) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "swipe_knob_bounce"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(trackHeight)
            .clip(RoundedCornerShape(trackHeight / 2))
            .background(
                if (colors.isDark) Color(0xFF14101A) else Color(0xFFEDE6EC)
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.45f),
                        colors.border.copy(alpha = 0.65f),
                        successColor.copy(alpha = if (isConfirmed) 0.7f else 0.25f)
                    )
                ),
                shape = RoundedCornerShape(trackHeight / 2)
            )
    ) {
        val maxDragPx = with(density) {
            (maxWidth - knobSize - trackPadding * 2).coerceAtLeast(1.dp).toPx()
        }
        val progress = (dragOffsetPx.value / maxDragPx).coerceIn(0f, 1f)

        fun triggerConfirm() {
            if (isConfirmed) return
            isConfirmed = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            scope.launch {
                dragOffsetPx.animateTo(
                    targetValue = maxDragPx,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = 460f
                    )
                )
                delay(120L)
                onConfirmed()
            }
        }

        // Progressive glowing trail behind the knob
        val fillWidthDp = with(density) {
            (dragOffsetPx.value + knobSize.toPx() + trackPadding.toPx() * 2)
                .coerceIn(0f, maxWidth.toPx())
                .toDp()
        }
        if (progress > 0.01f || isConfirmed) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(fillWidthDp)
                    .clip(RoundedCornerShape(trackHeight / 2))
                    .background(
                        Brush.horizontalGradient(
                            colors = if (isConfirmed) {
                                listOf(accentColor.copy(alpha = 0.85f), successColor.copy(alpha = 0.92f))
                            } else {
                                listOf(
                                    accentColor.copy(alpha = 0.28f + 0.45f * progress),
                                    ZedBrandCrimsonGlow.copy(alpha = 0.22f + 0.50f * progress)
                                )
                            }
                        )
                    )
            )
        }

        // Center prompt label + shimmering chevrons (fade out as you slide)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !isConfirmed,
                    onClick = { triggerConfirm() }
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(start = 24.dp)
            ) {
                Text(
                    text = if (isConfirmed) confirmedLabel else label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isConfirmed) {
                        Color.White
                    } else {
                        colors.textPrimary.copy(alpha = (1f - progress * 1.3f).coerceIn(0f, 0.92f))
                    }
                )
                if (!isConfirmed) {
                    val chevronBaseAlpha = (1f - progress * 1.5f).coerceIn(0f, 1f)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        for (i in 0..2) {
                            val wave = ((shimmerPhase * 3f - i * 0.45f) % 1f + 1f) % 1f
                            val alpha = (0.22f + 0.72f * (1f - kotlin.math.abs(wave - 0.5f) * 2f)) * chevronBaseAlpha
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = accentColor.copy(alpha = alpha.coerceIn(0f, 1f)),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Draggable glowing pill knob
        Box(
            modifier = Modifier
                .padding(trackPadding)
                .offset { IntOffset(dragOffsetPx.value.roundToInt(), 0) }
                .size(knobSize)
                .graphicsLayer {
                    scaleX = knobBounce
                    scaleY = knobBounce
                }
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = (if (isConfirmed) successColor else accentColor).copy(alpha = 0.65f),
                    spotColor = (if (isConfirmed) successColor else accentColor).copy(alpha = 0.75f)
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = if (isConfirmed) {
                            listOf(successColor, Color(0xFF16A34A))
                        } else {
                            listOf(ZedBrandCrimsonGlow, accentColor)
                        }
                    )
                )
                .pointerInput(maxDragPx, isConfirmed) {
                    if (isConfirmed) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragOffsetPx.value >= maxDragPx * 0.76f) {
                                triggerConfirm()
                            } else {
                                scope.launch {
                                    dragOffsetPx.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = 0.68f,
                                            stiffness = 420f
                                        )
                                    )
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                dragOffsetPx.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f)
                                )
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val next = (dragOffsetPx.value + dragAmount).coerceIn(0f, maxDragPx)
                            scope.launch { dragOffsetPx.snapTo(next) }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isConfirmed,
                transitionSpec = {
                    (fadeIn(tween(150)) + scaleIn(initialScale = 0.6f)) togetherWith
                        (fadeOut(tween(120)) + scaleOut(targetScale = 0.6f))
                },
                label = "swipe_knob_icon"
            ) { done ->
                Icon(
                    imageVector = if (done) Icons.Rounded.Check else Icons.Rounded.RocketLaunch,
                    contentDescription = if (done) "Confirmed" else label,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * UI Moments — Download Ring
 * Inspired by https://github.com/guanmo-ai/ui-moments (Download Ring).
 *
 * Crisp circular progress ring that smoothly animates its glowing arc and morphs
 * between idle badge, live percentage counter, and emerald completion checkmark.
 */
@Composable
fun UiMomentsDownloadRing(
    progress: Float,
    isDownloading: Boolean,
    isCompleted: Boolean = false,
    size: Dp = 64.dp,
    strokeWidth: Dp = 4.dp,
    accentColor: Color = ZedTheme.colors.accentPrimary,
    successColor: Color = ZedBrandLegibleGreen,
    modifier: Modifier = Modifier
) {
    val colors = ZedTheme.colors
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "download_ring_progress"
    )
    val ringColor by animateColorAsState(
        targetValue = if (isCompleted) successColor else accentColor,
        animationSpec = tween(260),
        label = "download_ring_color"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "download_ring_idle_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "download_ring_pulse"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)

            // Subtle track ring
            drawArc(
                color = if (colors.isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Active progress sweep
            val sweep = when {
                isCompleted -> 360f
                isDownloading -> (animatedProgress * 360f).coerceAtLeast(10f)
                else -> 360f * 0.28f
            }
            val startAngle = if (isDownloading || isCompleted) -90f else -135f
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(ringColor, ZedBrandCrimsonGlow, ringColor)
                ),
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        // Inner center glyph / percentage
        when {
            isCompleted -> {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Downloaded",
                    tint = successColor,
                    modifier = Modifier.size(size * 0.44f)
                )
            }
            isDownloading -> {
                Text(
                    text = "${(animatedProgress * 100f).roundToInt()}%",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = (size.value * 0.23f).sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.textPrimary
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.Rounded.ArrowDownward,
                    contentDescription = "Update Available",
                    tint = accentColor,
                    modifier = Modifier
                        .size(size * 0.44f)
                        .graphicsLayer {
                            scaleX = pulse
                            scaleY = pulse
                        }
                )
            }
        }
    }
}

/**
 * UI Moments — Ink Switch
 * Inspired by https://github.com/guanmo-ai/ui-moments (Ink Switch).
 *
 * Fluid ink-spill toggle switch: toggling blooms an expanding ink circle across
 * the pill track with spring thumb motion and subtle haptic feedback.
 */
@Composable
fun UiMomentsInkSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    activeColor: Color = ZedTheme.colors.accentPrimary
) {
    val colors = ZedTheme.colors
    val haptic = LocalHapticFeedback.current

    val inkRadiusFraction by animateFloatAsState(
        targetValue = if (checked) 1.35f else 0f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = 380f
        ),
        label = "ink_switch_spill"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = 480f
        ),
        label = "ink_switch_thumb_offset"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) activeColor.copy(alpha = 0.75f) else colors.border,
        animationSpec = tween(220),
        label = "ink_switch_border"
    )

    val trackWidth = 50.dp
    val trackHeight = 28.dp
    val thumbSize = 22.dp

    Box(
        modifier = modifier
            .width(trackWidth)
            .height(trackHeight)
            .clip(CircleShape)
            .background(
                if (colors.isDark) Color(0xFF1A1522) else Color(0xFFE5DCE3)
            )
            .border(1.dp, borderColor, CircleShape)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onValueChange = { next ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(next)
                }
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        // Ink-spill expanding circle from the right/left side
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (inkRadiusFraction > 0.01f) {
                val origin = Offset(x = size.width * 0.76f, y = size.height / 2f)
                drawCircle(
                    color = activeColor,
                    radius = size.width * inkRadiusFraction,
                    center = origin
                )
            }
        }

        // Tactile elevated thumb
        Box(
            modifier = Modifier
                .padding(3.dp)
                .offset(x = thumbOffset)
                .size(thumbSize)
                .shadow(
                    elevation = if (checked) 6.dp else 2.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.35f),
                    spotColor = Color.Black.copy(alpha = 0.4f)
                )
                .clip(CircleShape)
                .background(
                    if (checked) Color.White else if (colors.isDark) Color(0xFFD8D0E0) else Color.White
                )
        )
    }
}

/**
 * UI Moments — Copy Button
 * Inspired by https://github.com/guanmo-ai/ui-moments (Copy Button).
 *
 * Smoothly morphs from Copy icon to an emerald Checkmark with a spring pop
 * and auto-resets after 1.6s.
 */
@Composable
fun UiMomentsCopyButton(
    onCopy: () -> Unit,
    contentDescription: String = "Copy",
    modifier: Modifier = Modifier,
    tint: Color = ZedTheme.colors.accentPrimary,
    successTint: Color = ZedBrandLegibleGreen,
    iconSize: Dp = 18.dp
) {
    val haptic = LocalHapticFeedback.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1600L)
            copied = false
        }
    }

    val ringScale by animateFloatAsState(
        targetValue = if (copied) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 460f),
        label = "copy_morph_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (copied) successTint.copy(alpha = 0.16f) else Color.Transparent,
        animationSpec = tween(220),
        label = "copy_morph_bg"
    )

    Box(
        modifier = modifier
            .size(36.dp)
            .graphicsLayer {
                scaleX = ringScale
                scaleY = ringScale
            }
            .clip(CircleShape)
            .background(bgColor)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                copied = true
                onCopy()
            },
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = copied,
            transitionSpec = {
                (fadeIn(tween(150)) + scaleIn(initialScale = 0.5f, animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f))) togetherWith
                    (fadeOut(tween(110)) + scaleOut(targetScale = 0.5f))
            },
            label = "copy_icon_morph"
        ) { isDone ->
            Icon(
                imageVector = if (isDone) Icons.Default.Check else Icons.Default.ContentCopy,
                contentDescription = if (isDone) "Copied" else contentDescription,
                tint = if (isDone) successTint else tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * UI Moments — Paper Plane Send
 * Inspired by https://github.com/guanmo-ai/ui-moments (Paper Plane).
 *
 * Tilts back slightly, launches the paper plane diagonally up-right on send,
 * and springs smoothly back into the button from the bottom-left.
 */
@Composable
fun UiMomentsPaperPlaneSendButton(
    enabled: Boolean,
    onSend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ZedTheme.colors
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }
    val planeScale = remember { Animatable(1f) }
    val planeAlpha = remember { Animatable(1f) }

    fun launchPlane() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onSend()
        scope.launch {
            // 1. Anticipation pullback
            launch { offsetX.animateTo(-6f, tween(90, easing = FastOutSlowInEasing)) }
            launch { offsetY.animateTo(5f, tween(90, easing = FastOutSlowInEasing)) }
            rotation.animateTo(10f, tween(90, easing = FastOutSlowInEasing))

            // 2. Diagonal takeoff
            launch { offsetX.animateTo(62f, tween(340, easing = FastOutSlowInEasing)) }
            launch { offsetY.animateTo(-42f, tween(340, easing = FastOutSlowInEasing)) }
            launch { rotation.animateTo(-16f, tween(340)) }
            launch { planeScale.animateTo(0.45f, tween(340)) }
            planeAlpha.animateTo(0f, tween(300))

            // 3. Spring return from bottom-left
            offsetX.snapTo(-46f)
            offsetY.snapTo(24f)
            rotation.snapTo(12f)
            planeScale.snapTo(0.6f)

            launch { offsetX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)) }
            launch { offsetY.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)) }
            launch { rotation.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)) }
            launch { planeScale.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)) }
            planeAlpha.animateTo(1f, tween(240))
        }
    }

    Box(
        modifier = modifier
            .size(44.dp)
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
                shape = CircleShape,
                ambientColor = colors.accentPrimary.copy(alpha = 0.35f),
                spotColor = colors.accentPrimary.copy(alpha = 0.45f)
            )
            .zedGlassSurface(
                shape = CircleShape,
                fill = if (enabled) {
                    colors.accentPrimary
                } else if (colors.isDark) {
                    Color.White.copy(alpha = 0.06f)
                } else {
                    Color.Black.copy(alpha = 0.05f)
                },
                isDark = colors.isDark,
                sheenStrength = if (enabled) 1.4f else 0.6f
            )
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = { launchPlane() }),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = "Send to ZD",
            tint = if (enabled) colors.onAccentPrimary else colors.textMuted,
            modifier = Modifier
                .size(19.dp)
                .graphicsLayer {
                    translationX = offsetX.value
                    translationY = offsetY.value
                    rotationZ = rotation.value
                    scaleX = planeScale.value
                    scaleY = planeScale.value
                    alpha = planeAlpha.value
                }
        )
    }
}

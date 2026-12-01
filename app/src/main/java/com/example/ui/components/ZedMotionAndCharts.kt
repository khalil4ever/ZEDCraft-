package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.SweepGradientShader
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ZedEyebrowStyle
import com.example.ui.theme.ZedNumericStyle
import com.example.ui.theme.ZedTheme
import kotlinx.coroutines.delay

/**
 * ZEDCraft 2.0 motion + data-viz toolkit (native Compose interpretations of Motion, Magic UI and Recharts).
 *
 * Motion rules applied throughout (Emil Kowalski design-engineering guidance):
 *  - Entrances use a strong ease-out, 300–420ms; never animate from scale(0) — start at ~0.96 + fade.
 *  - Ambient loops are slow and subtle; all decorative motion is disabled when the user has
 *    turned system animations off (accessibility "Remove animations").
 */

/** True when the user disabled system animations (Developer options / Accessibility). */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
}

/** Staggered fade + rise entrance for list/bento items. */
fun Modifier.zedStaggeredEntrance(index: Int, baseDelayMs: Long = 45L): Modifier = composed {
    val reduced = rememberReducedMotion()
    val progress = remember { Animatable(if (reduced) 1f else 0f) }
    val density = LocalDensity.current
    LaunchedEffect(Unit) {
        if (!reduced) {
            delay((index.coerceIn(0, 10)) * baseDelayMs)
            progress.animateTo(1f, tween(durationMillis = 420, easing = ZedEaseOut))
        }
    }
    graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * with(density) { 14.dp.toPx() }
        val s = 0.97f + 0.03f * progress.value
        scaleX = s
        scaleY = s
    }
}

/**
 * Magic UI-inspired "border beam": a slow luminous arc travelling around the shape outline.
 * Falls back to a static brand hairline when motion is reduced.
 */
fun Modifier.zedBorderBeam(
    shape: Shape,
    width: Dp = 1.2.dp,
    durationMs: Int = 5200,
    beamColor: Color? = null
): Modifier = composed {
    val colors = ZedTheme.colors
    val reduced = rememberReducedMotion()
    val beam = beamColor ?: colors.accentPrimary
    val angle = if (reduced) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "border_beam")
        val a by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(durationMs, easing = LinearEasing), RepeatMode.Restart),
            label = "border_beam_angle"
        )
        a
    }
    drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val strokePx = width.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)
        onDrawWithContent {
            drawContent()
            val shader = SweepGradientShader(
                center = center,
                colors = listOf(
                    Color.Transparent,
                    Color.Transparent,
                    beam.copy(alpha = 0.0f),
                    beam.copy(alpha = 0.95f),
                    Color.Transparent
                ),
                colorStops = listOf(0f, 0.55f, 0.72f, 0.86f, 1f)
            )
            val matrix = android.graphics.Matrix().apply { setRotate(angle, center.x, center.y) }
            shader.setLocalMatrix(matrix)
            drawOutline(outline = outline, brush = ShaderBrush(shader), style = Stroke(width = strokePx))
        }
    }
}

/** Animated tabular-number counter text. */
@Composable
fun ZedAnimatedCounter(
    value: Int,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    color: Color = ZedTheme.colors.textPrimary,
    style: androidx.compose.ui.text.TextStyle = ZedNumericStyle
) {
    val reduced = rememberReducedMotion()
    val animated by animateIntAsState(
        targetValue = value,
        animationSpec = if (reduced) tween(0) else tween(900, easing = ZedEaseOut),
        label = "zed_counter"
    )
    Text(text = "$prefix$animated$suffix", style = style, color = color, modifier = modifier)
}

/** Eyebrow label (uppercase mono) used above section titles. */
@Composable
fun ZedEyebrow(text: String, modifier: Modifier = Modifier, color: Color = ZedTheme.colors.textMuted) {
    Text(text = text.uppercase(), style = ZedEyebrowStyle, color = color, modifier = modifier)
}

// ---------------------------------------------------------------------------
// Recharts-inspired Canvas charts
// ---------------------------------------------------------------------------

/**
 * Smooth monotone area chart with gradient fill, draw-in animation and a glowing end marker.
 */
@Composable
fun ZedSparklineChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = ZedTheme.colors.accentPrimary,
    fillAlpha: Float = 0.22f,
    strokeWidth: Dp = 2.dp,
    showGrid: Boolean = true,
    showEndDot: Boolean = true,
    contentDescription: String = "Trend chart"
) {
    val colors = ZedTheme.colors
    val reduced = rememberReducedMotion()
    val progress = remember(values) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(values) {
        if (!reduced) progress.animateTo(1f, tween(1100, easing = ZedEaseOut))
    }
    val gridColor = colors.border.copy(alpha = 0.6f)

    Canvas(modifier = modifier.semantics { this.contentDescription = contentDescription }) {
        if (values.size < 2) return@Canvas
        val maxV = values.max()
        val minV = values.min()
        val range = (maxV - minV).takeIf { it > 0f } ?: 1f
        val padTop = 6.dp.toPx()
        val padBottom = 4.dp.toPx()
        val usableH = size.height - padTop - padBottom
        val stepX = size.width / (values.size - 1)
        val points = values.mapIndexed { i, v ->
            Offset(i * stepX, padTop + usableH * (1f - (v - minV) / range))
        }

        if (showGrid) {
            repeat(3) { row ->
                val y = padTop + usableH * (row / 2f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f,
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
                )
            }
        }

        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                val p0 = points[i - 1]
                val p1 = points[i]
                val cx = (p0.x + p1.x) / 2f
                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
            }
        }
        val area = Path().apply {
            addPath(line)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }

        clipRect(right = size.width * progress.value) {
            drawPath(
                path = area,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = fillAlpha), lineColor.copy(alpha = 0f)),
                    startY = 0f,
                    endY = size.height
                )
            )
            drawPath(
                path = line,
                color = lineColor,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }

        if (showEndDot && progress.value > 0.98f) {
            val end = points.last()
            drawCircle(color = lineColor.copy(alpha = 0.22f), radius = 7.dp.toPx(), center = end)
            drawCircle(color = lineColor, radius = 3.5.dp.toPx(), center = end)
        }
    }
}

data class ZedChartBar(
    val label: String,
    val value: Float,
    val displayValue: String,
    val highlight: Boolean = false
)

/** Horizontal comparison bars (competitor benchmark, keyword opportunity vs difficulty, etc.). */
@Composable
fun ZedHorizontalBarChart(
    bars: List<ZedChartBar>,
    modifier: Modifier = Modifier,
    accent: Color = ZedTheme.colors.accentPrimary,
    maxValue: Float? = null
) {
    val colors = ZedTheme.colors
    val ceiling = (maxValue ?: bars.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(0.0001f)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        bars.forEachIndexed { index, bar ->
            val fraction = (bar.value / ceiling).coerceIn(0f, 1f)
            val reduced = rememberReducedMotion()
            val animated by animateFloatAsState(
                targetValue = fraction,
                animationSpec = if (reduced) tween(0) else tween(700 + index * 90, easing = ZedEaseOut),
                label = "bar_$index"
            )
            Column(modifier = Modifier.semantics { contentDescription = "${bar.label}: ${bar.displayValue}" }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bar.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (bar.highlight) colors.textPrimary else colors.textSecondary,
                        fontWeight = if (bar.highlight) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = bar.displayValue,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (bar.highlight) accent else colors.textSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.elevated)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animated)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (bar.highlight) {
                                    Brush.horizontalGradient(listOf(accent.copy(alpha = 0.65f), accent))
                                } else {
                                    Brush.horizontalGradient(listOf(colors.textMuted.copy(alpha = 0.35f), colors.textMuted.copy(alpha = 0.6f)))
                                }
                            )
                    )
                }
            }
        }
    }
}

data class ZedDonutSegment(val label: String, val value: Float, val color: Color)

/** Donut chart with rounded segment caps, gaps and an animated sweep; legend rendered beside it. */
@Composable
fun ZedDonutChart(
    segments: List<ZedDonutSegment>,
    centerValue: String,
    centerLabel: String,
    modifier: Modifier = Modifier,
    diameter: Dp = 132.dp,
    thickness: Dp = 14.dp
) {
    val colors = ZedTheme.colors
    val reduced = rememberReducedMotion()
    val progress = remember(segments) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(segments) {
        if (!reduced) progress.animateTo(1f, tween(1000, easing = ZedEaseOut))
    }
    val total = segments.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(0.0001f)
    val trackColor = colors.elevated

    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(diameter), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = thickness.toPx()
                val inset = strokePx / 2f
                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx)
                )
                val gap = if (segments.count { it.value > 0f } > 1) 6f else 0f
                var start = -90f
                segments.forEach { seg ->
                    val sweep = 360f * (seg.value / total) * progress.value
                    if (sweep > gap) {
                        drawArc(
                            color = seg.color,
                            startAngle = start + gap / 2f,
                            sweepAngle = sweep - gap,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                    start += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = centerValue,
                    style = ZedNumericStyle.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                    color = colors.textPrimary,
                    maxLines = 1
                )
                Text(text = centerLabel, style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            segments.forEach { seg ->
                val pct = (seg.value / total * 100f).toInt()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(seg.color)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = seg.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/** Vertical mini column chart (e.g. last N videos views) with rounded tops and highlighted max. */
@Composable
fun ZedColumnChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    accent: Color = ZedTheme.colors.accentPrimary,
    contentDescription: String = "Column chart"
) {
    val colors = ZedTheme.colors
    val reduced = rememberReducedMotion()
    val progress = remember(values) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(values) {
        if (!reduced) progress.animateTo(1f, tween(900, easing = ZedEaseOut))
    }
    val muted = colors.textMuted.copy(alpha = 0.35f)
    Canvas(modifier = modifier.semantics { this.contentDescription = contentDescription }) {
        if (values.isEmpty()) return@Canvas
        val maxV = values.max().coerceAtLeast(0.0001f)
        val maxIndex = values.indexOf(values.max())
        val gapPx = 6.dp.toPx()
        val barW = ((size.width - gapPx * (values.size - 1)) / values.size).coerceAtLeast(2f)
        values.forEachIndexed { i, v ->
            val h = (size.height * (v / maxV) * progress.value).coerceAtLeast(3.dp.toPx())
            val x = i * (barW + gapPx)
            drawRoundRect(
                color = if (i == maxIndex) accent else muted,
                topLeft = Offset(x, size.height - h),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW / 2.5f, barW / 2.5f)
            )
        }
    }
}

/** Segmented progress meter (e.g. tag character budget, checklist completion). */
@Composable
fun ZedSegmentedMeter(
    fraction: Float,
    modifier: Modifier = Modifier,
    segments: Int = 24,
    activeColor: Color = ZedTheme.colors.accentPrimary,
    height: Dp = 8.dp
) {
    val colors = ZedTheme.colors
    val animated by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(600, easing = ZedEaseOut), label = "meter")
    Row(modifier = modifier.height(height), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(segments) { i ->
            val on = (i + 1) / segments.toFloat() <= animated + 0.0001f
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (on) activeColor else colors.elevated)
            )
        }
    }
}

/** Soft radial spotlight backdrop used behind hero content (Magic UI "spotlight" feel). */
fun Modifier.zedSpotlight(color: Color, radiusFraction: Float = 0.9f, alpha: Float = 0.18f): Modifier =
    drawWithCache {
        val brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), Color.Transparent),
            center = Offset(size.width * 0.85f, 0f),
            radius = size.maxDimension * radiusFraction
        )
        onDrawBehind { drawRect(brush) }
    }

/** Small leading padding helper for consistent 4pt spacing. */
object ZedSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
}

@Composable
internal fun ZedDot(color: Color, size: Dp = 6.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
            .padding(0.dp)
    )
}

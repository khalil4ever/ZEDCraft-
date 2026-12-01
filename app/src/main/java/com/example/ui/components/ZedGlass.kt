package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ZedTheme

/**
 * ZEDCraft polished glassmorphism layer.
 *
 * One surface recipe used by every card, sheet row group and chat bubble:
 *  - translucent frosted fill (the brand background breathes through)
 *  - soft top-down light sheen (glass thickness)
 *  - diagonal light-catching hairline rim (bright top-left -> faint bottom-right)
 *  - optional accent tint on the rim for pressed / selected states
 */
object ZedGlass {
    fun rimBrush(isDark: Boolean, tint: Color? = null, strength: Float = 1f): Brush {
        val colors = if (isDark) {
            listOf(
                Color.White.copy(alpha = 0.24f * strength),
                Color.White.copy(alpha = 0.07f * strength),
                Color.White.copy(alpha = 0.03f * strength),
                (tint ?: Color.White).copy(alpha = (if (tint != null) 0.34f else 0.10f) * strength)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.95f),
                Color.Black.copy(alpha = 0.05f),
                Color.Black.copy(alpha = 0.07f),
                (tint ?: Color.Black).copy(alpha = if (tint != null) 0.30f else 0.08f)
            )
        }
        return Brush.linearGradient(colors, start = Offset.Zero, end = Offset.Infinite)
    }

    fun rimStroke(isDark: Boolean, width: Dp = 1.dp, tint: Color? = null): BorderStroke =
        BorderStroke(width, rimBrush(isDark, tint))
}

/** True when a caller passed the plain theme hairline (so we can upgrade it to a glass rim). */
@Composable
internal fun BorderStroke?.isNeutralThemeBorder(): Boolean {
    if (this == null) return true
    val solid = (brush as? SolidColor)?.value ?: return false
    val c = ZedTheme.colors
    fun sameRgb(a: Color, b: Color) = a.red == b.red && a.green == b.green && a.blue == b.blue
    return sameRgb(solid, c.border) || sameRgb(solid, c.borderStrong)
}

/**
 * Paints the full glass recipe around a composable: fill + sheen behind the content,
 * rim on top. Use with a transparent container so the fill is the one you control.
 */
fun Modifier.zedGlassSurface(
    shape: Shape,
    fill: Color,
    isDark: Boolean,
    drawRim: Boolean = true,
    rimTint: Color? = null,
    rimWidth: Dp = 1.dp,
    sheenStrength: Float = 1f
): Modifier = drawWithCache {
    val outline = shape.createOutline(size, layoutDirection, this)
    val sheen = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = (if (isDark) 0.06f else 0.55f) * sheenStrength),
            Color.Transparent
        ),
        startY = 0f,
        endY = size.height * 0.6f
    )
    val rim = ZedGlass.rimBrush(isDark, rimTint)
    val stroke = Stroke(width = rimWidth.toPx())
    onDrawWithContent {
        drawOutline(outline, color = fill)
        drawOutline(outline, brush = sheen)
        drawContent()
        if (drawRim) drawOutline(outline, brush = rim, style = stroke)
    }
}

/** Standalone polished glass container. */
@Composable
fun ZedGlassBox(
    modifier: Modifier = Modifier,
    shape: Shape,
    fill: Color = ZedTheme.colors.card,
    rimTint: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = ZedTheme.colors.isDark
    Box(
        modifier = modifier
            .zedGlassSurface(shape = shape, fill = fill, isDark = isDark, rimTint = rimTint)
            .clip(shape),
        content = content
    )
}

package com.example.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ZedTheme
import androidx.compose.material3.Button as M3Button
import androidx.compose.material3.Card as M3Card
import androidx.compose.material3.IconButton as M3IconButton
import androidx.compose.material3.OutlinedButton as M3OutlinedButton
import androidx.compose.material3.TextButton as M3TextButton

/**
 * ZEDCraft 2.0 drop-in primitives.
 *
 * These mirror the Material 3 Card / Button / OutlinedButton / TextButton / IconButton
 * signatures exactly, so screens keep every argument, callback, enabled-state and testTag,
 * while gaining the 2026 design-engineering layer:
 *  - Tactile press feedback (Emil Kowalski rule: scale ~0.97, ease-out, < 200ms, never from 0).
 *  - Specular hairline highlight on the top edge of cards (Linear / Vercel style surface depth).
 */

/** Strong ease-out curve ("easeOutQuint"-like) — the default curve for UI feedback. */
val ZedEaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

/** Smooth in-out curve for on-screen movement. */
val ZedEaseInOut = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)

@Composable
private fun pressScale(interactionSource: MutableInteractionSource, pressedScale: Float): Float {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = if (pressed) {
            tween(durationMillis = 110, easing = ZedEaseOut)
        } else {
            spring(dampingRatio = 0.52f, stiffness = 520f)
        },
        label = "zed_press_scale"
    )
    return scale
}

/** Specular top-edge highlight; avoids rounded corners by insetting the line. */
fun Modifier.zedSpecularEdge(color: Color, inset: Float = 0.12f): Modifier = drawWithContent {
    drawContent()
    if (color.alpha > 0f && size.width > 0f) {
        val startX = size.width * inset
        val endX = size.width * (1f - inset)
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, color, Color.Transparent),
                startX = startX,
                endX = endX
            ),
            start = Offset(startX, 0.75f),
            end = Offset(endX, 0.75f),
            strokeWidth = 1.2f
        )
    }
}

private fun CardColors.asGlassContainer(): CardColors = CardColors(
    containerColor = Color.Transparent,
    contentColor = contentColor,
    disabledContainerColor = Color.Transparent,
    disabledContentColor = disabledContentColor
)

@Composable
fun ZedCard(
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = ZedTheme.colors.isDark
    val upgradeRim = border.isNeutralThemeBorder()
    M3Card(
        modifier = modifier.zedGlassSurface(
            shape = shape,
            fill = colors.containerColor,
            isDark = isDark,
            drawRim = upgradeRim
        ),
        shape = shape,
        colors = colors.asGlassContainer(),
        elevation = elevation,
        border = if (upgradeRim) null else border,
        content = content
    )
}

@Composable
fun ZedCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val scale = pressScale(source, 0.975f)
    val pressed by source.collectIsPressedAsState()
    val theme = ZedTheme.colors
    val upgradeRim = border.isNeutralThemeBorder()
    M3Card(
        onClick = onClick,
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .zedGlassSurface(
                shape = shape,
                fill = colors.containerColor,
                isDark = theme.isDark,
                drawRim = upgradeRim,
                rimTint = if (pressed) theme.accentPrimary else null
            ),
        enabled = enabled,
        shape = shape,
        colors = colors.asGlassContainer(),
        elevation = elevation,
        border = if (upgradeRim) null else border,
        interactionSource = source,
        content = content
    )
}

/** Soft top specular glass sheen + subtle bottom internal glow for polished glass motion buttons. */
private fun Modifier.zedGlassButtonSheen(
    topAlpha: Float = 0.22f,
    bottomAlpha: Float = 0.20f,
    pressedBoost: Float = 0f
): Modifier = drawWithContent {
    drawContent()
    if (size.width <= 0f || size.height <= 0f) return@drawWithContent
    val boost = 1f + pressedBoost * 0.45f
    if (topAlpha > 0f) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = (topAlpha * boost).coerceAtMost(0.45f)),
                    Color.Transparent
                ),
                startY = 0f,
                endY = size.height * 0.55f
            )
        )
    }
    if (bottomAlpha > 0f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = (bottomAlpha * boost).coerceAtMost(0.40f)),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 1.12f),
                radius = size.width * 0.46f
            ),
            radius = size.width * 0.46f,
            center = Offset(size.width * 0.5f, size.height * 1.12f)
        )
    }
}

@Composable
fun ZedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.shape,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(
        defaultElevation = 0.dp,
        pressedElevation = 0.dp,
        focusedElevation = 0.dp,
        hoveredElevation = 0.dp,
        disabledElevation = 0.dp
    ),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale = pressScale(source, 0.965f)
    val pressGlow by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = tween(durationMillis = if (pressed) 90 else 220, easing = ZedEaseOut),
        label = "zed_btn_glow"
    )
    val isDark = ZedTheme.colors.isDark
    val glassRim = border ?: if (enabled) {
        BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.34f else 0.50f),
                    Color.White.copy(alpha = 0.06f)
                )
            )
        )
    } else {
        null
    }
    M3Button(
        onClick = onClick,
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .zedGlassButtonSheen(
                topAlpha = if (enabled) (if (isDark) 0.18f else 0.24f) else 0f,
                bottomAlpha = if (enabled) (if (isDark) 0.20f else 0.14f) else 0f,
                pressedBoost = pressGlow
            ),
        enabled = enabled,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = glassRim,
        contentPadding = contentPadding,
        interactionSource = source,
        content = content
    )
}

@Composable
fun ZedOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.outlinedShape,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale = pressScale(source, 0.965f)
    val pressGlow by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = tween(durationMillis = if (pressed) 90 else 220, easing = ZedEaseOut),
        label = "zed_outlined_btn_glow"
    )
    val theme = ZedTheme.colors
    val upgradeRim = border.isNeutralThemeBorder()
    M3OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .zedGlassSurface(
                shape = shape,
                fill = if (theme.isDark) Color.White.copy(alpha = 0.05f + 0.04f * pressGlow) else Color.White.copy(alpha = 0.65f),
                isDark = theme.isDark,
                drawRim = upgradeRim,
                rimTint = if (pressed) theme.accentPrimary else null,
                sheenStrength = 0.85f
            ),
        enabled = enabled,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = if (upgradeRim) null else border,
        contentPadding = contentPadding,
        interactionSource = source,
        content = content
    )
}

@Composable
fun ZedTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.textShape,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val scale = pressScale(source, 0.96f)
    M3TextButton(
        onClick = onClick,
        modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale },
        enabled = enabled,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        contentPadding = contentPadding,
        interactionSource = source,
        content = content
    )
}

@Composable
fun ZedIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val scale = pressScale(source, 0.90f)
    M3IconButton(
        onClick = onClick,
        modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale },
        enabled = enabled,
        colors = colors,
        interactionSource = source,
        content = content
    )
}

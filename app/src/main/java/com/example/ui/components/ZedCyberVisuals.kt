package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ZedAuroraCyan
import com.example.ui.theme.ZedAuroraGold
import com.example.ui.theme.ZedAuroraRimGradient
import com.example.ui.theme.ZedAuroraRose
import com.example.ui.theme.ZedAuroraViolet
import com.example.ui.theme.ZedBrandCrimson
import com.example.ui.theme.ZedBrandCrimsonDeep
import com.example.ui.theme.ZedBrandCrimsonGlow
import com.example.ui.theme.ZedEyebrowStyle
import com.example.ui.theme.ZedTheme
import kotlin.math.cos
import kotlin.math.sin

// =========================================================================
// 1. NON-INTRUSIVE LIVING CYBER THEME BACKDROP (Reference Image 4 + Image 1 Aura)
// =========================================================================

/**
 * Renders the user's Cyber-Mech Crimson artwork (`bg_zedcraft_theme.jpg`) behind the entire
 * app with:
 *  - Subtle, gentle floating drift & micro-breathing motion (automatically paused if Android
 *    Reduced Motion is active).
 *  - Soft native RenderEffect blur (API 31+) and a deep obsidian-crimson smoked glass scrim
 *    so UI cards, charts, and typography stay ultra-legible and the artwork is NEVER intrusive.
 *  - An atmospheric Nexora crimson radial glow rising behind the top studio header.
 */
@Composable
fun ZedCyberThemeBackdrop(
    enabled: Boolean,
    intensity: Int, // 0 = Subtle (default), 1 = Balanced, 2 = Vivid
    modifier: Modifier = Modifier
) {
    val colors = ZedTheme.colors
    val reducedMotion = rememberReducedMotion()

    val phase = if (enabled && !reducedMotion) {
        val infinite = rememberInfiniteTransition(label = "cyber_backdrop_drift")
        val p by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (Math.PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "cyber_backdrop_phase"
        )
        p
    } else {
        0f
    }

    val breathe = if (enabled && !reducedMotion) {
        val infinite = rememberInfiniteTransition(label = "cyber_backdrop_breathe")
        val s by infinite.animateFloat(
            initialValue = 1.06f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9_500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "cyber_backdrop_scale"
        )
        s
    } else {
        1.06f
    }

    val imageAlpha = when {
        !enabled -> 0f
        !colors.isDark -> when (intensity) {
            2 -> 0.14f
            1 -> 0.10f
            else -> 0.06f
        }
        else -> when (intensity) {
            2 -> 0.42f
            1 -> 0.30f
            else -> 0.21f
        }
    }

    val blurRadius = when (intensity) {
        2 -> 2.dp
        1 -> 6.dp
        else -> 11.dp
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        if (enabled && imageAlpha > 0f) {
            val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(blurRadius)
            } else {
                Modifier
            }
            Image(
                painter = painterResource(id = R.drawable.bg_zedcraft_theme),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = imageAlpha
                        scaleX = breathe
                        scaleY = breathe
                        translationX = sin(phase) * 26f
                        translationY = cos(phase * 0.85f) * 18f
                    }
                    .then(blurMod)
            )
        }

        // Smoked Obsidian-Crimson vignette + Nexora atmospheric top radial glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (colors.isDark) {
                val scrimAlpha = when (intensity) {
                    2 -> 0.56f
                    1 -> 0.68f
                    else -> 0.78f
                }
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF07050A).copy(alpha = scrimAlpha * 0.92f),
                            Color(0xFF0A050B).copy(alpha = scrimAlpha * 0.72f),
                            Color(0xFF060508).copy(alpha = scrimAlpha * 0.96f)
                        )
                    )
                )
                // Signature Nexora crimson atmospheric bloom behind hero area
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ZedBrandCrimson.copy(alpha = 0.24f),
                            ZedBrandCrimsonDeep.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.14f),
                        radius = size.maxDimension * 0.58f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.14f),
                    radius = size.maxDimension * 0.58f
                )
                // Soft subtle secondary aurora glow near bottom dock
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ZedAuroraViolet.copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.88f),
                        radius = size.maxDimension * 0.42f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.88f),
                    radius = size.maxDimension * 0.42f
                )
            } else {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            colors.background.copy(alpha = 0.86f),
                            colors.background.copy(alpha = 0.92f),
                            colors.background.copy(alpha = 0.96f)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ZedBrandCrimson.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.10f),
                        radius = size.maxDimension * 0.5f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.10f),
                    radius = size.maxDimension * 0.5f
                )
            }
        }

        // Tiny slowly floating Image 4 emblems (subtle, atmospheric, never distracting)
        if (enabled) {
            TinyFloatingImage4Layer(
                intensity = intensity,
                isDark = colors.isDark,
                reducedMotion = reducedMotion,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private data class FloatingEmblemSpec(
    val xFraction: Float,
    val startYFraction: Float,
    val sizeDp: Float,
    val speedMultiplier: Float,
    val swayAmplitudePx: Float,
    val phaseOffset: Float,
    val alphaFactor: Float
)

@Composable
private fun TinyFloatingImage4Layer(
    intensity: Int,
    isDark: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val specs = remember {
        listOf(
            FloatingEmblemSpec(0.08f, 0.14f, 20f, 0.72f, 10f, 0.2f, 0.85f),
            FloatingEmblemSpec(0.84f, 0.22f, 24f, 0.58f, 12f, 1.3f, 0.90f),
            FloatingEmblemSpec(0.24f, 0.42f, 18f, 0.80f, 9f, 2.5f, 0.75f),
            FloatingEmblemSpec(0.76f, 0.56f, 22f, 0.64f, 11f, 3.7f, 0.85f),
            FloatingEmblemSpec(0.12f, 0.78f, 26f, 0.54f, 13f, 4.9f, 0.80f),
            FloatingEmblemSpec(0.56f, 0.30f, 17f, 0.86f, 8f, 1.9f, 0.70f),
            FloatingEmblemSpec(0.90f, 0.82f, 19f, 0.68f, 10f, 5.4f, 0.85f),
            FloatingEmblemSpec(0.40f, 0.88f, 21f, 0.60f, 11f, 0.8f, 0.78f)
        )
    }

    val cycle = if (!reducedMotion) {
        val infinite = rememberInfiniteTransition(label = "bg_image4_floaters")
        val v by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 26_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bg_image4_cycle"
        )
        v
    } else {
        0f
    }

    val baseAlpha = when {
        !isDark -> when (intensity) {
            2 -> 0.14f
            1 -> 0.10f
            else -> 0.07f
        }
        else -> when (intensity) {
            2 -> 0.22f
            1 -> 0.16f
            else -> 0.12f
        }
    }

    androidx.compose.foundation.layout.BoxWithConstraints(modifier = modifier) {
        val maxW = maxWidth
        val maxH = maxHeight
        val painter = painterResource(id = R.drawable.img_bg_floater)
        specs.forEach { spec ->
            // Wrap vertically from bottom to top smoothly
            val progressY = ((spec.startYFraction - cycle * spec.speedMultiplier) % 1.12f + 1.12f) % 1.12f - 0.06f
            val angleRad = (cycle * 2.0 * Math.PI + spec.phaseOffset).toFloat()
            val posX = maxW * spec.xFraction
            val posY = maxH * progressY

            Image(
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(spec.sizeDp.dp)
                    .graphicsLayer {
                        translationX = posX.toPx() + sin(angleRad) * spec.swayAmplitudePx
                        translationY = posY.toPx()
                        rotationZ = cos(angleRad * 0.7f) * 14f
                        alpha = (baseAlpha * spec.alphaFactor).coerceIn(0.05f, 0.26f)
                    }
            )
        }
    }
}

// =========================================================================
// 2. LUMINOUS MESH-GRADIENT SQUIRCLE TILES (Reference Image 3)
// =========================================================================

enum class ZedMeshPreset {
    CRIMSON_EMBER,   // Fiery crimson/orange with obsidian top dip
    VOLT_INDIGO,     // Electric volt lime + violet-indigo core
    EMERALD_GLOW,    // Radiant mint-emerald rising from deep forest
    CYAN_MAGENTA,    // Iridescent cyan & rose-magenta liquid prism
    ORCHID_HALO,     // Neon orchid-violet halo with obsidian center
    COBALT_BEAM      // Sapphire cobalt with luminous ice-blue center bar
}

@Composable
fun ZedMeshSquircleBadge(
    preset: ZedMeshPreset,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 21.dp,
    cornerRadius: Dp = 14.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    val iconTint = when (preset) {
        ZedMeshPreset.VOLT_INDIGO -> Color(0xFF0A0810)
        ZedMeshPreset.CYAN_MAGENTA -> Color(0xFF09080E)
        else -> Color.White
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = preset.glowColor().copy(alpha = 0.45f),
                spotColor = preset.glowColor().copy(alpha = 0.5f)
            )
            .clip(shape)
            .drawBehind {
                when (preset) {
                    ZedMeshPreset.CRIMSON_EMBER -> {
                        drawRect(
                            Brush.verticalGradient(
                                listOf(Color(0xFF3A0606), Color(0xFFE11D2E), Color(0xFFFF5A1F))
                            )
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF0D0406), Color.Transparent),
                                center = Offset(this.size.width * 0.5f, this.size.height * 0.12f),
                                radius = this.size.width * 0.55f
                            ),
                            radius = this.size.width * 0.55f,
                            center = Offset(this.size.width * 0.5f, this.size.height * 0.12f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFFFF8833).copy(alpha = 0.7f), Color.Transparent),
                                center = Offset(this.size.width * 0.5f, this.size.height * 0.95f),
                                radius = this.size.width * 0.65f
                            ),
                            radius = this.size.width * 0.65f,
                            center = Offset(this.size.width * 0.5f, this.size.height * 0.95f)
                        )
                    }
                    ZedMeshPreset.VOLT_INDIGO -> {
                        drawRect(
                            Brush.linearGradient(
                                listOf(Color(0xFFD9FF00), Color(0xFFA3E635), Color(0xFF84CC16))
                            )
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF6D28D9), Color(0xFF4F46E5).copy(alpha = 0.75f), Color.Transparent),
                                center = Offset(this.size.width * 0.62f, this.size.height * 0.72f),
                                radius = this.size.width * 0.72f
                            ),
                            radius = this.size.width * 0.72f,
                            center = Offset(this.size.width * 0.62f, this.size.height * 0.72f)
                        )
                    }
                    ZedMeshPreset.EMERALD_GLOW -> {
                        drawRect(
                            Brush.verticalGradient(
                                listOf(Color(0xFF052012), Color(0xFF16A34A), Color(0xFF4ADE80))
                            )
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF86EFAC).copy(alpha = 0.85f), Color.Transparent),
                                center = Offset(this.size.width * 0.5f, this.size.height * 0.68f),
                                radius = this.size.width * 0.55f
                            ),
                            radius = this.size.width * 0.55f,
                            center = Offset(this.size.width * 0.5f, this.size.height * 0.68f)
                        )
                    }
                    ZedMeshPreset.CYAN_MAGENTA -> {
                        drawRect(
                            Brush.linearGradient(
                                listOf(Color(0xFF67E8F9), Color(0xFF38BDF8), Color(0xFFF472B6))
                            )
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFFF472B6).copy(alpha = 0.9f), Color.Transparent),
                                center = Offset(this.size.width * 0.25f, this.size.height * 0.3f),
                                radius = this.size.width * 0.55f
                            ),
                            radius = this.size.width * 0.55f,
                            center = Offset(this.size.width * 0.25f, this.size.height * 0.3f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF091318).copy(alpha = 0.55f), Color.Transparent),
                                center = Offset(this.size.width * 0.8f, this.size.height * 0.25f),
                                radius = this.size.width * 0.45f
                            ),
                            radius = this.size.width * 0.45f,
                            center = Offset(this.size.width * 0.8f, this.size.height * 0.25f)
                        )
                    }
                    ZedMeshPreset.ORCHID_HALO -> {
                        drawRect(
                            Brush.linearGradient(
                                listOf(Color(0xFFF0ABFC), Color(0xFFC026D3), Color(0xFF7E22CE))
                            )
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF14051A), Color(0xFF3B0764).copy(alpha = 0.7f), Color.Transparent),
                                center = Offset(this.size.width * 0.5f, this.size.height * 0.55f),
                                radius = this.size.width * 0.52f
                            ),
                            radius = this.size.width * 0.52f,
                            center = Offset(this.size.width * 0.5f, this.size.height * 0.55f)
                        )
                    }
                    ZedMeshPreset.COBALT_BEAM -> {
                        drawRect(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1E1B4B), Color(0xFF2563EB), Color(0xFF1D4ED8))
                            )
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFFBAE6FD), Color(0xFF60A5FA).copy(alpha = 0.7f), Color.Transparent),
                                center = Offset(this.size.width * 0.5f, this.size.height * 0.5f),
                                radius = this.size.width * 0.56f
                            ),
                            radius = this.size.width * 0.56f,
                            center = Offset(this.size.width * 0.5f, this.size.height * 0.5f)
                        )
                    }
                }
            }
            .border(1.dp, Color.White.copy(alpha = 0.24f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

private fun ZedMeshPreset.glowColor(): Color = when (this) {
    ZedMeshPreset.CRIMSON_EMBER -> ZedBrandCrimson
    ZedMeshPreset.VOLT_INDIGO -> Color(0xFF9BE61C)
    ZedMeshPreset.EMERALD_GLOW -> Color(0xFF22C55E)
    ZedMeshPreset.CYAN_MAGENTA -> ZedAuroraCyan
    ZedMeshPreset.ORCHID_HALO -> ZedAuroraViolet
    ZedMeshPreset.COBALT_BEAM -> Color(0xFF3B82F6)
}

// =========================================================================
// 3. LUMINOUS AURORA GLASS PILL BUTTONS (Reference Image 2)
// =========================================================================

enum class ZedAuroraPillStyle {
    CRIMSON_GLOW,    // Nexora electric crimson with radiant bottom luminescence
    IRIDESCENT_DARK, // Obsidian glass pill with multi-hue aurora border & rising inner light
    AURORA_FROST     // Luminous icy cyan/violet/pearl frosted pill with dark ink text
}

/**
 * Capsule CTA directly inspired by Reference Image 2:
 *  - Full pill geometry (`RoundedCornerShape(50)`).
 *  - Signature bottom-center internal luminescence pool.
 *  - Crisp iridescent multi-color rim border & Emil Kowalski tactile press-scale (`0.97`).
 */
@Composable
fun ZedAuroraPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ZedAuroraPillStyle = ZedAuroraPillStyle.CRIMSON_GLOW,
    trailingIcon: ImageVector? = Icons.AutoMirrored.Filled.Send,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = tween(durationMillis = if (pressed) 110 else 210, easing = ZedEaseOut),
        label = "aurora_pill_scale"
    )
    val pillShape = RoundedCornerShape(50)
    val contentColor = when (style) {
        ZedAuroraPillStyle.AURORA_FROST -> Color(0xFF0A0812)
        else -> Color.White
    }

    Box(
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.55f
            }
            .shadow(
                elevation = if (style == ZedAuroraPillStyle.CRIMSON_GLOW) 16.dp else 10.dp,
                shape = pillShape,
                ambientColor = when (style) {
                    ZedAuroraPillStyle.CRIMSON_GLOW -> ZedBrandCrimson.copy(alpha = 0.55f)
                    ZedAuroraPillStyle.AURORA_FROST -> ZedAuroraCyan.copy(alpha = 0.45f)
                    ZedAuroraPillStyle.IRIDESCENT_DARK -> ZedAuroraViolet.copy(alpha = 0.35f)
                },
                spotColor = when (style) {
                    ZedAuroraPillStyle.CRIMSON_GLOW -> ZedBrandCrimson.copy(alpha = 0.65f)
                    ZedAuroraPillStyle.AURORA_FROST -> ZedAuroraCyan.copy(alpha = 0.55f)
                    ZedAuroraPillStyle.IRIDESCENT_DARK -> ZedAuroraRose.copy(alpha = 0.4f)
                }
            )
            .clip(pillShape)
            .drawBehind {
                when (style) {
                    ZedAuroraPillStyle.CRIMSON_GLOW -> {
                        drawRect(
                            Brush.horizontalGradient(
                                listOf(ZedBrandCrimsonDeep, ZedBrandCrimson, ZedBrandCrimsonGlow)
                            )
                        )
                        // Bottom-center radiant light bloom (Image 2 signature)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.52f),
                                    Color(0xFFFF8FA3).copy(alpha = 0.25f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.5f, size.height * 1.05f),
                                radius = size.width * 0.45f
                            ),
                            radius = size.width * 0.45f,
                            center = Offset(size.width * 0.5f, size.height * 1.05f)
                        )
                    }
                    ZedAuroraPillStyle.IRIDESCENT_DARK -> {
                        drawRect(
                            Brush.horizontalGradient(
                                listOf(Color(0xE6100E16), Color(0xEB1B1424), Color(0xE6120D18))
                            )
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    ZedAuroraRose.copy(alpha = 0.28f),
                                    ZedAuroraViolet.copy(alpha = 0.14f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.45f, size.height * 1.05f),
                                radius = size.width * 0.5f
                            ),
                            radius = size.width * 0.5f,
                            center = Offset(size.width * 0.45f, size.height * 1.05f)
                        )
                    }
                    ZedAuroraPillStyle.AURORA_FROST -> {
                        drawRect(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF93C5FD), Color(0xFFE0F2FE), Color(0xFFF5D0FE))
                            )
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.85f), Color.Transparent),
                                center = Offset(size.width * 0.5f, size.height * 0.98f),
                                radius = size.width * 0.42f
                            ),
                            radius = size.width * 0.42f,
                            center = Offset(size.width * 0.5f, size.height * 0.98f)
                        )
                    }
                }
            }
            .border(
                width = 1.25.dp,
                brush = when (style) {
                    ZedAuroraPillStyle.IRIDESCENT_DARK -> ZedAuroraRimGradient
                    ZedAuroraPillStyle.CRIMSON_GLOW -> Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.48f), ZedAuroraRose.copy(alpha = 0.65f), ZedAuroraGold.copy(alpha = 0.35f))
                    )
                    ZedAuroraPillStyle.AURORA_FROST -> Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.9f), ZedAuroraCyan.copy(alpha = 0.7f))
                    )
                },
                shape = pillShape
            )
            .clickable(
                enabled = enabled && !isLoading,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = contentColor
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!isLoading && trailingIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

// =========================================================================
// 4. NEXORA VIVID-CRIMSON PERFORMANCE CARD (Reference Image 1 Signature)
// =========================================================================

/**
 * Directly inspired by Reference Image 1's iconic bottom-left vivid crimson card
 * ("Engineered for High Performance") featuring jet-black rounded bars directly over a
 * crimson gradient field.
 */
@Composable
fun ZedNexoraCrimsonVelocityCard(
    eyebrow: String,
    title: String,
    subtitle: String,
    values: List<Float>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduced = rememberReducedMotion()
    val progress = remember(values) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(values) {
        if (!reduced) progress.animateTo(1f, tween(950, easing = ZedEaseOut))
    }
    val shape = RoundedCornerShape(24.dp)

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = ZedBrandCrimson.copy(alpha = 0.45f),
                spotColor = ZedBrandCrimson.copy(alpha = 0.55f)
            ),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFF2652), Color(0xFFE11240), Color(0xFFB30B31))
                    )
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = eyebrow.uppercase(),
                    style = ZedEyebrowStyle,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF0A060B).copy(alpha = 0.45f)
                ) {
                    Text(
                        text = "LIVE PULSE",
                        style = ZedEyebrowStyle,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.84f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (values.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .semantics { contentDescription = "Channel performance velocity bars" }
                ) {
                    val maxV = values.max().coerceAtLeast(1f)
                    val gapPx = 7.dp.toPx()
                    val barW = ((size.width - gapPx * (values.size - 1)) / values.size).coerceAtLeast(4f)
                    values.forEachIndexed { idx, v ->
                        val ratio = (v / maxV).coerceIn(0.10f, 1f)
                        val barH = (size.height * ratio * progress.value).coerceAtLeast(6.dp.toPx())
                        val x = idx * (barW + gapPx)
                        drawRoundRect(
                            color = Color(0xFF0A060C),
                            topLeft = Offset(x, size.height - barH),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}

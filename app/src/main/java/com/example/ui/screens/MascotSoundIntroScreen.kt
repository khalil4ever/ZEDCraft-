package com.example.ui.screens

import android.media.MediaPlayer
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Stage 0 — 5-second premium motion-graphics intro.
 *
 * Choreography is locked to the extracted reference soundtrack (`res/raw/zed_intro_sfx.m4a`):
 *  0.00–0.70  glass icon ring bursts toward the camera on the opening whoosh (blue flash)
 *  0.40–1.90  glass tiles drift in parallax around the "Any idea" title
 *  1.85–2.90  tiles swap on the swoosh, "Any channel" title
 *  2.85–3.30  tiles fly out, the cute AI mascot springs in with a tilt-and-settle
 *  3.30–4.70  mascot glows to the beat, blinks, looks down, hops & looks up, glances
 *  4.30–5.00  "ZEDCraft" wordmark + closing ring whoosh into the next stage
 *
 * Glow, tile pulse and halo radius also follow the real audio loudness envelope.
 */
private const val INTRO_SECONDS = 5f

// 30 fps RMS loudness envelope of the intro soundtrack (normalized 0..1).
private val INTRO_ENVELOPE = floatArrayOf(
    0.17f, 0.41f, 0.60f, 0.95f, 0.74f, 0.96f, 0.76f, 0.76f, 1.00f, 0.69f, 0.71f, 0.95f, 0.78f, 0.57f, 0.54f,
    0.86f, 0.80f, 0.67f, 0.68f, 0.74f, 0.78f, 0.74f, 0.65f, 0.69f, 0.57f, 0.74f, 0.56f, 0.57f, 0.49f, 0.42f,
    0.42f, 0.38f, 0.35f, 0.30f, 0.26f, 0.28f, 0.27f, 0.27f, 0.33f, 0.33f, 0.26f, 0.28f, 0.39f, 0.39f, 0.39f,
    0.42f, 0.40f, 0.49f, 0.36f, 0.43f, 0.58f, 0.54f, 0.58f, 0.80f, 0.98f, 0.78f, 0.90f, 0.69f, 0.75f, 0.60f,
    0.44f, 0.50f, 0.47f, 0.58f, 0.35f, 0.37f, 0.36f, 0.33f, 0.38f, 0.39f, 0.36f, 0.35f, 0.30f, 0.23f, 0.40f,
    0.36f, 0.34f, 0.39f, 0.38f, 0.41f, 0.42f, 0.41f, 0.37f, 0.43f, 0.43f, 0.38f, 0.40f, 0.40f, 0.41f, 0.65f,
    0.65f, 0.56f, 0.57f, 0.49f, 0.61f, 0.68f, 0.64f, 0.69f, 0.55f, 0.64f, 0.79f, 0.63f, 0.71f, 0.51f, 0.57f,
    0.65f, 0.55f, 0.43f, 0.38f, 0.34f, 0.41f, 0.51f, 0.41f, 0.66f, 0.48f, 0.46f, 0.44f, 0.49f, 0.56f, 0.60f,
    0.52f, 0.56f, 0.47f, 0.41f, 0.36f, 0.38f, 0.38f, 0.38f, 0.36f, 0.44f, 0.40f, 0.46f, 0.45f, 0.40f, 0.35f,
    0.48f, 0.50f, 0.49f, 0.50f, 0.82f, 0.75f, 0.71f, 0.74f, 0.72f, 0.56f, 0.08f, 0.24f, 0.15f, 0.15f, 0.04f
)

private val IntroBackground = Color(0xFF05060D)
private val IntroBlue = Color(0xFF3D5AFE)
private val IntroIndigo = Color(0xFF4F46E5)
private val IntroViolet = Color(0xFF7C3AED)
private val RimOrange = Color(0xFFFF9A3C)
private val RimViolet = Color(0xFFA855F7)
private val RimBlue = Color(0xFF3B82F6)

private data class IntroTile(
    val icon: ImageVector,
    val colors: List<Color>,
    val ringAngleDeg: Float,
    val scatterX: Float,
    val scatterY: Float,
    val depth: Float,
    val baseRotation: Float
)

private val TILE_SET_A = listOf(
    IntroTile(Icons.Rounded.PlayArrow, listOf(Color(0xFF34D399), Color(0xFF22D3EE)), -90f, -0.52f, -0.56f, 1.10f, -6f),
    IntroTile(Icons.Rounded.Visibility, listOf(Color(0xFFFFFFFF), Color(0xFF67E8F9)), -30f, 0.56f, -0.62f, 0.95f, 5f),
    IntroTile(Icons.Rounded.Search, listOf(Color(0xFF22D3EE), Color(0xFF34D399)), 30f, 0.84f, 0.06f, 0.85f, -4f),
    IntroTile(Icons.Rounded.Insights, listOf(Color(0xFFFF9A3C), Color(0xFF3B82F6)), 90f, 0.50f, 0.58f, 1.15f, 6f),
    IntroTile(Icons.Rounded.AutoAwesome, listOf(Color(0xFF22D3EE), Color(0xFFA855F7), Color(0xFFFF4FD8)), 150f, -0.52f, 0.55f, 1.05f, -5f),
    IntroTile(Icons.Rounded.MusicNote, listOf(Color(0xFFFFD166), Color(0xFFFFFFFF)), 210f, -0.84f, -0.04f, 0.80f, 4f)
)

private val TILE_SET_B = listOf(
    IntroTile(Icons.Rounded.Favorite, listOf(Color(0xFF67E8F9), Color(0xFF3B82F6)), 0f, 0.02f, -0.66f, 1.0f, 4f),
    IntroTile(Icons.Rounded.Diamond, listOf(Color(0xFFF0ABFC), Color(0xFFA855F7)), 0f, -0.70f, -0.30f, 1.1f, -6f),
    IntroTile(Icons.Rounded.Bolt, listOf(Color(0xFFC084FC), Color(0xFF7C3AED)), 0f, 0.72f, -0.30f, 0.9f, 5f),
    IntroTile(Icons.Rounded.ChatBubble, listOf(Color(0xFFE9D5FF), Color(0xFF818CF8)), 0f, 0.70f, 0.36f, 1.05f, -4f),
    IntroTile(Icons.Rounded.ContentCut, listOf(Color(0xFFFF9A3C), Color(0xFFFF4FD8)), 0f, -0.70f, 0.34f, 0.95f, 6f),
    IntroTile(Icons.Rounded.TrendingUp, listOf(Color(0xFF34D399), Color(0xFF22D3EE)), 0f, 0.00f, 0.64f, 1.1f, -3f)
)

// ---- Timeline helpers ----
private fun seg(t: Float, a: Float, b: Float): Float = ((t - a) / (b - a)).coerceIn(0f, 1f)
private fun easeOutCubic(x: Float): Float { val p = 1f - x; return 1f - p * p * p }
private fun easeInCubic(x: Float): Float = x * x * x
private fun easeOutBack(x: Float, s: Float = 1.70158f): Float {
    val p = x - 1f
    return 1f + (s + 1f) * p * p * p + s * p * p
}
private fun smooth(x: Float): Float = x * x * (3f - 2f * x)
private fun lerp(a: Float, b: Float, f: Float): Float = a + (b - a) * f
private fun bump(t: Float, a: Float, b: Float): Float {
    if (t <= a || t >= b) return 0f
    return sin(((t - a) / (b - a)) * PI.toFloat())
}

/** Piecewise smooth keyframes: list of (time, value). */
private fun keyframes(t: Float, frames: List<Pair<Float, Float>>): Float {
    if (t <= frames.first().first) return frames.first().second
    for (i in 0 until frames.size - 1) {
        val (t0, v0) = frames[i]
        val (t1, v1) = frames[i + 1]
        if (t <= t1) return lerp(v0, v1, smooth(seg(t, t0, t1)))
    }
    return frames.last().second
}

private fun envelopeAt(t: Float): Float {
    val pos = (t * 30f).coerceIn(0f, (INTRO_ENVELOPE.size - 1).toFloat())
    val i = pos.toInt()
    val j = (i + 1).coerceAtMost(INTRO_ENVELOPE.size - 1)
    return lerp(INTRO_ENVELOPE[i], INTRO_ENVELOPE[j], pos - i)
}

private val LOOK_X = listOf(0f to 0f, 3.70f to 0f, 3.98f to 0f, 4.30f to 0f, 4.40f to 0.05f, 4.62f to 0.05f, 4.78f to 0f)
private val LOOK_Y = listOf(0f to 0f, 3.70f to 0f, 3.80f to 0.065f, 3.98f to 0.065f, 4.07f to -0.06f, 4.30f to -0.06f, 4.40f to -0.01f, 5f to 0f)

@Composable
fun MascotSoundIntroScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var t by remember { mutableFloatStateOf(0f) }
    val player = remember {
        runCatching { MediaPlayer.create(context, R.raw.zed_intro_sfx) }.getOrNull()
    }

    DisposableEffect(player) {
        onDispose { runCatching { player?.release() } }
    }

    LaunchedEffect(player) {
        runCatching {
            player?.setVolume(0.92f, 0.92f)
            player?.start()
        }
        val startNanos = withFrameNanos { it }
        while (t < INTRO_SECONDS + 0.4f) {
            withFrameNanos { now -> t = (now - startNanos) / 1_000_000_000f }
        }
    }

    val density = LocalDensity.current
    val env = envelopeAt(t)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(IntroBackground)
            .testTag("zedcraft_mascot_sound_intro"),
        contentAlignment = Alignment.Center
    ) {
        val halfW = with(density) { maxWidth.toPx() } / 2f
        val halfH = with(density) { maxHeight.toPx() } / 2f
        val dp1 = with(density) { 1.dp.toPx() }

        // Closing camera push into the next stage
        val camera = 1f + 0.10f * easeInCubic(seg(t, 4.70f, 5.0f))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { scaleX = camera; scaleY = camera },
            contentAlignment = Alignment.Center
        ) {
            // ---- Ambient audio-reactive background glow + slow dust ----
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                // Opening blue burst portal
                val burst = (1f - seg(t, 0.30f, 0.80f)) * seg(t, 0f, 0.06f)
                if (burst > 0f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(IntroBlue.copy(alpha = 0.85f * burst * (0.55f + 0.45f * env)), IntroIndigo.copy(alpha = 0.35f * burst), Color.Transparent),
                            center = c,
                            radius = size.minDimension * (0.45f + 0.35f * seg(t, 0f, 0.4f))
                        ),
                        radius = size.minDimension * (0.45f + 0.35f * seg(t, 0f, 0.4f)),
                        center = c
                    )
                }
                // Mascot halo
                val haloIn = seg(t, 3.20f, 3.60f)
                if (haloIn > 0f) {
                    val r = size.minDimension * (0.34f + 0.10f * env) * (0.7f + 0.3f * haloIn)
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(IntroBlue.copy(alpha = 0.55f * haloIn * (0.45f + 0.55f * env)), IntroViolet.copy(alpha = 0.22f * haloIn), Color.Transparent),
                            center = c,
                            radius = r
                        ),
                        radius = r,
                        center = c
                    )
                }
                // Gentle floating dust
                for (i in 0 until 26) {
                    val seed = i * 37.17f
                    val x = ((sin(seed) * 0.5f + 0.5f) * size.width + t * (6f + i % 5) * dp1) % size.width
                    val y = ((cos(seed * 1.3f) * 0.5f + 0.5f) * size.height - t * (10f + i % 7) * dp1 + size.height) % size.height
                    val a = 0.06f + 0.10f * env * ((i % 3) / 2f)
                    drawCircle(Color.White.copy(alpha = a), radius = (0.8f + (i % 3) * 0.5f) * dp1, center = Offset(x, y))
                }
            }

            // ---- Glass tile set A: ring burst -> drift -> fly out ----
            TILE_SET_A.forEachIndexed { i, tile ->
                val angle = Math.toRadians(tile.ringAngleDeg.toDouble()).toFloat()
                val ringR = 64f * dp1
                val ringX = cos(angle) * ringR
                val ringY = sin(angle) * ringR
                val scatterX = tile.scatterX * halfW * 0.78f
                val scatterY = tile.scatterY * halfH * 0.62f
                val p = easeOutBack(seg(t, 0.14f, 0.72f), 1.25f)
                val driftX = sin(t * 0.9f + i * 1.7f) * 9f * dp1 * seg(t, 0.5f, 1f)
                val driftY = cos(t * 0.75f + i * 1.1f) * 11f * dp1 * seg(t, 0.5f, 1f) - t * 6f * dp1 * tile.depth
                val exit = easeInCubic(seg(t, 1.84f + i * 0.02f, 2.14f + i * 0.02f))
                val x = lerp(ringX, scatterX, p) * (1f + 1.3f * exit) + driftX
                val y = lerp(ringY, scatterY, p) * (1f + 1.3f * exit) + driftY
                val alpha = seg(t, 0f, 0.10f) * (1f - exit)
                val scale = lerp(0.52f, tile.depth, p) * (1f + 0.05f * env * tile.depth) * (1f + 0.35f * exit)
                val rot = lerp(tile.ringAngleDeg * 0.08f, tile.baseRotation, p) + sin(t * 1.1f + i) * 3f
                if (alpha > 0.01f) GlassIconTile(tile, x, y, scale, rot, alpha)
            }

            // ---- Glass tile set B: swoosh in -> drift -> fly out ----
            TILE_SET_B.forEachIndexed { i, tile ->
                val scatterX = tile.scatterX * halfW * 0.78f
                val scatterY = tile.scatterY * halfH * 0.62f
                val enter = easeOutBack(seg(t, 1.90f + i * 0.03f, 2.36f + i * 0.03f), 1.3f)
                val exit = easeInCubic(seg(t, 2.74f + i * 0.025f, 3.04f + i * 0.025f))
                val drift = sin(t * 1.0f + i * 1.3f) * 8f * dp1
                val x = lerp(scatterX * 2.3f, scatterX, enter) * (1f + 1.4f * exit) + drift
                val y = lerp(scatterY * 2.3f, scatterY, enter) * (1f + 1.4f * exit) - drift * 0.6f
                val alpha = seg(t, 1.90f, 2.08f) * (1f - exit)
                val scale = tile.depth * (1f + 0.05f * env) * (1f + 0.3f * exit)
                val rot = tile.baseRotation * (2f - enter) + sin(t * 1.3f + i) * 3f
                if (alpha > 0.01f) GlassIconTile(tile, x, y, scale, rot, alpha)
            }

            // ---- Kinetic titles ----
            val title1 = seg(t, 0.36f, 0.62f) * (1f - seg(t, 1.78f, 1.94f))
            val title2 = seg(t, 1.96f, 2.22f) * (1f - seg(t, 2.68f, 2.86f))
            if (title1 > 0f) IntroTitle("Any idea", title1, 8f * (1f - easeOutCubic(seg(t, 0.36f, 0.7f))))
            if (title2 > 0f) IntroTitle("Any channel", title2, 8f * (1f - easeOutCubic(seg(t, 1.96f, 2.3f))))

            // ---- Closing mini glass ring around the mascot (final whoosh) ----
            val ringIn = seg(t, 4.66f, 4.86f)
            if (ringIn > 0f) {
                TILE_SET_A.forEachIndexed { i, tile ->
                    val a = Math.toRadians((i * 60f - 90f + t * 160f).toDouble()).toFloat()
                    val r = lerp(170f, 112f, easeOutCubic(ringIn)) * dp1
                    GlassIconTile(tile, cos(a) * r, sin(a) * r, 0.55f, 0f, ringIn * (1f - seg(t, 4.92f, 5.0f) * 0.4f))
                }
            }

            // ---- The cute AI mascot ----
            val mIn = seg(t, 2.86f, 3.30f)
            if (mIn > 0f) {
                val hop = bump(t, 4.00f, 4.34f)
                val landing = bump(t, 4.30f, 4.46f)
                val beat = 0.06f * env * seg(t, 3.30f, 3.5f)
                val breathe = 1f + 0.025f * sin(t * 5.5f) + beat
                val enterScale = easeOutBack(mIn, 2.2f)
                val rise = 10f * dp1 * easeOutCubic(seg(t, 4.30f, 4.70f))
                val blink = maxOf(bump(t, 3.56f, 3.68f), bump(t, 4.62f, 4.72f), bump(t, 4.78f, 4.86f))
                IntroMascot(
                    sizeDp = 132f,
                    alpha = seg(t, 2.86f, 3.00f),
                    scaleX = enterScale * breathe * (1f - 0.05f * hop + 0.07f * landing),
                    scaleY = enterScale * breathe * (1f + 0.08f * hop - 0.07f * landing),
                    rotation = -16f * (1f - easeOutCubic(mIn)) + sin(t * 2.2f) * 2f * seg(t, 3.3f, 3.6f),
                    translationY = 46f * dp1 * (1f - easeOutCubic(mIn)) - 18f * dp1 * hop - rise,
                    eyeOpen = (1f - blink).coerceAtLeast(0.08f),
                    lookX = keyframes(t, LOOK_X),
                    lookY = keyframes(t, LOOK_Y)
                )
            }

            // ---- Wordmark ----
            val word = seg(t, 4.30f, 4.62f)
            if (word > 0f) {
                Text(
                    text = "ZEDCraft",
                    color = Color.White.copy(alpha = 0.95f * word),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = lerp(6f, 1.5f, easeOutCubic(word)).sp,
                    modifier = Modifier.graphicsLayer {
                        translationY = 112f * dp1 + 14f * dp1 * (1f - easeOutCubic(word))
                    }
                )
            }
        }

        // Closing soft light flash that hands off to the next stage
        val flash = seg(t, 4.86f, 5.0f)
        if (flash > 0f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFFB4C1FF).copy(alpha = 0.35f * flash), IntroBackground.copy(alpha = 0.6f * flash))
                        )
                    )
            )
        }
    }
}

@Composable
private fun IntroTitle(text: String, alpha: Float, offsetDp: Float) {
    val density = LocalDensity.current
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.92f * alpha),
        fontSize = 22.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = (0.5f + 2f * (1f - alpha)).sp,
        modifier = Modifier.graphicsLayer {
            translationY = with(density) { offsetDp.dp.toPx() }
        }
    )
}

@Composable
private fun GlassIconTile(
    tile: IntroTile,
    x: Float,
    y: Float,
    scale: Float,
    rotation: Float,
    alpha: Float
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .size(68.dp)
            .graphicsLayer {
                translationX = x
                translationY = y
                scaleX = scale
                scaleY = scale
                rotationZ = rotation
                this.alpha = alpha
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(68.dp)) {
            val inset = size.width * 0.06f
            val tileSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)
            val radius = CornerRadius(tileSize.width * 0.30f)
            // Soft colored under-glow
            drawCircle(
                brush = Brush.radialGradient(listOf(tile.colors.last().copy(alpha = 0.28f), Color.Transparent)),
                radius = size.width * 0.62f
            )
            // Frosted glass body
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1C1930), Color(0xFF0B0A14))),
                topLeft = topLeft,
                size = tileSize,
                cornerRadius = radius
            )
            // Glossy top sheen
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                    startY = inset,
                    endY = inset + tileSize.height * 0.5f
                ),
                topLeft = topLeft,
                size = tileSize,
                cornerRadius = radius
            )
            // Iridescent rim light
            drawRoundRect(
                brush = Brush.sweepGradient(listOf(RimOrange, RimViolet, RimBlue, Color.White, RimOrange)),
                topLeft = topLeft,
                size = tileSize,
                cornerRadius = radius,
                style = Stroke(width = size.width * 0.028f)
            )
        }
        Icon(
            imageVector = tile.icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .size(32.dp)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithCache {
                    val brush = Brush.linearGradient(tile.colors, start = Offset.Zero, end = Offset(size.width, size.height))
                    onDrawWithContent {
                        drawContent()
                        drawRect(brush = brush, blendMode = BlendMode.SrcAtop)
                    }
                }
        )
    }
}

@Composable
private fun IntroMascot(
    sizeDp: Float,
    alpha: Float,
    scaleX: Float,
    scaleY: Float,
    rotation: Float,
    translationY: Float,
    eyeOpen: Float,
    lookX: Float,
    lookY: Float
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .graphicsLayer {
                this.alpha = alpha
                this.scaleX = scaleX
                this.scaleY = scaleY
                rotationZ = rotation
                this.translationY = translationY
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_ai_mascot_body),
            contentDescription = "ZEDCraft AI",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
        )
        Canvas(modifier = Modifier.size(sizeDp.dp)) {
            val w = size.width
            val h = size.height
            // Glass rim + specular highlight
            drawCircle(
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.55f), Color(0xFFC4B5FD).copy(alpha = 0.25f), Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                style = Stroke(width = w * 0.012f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.32f, h * 0.22f),
                    radius = w * 0.22f
                ),
                radius = w * 0.22f,
                center = Offset(w * 0.32f, h * 0.22f)
            )

            val eyeW = w * 0.105f
            val fullEyeH = h * 0.235f
            val eyeH = (fullEyeH * eyeOpen).coerceAtLeast(h * 0.028f)
            val cr = CornerRadius(eyeW * 0.55f, eyeW * 0.55f)
            val cy = h * 0.435f + h * lookY
            val lx = w * 0.275f + w * lookX
            val rx = w * 0.505f + w * lookX
            listOf(lx, rx).forEach { cx ->
                val gr = eyeW * 1.5f
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.28f * eyeOpen), Color.Transparent), center = Offset(cx, cy), radius = gr),
                    radius = gr,
                    center = Offset(cx, cy)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(cx - eyeW / 2f, cy - eyeH / 2f),
                    size = Size(eyeW, eyeH),
                    cornerRadius = cr
                )
            }
        }
    }
}

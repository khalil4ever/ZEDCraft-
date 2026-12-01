package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

private val SplashDarkBackground = Color(0xFF05060D)
private val YouTubeBrightRed = Color(0xFFFF0000)
private val YouTubeDeepRed = Color(0xFFB80000)
private val YouTubeNeonGlow = Color(0xFFFF2A2A)
private val ClqxNeonViolet = Color(0xFFB517FF)
private val ClqxNeonPink = Color(0xFFFF2EA6)

private val SPLASH_STATUS_MESSAGES = listOf(
    "Optimizing YouTube...",
    "Fetching creator insights...",
    "Analyzing your channel...",
    "Scoring your titles...",
    "Warming up ZD...",
    "Almost ready..."
)

private data class SparkleParticle(
    val angleRad: Float,
    val baseRadiusFraction: Float,
    val speedMultiplier: Float,
    val sizeDp: Float,
    val isRed: Boolean,
    val phaseOffset: Float
)

@Composable
fun ZedCraftSplashLoadingScreen(
    splashStage: Int = 1,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = splashStage,
        transitionSpec = {
            (fadeIn(tween(520, easing = FastOutSlowInEasing)) + scaleIn(initialScale = 0.94f, animationSpec = tween(520))) togetherWith
                (fadeOut(tween(420, easing = FastOutSlowInEasing)) + scaleOut(targetScale = 1.04f, animationSpec = tween(420)))
        },
        label = "zedcraft_two_stage_splash",
        modifier = modifier
            .fillMaxSize()
            .background(SplashDarkBackground)
            .testTag("zedcraft_splash_loading_screen")
    ) { stage ->
        when (stage) {
            0 -> MascotSoundIntroScreen()
            1 -> SplashStageOneCreatorsAndYouTube()
            else -> SplashStageTwoClqxBrandReveal()
        }
    }
}

@Composable
private fun SplashStageOneCreatorsAndYouTube() {
    var entered by remember { mutableStateOf(false) }
    var messageIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        entered = true
        while (true) {
            delay(1100L)
            messageIndex = (messageIndex + 1) % SPLASH_STATUS_MESSAGES.size
        }
    }

    val entranceScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.76f,
        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
        label = "splash_entrance_scale"
    )
    val entranceAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
        label = "splash_entrance_alpha"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "splash_infinite")

    // Soft breathing red neon halo
    val haloPulse by infiniteTransition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_pulse"
    )

    // Sweeping shine across the 3D play button
    val shineProgress by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shine_sweep"
    )

    // Floating sparkle phase
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )

    // Smooth slow orbital floating phase for Abdi Osman & Khalil Creative spheres
    val creatorFloatPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "creator_float_phase"
    )

    // Rainbow circular spinner rotation
    val spinnerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinner_rotation"
    )

    val sparkles = remember {
        listOf(
            SparkleParticle(0.35f, 0.70f, 1.0f, 3.2f, false, 0.0f),
            SparkleParticle(1.15f, 0.82f, 1.3f, 2.6f, true, 1.1f),
            SparkleParticle(2.05f, 0.74f, 0.9f, 3.5f, false, 2.2f),
            SparkleParticle(2.85f, 0.86f, 1.2f, 2.8f, true, 3.0f),
            SparkleParticle(3.75f, 0.72f, 1.1f, 3.0f, false, 4.1f),
            SparkleParticle(4.65f, 0.84f, 1.4f, 2.5f, true, 5.0f),
            SparkleParticle(5.45f, 0.76f, 1.0f, 3.4f, false, 5.7f),
            SparkleParticle(6.05f, 0.88f, 1.25f, 2.4f, true, 1.8f)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashDarkBackground)
    ) {
        // Floating Creator 1 (Top-Left drift): Image 1 + attached "Abdi Osman" tag
        FloatingCreatorSphereWithTag(
            drawableRes = R.drawable.img_creator_abdi,
            tagName = "Abdi Osman",
            offsetX = (sin(creatorFloatPhase) * 14f).dp,
            offsetY = (cos(creatorFloatPhase * 0.9f) * 16f).dp,
            tiltDegrees = sin(creatorFloatPhase * 0.8f) * 3.5f,
            accentGlow = Color(0xFF00E5FF),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 74.dp, start = 24.dp)
                .alpha(entranceAlpha)
                .testTag("splash_creator_abdi")
        )

        // Floating Creator 2 (Bottom-Right drift): Image 2 + attached "Khalil Creative" tag
        FloatingCreatorSphereWithTag(
            drawableRes = R.drawable.img_creator_khalil,
            tagName = "Khalil Creative",
            offsetX = (cos(creatorFloatPhase + 1.4f) * 14f).dp,
            offsetY = (sin(creatorFloatPhase * 0.95f + 0.8f) * 16f).dp,
            tiltDegrees = cos(creatorFloatPhase * 0.75f) * -3.5f,
            accentGlow = Color(0xFFF41F4E),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 76.dp, end = 24.dp)
                .alpha(entranceAlpha)
                .testTag("splash_creator_khalil")
        )

        // Center Glossy 3D YouTube Play Button + Rainbow Spinner + Rotating Status
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .scale(entranceScale)
                .alpha(entranceAlpha)
        ) {
            Box(
                modifier = Modifier.size(196.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = size.minDimension / 2f

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                YouTubeNeonGlow.copy(alpha = 0.44f * (haloPulse / 1.16f)),
                                YouTubeBrightRed.copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = maxRadius * haloPulse
                        ),
                        radius = maxRadius * haloPulse,
                        center = center
                    )

                    sparkles.forEach { sp ->
                        val drift = sin(particlePhase * sp.speedMultiplier + sp.phaseOffset)
                        val r = maxRadius * sp.baseRadiusFraction + drift * 8.dp.toPx()
                        val angle = sp.angleRad + cos(particlePhase * 0.5f + sp.phaseOffset) * 0.14f
                        val px = center.x + cos(angle) * r
                        val py = center.y + sin(angle) * r
                        val twinkleAlpha = ((sin(particlePhase * 2f + sp.phaseOffset) + 1f) / 2f)
                            .coerceIn(0.22f, 0.95f)
                        val particleColor = if (sp.isRed) {
                            Color(0xFFFF4D4D).copy(alpha = twinkleAlpha)
                        } else {
                            Color.White.copy(alpha = twinkleAlpha)
                        }
                        drawCircle(
                            color = particleColor,
                            radius = sp.sizeDp.dp.toPx(),
                            center = Offset(px, py)
                        )
                    }

                    val btnWidth = size.width * 0.54f
                    val btnHeight = size.height * 0.38f
                    val btnLeft = center.x - btnWidth / 2f
                    val btnTop = center.y - btnHeight / 2f
                    val cornerRadius = CornerRadius(btnHeight * 0.30f, btnHeight * 0.30f)

                    drawRoundRect(
                        color = Color(0xFF5A0000),
                        topLeft = Offset(btnLeft, btnTop + 5.dp.toPx()),
                        size = Size(btnWidth, btnHeight),
                        cornerRadius = cornerRadius
                    )

                    val buttonPath = Path().apply {
                        addRoundRect(
                            RoundRect(
                                left = btnLeft,
                                top = btnTop,
                                right = btnLeft + btnWidth,
                                bottom = btnTop + btnHeight,
                                cornerRadius = cornerRadius
                            )
                        )
                    }

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFF3838), YouTubeBrightRed, YouTubeDeepRed),
                            startY = btnTop,
                            endY = btnTop + btnHeight
                        ),
                        topLeft = Offset(btnLeft, btnTop),
                        size = Size(btnWidth, btnHeight),
                        cornerRadius = cornerRadius
                    )

                    clipPath(buttonPath) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.45f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.Transparent
                                ),
                                startY = btnTop,
                                endY = btnTop + btnHeight * 0.52f
                            ),
                            topLeft = Offset(btnLeft + 2.dp.toPx(), btnTop + 1.5.dp.toPx()),
                            size = Size(btnWidth - 4.dp.toPx(), btnHeight * 0.48f),
                            cornerRadius = cornerRadius
                        )

                        val sweepCenterX = btnLeft + btnWidth * shineProgress
                        val sweepWidth = btnWidth * 0.38f
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.38f),
                                    Color.Transparent
                                ),
                                start = Offset(sweepCenterX - sweepWidth, btnTop),
                                end = Offset(sweepCenterX + sweepWidth, btnTop + btnHeight)
                            ),
                            topLeft = Offset(btnLeft, btnTop),
                            size = Size(btnWidth, btnHeight)
                        )
                    }

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.65f),
                                Color(0xFFFF6B6B).copy(alpha = 0.35f),
                                Color(0xFF7A0000).copy(alpha = 0.6f)
                            ),
                            startY = btnTop,
                            endY = btnTop + btnHeight
                        ),
                        topLeft = Offset(btnLeft, btnTop),
                        size = Size(btnWidth, btnHeight),
                        cornerRadius = cornerRadius,
                        style = Stroke(width = 1.6.dp.toPx())
                    )

                    val triWidth = btnWidth * 0.27f
                    val triHeight = btnHeight * 0.42f
                    val triLeft = center.x - triWidth * 0.38f
                    val triRight = triLeft + triWidth
                    val triTop = center.y - triHeight / 2f
                    val triBottom = center.y + triHeight / 2f

                    val shadowTriangle = Path().apply {
                        moveTo(triLeft, triTop + 2.dp.toPx())
                        lineTo(triRight, center.y + 2.dp.toPx())
                        lineTo(triLeft, triBottom + 2.dp.toPx())
                        close()
                    }
                    drawPath(path = shadowTriangle, color = Color.Black.copy(alpha = 0.28f))

                    val playTriangle = Path().apply {
                        moveTo(triLeft, triTop)
                        lineTo(triRight, center.y)
                        lineTo(triLeft, triBottom)
                        close()
                    }
                    drawPath(
                        path = playTriangle,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White, Color(0xFFF0F4FF)),
                            startY = triTop,
                            endY = triBottom
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .size(30.dp)
                    .testTag("splash_rainbow_spinner")
            ) {
                val strokeWidth = 3.2.dp.toPx()
                rotate(degrees = spinnerRotation) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFFFF1744),
                                Color(0xFFFF9100),
                                Color(0xFFFFEA00),
                                Color(0xFF00E676),
                                Color(0xFF00E5FF),
                                Color(0xFF2979FF),
                                Color(0xFFD500F9),
                                Color(0xFFFF1744)
                            )
                        ),
                        startAngle = 15f,
                        sweepAngle = 305f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedContent(
                targetState = SPLASH_STATUS_MESSAGES[messageIndex],
                transitionSpec = {
                    fadeIn(animationSpec = tween(320)) togetherWith fadeOut(animationSpec = tween(320))
                },
                label = "splash_status_text"
            ) { statusText ->
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFB8C7E0),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Floating glass-sphere creator portrait with its attached name tag moving together as one smooth unit.
 */
@Composable
private fun FloatingCreatorSphereWithTag(
    drawableRes: Int,
    tagName: String,
    offsetX: androidx.compose.ui.unit.Dp,
    offsetY: androidx.compose.ui.unit.Dp,
    tiltDegrees: Float,
    accentGlow: Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .offset(x = offsetX, y = offsetY)
            .graphicsLayer {
                rotationZ = tiltDegrees
            }
    ) {
        Box(
            modifier = Modifier.size(104.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentGlow.copy(alpha = 0.28f),
                            accentGlow.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
            }
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = tagName,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(94.dp)
                    .clip(CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Attached frosted name pill right below the sphere
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xCC11131E),
            border = BorderStroke(1.dp, accentGlow.copy(alpha = 0.45f))
        ) {
            Text(
                text = tagName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 0.3.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
    }
}

/**
 * Stage 2 Splash (3 seconds): Displays Image 5 (CLQX) centered with a subtle violet ambient bloom
 * and a sleek small loading progress bar directly below it before smoothly opening the Main UI.
 */
@Composable
private fun SplashStageTwoClqxBrandReveal() {
    val progress = remember { Animatable(0f) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2850, easing = FastOutSlowInEasing)
        )
    }

    val logoScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.84f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "clqx_stage2_scale"
    )

    val infinite = rememberInfiniteTransition(label = "clqx_glow")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "clqx_glow_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF040208))
            .testTag("splash_stage_two_clqx"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle electric-violet studio glow behind Image 5
        Canvas(modifier = Modifier.size(300.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ClqxNeonViolet.copy(alpha = 0.32f),
                        ClqxNeonPink.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    radius = (size.minDimension / 2f) * glowPulse
                ),
                radius = (size.minDimension / 2f) * glowPulse
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.scale(logoScale)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_brand_clqx),
                contentDescription = "CLQX Studio",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(164.dp)
                    .clip(RoundedCornerShape(36.dp))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                ClqxNeonViolet.copy(alpha = 0.7f),
                                Color.White.copy(alpha = 0.25f),
                                ClqxNeonPink.copy(alpha = 0.6f)
                            )
                        ),
                        shape = RoundedCornerShape(36.dp)
                    )
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Cool sleek small loading bar directly below Image 5
            Box(
                modifier = Modifier
                    .width(136.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.12f))
                    .testTag("splash_stage2_loading_bar")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value.coerceIn(0.04f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ClqxNeonViolet,
                                    ClqxNeonPink,
                                    Color.White.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
            }
        }
    }
}

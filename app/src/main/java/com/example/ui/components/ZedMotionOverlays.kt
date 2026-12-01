package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.ZedTheme
import com.example.util.ViewMilestoneAlert
import com.example.util.ViewMilestoneNotifier
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay

const val WHATSAPP_LETS_YOUTUBE_URL = "https://chat.whatsapp.com/IE0CJZodDbzEhG2ghplsm8?s=cl&p=a&iam=2"
private val MascotVioletGlow = Color(0xFF7C4DFF)
private val MascotIndigoGlow = Color(0xFF5333FF)
private val WhatsAppGreen = Color(0xFF25D366)

/**
 * Cute, alive, high-quality floating motion orb using Image 3 (`img_ai_mascot_body.png`)
 * with LIVE GPU Canvas animated blinking eyes (natural single & double-blinks), curious smooth
 * eye glances, breathing violet halo, gentle hover float, and squishy spring bounce on tap.
 */
@Composable
fun CuteAiMascotMotionOrb(
    size: Dp = 56.dp,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.87f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mascot_press_scale"
    )

    val phase = if (!reducedMotion) {
        val infinite = rememberInfiniteTransition(label = "mascot_float")
        val p by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "mascot_phase"
        )
        p
    } else {
        0f
    }

    // Real alive blinking cycle (natural single blinks + occasional cute double-blink!)
    var eyesClosed by remember { mutableStateOf(false) }
    var lookOffsetX by remember { mutableStateOf(0f) }
    var lookOffsetY by remember { mutableStateOf(0f) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) return@LaunchedEffect
        var blinkCount = 0
        while (true) {
            // Subtle curious eye glance between blinks
            when (blinkCount % 4) {
                0 -> { lookOffsetX = 0f; lookOffsetY = 0f }
                1 -> { lookOffsetX = 0.045f; lookOffsetY = -0.02f }
                2 -> { lookOffsetX = -0.035f; lookOffsetY = 0.015f }
                else -> { lookOffsetX = 0.02f; lookOffsetY = -0.025f }
            }
            delay(2700L + (blinkCount % 3) * 450L)

            // Blink 1
            eyesClosed = true
            delay(130L)
            eyesClosed = false

            // Every 3rd cycle, do an adorable quick double-blink!
            if (blinkCount % 3 == 2) {
                delay(150L)
                eyesClosed = true
                delay(115L)
                eyesClosed = false
            }
            blinkCount++
        }
    }

    val eyeOpenFraction by animateFloatAsState(
        targetValue = if (eyesClosed) 0.08f else 1f,
        animationSpec = tween(durationMillis = if (eyesClosed) 75 else 110, easing = FastOutSlowInEasing),
        label = "mascot_eye_blink"
    )

    val animatedLookX by animateFloatAsState(
        targetValue = lookOffsetX,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 180f),
        label = "mascot_look_x"
    )
    val animatedLookY by animateFloatAsState(
        targetValue = lookOffsetY,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 180f),
        label = "mascot_look_y"
    )

    val floatY = sin(phase) * 4.5f
    val tiltZ = sin(phase * 0.85f) * 4.2f
    val breathe = 1f + sin(phase * 1.1f) * 0.035f

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size + 12.dp)
            .graphicsLayer {
                translationY = floatY
                scaleX = pressScale * breathe
                scaleY = pressScale * breathe
                rotationZ = tiltZ
            }
            .then(clickMod),
        contentAlignment = Alignment.Center
    ) {
        // Luminous glowing aura behind the cute violet mascot
        Canvas(modifier = Modifier.size(size + 12.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MascotVioletGlow.copy(alpha = if (selected) 0.62f else 0.44f),
                        MascotIndigoGlow.copy(alpha = 0.18f),
                        Color.Transparent
                    )
                )
            )
        }

        // High-quality spotless violet orb + LIVE blinking & glancing glowing white pill eyes
        Box(
            modifier = Modifier
                .size(size)
                .shadow(
                    elevation = if (selected) 14.dp else 10.dp,
                    shape = CircleShape,
                    ambientColor = MascotVioletGlow,
                    spotColor = MascotVioletGlow
                )
                .clip(CircleShape)
                .border(
                    width = if (selected) 2.dp else 1.2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.74f),
                            MascotVioletGlow.copy(alpha = 0.78f),
                            Color(0xFFC4B5FD).copy(alpha = 0.62f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_ai_mascot_body),
                contentDescription = "AI Assistant",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size)
            )

            // Live GPU Canvas blinking & looking-around cute pill eyes (matching Image 3's exact proportions)
            Canvas(modifier = Modifier.size(size)) {
                val w = this.size.width
                val h = this.size.height
                val eyeW = w * 0.105f
                val fullEyeH = h * 0.235f
                val currentEyeH = (fullEyeH * eyeOpenFraction).coerceAtLeast(h * 0.028f)
                val cornerR = androidx.compose.ui.geometry.CornerRadius(eyeW * 0.55f, eyeW * 0.55f)

                val shiftX = w * animatedLookX
                val shiftY = h * animatedLookY
                val centerY = h * 0.435f + shiftY
                val leftCenterX = w * 0.275f + shiftX
                val rightCenterX = w * 0.505f + shiftX

                // Soft luminous white glow around both eyes
                val glowRadius = eyeW * 1.45f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.26f * eyeOpenFraction), Color.Transparent),
                        center = Offset(leftCenterX, centerY),
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = Offset(leftCenterX, centerY)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.26f * eyeOpenFraction), Color.Transparent),
                        center = Offset(rightCenterX, centerY),
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = Offset(rightCenterX, centerY)
                )

                // Left blinking pill eye
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(leftCenterX - eyeW / 2f, centerY - currentEyeH / 2f),
                    size = androidx.compose.ui.geometry.Size(eyeW, currentEyeH),
                    cornerRadius = cornerR
                )
                // Right blinking pill eye
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(rightCenterX - eyeW / 2f, centerY - currentEyeH / 2f),
                    size = androidx.compose.ui.geometry.Size(eyeW, currentEyeH),
                    cornerRadius = cornerR
                )
            }
        }
    }
}

/**
 * Animated WhatsApp Community Motion Bar popping up right after opening the Main UI.
 * Invites the user to join "Let's YouTube" with Join Now & Join Later actions.
 * Appears on every fresh app open (not permanently suppressed across restarts).
 */
@Composable
fun WhatsAppCommunityMotionBar(
    visible: Boolean,
    onJoinNow: () -> Unit,
    onJoinLater: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ZedTheme.colors

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { -it - 80 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            )
        ) + fadeIn(tween(280)),
        exit = slideOutVertically(
            targetOffsetY = { -it - 80 },
            animationSpec = tween(240, easing = FastOutSlowInEasing)
        ) + fadeOut(tween(200)),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .shadow(16.dp, RoundedCornerShape(22.dp))
                .testTag("whatsapp_community_popup"),
            shape = RoundedCornerShape(22.dp),
            color = colors.card,
            border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(WhatsAppGreen.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = "WhatsApp Community",
                            tint = WhatsAppGreen,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Join \"Let's YouTube\" on WhatsApp",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Connect with creators, share clips & grow faster together.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 2
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onJoinLater,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("whatsapp_join_later_button"),
                        shape = RoundedCornerShape(50),
                        color = colors.elevated,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Join Later",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textSecondary
                            )
                        }
                    }

                    Surface(
                        onClick = onJoinNow,
                        modifier = Modifier
                            .weight(1.25f)
                            .height(42.dp)
                            .testTag("whatsapp_join_now_button"),
                        shape = RoundedCornerShape(50),
                        color = WhatsAppGreen
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Join Now",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF041C0C)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class TutorialStep(
    val title: String,
    val description: String,
    val pillLabel: String
)

/**
 * First-time interactive AI guide modal shown ONCE right after the WhatsApp pop-up is dismissed.
 * Features the animated cute Image 3 mascot guiding the user through the app with easy Skip / Cancel.
 */
@Composable
fun AiInteractiveTutorialModal(
    onFinishOrSkip: () -> Unit,
    onTryAiChatNow: () -> Unit
) {
    val colors = ZedTheme.colors
    var stepIndex by remember { mutableIntStateOf(0) }

    val steps = remember {
        listOf(
            TutorialStep(
                pillLabel = "STEP 1 OF 4",
                title = "Meet Your Floating AI Companion",
                description = "Hi! I'm your built-in creator assistant. Once you close this guide, I'll shrink into a cute floating orb you can tap anytime for instant YouTube help."
            ),
            TutorialStep(
                pillLabel = "STEP 2 OF 4",
                title = "Watch & Clip YouTube Videos",
                description = "Swipe your videos on Home or open Watch & Clip Studio to watch right inside the app, trim 15s–60s Shorts highlights, and share clip links."
            ),
            TutorialStep(
                pillLabel = "STEP 3 OF 4",
                title = "Optimize & Research Faster",
                description = "Use Optimize to boost titles, tags, descriptions, scripts, and thumbnails — and Research to discover high-opportunity keywords and trends."
            ),
            TutorialStep(
                pillLabel = "STEP 4 OF 4",
                title = "500-View Milestone Alerts",
                description = "Connect your channel and we'll celebrate with you — sending live notifications every time any of your videos crosses 500, 1K, 1.5K, 2K+ views!"
            )
        )
    }

    Dialog(
        onDismissRequest = onFinishOrSkip,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .shadow(24.dp, RoundedCornerShape(28.dp))
                .testTag("ai_tutorial_modal"),
            shape = RoundedCornerShape(28.dp),
            color = colors.card,
            border = BorderStroke(1.dp, MascotVioletGlow.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = steps[stepIndex].pillLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MascotVioletGlow
                    )
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onFinishOrSkip)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("ai_tutorial_skip_button")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Cute animated Image 3 mascot at hero size (shrinks to floating orb after dismiss!)
                CuteAiMascotMotionOrb(size = 96.dp, selected = true)

                Spacer(modifier = Modifier.height(14.dp))

                AnimatedContent(
                    targetState = stepIndex,
                    transitionSpec = {
                        (fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(240))) togetherWith
                            fadeOut(tween(180))
                    },
                    label = "tutorial_step_content"
                ) { idx ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = steps[idx].title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = steps[idx].description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Minimal progress dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    steps.indices.forEach { i ->
                        Box(
                            modifier = Modifier
                                .width(if (i == stepIndex) 20.dp else 6.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (i == stepIndex) MascotVioletGlow else colors.border
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                val isLast = stepIndex == steps.lastIndex
                ZedPrimaryPill(
                    text = if (isLast) "Start Using App" else "Next Tip",
                    icon = if (isLast) Icons.Rounded.AutoAwesome else Icons.Rounded.TrendingUp,
                    onClick = {
                        if (isLast) onFinishOrSkip() else stepIndex += 1
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_tutorial_next_button")
                )

                if (isLast) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Chat with AI Assistant now",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MascotVioletGlow,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onTryAiChatNow)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

/**
 * Celebratory floating banner shown in-app whenever any video crosses a 500-view milestone.
 */
@Composable
fun MilestoneCelebrationBanner(
    alert: ViewMilestoneAlert?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ZedTheme.colors
    AnimatedVisibility(
        visible = alert != null,
        enter = slideInVertically(initialOffsetY = { -it - 40 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it - 40 }) + fadeOut(),
        modifier = modifier
    ) {
        if (alert != null) {
            val label = ViewMilestoneNotifier.formatMilestoneLabel(alert.milestoneViews)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(14.dp, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = colors.card,
                border = BorderStroke(1.dp, colors.accentPrimary.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.accentPrimary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "Milestone",
                            tint = colors.accentPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Milestone Hit: $label Views!",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = alert.videoTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss",
                        tint = colors.textMuted,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(onClick = onDismiss)
                    )
                }
            }
        }
    }
}

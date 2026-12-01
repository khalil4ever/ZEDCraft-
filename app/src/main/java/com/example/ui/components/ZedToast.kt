package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.ui.theme.ZedTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * ZEDCraft "Sonner-style" toaster.
 *
 * API-compatible with android.widget.Toast (`ZedToast.makeText(ctx, text, ZedToast.LENGTH_SHORT).show()`),
 * so every existing confirmation keeps firing. When a [ZedToastHost] is on screen, messages are
 * rendered as stacked floating pills with icon, spring entrance and auto-dismiss; otherwise they
 * transparently fall back to the platform Toast (e.g. during tests or before the shell is composed).
 */
enum class ZedToastKind { Success, Error, Info, Copied, Saved }

data class ZedToastMessage(
    val id: Long,
    val text: String,
    val kind: ZedToastKind,
    val durationMs: Long
)

object ZedToast {
    const val LENGTH_SHORT = Toast.LENGTH_SHORT
    const val LENGTH_LONG = Toast.LENGTH_LONG

    private val nextId = AtomicLong(1L)
    internal val activeHosts = AtomicInteger(0)
    private val _messages = MutableStateFlow<List<ZedToastMessage>>(emptyList())
    val messages: StateFlow<List<ZedToastMessage>> = _messages.asStateFlow()

    class Handle internal constructor(
        private val context: Context,
        private val text: CharSequence,
        private val duration: Int
    ) {
        fun show() {
            if (activeHosts.get() > 0) {
                enqueue(text.toString(), duration)
            } else {
                Toast.makeText(context, text, duration).show()
            }
        }
    }

    fun makeText(context: Context, text: CharSequence, duration: Int): Handle =
        Handle(context.applicationContext ?: context, text, duration)

    fun show(text: String, kind: ZedToastKind = inferKind(text), long: Boolean = false) {
        enqueue(text, if (long) LENGTH_LONG else LENGTH_SHORT, kind)
    }

    private fun enqueue(text: String, duration: Int, kind: ZedToastKind = inferKind(text)) {
        val message = ZedToastMessage(
            id = nextId.getAndIncrement(),
            text = text,
            kind = kind,
            durationMs = if (duration == LENGTH_LONG) 4200L else 2600L
        )
        _messages.update { (it + message).takeLast(3) }
    }

    fun dismiss(id: Long) {
        _messages.update { list -> list.filterNot { it.id == id } }
    }

    internal fun inferKind(text: String): ZedToastKind {
        val t = text.lowercase()
        return when {
            listOf("could not", "failed", "error", "exceed", "invalid", "unable").any { it in t } -> ZedToastKind.Error
            "copied" in t -> ZedToastKind.Copied
            "saved" in t || "vault" in t -> ZedToastKind.Saved
            listOf("loaded", "refreshed", "disconnected", "applied", "updated", "success").any { it in t } -> ZedToastKind.Success
            else -> ZedToastKind.Info
        }
    }
}

/** Overlay host — place once at the top of the app shell, aligned to the bottom. */
@Composable
fun ZedToastHost(modifier: Modifier = Modifier) {
    DisposableEffect(Unit) {
        ZedToast.activeHosts.incrementAndGet()
        onDispose { ZedToast.activeHosts.decrementAndGet() }
    }
    val messages by ZedToast.messages.collectAsState()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        val count = messages.size
        messages.forEachIndexed { index, message ->
            // depth 0 = newest (front). Older toasts tuck behind, Sonner-style.
            val depth = count - 1 - index
            key(message.id) {
                ZedToastPill(message = message, depth = depth)
            }
        }
    }
}

@Composable
private fun ZedToastPill(message: ZedToastMessage, depth: Int) {
    val colors = ZedTheme.colors
    val enter = remember { Animatable(0f) }
    LaunchedEffect(message.id) {
        enter.animateTo(1f, tween(durationMillis = 380, easing = ZedEaseOut))
        delay(message.durationMs)
        enter.animateTo(0f, tween(durationMillis = 200, easing = ZedEaseOut))
        ZedToast.dismiss(message.id)
    }
    val stackScale by animateFloatAsState(1f - depth * 0.05f, tween(260, easing = ZedEaseOut), label = "toast_scale")
    val stackOffset by animateDpAsState((-12 * depth).dp, tween(260, easing = ZedEaseOut), label = "toast_offset")
    val density = LocalDensity.current

    val (icon, tint) = when (message.kind) {
        ZedToastKind.Success -> Icons.Default.CheckCircle to colors.success
        ZedToastKind.Error -> Icons.Default.ErrorOutline to colors.error
        ZedToastKind.Info -> Icons.Default.Info to colors.info
        ZedToastKind.Copied -> Icons.Default.ContentCopy to colors.accentPrimary
        ZedToastKind.Saved -> Icons.Default.BookmarkAdded to colors.accentPrimary
    }

    Surface(
        modifier = Modifier
            .zIndex(10f - depth)
            .widthIn(max = 420.dp)
            .graphicsLayer {
                val progress = enter.value
                alpha = progress * (1f - depth * 0.28f).coerceAtLeast(0f)
                translationY = with(density) { stackOffset.toPx() } + (1f - progress) * with(density) { 28.dp.toPx() }
                scaleX = stackScale * (0.96f + 0.04f * progress)
                scaleY = stackScale * (0.96f + 0.04f * progress)
            }
            .shadow(18.dp, RoundedCornerShape(16.dp), ambientColor = Color.Black.copy(alpha = 0.35f), spotColor = Color.Black.copy(alpha = 0.35f))
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { ZedToast.dismiss(message.id) }
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(16.dp),
        color = if (colors.isDark) Color(0xFF151C21) else Color.White,
        border = BorderStroke(1.dp, colors.borderStrong.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            ToastIconBadge(icon = icon, tint = tint)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ToastIconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
    }
}

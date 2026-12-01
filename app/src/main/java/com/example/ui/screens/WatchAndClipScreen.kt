package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.data.remote.YouTubeApiClient
import com.example.ui.components.ZedCleanCard
import com.example.ui.components.ZedLayout
import com.example.ui.components.ZedMinimalSectionTitle
import com.example.ui.components.ZedPrimaryPill
import com.example.ui.components.ZedToast
import com.example.ui.theme.ZedTheme
import com.example.ui.viewmodel.ZedCraftUiState
import com.example.ui.viewmodel.ZedCraftViewModel
import java.util.Locale

private fun formatSecondsClock(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

private fun extractYouTubeVideoId(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return null
    if (Regex("^[a-zA-Z0-9_-]{11}$").matches(trimmed)) return trimmed
    val patterns = listOf(
        Regex("[?&]v=([a-zA-Z0-9_-]{11})"),
        Regex("youtu\\.be/([a-zA-Z0-9_-]{11})"),
        Regex("youtube\\.com/shorts/([a-zA-Z0-9_-]{11})"),
        Regex("youtube\\.com/embed/([a-zA-Z0-9_-]{11})")
    )
    for (p in patterns) {
        p.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
    }
    return null
}

/**
 * Interactive Watch & Clip Studio:
 * - Embedded HTML5 YouTube IFrame Player with real playback & timestamp reporting
 * - Interactive Clip Trimmer (Start/End markers, 15s/30s/60s Shorts presets, loop preview)
 * - 1-tap Copy Timestamped Clip Link, Share Clip, Open in YouTube, and Save Clip to Ideas Vault
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WatchAndClipScreen(
    uiState: ZedCraftUiState,
    viewModel: ZedCraftViewModel
) {
    val colors = ZedTheme.colors
    val context = LocalContext.current

    val initialVideo = uiState.activeClipVideo ?: uiState.activeChannelVideos.firstOrNull()
    var activeVideoId by remember(initialVideo?.videoId) {
        mutableStateOf(initialVideo?.videoId.orEmpty())
    }
    var activeVideoTitle by remember(initialVideo?.videoId) {
        mutableStateOf(initialVideo?.title ?: "Paste any YouTube link to watch & clip")
    }
    var urlInput by remember { mutableStateOf("") }
    var clipTitle by remember(activeVideoId) {
        mutableStateOf(if (activeVideoTitle.isNotBlank()) "Clip: ${activeVideoTitle.take(40)}" else "Viral Short Clip")
    }

    var currentTimeSec by remember(activeVideoId) { mutableIntStateOf(0) }
    var durationSec by remember(activeVideoId) { mutableIntStateOf(180) }
    var clipStartSec by remember(activeVideoId) { mutableIntStateOf(0) }
    var clipEndSec by remember(activeVideoId) { mutableIntStateOf(30) }
    var isLoopingClip by remember(activeVideoId) { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val safeDuration = durationSec.coerceAtLeast(30)
    val clampedStart = clipStartSec.coerceIn(0, (safeDuration - 5).coerceAtLeast(0))
    val clampedEnd = clipEndSec.coerceIn((clampedStart + 5).coerceAtMost(safeDuration), safeDuration)
    val clipLengthSec = (clampedEnd - clampedStart).coerceAtLeast(1)

    LaunchedEffect(activeVideoId) {
        val wv = webViewRef
        if (wv != null && activeVideoId.isNotBlank()) {
            wv.loadUrl("file:///android_asset/youtube_clip_player.html?v=$activeVideoId")
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                webViewRef?.stopLoading()
                webViewRef?.destroy()
                webViewRef = null
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("watch_and_clip_screen"),
        contentPadding = PaddingValues(
            start = ZedLayout.ScreenHorizontal,
            end = ZedLayout.ScreenHorizontal,
            top = 12.dp,
            bottom = 48.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. HTML5 YouTube Video Player
        item {
            ZedCleanCard(contentPadding = PaddingValues(0.dp)) {
                if (activeVideoId.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(topStart = ZedLayout.CardRadius, topEnd = ZedLayout.CardRadius))
                            .background(Color.Black)
                    ) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                                    webChromeClient = WebChromeClient()
                                    webViewClient = WebViewClient()
                                    addJavascriptInterface(
                                        object {
                                            @JavascriptInterface
                                            fun onPlayerReady(dur: Int) {
                                                if (dur > 0) post {
                                                    durationSec = dur
                                                    clipEndSec = minOf(30, dur)
                                                }
                                            }

                                            @JavascriptInterface
                                            fun onDurationKnown(dur: Int) {
                                                if (dur > 0) post { durationSec = dur }
                                            }

                                            @JavascriptInterface
                                            fun onTimeUpdate(cur: Int, dur: Int) {
                                                post {
                                                    currentTimeSec = cur.coerceAtLeast(0)
                                                    if (dur > 0) durationSec = dur
                                                }
                                            }
                                        },
                                        "AndroidClipBridge"
                                    )
                                    loadUrl("file:///android_asset/youtube_clip_player.html?v=$activeVideoId")
                                    webViewRef = this
                                }
                            }
                        )
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = activeVideoTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Playing ${formatSecondsClock(currentTimeSec)} / ${formatSecondsClock(safeDuration)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textMuted
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = colors.accentPrimary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Load a YouTube video to watch & clip",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Paste any YouTube URL below or pick a video from your channel.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        // 2. Load Any YouTube URL / Video ID
        item {
            ZedCleanCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        placeholder = {
                            Text(
                                text = "Paste YouTube link or video ID",
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clip_url_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentPrimary,
                            unfocusedBorderColor = colors.border,
                            focusedContainerColor = colors.elevated,
                            unfocusedContainerColor = colors.elevated
                        )
                    )
                    ZedPrimaryPill(
                        text = "Load",
                        onClick = {
                            val id = extractYouTubeVideoId(urlInput)
                            if (id == null) {
                                ZedToast.makeText(context, "Enter a valid YouTube link or 11-char ID", ZedToast.LENGTH_SHORT).show()
                            } else {
                                activeVideoId = id
                                activeVideoTitle = "YouTube Video ($id)"
                                isLoopingClip = false
                                urlInput = ""
                            }
                        },
                        modifier = Modifier.testTag("clip_load_button")
                    )
                }
            }
        }

        // 3. Interactive Clip Trimmer & Export Controls
        if (activeVideoId.isNotBlank()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ZedMinimalSectionTitle(
                        title = "Clip Trimmer",
                        actionLabel = "${clipLengthSec}s selected",
                        onAction = {}
                    )
                    ZedCleanCard {
                        // Quick Shorts/Highlight duration presets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(15 to "15s Short", 30 to "30s Clip", 60 to "60s Max").forEach { (secs, label) ->
                                Surface(
                                    onClick = {
                                        clipEndSec = (clampedStart + secs).coerceAtMost(safeDuration)
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (clipLengthSec == secs) colors.accentPrimary.copy(alpha = 0.16f) else colors.elevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (clipLengthSec == secs) colors.accentPrimary else colors.border
                                    )
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (clipLengthSec == secs) colors.accentPrimary else colors.textSecondary,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Start Time slider + Mark Now
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Start: ${formatSecondsClock(clampedStart)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Use current (${formatSecondsClock(currentTimeSec)})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.accentPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        clipStartSec = currentTimeSec.coerceIn(0, (safeDuration - 5).coerceAtLeast(0))
                                        if (clipEndSec <= clipStartSec + 4) {
                                            clipEndSec = (clipStartSec + 15).coerceAtMost(safeDuration)
                                        }
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                        Slider(
                            value = clampedStart.toFloat(),
                            onValueChange = { v ->
                                val nextStart = v.toInt()
                                clipStartSec = nextStart
                                if (clipEndSec <= nextStart + 4) {
                                    clipEndSec = (nextStart + 15).coerceAtMost(safeDuration)
                                }
                            },
                            valueRange = 0f..(safeDuration - 5).coerceAtLeast(1).toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = colors.accentPrimary,
                                activeTrackColor = colors.accentPrimary
                            )
                        )

                        // End Time slider + Mark Now
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "End: ${formatSecondsClock(clampedEnd)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Use current (${formatSecondsClock(currentTimeSec)})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.accentPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (currentTimeSec > clampedStart + 3) {
                                            clipEndSec = currentTimeSec.coerceAtMost(safeDuration)
                                        }
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                        Slider(
                            value = clampedEnd.toFloat(),
                            onValueChange = { v ->
                                clipEndSec = v.toInt().coerceAtLeast(clampedStart + 5)
                            },
                            valueRange = (clampedStart + 5).coerceAtMost(safeDuration).toFloat()..safeDuration.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = colors.accentPrimary,
                                activeTrackColor = colors.accentPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = clipTitle,
                            onValueChange = { clipTitle = it },
                            label = { Text("Clip Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accentPrimary,
                                unfocusedBorderColor = colors.border,
                                focusedContainerColor = colors.elevated,
                                unfocusedContainerColor = colors.elevated
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Single primary CTA: Preview Clip Loop
                        ZedPrimaryPill(
                            text = if (isLoopingClip) "Stop Clip Loop" else "Preview Clip Loop (${formatSecondsClock(clampedStart)}–${formatSecondsClock(clampedEnd)})",
                            icon = if (isLoopingClip) Icons.Rounded.Stop else Icons.Rounded.Loop,
                            onClick = {
                                if (isLoopingClip) {
                                    isLoopingClip = false
                                    webViewRef?.evaluateJavascript("window.stopClipLoop();", null)
                                } else {
                                    isLoopingClip = true
                                    webViewRef?.evaluateJavascript(
                                        "window.previewClipLoop($clampedStart, $clampedEnd);",
                                        null
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("clip_preview_loop_button")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Clean secondary actions row: Copy Link, Share, Save Clip, Open on YouTube
                        val clipLink = "https://youtu.be/$activeVideoId?t=$clampedStart"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClipActionChip(
                                icon = Icons.Rounded.ContentCopy,
                                label = "Copy",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("YouTube Clip", clipLink))
                                    ZedToast.makeText(context, "Copied clip link (${formatSecondsClock(clampedStart)})", ZedToast.LENGTH_SHORT).show()
                                }
                            )
                            ClipActionChip(
                                icon = Icons.Rounded.Share,
                                label = "Share",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "$clipTitle (${formatSecondsClock(clampedStart)}–${formatSecondsClock(clampedEnd)})\n$clipLink"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share YouTube Clip"))
                                }
                            )
                            ClipActionChip(
                                icon = Icons.Rounded.BookmarkAdd,
                                label = "Save",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    viewModel.saveIdeaToVault(
                                        category = "YouTube Clip",
                                        title = clipTitle.ifBlank { "Clip: $activeVideoTitle" },
                                        content = "Video: $activeVideoTitle\nSegment: ${formatSecondsClock(clampedStart)} – ${formatSecondsClock(clampedEnd)} (${clipLengthSec}s)\nDirect Link: $clipLink"
                                    )
                                    ZedToast.makeText(context, "Saved clip to Vault!", ZedToast.LENGTH_SHORT).show()
                                }
                            )
                            ClipActionChip(
                                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                label = "YouTube",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(clipLink)))
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // 4. Quick Channel Video Switcher
        if (uiState.activeChannelVideos.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ZedMinimalSectionTitle(title = "Your Videos")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.activeChannelVideos.take(15), key = { it.videoId }) { video ->
                            val selected = video.videoId == activeVideoId
                            Surface(
                                onClick = {
                                    activeVideoId = video.videoId
                                    activeVideoTitle = video.title
                                    isLoopingClip = false
                                    clipStartSec = 0
                                    clipEndSec = 30
                                },
                                modifier = Modifier.width(204.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = colors.card,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) colors.accentPrimary else colors.border
                                )
                            ) {
                                Column {
                                    AsyncImage(
                                        model = video.thumbnailUrl,
                                        contentDescription = video.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
                                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                    )
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = video.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = "${YouTubeApiClient.formatCompact(video.viewCount)} views",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClipActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ZedTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(12.dp),
        color = colors.elevated,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = colors.textPrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                maxLines = 1
            )
        }
    }
}

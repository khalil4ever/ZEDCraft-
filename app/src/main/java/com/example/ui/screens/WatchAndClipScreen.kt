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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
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
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.data.remote.YouTubeApiClient
import com.example.engine.VideoClipExportEngine
import com.example.engine.VideoClipExportRequest
import com.example.ui.components.ZedCleanCard
import com.example.ui.components.ZedEditorialTabBar
import com.example.ui.components.ZedLayout
import com.example.ui.components.ZedMinimalSectionTitle
import com.example.ui.components.ZedPrimaryPill
import com.example.ui.components.ZedToast
import com.example.ui.theme.ZedTheme
import com.example.ui.viewmodel.ZedCraftUiState
import com.example.ui.viewmodel.ZedCraftViewModel
import java.io.File
import java.util.Locale
import kotlinx.coroutines.delay

private enum class WatchClipMode(val label: String) {
    YouTubeStream("YouTube Stream"),
    ProMp4Clipper("Pro MP4 Clipper")
}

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
        Regex("youtube\\.com/live/([a-zA-Z0-9_-]{11})"),
        Regex("youtube\\.com/embed/([a-zA-Z0-9_-]{11})"),
        Regex("youtube\\.com/v/([a-zA-Z0-9_-]{11})")
    )
    for (p in patterns) {
        p.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
    }
    return null
}

private fun buildYouTubeEmbedHtml(videoId: String): String {
    val safeId = videoId.replace(Regex("[^a-zA-Z0-9_-]"), "")
    return """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    html, body { width: 100%; height: 100%; background: #000000; overflow: hidden; }
    #yt-frame { width: 100%; height: 100%; border: 0; display: block; }
    #loop-badge {
      position: absolute; top: 10px; right: 10px; padding: 4px 10px; border-radius: 999px;
      background: rgba(244, 31, 78, 0.92); color: #fff; font: 700 11px system-ui, sans-serif;
      letter-spacing: 0.4px; display: none; pointer-events: none; z-index: 10;
    }
  </style>
</head>
<body>
  <iframe id="yt-frame"
    src="https://www.youtube.com/embed/$safeId?enablejsapi=1&playsinline=1&rel=0&modestbranding=1&fs=1&origin=https://www.youtube.com&widget_referrer=https://www.youtube.com"
    allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share; fullscreen"
    referrerpolicy="strict-origin-when-cross-origin"
    allowfullscreen>
  </iframe>
  <div id="loop-badge">CLIP LOOP</div>
  <script src="https://www.youtube.com/iframe_api"></script>
  <script>
    var player = null;
    var clipStart = 0;
    var clipEnd = 30;
    var loopActive = false;
    var pollTimer = null;

    function onYouTubeIframeAPIReady() {
      try {
        player = new YT.Player('yt-frame', {
          events: {
            onReady: function () {
              startPolling();
              if (window.AndroidClipBridge && window.AndroidClipBridge.onPlayerReady) {
                window.AndroidClipBridge.onPlayerReady(Math.floor(player.getDuration() || 0));
              }
            },
            onStateChange: function () {
              if (window.AndroidClipBridge && window.AndroidClipBridge.onDurationKnown) {
                var dur = Math.floor(player.getDuration() || 0);
                if (dur > 0) window.AndroidClipBridge.onDurationKnown(dur);
              }
            },
            onError: function (e) {
              if (window.AndroidClipBridge && window.AndroidClipBridge.onPlayerError) {
                window.AndroidClipBridge.onPlayerError(Number(e && e.data ? e.data : -1));
              }
            }
          }
        });
      } catch (err) {}
    }

    function startPolling() {
      if (pollTimer) clearInterval(pollTimer);
      pollTimer = setInterval(function () {
        if (!player || typeof player.getCurrentTime !== 'function') return;
        var t = player.getCurrentTime() || 0;
        var dur = player.getDuration() || 0;
        if (loopActive && clipEnd > clipStart && t >= clipEnd) {
          player.seekTo(clipStart, true);
        }
        if (window.AndroidClipBridge && window.AndroidClipBridge.onTimeUpdate) {
          window.AndroidClipBridge.onTimeUpdate(Math.floor(t), Math.floor(dur));
        }
      }, 350);
    }

    window.previewClipLoop = function (startSec, endSec) {
      clipStart = Math.max(0, Number(startSec) || 0);
      clipEnd = Math.max(clipStart + 1, Number(endSec) || clipStart + 15);
      loopActive = true;
      document.getElementById('loop-badge').style.display = 'block';
      if (player && typeof player.seekTo === 'function') {
        player.seekTo(clipStart, true);
        player.playVideo();
      }
    };

    window.stopClipLoop = function () {
      loopActive = false;
      document.getElementById('loop-badge').style.display = 'none';
    };
  </script>
</body>
</html>
""".trimIndent()
}

/**
 * Dual-Engine Watch & Clip Studio:
 * 1) YouTube Stream Mode: Embedded HTML5 YouTube IFrame Player with HTTPS Origin (fixes Error 150/152),
 *    automatic YouTube API metadata lookup, and interactive timestamped clip looping & sharing
 * 2) Pro MP4 Clipper Mode: Native Google Media3 ExoPlayer + Transformer hardware video editor
 *    with 60fps playback, Start/End trim, 9:16 Vertical Shorts auto-crop, and real MP4 export!
 */
@Composable
fun WatchAndClipScreen(
    uiState: ZedCraftUiState,
    viewModel: ZedCraftViewModel
) {
    var mode by remember { mutableStateOf(WatchClipMode.YouTubeStream) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("watch_and_clip_screen")
    ) {
        ZedEditorialTabBar(
            tabs = WatchClipMode.entries,
            selectedTab = mode,
            labelOf = { it.label },
            testTagOf = { "watch_clip_mode_${it.name.lowercase()}" },
            onSelect = { mode = it }
        )

        if (mode == WatchClipMode.YouTubeStream) {
            YouTubeStreamClipView(uiState = uiState, viewModel = viewModel)
        } else {
            ProMedia3LocalClipperView(viewModel = viewModel)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeStreamClipView(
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
    var embedErrorCode by remember(activeVideoId) { mutableStateOf<Int?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val safeDuration = durationSec.coerceAtLeast(30)
    val clampedStart = clipStartSec.coerceIn(0, (safeDuration - 5).coerceAtLeast(0))
    val clampedEnd = clipEndSec.coerceIn((clampedStart + 5).coerceAtMost(safeDuration), safeDuration)
    val clipLengthSec = (clampedEnd - clampedStart).coerceAtLeast(1)

    // Load HTML5 YouTube IFrame with genuine https://www.youtube.com origin so YouTube never blocks playback
    LaunchedEffect(activeVideoId, webViewRef) {
        val wv = webViewRef
        if (wv != null && activeVideoId.isNotBlank()) {
            embedErrorCode = null
            wv.loadDataWithBaseURL(
                "https://www.youtube.com",
                buildYouTubeEmbedHtml(activeVideoId),
                "text/html",
                "UTF-8",
                null
            )
        }
    }

    // Automatically fetch real YouTube title & duration for any pasted link via YouTube Data API
    LaunchedEffect(activeVideoId) {
        if (activeVideoId.isNotBlank()) {
            val detail = runCatching {
                viewModel.youTubeApi.fetchVideoById(activeVideoId, uiState.oauthAccessToken).getOrNull()
            }.getOrNull()
            if (detail != null) {
                activeVideoTitle = detail.title
                clipTitle = "Clip: ${detail.title.take(40)}"
                if (detail.durationSeconds > 5) {
                    durationSec = detail.durationSeconds.toInt()
                    clipEndSec = minOf(30, durationSec)
                }
            }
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
            .background(Color.Transparent),
        contentPadding = PaddingValues(
            start = ZedLayout.ScreenHorizontal,
            end = ZedLayout.ScreenHorizontal,
            top = 14.dp,
            bottom = 48.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. HTML5 YouTube Video Player (HTTPS origin — plays pasted links smoothly!)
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
                                    settings.databaseEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                                    settings.loadWithOverviewMode = true
                                    settings.useWideViewPort = true
                                    settings.userAgentString =
                                        "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"
                                    webChromeClient = WebChromeClient()
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: android.webkit.WebResourceRequest?
                                        ): Boolean {
                                            val url = request?.url?.toString().orEmpty()
                                            return !(url.contains("youtube.com") || url.contains("youtu.be") || url.contains("googlevideo.com") || url.contains("google.com"))
                                        }
                                    }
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

                                            @JavascriptInterface
                                            fun onPlayerError(code: Int) {
                                                post { embedErrorCode = code }
                                            }
                                        },
                                        "AndroidClipBridge"
                                    )
                                    loadDataWithBaseURL(
                                        "https://www.youtube.com",
                                        buildYouTubeEmbedHtml(activeVideoId),
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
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
                        if (embedErrorCode == 101 || embedErrorCode == 150) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "This video's creator disabled embedded playback. Tap below to open directly in YouTube:",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.warning
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            ZedPrimaryPill(
                                text = "Watch Directly in YouTube",
                                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse("https://youtu.be/$activeVideoId?t=$clampedStart"))
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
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
                            text = "Paste any YouTube URL below or switch to Pro MP4 Clipper to edit gallery videos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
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
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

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

/**
 * Hardware-accelerated local MP4 clipper powered by Google Media3 ExoPlayer + Transformer:
 * Pick any video from phone storage -> 60fps native playback -> trim Start/End ->
 * optional 9:16 Vertical Shorts auto-crop & audio mute -> hardware-export real MP4 & share!
 */
@OptIn(UnstableApi::class)
@Composable
private fun ProMedia3LocalClipperView(
    viewModel: ZedCraftViewModel
) {
    val colors = ZedTheme.colors
    val context = LocalContext.current

    var pickedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var totalDurationSec by remember { mutableIntStateOf(60) }
    var currentPosSec by remember { mutableIntStateOf(0) }
    var startSec by remember { mutableIntStateOf(0) }
    var endSec by remember { mutableIntStateOf(15) }
    var verticalShorts9x16 by remember { mutableStateOf(true) }
    var muteAudio by remember { mutableStateOf(false) }

    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableIntStateOf(0) }
    var exportedFile by remember { mutableStateOf<File?>(null) }
    var exportError by remember { mutableStateOf<String?>(null) }
    var cancelExportRef by remember { mutableStateOf<(() -> Unit)?>(null) }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            cancelExportRef?.invoke()
            exoPlayer.release()
        }
    }

    LaunchedEffect(pickedVideoUri) {
        val uri = pickedVideoUri
        if (uri != null) {
            exportedFile = null
            exportError = null
            exoPlayer.setMediaItem(MediaItem.fromUri(uri))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    LaunchedEffect(pickedVideoUri, exoPlayer) {
        while (pickedVideoUri != null) {
            val durMs = exoPlayer.duration
            if (durMs > 0L) {
                val durS = (durMs / 1000L).toInt().coerceAtLeast(5)
                if (durS != totalDurationSec) {
                    totalDurationSec = durS
                    endSec = minOf(30, durS)
                }
            }
            currentPosSec = (exoPlayer.currentPosition / 1000L).toInt().coerceAtLeast(0)
            delay(300L)
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedVideoUri = uri
            startSec = 0
            endSec = 15
        }
    }

    val safeDur = totalDurationSec.coerceAtLeast(10)
    val clampedStart = startSec.coerceIn(0, (safeDur - 2).coerceAtLeast(0))
    val clampedEnd = endSec.coerceIn((clampedStart + 2).coerceAtMost(safeDur), safeDur)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(
            start = ZedLayout.ScreenHorizontal,
            end = ZedLayout.ScreenHorizontal,
            top = 14.dp,
            bottom = 48.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            ZedCleanCard(contentPadding = PaddingValues(0.dp)) {
                if (pickedVideoUri != null) {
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
                                PlayerView(ctx).apply {
                                    player = exoPlayer
                                    useController = true
                                }
                            },
                            update = { view ->
                                view.player = exoPlayer
                            }
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Media3 Engine · ${formatSecondsClock(currentPosSec)} / ${formatSecondsClock(safeDur)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                        Text(
                            text = "Change video",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.accentPrimary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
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
                            imageVector = Icons.Rounded.MovieCreation,
                            contentDescription = null,
                            tint = colors.accentPrimary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Pro Hardware MP4 Clipper",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Powered by Google Media3 ExoPlayer & Transformer. Pick any video from your phone to trim, auto-crop to 9:16 YouTube Shorts, and export a real MP4 clip.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        ZedPrimaryPill(
                            text = "Pick Video from Phone",
                            icon = Icons.Rounded.VideoLibrary,
                            onClick = {
                                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("media3_pick_video_button")
                        )
                    }
                }
            }
        }

        if (pickedVideoUri != null) {
            item {
                ZedCleanCard {
                    ZedMinimalSectionTitle(
                        title = "Trim & Shorts Engine",
                        actionLabel = "${(clampedEnd - clampedStart).coerceAtLeast(1)}s clip",
                        onAction = {}
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Start: ${formatSecondsClock(clampedStart)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textPrimary
                    )
                    Slider(
                        value = clampedStart.toFloat(),
                        onValueChange = { v ->
                            startSec = v.toInt()
                            exoPlayer.seekTo(startSec * 1000L)
                            if (endSec <= startSec + 1) endSec = (startSec + 5).coerceAtMost(safeDur)
                        },
                        valueRange = 0f..(safeDur - 2).coerceAtLeast(1).toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = colors.accentPrimary,
                            activeTrackColor = colors.accentPrimary
                        )
                    )

                    Text(
                        text = "End: ${formatSecondsClock(clampedEnd)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textPrimary
                    )
                    Slider(
                        value = clampedEnd.toFloat(),
                        onValueChange = { v ->
                            endSec = v.toInt().coerceAtLeast(clampedStart + 2)
                        },
                        valueRange = (clampedStart + 2).coerceAtMost(safeDur).toFloat()..safeDur.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = colors.accentPrimary,
                            activeTrackColor = colors.accentPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("9:16 YouTube Shorts Crop", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                            Text("Hardware center-crop for vertical Shorts", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                        }
                        Switch(
                            checked = verticalShorts9x16,
                            onCheckedChange = { verticalShorts9x16 = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onAccentPrimary,
                                checkedTrackColor = colors.accentPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mute Original Audio", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                            Text("Remove audio track for voiceover/music", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                        }
                        Switch(
                            checked = muteAudio,
                            onCheckedChange = { muteAudio = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onAccentPrimary,
                                checkedTrackColor = colors.accentPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isExporting) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Hardware encoding MP4…", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                                Text("$exportProgress%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.accentPrimary)
                            }
                            LinearProgressIndicator(
                                progress = { exportProgress / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = colors.accentPrimary,
                                trackColor = colors.elevated
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    ZedPrimaryPill(
                        text = if (isExporting) "Cancel Export" else "Export Real MP4 Clip",
                        icon = if (isExporting) Icons.Rounded.Stop else Icons.Rounded.ContentCut,
                        onClick = {
                            if (isExporting) {
                                cancelExportRef?.invoke()
                                isExporting = false
                            } else {
                                val src = pickedVideoUri ?: return@ZedPrimaryPill
                                exoPlayer.pause()
                                isExporting = true
                                exportProgress = 0
                                exportedFile = null
                                exportError = null
                                cancelExportRef = VideoClipExportEngine.exportClipMp4(
                                    context = context,
                                    request = VideoClipExportRequest(
                                        sourceUri = src,
                                        startMs = clampedStart * 1000L,
                                        endMs = clampedEnd * 1000L,
                                        verticalShorts9x16 = verticalShorts9x16,
                                        muteAudio = muteAudio
                                    ),
                                    onProgress = { pct -> exportProgress = pct },
                                    onSuccess = { outFile ->
                                        isExporting = false
                                        exportedFile = outFile
                                        viewModel.saveIdeaToVault(
                                            category = "Exported MP4 Clip",
                                            title = if (verticalShorts9x16) "9:16 Short (${clampedEnd - clampedStart}s)" else "Clip (${clampedEnd - clampedStart}s)",
                                            content = "Exported locally with Media3 Transformer (${outFile.length() / 1024} KB): ${outFile.name}"
                                        )
                                        ZedToast.makeText(context, "MP4 clip exported successfully!", ZedToast.LENGTH_SHORT).show()
                                    },
                                    onError = { msg ->
                                        isExporting = false
                                        exportError = msg
                                    }
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("media3_export_mp4_button")
                    )

                    if (!exportError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = exportError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error
                        )
                    }

                    val readyFile = exportedFile
                    if (readyFile != null && readyFile.exists()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            onClick = {
                                runCatching {
                                    val shareIntent = VideoClipExportEngine.buildShareMp4Intent(context, readyFile)
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Exported MP4 Clip"))
                                }.onFailure {
                                    ZedToast.makeText(context, "Could not share MP4 clip", ZedToast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = colors.success.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, colors.success.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share MP4",
                                    tint = colors.success,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Share Exported MP4 (${readyFile.length() / 1024} KB)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.success
                                )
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

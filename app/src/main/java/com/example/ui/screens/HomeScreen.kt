package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import com.example.ui.components.ZedButton as Button
import androidx.compose.material3.ButtonDefaults
import com.example.ui.components.ZedCard as Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import com.example.ui.components.ZedIconButton as IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.ZedOutlinedButton as OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.remote.ChannelHealthReport
import com.example.data.remote.YouTubeApiClient
import com.example.data.remote.YtAnalyticsSummary
import com.example.data.remote.YtChannelDetail
import com.example.data.remote.YtVideoDetail
import com.example.ui.components.AnimatedScoreRing
import com.example.ui.components.ShimmerCardPlaceholder
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.SubScoreBar
import com.example.ui.components.ZedAuroraPillButton
import com.example.ui.components.ZedAuroraPillStyle
import com.example.ui.components.ZedChartBar
import com.example.ui.components.ZedColumnChart
import com.example.ui.components.ZedEyebrow
import com.example.ui.components.ZedHorizontalBarChart
import com.example.ui.components.ZedMeshPreset
import com.example.ui.components.ZedMeshSquircleBadge
import com.example.ui.components.ZedNexoraCrimsonVelocityCard
import com.example.ui.components.ZedSparklineChart
import com.example.ui.components.scoreGradeLabel
import com.example.ui.components.zedBorderBeam
import com.example.ui.components.zedSpotlight
import com.example.ui.components.zedStaggeredEntrance
import com.example.ui.theme.*
import com.example.ui.theme.ZedBrandKellyGreen
import com.example.ui.theme.ZedNumericStyle
import com.example.ui.theme.ZedTheme
import com.example.ui.viewmodel.DetailDestination
import com.example.ui.viewmodel.OptimizeSubTab
import com.example.ui.viewmodel.PrimaryTab
import com.example.ui.viewmodel.ZedCraftUiState
import com.example.ui.viewmodel.ZedCraftViewModel
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: ZedCraftUiState,
    viewModel: ZedCraftViewModel
) {
    val colors = ZedTheme.colors
    var quickVideoUrl by remember { mutableStateOf("") }
    var quickVideoError by remember { mutableStateOf<String?>(null) }
    var quickChannelHandle by remember { mutableStateOf("") }

    val launchOAuth = rememberYouTubeOAuthLauncher(
        onAuthorized = { token -> viewModel.connectWithOAuthToken(token) },
        onError = { err -> viewModel.setOAuthError(err) }
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = 44.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Active Channel Command Banner OR Connect Hero Card
        item {
            if (uiState.activeChannel != null) {
                ConnectedChannelBannerCard(
                    channel = uiState.activeChannel,
                    health = uiState.channelHealthReport,
                    recentVideos = uiState.activeChannelVideos,
                    isLoading = uiState.isLoadingChannel,
                    onRefresh = { viewModel.refreshActiveChannel() },
                    onSwitchChannel = { viewModel.setShowOnboardingSheet(true) },
                    onOpenHealthAudit = { viewModel.openDetailScreen(DetailDestination.ChannelHealthAudit) }
                )
            } else {
                UnconnectedChannelHeroCard(
                    isLoading = uiState.isLoadingChannel,
                    channelHandleInput = quickChannelHandle,
                    onChannelHandleChange = { quickChannelHandle = it },
                    onConnectPublic = { viewModel.connectChannelByInput(quickChannelHandle) },
                    onConnectOAuth = launchOAuth,
                    errorMessage = uiState.channelError
                )
            }
        }

        // Loading Skeleton when fetching channel videos
        if (uiState.isLoadingChannel && uiState.activeChannelVideos.isEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ShimmerCardPlaceholder(height = 108.dp)
                    ShimmerCardPlaceholder(height = 108.dp)
                }
            }
        }

        // 2. Quick Win Spotlight (VidIQ-caliber priority callout when an underperforming upload is detected)
        val topQuickWin = uiState.channelHealthReport?.underperformingVideos?.firstOrNull()
        if (topQuickWin != null) {
            item {
                QuickWinSpotlightCard(
                    video = topQuickWin.first,
                    diagnosis = topQuickWin.second,
                    onFixNow = {
                        viewModel.selectTargetVideoForOptimize(
                            video = topQuickWin.first,
                            subTab = OptimizeSubTab.Title,
                            navigateToOptimize = true,
                            autoRunOptimizer = true
                        )
                    }
                )
            }
        }

        // 3. MY VIDEOS (Core Feature: Pick any video to score, optimize & apply directly to YouTube)
        if (uiState.activeChannelVideos.isNotEmpty()) {
            item {
                StudioSectionHeader(
                    title = "My Videos (${uiState.activeChannelVideos.size})",
                    subtitle = "Tap any upload to score, optimize & publish live to YouTube",
                    actionLabel = "Refresh",
                    onAction = { viewModel.refreshActiveChannel() }
                )
            }

            items(
                items = uiState.activeChannelVideos.take(12),
                key = { "my_video_${it.videoId}" }
            ) { video ->
                MyUploadedVideoOptimizeCard(
                    video = video,
                    isSelectedTarget = uiState.selectedTargetVideo?.videoId == video.videoId,
                    onOptimizeTitle = {
                        viewModel.selectTargetVideoForOptimize(
                            video = video,
                            subTab = OptimizeSubTab.Title,
                            navigateToOptimize = true,
                            autoRunOptimizer = true
                        )
                    },
                    onOptimizeDescTags = {
                        viewModel.selectTargetVideoForOptimize(
                            video = video,
                            subTab = OptimizeSubTab.Description,
                            navigateToOptimize = true,
                            autoRunOptimizer = true
                        )
                    },
                    onOptimizeThumbnail = {
                        viewModel.selectTargetVideoForOptimize(
                            video = video,
                            subTab = OptimizeSubTab.Thumbnail,
                            navigateToOptimize = true,
                            autoRunOptimizer = false
                        )
                    },
                    onDeepAudit = {
                        viewModel.analyzeVideoDeeply(video.videoId)
                    }
                )
            }
        }

        // 4. Owner YouTube Analytics Summary (when connected via OAuth)
        if (uiState.analyticsSummary != null) {
            item {
                OwnerAnalyticsCard(summary = uiState.analyticsSummary)
            }
        }

        // 5. Instant Video SEO & Packaging Audit Bar
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colors.card),
                border = BorderStroke(1.dp, colors.border)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.accentPrimary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = "Video Deep Analyzer",
                                tint = colors.accentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Instant Video SEO & Packaging Audit",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Inspect any public YouTube video's score, tags & AI suggestions",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = quickVideoUrl,
                            onValueChange = {
                                quickVideoUrl = it
                                quickVideoError = null
                            },
                            placeholder = {
                                Text(
                                    text = "Paste YouTube Video URL or 11-char ID",
                                    color = colors.textMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            singleLine = true,
                            isError = quickVideoError != null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_quick_video_audit_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                focusedBorderColor = colors.accentPrimary,
                                unfocusedBorderColor = colors.border,
                                focusedContainerColor = colors.elevated,
                                unfocusedContainerColor = colors.elevated
                            )
                        )
                        Button(
                            onClick = {
                                val trimmed = quickVideoUrl.trim()
                                if (trimmed.length < 11) {
                                    quickVideoError = "Enter a valid YouTube video URL or 11-character video ID."
                                } else {
                                    quickVideoError = null
                                    viewModel.analyzeVideoDeeply(trimmed)
                                }
                            },
                            enabled = quickVideoUrl.isNotBlank(),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("home_quick_video_audit_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accentPrimary,
                                contentColor = colors.onAccentPrimary
                            )
                        ) {
                            Text("Audit", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    if (quickVideoError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = quickVideoError!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.error
                        )
                    }
                }
            }
        }

        // 5b. Signature Nexora Vivid-Crimson Performance Velocity Card (Reference Image 1)
        item {
            val velocitySeries = remember(uiState.activeChannelVideos) {
                if (uiState.activeChannelVideos.size >= 3) {
                    uiState.activeChannelVideos.take(8).reversed().map { it.viewCount.toFloat() }
                } else {
                    listOf(18f, 34f, 46f, 58f, 67f, 82f, 94f, 100f)
                }
            }
            ZedNexoraCrimsonVelocityCard(
                eyebrow = if (uiState.activeChannel != null) "PERFORMANCE VELOCITY" else "BUILT FOR CREATOR VELOCITY",
                title = if (uiState.activeChannel != null) {
                    "Engineered for High CTR & Views"
                } else {
                    "Turn Channel Data Into Viral Decisions"
                },
                subtitle = if (uiState.activeChannel != null) {
                    "Real-time upload pulse across your last ${uiState.activeChannelVideos.take(8).size} videos. Tap to inspect full 360° health & AI recommendations."
                } else {
                    "Score titles, thumbnails, keywords, and ask ZD AI Coach powered by 2026 Gemini free-tier models."
                },
                values = velocitySeries,
                onClick = {
                    if (uiState.activeChannel != null) {
                        viewModel.openDetailScreen(DetailDestination.ChannelHealthAudit)
                    } else {
                        viewModel.selectTab(PrimaryTab.Zd)
                    }
                }
            )
        }

        // 6. Creator Power Tools Grid (Image 3 Luminous Mesh-Gradient Squircles)
        item {
            StudioSectionHeader(
                title = "Creator Growth Suite",
                subtitle = "Studio tools built to optimize clicks, retention & revenue"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickSuiteToolCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.AutoAwesome,
                        title = "Title & Thumb Lab",
                        subtitle = "Score & Apply Live",
                        meshPreset = ZedMeshPreset.CRIMSON_EMBER,
                        onClick = { viewModel.selectTab(PrimaryTab.Optimize) }
                    )
                    QuickSuiteToolCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Search,
                        title = "Keyword Radar",
                        subtitle = "Opportunity vs Diff",
                        meshPreset = ZedMeshPreset.VOLT_INDIGO,
                        onClick = { viewModel.selectTab(PrimaryTab.Research) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickSuiteToolCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.AttachMoney,
                        title = "Revenue & Sponsor",
                        subtitle = "RPM & Brand Rates",
                        meshPreset = ZedMeshPreset.EMERALD_GLOW,
                        onClick = { viewModel.openDetailScreen(DetailDestination.RevenueAndSponsorCalculator) }
                    )
                    QuickSuiteToolCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Checklist,
                        title = "Launch & YPP",
                        subtitle = "500/1K Milestones",
                        meshPreset = ZedMeshPreset.COBALT_BEAM,
                        onClick = { viewModel.openDetailScreen(DetailDestination.LaunchChecklist) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickSuiteToolCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.HealthAndSafety,
                        title = "Channel Health",
                        subtitle = "360° Audit & Drops",
                        meshPreset = ZedMeshPreset.CYAN_MAGENTA,
                        onClick = { viewModel.openDetailScreen(DetailDestination.ChannelHealthAudit) }
                    )
                    QuickSuiteToolCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Bookmark,
                        title = "Saved Vault",
                        subtitle = "Scripts & Hooks",
                        meshPreset = ZedMeshPreset.ORCHID_HALO,
                        onClick = { viewModel.openDetailScreen(DetailDestination.SavedVault) }
                    )
                }
            }
        }

        // 7. Channel Health & Drop Diagnosis Summary (when channel is connected)
        val health = uiState.channelHealthReport
        if (health != null) {
            item {
                ChannelHealthSummaryCard(
                    health = health,
                    recentVideos = uiState.activeChannelVideos,
                    onViewFullAudit = { viewModel.openDetailScreen(DetailDestination.ChannelHealthAudit) }
                )
            }

            // Underperforming Videos Diagnosis
            if (health.underperformingVideos.isNotEmpty()) {
                item {
                    StudioSectionHeader(
                        title = "Underperforming Uploads",
                        subtitle = "Videos below channel median — refresh packaging to lift CTR"
                    )
                }
                items(
                    items = health.underperformingVideos,
                    key = { "under_${it.first.videoId}" }
                ) { (video, diagnosis) ->
                    VideoPerformanceRowCard(
                        video = video,
                        diagnosisBadge = diagnosis,
                        isWarning = true,
                        onClickAudit = { viewModel.analyzeVideoDeeply(video.videoId) },
                        onClickOptimize = {
                            viewModel.selectTargetVideoForOptimize(
                                video = video,
                                subTab = OptimizeSubTab.Title,
                                navigateToOptimize = true,
                                autoRunOptimizer = true
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickWinSpotlightCard(
    video: YtVideoDetail,
    diagnosis: String,
    onFixNow: () -> Unit
) {
    val colors = ZedTheme.colors
    val shape = RoundedCornerShape(20.dp)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .zedStaggeredEntrance(1)
            .zedBorderBeam(shape = shape, width = 1.3.dp, durationMs = 4600, beamColor = colors.warning),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = colors.card),
        border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .zedSpotlight(colors.warning, radiusFraction = 0.85f, alpha = if (colors.isDark) 0.12f else 0.08f)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(colors.warning.copy(alpha = 0.14f))
                    .border(1.dp, colors.warning.copy(alpha = 0.3f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = "Quick Win",
                    tint = colors.warning,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                ZedEyebrow(text = "Quick Win Opportunity", color = colors.warning)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = diagnosis,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onFixNow,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentPrimary,
                    contentColor = colors.onAccentPrimary
                )
            ) {
                Text("Boost", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun MyUploadedVideoOptimizeCard(
    video: YtVideoDetail,
    isSelectedTarget: Boolean,
    onOptimizeTitle: () -> Unit,
    onOptimizeDescTags: () -> Unit,
    onOptimizeThumbnail: () -> Unit,
    onDeepAudit: () -> Unit
) {
    val colors = ZedTheme.colors
    val score = video.quickSeoScore
    val scoreTint = when {
        score >= 80 -> colors.success
        score >= 60 -> colors.accentPrimary
        else -> colors.warning
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOptimizeTitle() }
            .testTag("my_video_card_${video.videoId}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.card),
        border = BorderStroke(
            width = if (isSelectedTarget) 1.5.dp else 1.dp,
            color = if (isSelectedTarget) colors.accentPrimary else colors.border
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(124.dp)
                        .height(70.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.elevated)
                ) {
                    AsyncImage(
                        model = video.thumbnailUrl,
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp),
                        color = Color.Black.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(5.dp)
                    ) {
                        Text(
                            text = if (video.isShort) "SHORT" else YouTubeApiClient.formatDuration(video.durationSeconds),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${YouTubeApiClient.formatCompact(video.viewCount)} views",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(
                            color = scoreTint.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, scoreTint.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "SEO $score",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = scoreTint,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Direct Optimize Action Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOptimizeTitle,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(36.dp)
                        .testTag("optimize_title_btn_${video.videoId}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentPrimary,
                        contentColor = colors.onAccentPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Title,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Optimize Title",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onOptimizeDescTags,
                    modifier = Modifier
                        .weight(1.05f)
                        .height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.border),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = colors.accentSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Desc & Tags",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onOptimizeThumbnail,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.border),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = colors.success,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Thumb",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                IconButton(
                    onClick = onDeepAudit,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.elevated)
                        .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = "Deep Audit Video",
                        tint = colors.accentPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectedChannelBannerCard(
    channel: YtChannelDetail,
    health: ChannelHealthReport?,
    recentVideos: List<YtVideoDetail>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onSwitchChannel: () -> Unit,
    onOpenHealthAudit: () -> Unit
) {
    val colors = ZedTheme.colors
    val cardShape = RoundedCornerShape(24.dp)
    val recentViewTrend = remember(recentVideos) {
        recentVideos.take(10).reversed().map { it.viewCount.toFloat() }
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .zedStaggeredEntrance(0)
            .zedBorderBeam(shape = cardShape, width = 1.4.dp, durationMs = 5400),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = colors.card),
        border = BorderStroke(1.dp, colors.borderStrong.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier
                .zedSpotlight(colors.accentPrimary, radiusFraction = 0.9f, alpha = if (colors.isDark) 0.14f else 0.08f)
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = channel.thumbnailUrl,
                    contentDescription = channel.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .border(2.dp, colors.accentPrimary, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    ZedEyebrow(
                        text = if (channel.isOAuthMine) "LIVE STUDIO CONNECTED" else "PUBLIC AUDIT MODE",
                        color = if (channel.isOAuthMine) colors.success else colors.accentPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = channel.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (channel.isOAuthMine) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "OAuth Connected",
                                tint = colors.success,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = channel.handle,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.accentPrimary
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    enabled = !isLoading,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.elevated)
                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                        .testTag("refresh_channel_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.accentPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Channel Stats",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4-Column Glanceable KPI Strip (tabular numerals)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiMetricBox(
                    modifier = Modifier.weight(1f),
                    label = "Subs",
                    value = YouTubeApiClient.formatCompact(channel.subscriberCount),
                    accent = colors.accentPrimary
                )
                KpiMetricBox(
                    modifier = Modifier.weight(1f),
                    label = "Views",
                    value = YouTubeApiClient.formatCompact(channel.viewCount),
                    accent = colors.accentSecondary
                )
                KpiMetricBox(
                    modifier = Modifier.weight(1f),
                    label = "Videos",
                    value = YouTubeApiClient.formatCompact(channel.videoCount),
                    accent = colors.success
                )
                if (health != null) {
                    KpiMetricBox(
                        modifier = Modifier.weight(1f),
                        label = "Health",
                        value = "${health.overallHealthScore}",
                        accent = if (health.overallHealthScore >= 75) colors.success else colors.warning
                    )
                }
            }

            if (recentViewTrend.size >= 3) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.elevated,
                    border = BorderStroke(1.dp, colors.border.copy(alpha = 0.8f))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ZedEyebrow(text = "Upload View Velocity", color = colors.textMuted)
                            Text(
                                text = "Last ${recentViewTrend.size} videos",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        ZedSparklineChart(
                            values = recentViewTrend,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            lineColor = colors.accentPrimary,
                            contentDescription = "Recent upload views velocity chart"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenHealthAudit,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentPrimary.copy(alpha = 0.14f),
                        contentColor = colors.accentPrimary
                    ),
                    border = BorderStroke(1.dp, colors.accentPrimary.copy(alpha = 0.45f)),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("Full Health Report", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onSwitchChannel,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.borderStrong),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("Switch Channel", color = colors.textSecondary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun UnconnectedChannelHeroCard(
    isLoading: Boolean,
    channelHandleInput: String,
    onChannelHandleChange: (String) -> Unit,
    onConnectPublic: () -> Unit,
    onConnectOAuth: () -> Unit,
    errorMessage: String?
) {
    val colors = ZedTheme.colors
    val heroShape = RoundedCornerShape(24.dp)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .zedStaggeredEntrance(0)
            .zedBorderBeam(shape = heroShape, width = 1.5.dp, durationMs = 5000),
        shape = heroShape,
        colors = CardDefaults.cardColors(containerColor = colors.card),
        border = BorderStroke(1.dp, colors.borderStrong.copy(alpha = 0.7f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .zedSpotlight(colors.accentPrimary, radiusFraction = 0.95f, alpha = if (colors.isDark) 0.18f else 0.10f)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                ZedBrandCrimsonDeep.copy(alpha = if (colors.isDark) 0.42f else 0.12f),
                                colors.elevated.copy(alpha = 0.72f),
                                colors.accentPrimary.copy(alpha = if (colors.isDark) 0.14f else 0.06f)
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_zedcraft_logo),
                        contentDescription = "ZEDCraft Logo",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        ZedEyebrow(text = "ZEDCRAFT STUDIO • 2026 EDITION", color = colors.accentPrimary)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Connect Your YouTube Channel",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Unlock live video scorecards, AI packaging suggestions, and 1-tap YouTube updates.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                ZedAuroraPillButton(
                    text = "Connect YouTube Channel",
                    onClick = onConnectOAuth,
                    enabled = !isLoading,
                    isLoading = isLoading,
                    style = ZedAuroraPillStyle.CRIMSON_GLOW,
                    trailingIcon = Icons.Default.PlayCircleFilled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_oauth_connect_button")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = channelHandleInput,
                        onValueChange = onChannelHandleChange,
                        placeholder = {
                            Text(
                                text = "Or inspect @handle / Channel ID",
                                color = colors.textMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_channel_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            focusedBorderColor = colors.accentPrimary,
                            unfocusedBorderColor = colors.border,
                            focusedContainerColor = colors.elevated,
                            unfocusedContainerColor = colors.elevated
                        )
                    )
                    OutlinedButton(
                        onClick = onConnectPublic,
                        enabled = !isLoading && channelHandleInput.isNotBlank(),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("home_connect_channel_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.accentPrimary.copy(alpha = 0.55f))
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = colors.accentPrimary
                            )
                        } else {
                            Text("Audit", fontWeight = FontWeight.Bold, color = colors.accentPrimary)
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiMetricBox(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    accent: Color
) {
    val colors = ZedTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = colors.elevated,
        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = ZedNumericStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun OwnerAnalyticsCard(summary: YtAnalyticsSummary) {
    val colors = ZedTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.card),
        border = BorderStroke(1.dp, colors.success.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .zedSpotlight(colors.success, radiusFraction = 0.85f, alpha = if (colors.isDark) 0.10f else 0.06f)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.success.copy(alpha = 0.14f))
                        .border(1.dp, colors.success.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = "YouTube Analytics Last 28 Days",
                        tint = colors.success,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    ZedEyebrow(text = "OWNER ANALYTICS", color = colors.success)
                    Text(
                        text = "YouTube Analytics (Last 28 Days)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiMetricBox(
                    modifier = Modifier.weight(1f),
                    label = "28d Views",
                    value = YouTubeApiClient.formatCompact(summary.last28DaysViews),
                    accent = colors.accentPrimary
                )
                KpiMetricBox(
                    modifier = Modifier.weight(1f),
                    label = "Watch Hrs",
                    value = String.format(Locale.US, "%.1fK", summary.last28DaysWatchTimeMinutes / 60.0 / 1000.0),
                    accent = colors.accentSecondary
                )
                KpiMetricBox(
                    modifier = Modifier.weight(1f),
                    label = "Avg View %",
                    value = String.format(Locale.US, "%.1f%%", summary.avgViewPercentage),
                    accent = colors.success
                )
                KpiMetricBox(
                    modifier = Modifier.weight(1f),
                    label = "Net Subs",
                    value = "+${YouTubeApiClient.formatCompact(summary.subscribersGained - summary.subscribersLost)}",
                    accent = colors.accentPrimary
                )
            }
            if (summary.topTrafficSources.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                ZedEyebrow(text = "Top Traffic Sources", color = colors.textMuted)
                Spacer(modifier = Modifier.height(8.dp))
                val topSources = summary.topTrafficSources.take(4)
                ZedHorizontalBarChart(
                    bars = topSources.mapIndexed { idx, (source, views) ->
                        ZedChartBar(
                            label = source,
                            value = views.toFloat(),
                            displayValue = "${YouTubeApiClient.formatCompact(views)} views",
                            highlight = idx == 0
                        )
                    },
                    accent = colors.success
                )
            }
        }
    }
}

@Composable
private fun ChannelHealthSummaryCard(
    health: ChannelHealthReport,
    recentVideos: List<YtVideoDetail> = emptyList(),
    onViewFullAudit: () -> Unit
) {
    val colors = ZedTheme.colors
    Card(
        onClick = onViewFullAudit,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.card),
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    ZedEyebrow(text = "360° DIAGNOSTICS", color = colors.textMuted)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Channel Health Scorecard",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${String.format(Locale.US, "%.1f", health.uploadsPerMonth)} uploads/mo • ${health.shortsRatioPercent}% Shorts • ${String.format(Locale.US, "%.1f%%", health.avgEngagementPercent)} engagement",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.accentPrimary.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, colors.accentPrimary.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = scoreGradeLabel(health.overallHealthScore),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.accentPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                AnimatedScoreRing(
                    score = health.overallHealthScore,
                    label = "Overall",
                    size = 82.dp,
                    strokeWidth = 8.dp
                )
            }

            if (recentVideos.size >= 3) {
                Spacer(modifier = Modifier.height(12.dp))
                ZedEyebrow(text = "Recent Uploads Comparison", color = colors.textMuted)
                Spacer(modifier = Modifier.height(6.dp))
                ZedColumnChart(
                    values = recentVideos.take(10).reversed().map { it.viewCount.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    accent = colors.accentPrimary,
                    contentDescription = "Recent uploads view comparison chart"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            SubScoreBar("Upload Consistency", health.uploadConsistencyScore)
            SubScoreBar("CTR & Packaging Readiness", health.ctrAndPackagingScore)
            SubScoreBar("Retention & Chapter Structure", health.retentionAndDurationScore)
            SubScoreBar("Audience Engagement Velocity", health.engagementLoyaltyScore)

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.elevated,
                border = BorderStroke(1.dp, colors.border)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Best Upload Schedule",
                            tint = colors.accentPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Best Upload Windows: ${health.bestUploadSchedule}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accentPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = health.dropDiagnosisSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickSuiteToolCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    meshPreset: ZedMeshPreset,
    onClick: () -> Unit
) {
    val colors = ZedTheme.colors
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.card),
        border = BorderStroke(1.dp, colors.borderStrong.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ZedMeshSquircleBadge(
                preset = meshPreset,
                icon = icon,
                contentDescription = title,
                size = 44.dp,
                iconSize = 21.dp,
                cornerRadius = 14.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun VideoPerformanceRowCard(
    video: YtVideoDetail,
    diagnosisBadge: String,
    isWarning: Boolean,
    onClickAudit: () -> Unit,
    onClickOptimize: () -> Unit
) {
    val colors = ZedTheme.colors
    val statusAccent = if (isWarning) colors.warning else colors.success
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClickAudit() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.card),
        border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(116.dp)
                        .height(66.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.elevated)
                ) {
                    AsyncImage(
                        model = video.thumbnailUrl,
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp),
                        color = Color.Black.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = if (video.isShort) "SHORT" else YouTubeApiClient.formatDuration(video.durationSeconds),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${YouTubeApiClient.formatCompact(video.viewCount)} views",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accentPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "SEO ${video.quickSeoScore}/100",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.success,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                IconButton(onClick = onClickOptimize) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Optimize Video",
                        tint = colors.accentPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = statusAccent.copy(alpha = 0.12f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isWarning) Icons.Default.Warning else Icons.Default.PlayCircleFilled,
                        contentDescription = null,
                        tint = statusAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = diagnosisBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusAccent,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

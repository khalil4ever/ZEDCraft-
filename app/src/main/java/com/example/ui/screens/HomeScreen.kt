package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.remote.ChannelHealthReport
import com.example.data.remote.YouTubeApiClient
import com.example.data.remote.YtAnalyticsSummary
import com.example.data.remote.YtChannelDetail
import com.example.data.remote.YtVideoDetail
import com.example.ui.components.AnimatedScoreRing
import com.example.ui.components.ShimmerCardPlaceholder
import com.example.ui.components.SubScoreBar
import com.example.ui.components.ZedChartBar
import com.example.ui.components.ZedCleanCard
import com.example.ui.components.ZedGroupedListCard
import com.example.ui.components.ZedGroupedListRow
import com.example.ui.components.ZedHorizontalBarChart
import com.example.ui.components.ZedIconButton as IconButton
import com.example.ui.components.ZedLayout
import com.example.ui.components.ZedMinimalSectionTitle
import com.example.ui.components.ZedPrimaryPill
import com.example.ui.components.ZedSparklineChart
import com.example.ui.components.scoreColor
import com.example.ui.components.zedBorderBeam
import com.example.ui.components.zedSpotlight
import com.example.ui.theme.ZedNumericStyle
import com.example.ui.theme.ZedTheme
import com.example.ui.viewmodel.DetailDestination
import com.example.ui.viewmodel.OptimizeSubTab
import com.example.ui.viewmodel.PrimaryTab
import com.example.ui.viewmodel.ZedCraftUiState
import com.example.ui.viewmodel.ZedCraftViewModel
import com.example.util.ViewMilestoneNotifier
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: ZedCraftUiState,
    viewModel: ZedCraftViewModel
) {
    val colors = ZedTheme.colors
    var quickVideoUrl by remember { mutableStateOf("") }
    var quickVideoError by remember { mutableStateOf<String?>(null) }
    var showAuditInput by remember { mutableStateOf(false) }

    var quickChannelHandle by remember { mutableStateOf("") }
    var showPublicLookup by remember { mutableStateOf(false) }

    var actionSheetVideo by remember { mutableStateOf<YtVideoDetail?>(null) }
    var showToolsSheet by remember { mutableStateOf(false) }
    var showAnalyticsSheet by remember { mutableStateOf(false) }

    val launchOAuth = rememberYouTubeOAuthLauncher(
        onAuthorized = { token -> viewModel.connectWithOAuthToken(token) },
        onError = { err -> viewModel.setOAuthError(err) }
    )

    // Progressive Disclosure Sheet 1: Secondary Video Actions (Desc/Tags, Thumbnail, Deep Audit)
    val sheetVideo = actionSheetVideo
    if (sheetVideo != null) {
        ModalBottomSheet(
            onDismissRequest = { actionSheetVideo = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.card,
            contentColor = colors.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ZedLayout.ScreenHorizontal)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = sheetVideo.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${YouTubeApiClient.formatCompact(sheetVideo.viewCount)} views · ${YouTubeApiClient.formatCompact(sheetVideo.likeCount)} likes",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
                Spacer(modifier = Modifier.height(16.dp))
                ZedGroupedListCard {
                    ZedGroupedListRow(
                        title = "Watch & Clip Video",
                        subtitle = "Play in-app, trim 15s–60s clips & share",
                        icon = Icons.Default.PlayArrow,
                        onClick = {
                            actionSheetVideo = null
                            viewModel.openWatchAndClip(sheetVideo)
                        }
                    )
                    ZedGroupedListRow(
                        title = "Optimize Title",
                        subtitle = "Score, rewrite & publish live",
                        icon = Icons.Default.Title,
                        onClick = {
                            actionSheetVideo = null
                            viewModel.selectTargetVideoForOptimize(sheetVideo, OptimizeSubTab.Title, true, true)
                        }
                    )
                    ZedGroupedListRow(
                        title = "Description & Tags",
                        subtitle = "SEO chapters, hashtags & 500-char tags",
                        icon = Icons.Default.Description,
                        onClick = {
                            actionSheetVideo = null
                            viewModel.selectTargetVideoForOptimize(sheetVideo, OptimizeSubTab.Description, true, true)
                        }
                    )
                    ZedGroupedListRow(
                        title = "Thumbnail Vision Lab",
                        subtitle = "AI CTR score & A/B comparison",
                        icon = Icons.Default.Image,
                        onClick = {
                            actionSheetVideo = null
                            viewModel.selectTargetVideoForOptimize(sheetVideo, OptimizeSubTab.Thumbnail, true, false)
                        }
                    )
                    ZedGroupedListRow(
                        title = "Deep SEO Audit",
                        subtitle = "Full checklist & comment sentiment",
                        icon = Icons.Default.Analytics,
                        showDivider = false,
                        onClick = {
                            actionSheetVideo = null
                            viewModel.analyzeVideoDeeply(sheetVideo.videoId)
                        }
                    )
                }
            }
        }
    }

    // Progressive Disclosure Sheet 2: Creator Tools Drawer
    if (showToolsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showToolsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.card,
            contentColor = colors.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ZedLayout.ScreenHorizontal)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = "Creator Tools",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))
                ZedGroupedListCard {
                    ZedGroupedListRow(
                        title = "Title & Thumbnail Lab",
                        subtitle = "Score & publish metadata live",
                        icon = Icons.Default.AutoAwesome,
                        onClick = {
                            showToolsSheet = false
                            viewModel.selectTab(PrimaryTab.Optimize)
                        }
                    )
                    ZedGroupedListRow(
                        title = "Keyword & Competitor Radar",
                        subtitle = "Demand vs difficulty & channel benchmarks",
                        icon = Icons.Default.Search,
                        onClick = {
                            showToolsSheet = false
                            viewModel.selectTab(PrimaryTab.Research)
                        }
                    )
                    ZedGroupedListRow(
                        title = "Channel Health & Policy Audit",
                        subtitle = "360° upload cadence & monetization safety",
                        icon = Icons.Default.HealthAndSafety,
                        onClick = {
                            showToolsSheet = false
                            viewModel.openDetailScreen(DetailDestination.ChannelHealthAudit)
                        }
                    )
                    ZedGroupedListRow(
                        title = "Revenue & Sponsor Calculator",
                        subtitle = "RPM projections & sponsor rate card",
                        icon = Icons.Default.AttachMoney,
                        onClick = {
                            showToolsSheet = false
                            viewModel.openDetailScreen(DetailDestination.RevenueAndSponsorCalculator)
                        }
                    )
                    ZedGroupedListRow(
                        title = "Launch & YPP Checklist",
                        subtitle = "500 / 1K monetization milestones",
                        icon = Icons.Default.Checklist,
                        onClick = {
                            showToolsSheet = false
                            viewModel.openDetailScreen(DetailDestination.LaunchChecklist)
                        }
                    )
                    ZedGroupedListRow(
                        title = "Saved Ideas Vault",
                        subtitle = "Saved hooks, scripts & titles",
                        icon = Icons.Default.Bookmark,
                        showDivider = false,
                        onClick = {
                            showToolsSheet = false
                            viewModel.openDetailScreen(DetailDestination.SavedVault)
                        }
                    )
                }
            }
        }
    }

    // Progressive Disclosure Sheet 3: Owner 28-Day YouTube Analytics
    val analytics = uiState.analyticsSummary
    if (showAnalyticsSheet && analytics != null) {
        ModalBottomSheet(
            onDismissRequest = { showAnalyticsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.card,
            contentColor = colors.textPrimary
        ) {
            OwnerAnalyticsSheetContent(summary = analytics)
        }
    }

    // Main Minimalist Editorial Home Canvas (3 focused zones, generous breathing room)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(
            start = ZedLayout.ScreenHorizontal,
            end = ZedLayout.ScreenHorizontal,
            top = 12.dp,
            bottom = 44.dp
        ),
        verticalArrangement = Arrangement.spacedBy(ZedLayout.SectionGap)
    ) {
        // ZONE 1: Editorial Channel Header OR Minimalist Connect Canvas
        item {
            if (uiState.activeChannel != null) {
                ProChannelTelemetryDeck(
                    channel = uiState.activeChannel,
                    videos = uiState.activeChannelVideos,
                    health = uiState.channelHealthReport,
                    isLoading = uiState.isLoadingChannel,
                    onRefresh = { viewModel.refreshActiveChannel() },
                    onOpenHealth = { viewModel.openDetailScreen(DetailDestination.ChannelHealthAudit) }
                )
            } else {
                MinimalWelcomeConnectBlock(
                    isLoading = uiState.isLoadingChannel,
                    showPublicLookup = showPublicLookup,
                    onTogglePublicLookup = { showPublicLookup = !showPublicLookup },
                    channelHandleInput = quickChannelHandle,
                    onChannelHandleChange = { quickChannelHandle = it },
                    onConnectOAuth = launchOAuth,
                    onConnectPublic = { viewModel.connectChannelByInput(quickChannelHandle) },
                    errorMessage = uiState.channelError
                )
            }
        }

        // Loading Skeleton when fetching videos
        if (uiState.isLoadingChannel && uiState.activeChannelVideos.isEmpty()) {
            item {
                ShimmerCardPlaceholder(height = 180.dp)
            }
        }

        // ZONE 2: Single Priority Focus Card (1 primary action only)
        val topQuickWin = uiState.channelHealthReport?.underperformingVideos?.firstOrNull()
        if (topQuickWin != null) {
            item {
                FocusPriorityCard(
                    video = topQuickWin.first,
                    diagnosis = topQuickWin.second,
                    onBoost = {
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

        // ZONE 3: Horizontal Swipeable Filmstrip of Recent Videos
        if (uiState.activeChannelVideos.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ZedMinimalSectionTitle(
                        title = "Recent Uploads",
                        actionLabel = "Refresh",
                        onAction = { viewModel.refreshActiveChannel() }
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(
                            items = uiState.activeChannelVideos.take(12),
                            key = { "my_video_${it.videoId}" }
                        ) { video ->
                            VideoFilmstripCard(
                                video = video,
                                isSelected = uiState.selectedTargetVideo?.videoId == video.videoId,
                                onCardTap = { actionSheetVideo = video },
                                onPrimaryOptimize = {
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

        // ZONE 4: Compact Actions & Progressive Disclosure List
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ZedMinimalSectionTitle(title = "Quick Actions")
                ZedGroupedListCard {
                    ZedGroupedListRow(
                        title = "Watch & Clip YouTube Videos",
                        subtitle = "Play videos in-app, trim 15s–60s clips & share",
                        icon = Icons.Default.PlayArrow,
                        showDivider = true,
                        onClick = { viewModel.openWatchAndClip() }
                    )

                    ZedGroupedListRow(
                        title = "Audit any YouTube video",
                        subtitle = "Paste a video link or ID for instant SEO score",
                        icon = Icons.Default.Analytics,
                        trailingText = if (showAuditInput) "Hide" else null,
                        showChevron = !showAuditInput,
                        showDivider = true,
                        onClick = { showAuditInput = !showAuditInput }
                    )

                    AnimatedVisibility(visible = showAuditInput) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = quickVideoUrl,
                                onValueChange = {
                                    quickVideoUrl = it
                                    quickVideoError = null
                                },
                                placeholder = {
                                    Text(
                                        text = "YouTube URL or 11-char ID",
                                        color = colors.textMuted,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                singleLine = true,
                                isError = quickVideoError != null,
                                modifier = Modifier
                                    .fillMaxWidth()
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
                            if (quickVideoError != null) {
                                Text(
                                    text = quickVideoError!!,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.error
                                )
                            }
                            ZedPrimaryPill(
                                text = "Run SEO Audit",
                                onClick = {
                                    val trimmed = quickVideoUrl.trim()
                                    if (trimmed.length < 11) {
                                        quickVideoError = "Enter a valid YouTube URL or 11-character ID."
                                    } else {
                                        quickVideoError = null
                                        viewModel.analyzeVideoDeeply(trimmed)
                                    }
                                },
                                enabled = quickVideoUrl.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_quick_video_audit_button")
                            )
                            HorizontalDivider(color = colors.border.copy(alpha = 0.6f), thickness = 0.8.dp)
                        }
                    }

                    if (analytics != null) {
                        ZedGroupedListRow(
                            title = "28-Day Analytics",
                            subtitle = "Watch hours, retention & traffic sources",
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            trailingText = "${YouTubeApiClient.formatCompact(analytics.last28DaysViews)} views",
                            trailingColor = colors.success,
                            showDivider = true,
                            onClick = { showAnalyticsSheet = true }
                        )
                    }

                    ZedGroupedListRow(
                        title = "All Creator Tools",
                        subtitle = "Revenue calculator, YPP checklist, Health & Vault",
                        icon = Icons.Default.Tune,
                        showDivider = false,
                        onClick = { showToolsSheet = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProChannelTelemetryDeck(
    channel: YtChannelDetail,
    videos: List<YtVideoDetail>,
    health: ChannelHealthReport?,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onOpenHealth: () -> Unit
) {
    val colors = ZedTheme.colors
    val cardShape = RoundedCornerShape(22.dp)
    val sparklineValues = remember(videos) {
        videos.take(10).reversed().map { it.viewCount.toFloat().coerceAtLeast(1f) }
    }
    val latestVideo = videos.firstOrNull()
    val nextMilestoneProgress = remember(latestVideo) {
        if (latestVideo == null) null else {
            val step = ViewMilestoneNotifier.MILESTONE_STEP
            val nextTarget = ((latestVideo.viewCount / step) + 1L) * step
            val intoStep = (latestVideo.viewCount % step).toFloat() / step.toFloat()
            Triple(latestVideo.title, nextTarget, intoStep.coerceIn(0.05f, 1f))
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Flagship Studio Channel Hero Card (Border Beam + Radial Spotlight + Live Sparkline)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .zedBorderBeam(shape = cardShape, width = 1.4.dp, durationMs = 5200),
            shape = cardShape,
            color = colors.card,
            border = BorderStroke(1.dp, colors.borderStrong.copy(alpha = 0.72f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .zedSpotlight(
                        color = colors.accentPrimary,
                        radiusFraction = 0.92f,
                        alpha = if (colors.isDark) 0.14f else 0.08f
                    )
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Channel Avatar with glowing studio ring + Handle + Refresh
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(colors.accentPrimary, colors.accentSecondary)
                                )
                            )
                            .padding(2.dp)
                    ) {
                        AsyncImage(
                            model = channel.thumbnailUrl,
                            contentDescription = channel.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(colors.elevated)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = channel.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (channel.isOAuthMine) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Connected",
                                    tint = colors.success,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (channel.isOAuthMine) colors.success else colors.accentPrimary)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${channel.handle} · ${YouTubeApiClient.formatCompact(channel.videoCount)} videos",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onRefresh,
                        enabled = !isLoading,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.elevated)
                            .border(1.dp, colors.border, CircleShape)
                            .testTag("refresh_channel_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = colors.accentPrimary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh Channel",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Pro Dual-Tile Subscribers & Total Views Telemetry Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProStatTile(
                        eyebrow = "SUBSCRIBERS",
                        value = YouTubeApiClient.formatCompact(channel.subscriberCount),
                        caption = if (channel.isOAuthMine) "Live Studio" else "Public Sync",
                        accent = colors.accentPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    ProStatTile(
                        eyebrow = "TOTAL VIEWS",
                        value = YouTubeApiClient.formatCompact(channel.viewCount),
                        caption = if (videos.isNotEmpty()) {
                            val avg = videos.map { it.viewCount }.average().toLong()
                            "Avg ${YouTubeApiClient.formatCompact(avg)}/vid"
                        } else {
                            "Channel lifetime"
                        },
                        accent = colors.success,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Live GPU Canvas Upload View Velocity Sparkline
                if (sparklineValues.size >= 2) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "UPLOAD VELOCITY",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textMuted,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Last ${sparklineValues.size} uploads",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.accentPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        ZedSparklineChart(
                            values = sparklineValues,
                            lineColor = colors.accentPrimary,
                            fillAlpha = 0.24f,
                            strokeWidth = 2.4.dp,
                            showGrid = true,
                            showEndDot = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                        )
                    }
                }

                // Next 500-View Milestone Progress Strip
                if (nextMilestoneProgress != null) {
                    val (vidTitle, nextTarget, fraction) = nextMilestoneProgress
                    val targetLabel = ViewMilestoneNotifier.formatMilestoneLabel(nextTarget)
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Next alert: $targetLabel views",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textSecondary
                            )
                            Text(
                                text = "${(fraction * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.accentPrimary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.elevated)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(colors.accentPrimary, colors.accentSecondary)
                                        )
                                    )
                            )
                        }
                        Text(
                            text = vidTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 2. Pro Interactive Channel Health Gauge Card (Animated Radial Ring + Live Sub-Meters)
        if (health != null) {
            val gradeLabel = when {
                health.overallHealthScore >= 90 -> "A+ Elite"
                health.overallHealthScore >= 80 -> "A Strong"
                health.overallHealthScore >= 70 -> "B+ Growing"
                health.overallHealthScore >= 55 -> "B Building"
                else -> "C Needs Boost"
            }
            Surface(
                onClick = onOpenHealth,
                modifier = Modifier.fillMaxWidth(),
                shape = cardShape,
                color = colors.card,
                border = BorderStroke(1.dp, scoreColor(health.overallHealthScore).copy(alpha = 0.42f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zedSpotlight(
                            color = scoreColor(health.overallHealthScore),
                            radiusFraction = 0.85f,
                            alpha = if (colors.isDark) 0.11f else 0.06f
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedScoreRing(
                            score = health.overallHealthScore,
                            label = "Health",
                            size = 92.dp,
                            strokeWidth = 8.5.dp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = scoreColor(health.overallHealthScore).copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = gradeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = scoreColor(health.overallHealthScore),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CHANNEL HEALTH",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textMuted,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Full audit →",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.accentPrimary
                            )
                        }
                        SubScoreBar(
                            label = "Consistency",
                            score = health.uploadConsistencyScore
                        )
                        SubScoreBar(
                            label = "Packaging & CTR",
                            score = health.ctrAndPackagingScore
                        )
                        SubScoreBar(
                            label = "Engagement",
                            score = health.engagementLoyaltyScore
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProStatTile(
    eyebrow: String,
    value: String,
    caption: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = ZedTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = colors.elevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = eyebrow,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textMuted,
                    letterSpacing = 0.6.sp,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = ZedNumericStyle.copy(fontSize = 24.sp),
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CleanMetricItem(
    label: String,
    value: String,
    valueColor: Color
) {
    val colors = ZedTheme.colors
    Column {
        Text(
            text = value,
            style = ZedNumericStyle.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun MinimalWelcomeConnectBlock(
    isLoading: Boolean,
    showPublicLookup: Boolean,
    onTogglePublicLookup: () -> Unit,
    channelHandleInput: String,
    onChannelHandleChange: (String) -> Unit,
    onConnectOAuth: () -> Unit,
    onConnectPublic: () -> Unit,
    errorMessage: String?
) {
    val colors = ZedTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Your YouTube studio,\nfocused.",
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
        Text(
            text = "Connect your channel to score uploads, craft stronger titles, and publish directly to YouTube.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        ZedPrimaryPill(
            text = "Connect YouTube Channel",
            onClick = onConnectOAuth,
            icon = Icons.Default.PlayCircleFilled,
            enabled = !isLoading,
            isLoading = isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_oauth_connect_button")
        )
        Text(
            text = if (showPublicLookup) "Hide public channel lookup" else "Or inspect a public @handle instead",
            style = MaterialTheme.typography.labelLarge,
            color = colors.textSecondary,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onTogglePublicLookup)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        )

        AnimatedVisibility(visible = showPublicLookup) {
            ZedCleanCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = channelHandleInput,
                        onValueChange = onChannelHandleChange,
                        placeholder = {
                            Text(
                                text = "@handle or Channel ID",
                                color = colors.textMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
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
                    ZedPrimaryPill(
                        text = "Inspect Channel",
                        onClick = onConnectPublic,
                        enabled = !isLoading && channelHandleInput.isNotBlank(),
                        isLoading = isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_connect_channel_button")
                    )
                }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = colors.error
            )
        }
    }
}

@Composable
private fun FocusPriorityCard(
    video: YtVideoDetail,
    diagnosis: String,
    onBoost: () -> Unit
) {
    val colors = ZedTheme.colors
    ZedCleanCard {
        Text(
            text = "NEXT BEST ACTION",
            style = MaterialTheme.typography.labelSmall,
            color = colors.accentPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = video.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = diagnosis,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(14.dp))
        ZedPrimaryPill(
            text = "Optimize This Video",
            onClick = onBoost,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun VideoFilmstripCard(
    video: YtVideoDetail,
    isSelected: Boolean,
    onCardTap: () -> Unit,
    onPrimaryOptimize: () -> Unit
) {
    val colors = ZedTheme.colors
    Surface(
        onClick = onCardTap,
        modifier = Modifier
            .width(264.dp)
            .testTag("my_video_card_${video.videoId}"),
        shape = RoundedCornerShape(ZedLayout.CardRadius),
        color = colors.card,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) colors.accentPrimary else colors.border
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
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
                        .padding(8.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.78f)
                ) {
                    Text(
                        text = if (video.isShort) "SHORT" else YouTubeApiClient.formatDuration(video.durationSeconds),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${YouTubeApiClient.formatCompact(video.viewCount)} views · ${YouTubeApiClient.formatCompact(video.likeCount)} likes",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted,
                    maxLines = 1
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ZedPrimaryPill(
                        text = "Optimize",
                        onClick = onPrimaryOptimize,
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("optimize_title_btn_${video.videoId}")
                    )
                    Text(
                        text = "More →",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun OwnerAnalyticsSheetContent(summary: YtAnalyticsSummary) {
    val colors = ZedTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ZedLayout.ScreenHorizontal)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Last 28 Days",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
        ZedCleanCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CleanMetricItem(
                    label = "Views",
                    value = YouTubeApiClient.formatCompact(summary.last28DaysViews),
                    valueColor = colors.textPrimary
                )
                CleanMetricItem(
                    label = "Watch Hrs",
                    value = String.format(Locale.US, "%.1fK", summary.last28DaysWatchTimeMinutes / 60.0 / 1000.0),
                    valueColor = colors.textPrimary
                )
                CleanMetricItem(
                    label = "Avg View %",
                    value = String.format(Locale.US, "%.1f%%", summary.avgViewPercentage),
                    valueColor = colors.success
                )
            }
        }
        if (summary.topTrafficSources.isNotEmpty()) {
            ZedCleanCard {
                Text(
                    text = "Top Traffic Sources",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                ZedHorizontalBarChart(
                    bars = summary.topTrafficSources.take(4).mapIndexed { idx, (source, views) ->
                        ZedChartBar(
                            label = source,
                            value = views.toFloat(),
                            displayValue = "${YouTubeApiClient.formatCompact(views)} views",
                            highlight = idx == 0
                        )
                    },
                    accent = colors.accentPrimary
                )
            }
        }
    }
}

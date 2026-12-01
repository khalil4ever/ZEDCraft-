package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.ui.components.ZedToast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Warning
import com.example.ui.components.ZedButton as Button
import androidx.compose.material3.ButtonDefaults
import com.example.ui.components.ZedCard as Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.example.ui.components.ZedIconButton as IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.ZedOutlinedButton as OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.data.local.ChecklistItemEntity
import com.example.data.local.SavedIdeaEntity
import com.example.data.remote.YouTubeApiClient
import androidx.compose.animation.AnimatedVisibility
import com.example.ui.components.AnimatedScoreRing
import com.example.ui.components.SubScoreBar
import com.example.ui.components.ZedAiEngineSetupCard
import com.example.ui.components.ZedAnimatedCounter
import com.example.ui.components.ZedCleanCard
import com.example.ui.components.ZedDonutChart
import com.example.ui.components.ZedDonutSegment
import com.example.ui.components.ZedEyebrow
import com.example.ui.components.ZedGlass
import com.example.ui.components.ZedGlassIconBadge
import com.example.ui.components.ZedGroupedListCard
import com.example.ui.components.ZedGroupedListRow
import com.example.ui.components.ZedLayout
import com.example.ui.components.ZedMeshPreset
import com.example.ui.components.ZedMeshSquircleBadge
import com.example.ui.components.ZedMinimalSectionTitle
import com.example.ui.components.ZedPrimaryPill
import com.example.ui.components.ZedSegmentedMeter
import com.example.ui.components.ZedSparklineChart
import com.example.ui.components.ZdMarkdownMessage
import com.example.ui.components.zedBorderBeam
import com.example.ui.components.zedGlassSurface
import com.example.ui.components.zedSpotlight
import com.example.ui.theme.*
import com.example.ui.viewmodel.DetailDestination
import com.example.ui.viewmodel.OptimizeSubTab
import com.example.ui.viewmodel.ZedCraftUiState
import com.example.ui.viewmodel.ZedCraftViewModel
import java.util.Locale

@Composable
fun ProfileScreen(
    uiState: ZedCraftUiState,
    savedIdeasCount: Int,
    checklistCompletedCount: Int,
    checklistTotalCount: Int,
    viewModel: ZedCraftViewModel
) {
    val colors = ZedTheme.colors
    val context = LocalContext.current
    var showAiEnginePanel by remember { mutableStateOf(false) }
    var showUpdatesPanel by remember { mutableStateOf(false) }
    var showBackdropIntensity by remember { mutableStateOf(false) }

    val launchOAuth = rememberYouTubeOAuthLauncher(
        onAuthorized = { token -> viewModel.connectWithOAuthToken(token) },
        onError = { msg -> viewModel.setOAuthError(msg) }
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(
            start = ZedLayout.ScreenHorizontal,
            end = ZedLayout.ScreenHorizontal,
            top = 12.dp,
            bottom = 120.dp
        ),
        verticalArrangement = Arrangement.spacedBy(ZedLayout.SectionGap)
    ) {
        // 1. Polished Frosted Glass Channel Identity Card
        item {
            ZedCleanCard {
                val ch = uiState.activeChannel
                if (ch != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 1.2.dp,
                                    brush = ZedGlass.rimBrush(colors.isDark, strength = 1.3f),
                                    shape = CircleShape
                                )
                                .padding(2.dp)
                        ) {
                            AsyncImage(
                                model = ch.thumbnailUrl,
                                contentDescription = ch.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(colors.elevated)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ch.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${ch.handle} · ${YouTubeApiClient.formatCompact(ch.subscriberCount)} subscribers",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (ch.isOAuthMine) "Live YouTube edits enabled" else "Public lookup mode",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ch.isOAuthMine) colors.success else colors.textMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (ch.isOAuthMine) {
                        ZedPrimaryPill(
                            text = "Sync Channel",
                            icon = Icons.Default.CloudSync,
                            onClick = { viewModel.refreshActiveChannel() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_sync_channel_button")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Disconnect channel",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textMuted,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        viewModel.disconnectChannel()
                                        ZedToast.makeText(context, "YouTube channel disconnected", ZedToast.LENGTH_SHORT).show()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("profile_disconnect_channel_button")
                            )
                        }
                    } else {
                        ZedPrimaryPill(
                            text = "Connect for Live Edits",
                            icon = Icons.Default.PlayArrow,
                            onClick = launchOAuth,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Refresh videos",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.refreshActiveChannel() }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("profile_sync_channel_button")
                            )
                            Text(
                                text = "Disconnect",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textMuted,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        viewModel.disconnectChannel()
                                        ZedToast.makeText(context, "YouTube channel disconnected", ZedToast.LENGTH_SHORT).show()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("profile_disconnect_channel_button")
                            )
                        }
                    }
                } else {
                    Text(
                        text = "No channel connected",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Connect your YouTube channel to load your videos and publish edits live.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ZedPrimaryPill(
                        text = "Connect YouTube Channel",
                        icon = Icons.Default.PlayArrow,
                        onClick = launchOAuth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_connect_youtube_button")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Or look up a public @handle",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.setShowOnboardingSheet(true) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Polished glass channel/auth error callout (if any)
                if (!uiState.channelError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SettingsGlassCallout(
                        message = uiState.channelError,
                        accent = colors.error,
                        actionLabel = "Retry",
                        onAction = launchOAuth
                    )
                }
            }
        }

        // 2. Studio Tools (single frosted glass grouped list card)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ZedMinimalSectionTitle(title = "Studio Tools")
                ZedGroupedListCard {
                    ZedGroupedListRow(
                        title = "Watch & Clip Studio",
                        subtitle = "Watch YouTube videos, trim clips & share",
                        icon = Icons.Default.PlayArrow,
                        onClick = { viewModel.openWatchAndClip() }
                    )
                    ZedGroupedListRow(
                        title = "Channel Health & Policy",
                        subtitle = "Health score, schedule & YPP compliance",
                        icon = Icons.Default.HealthAndSafety,
                        onClick = { viewModel.openDetailScreen(DetailDestination.ChannelHealthAudit) }
                    )
                    ZedGroupedListRow(
                        title = "Revenue & Sponsor Calculator",
                        subtitle = "AdSense RPM, Shorts & sponsor pricing",
                        icon = Icons.Default.AttachMoney,
                        onClick = { viewModel.openDetailScreen(DetailDestination.RevenueAndSponsorCalculator) }
                    )
                    ZedGroupedListRow(
                        title = "Launch & YPP Checklist",
                        subtitle = "Pre-publish & monetization milestones",
                        icon = Icons.Default.Checklist,
                        trailingText = "$checklistCompletedCount/$checklistTotalCount",
                        onClick = { viewModel.openDetailScreen(DetailDestination.LaunchChecklist) }
                    )
                    ZedGroupedListRow(
                        title = "Saved Ideas Vault",
                        subtitle = "Saved titles, scripts, clips & packs",
                        icon = Icons.Default.Bookmark,
                        trailingText = "$savedIdeasCount",
                        showDivider = false,
                        onClick = { viewModel.openDetailScreen(DetailDestination.SavedVault) }
                    )
                }
            }
        }

        // 3. Notifications & App Updates (progressive disclosure — AI details kept strictly private)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ZedMinimalSectionTitle(title = "Alerts & Updates")
                ZedGroupedListCard {
                    // 500-View Milestone Notifications Toggle + Tap to Test Alert
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.triggerTestMilestoneAlert()
                                ZedToast.makeText(context, "Sent sample 1K-view milestone alert!", ZedToast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            ZedGlassIconBadge(
                                icon = Icons.Default.Notifications,
                                tint = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "500-View Milestone Alerts",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Notify every 500 views · Tap to test",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = uiState.isMilestoneNotificationsEnabled,
                            onCheckedChange = { viewModel.toggleMilestoneNotifications(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onAccentPrimary,
                                checkedTrackColor = colors.accentPrimary,
                                uncheckedBorderColor = colors.border
                            )
                        )
                    }

                    HorizontalDivider(
                        color = colors.border.copy(alpha = 0.45f),
                        thickness = 0.75.dp,
                        modifier = Modifier.padding(start = 62.dp)
                    )

                    val rel = uiState.githubReleaseInfo
                    val updateTrailing = when {
                        uiState.isCheckingUpdate -> "Checking…"
                        rel?.isUpdateAvailable == true -> "Update"
                        rel != null -> "Up to date"
                        else -> "Check"
                    }
                    ZedGroupedListRow(
                        title = "App Updates",
                        subtitle = "v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                        icon = Icons.Default.SystemUpdateAlt,
                        trailingText = updateTrailing,
                        trailingColor = if (rel?.isUpdateAvailable == true) colors.success else colors.accentPrimary,
                        showDivider = showUpdatesPanel || rel != null || !uiState.updateCheckError.isNullOrBlank(),
                        modifier = Modifier.testTag("check_github_updates_button"),
                        onClick = {
                            showUpdatesPanel = true
                            if (!uiState.isCheckingUpdate && !uiState.isDownloadingUpdate) {
                                viewModel.checkForGitHubUpdates(isSilent = false)
                            }
                        }
                    )

                    AnimatedVisibility(
                        visible = showUpdatesPanel || rel != null || !uiState.updateCheckError.isNullOrBlank()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (uiState.isCheckingUpdate) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = colors.accentPrimary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Checking for updates…",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                            if (rel != null) {
                                Text(
                                    text = rel.releaseTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (rel.isUpdateAvailable) colors.success else colors.textPrimary
                                )
                                Text(
                                    text = rel.releaseNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    maxLines = 5,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (rel.isUpdateAvailable && !rel.apkDownloadUrl.isNullOrBlank()) {
                                    ZedPrimaryPill(
                                        text = "Update Now (${rel.latestTag})",
                                        icon = Icons.Default.SystemUpdateAlt,
                                        enabled = !uiState.isDownloadingUpdate,
                                        isLoading = uiState.isDownloadingUpdate,
                                        onClick = { viewModel.startInAppUpdateDownload() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("profile_install_update_now_button")
                                    )
                                }
                            }
                            if (!uiState.updateCheckError.isNullOrBlank()) {
                                SettingsGlassCallout(
                                    message = uiState.updateCheckError,
                                    accent = colors.warning,
                                    actionLabel = "Retry",
                                    onAction = {
                                        if (!uiState.isCheckingUpdate) {
                                            viewModel.checkForGitHubUpdates(isSilent = false)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Preferences & About (single frosted glass grouped list card)
        item {
            val intensityLabel = when (uiState.backdropIntensity) {
                0 -> "Subtle"
                2 -> "Vivid"
                else -> "Balanced"
            }
            val nestedGlassFill = if (colors.isDark) Color.White.copy(alpha = 0.045f) else Color.Black.copy(alpha = 0.035f)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ZedMinimalSectionTitle(title = "Preferences")
                ZedGroupedListCard {
                    // Dark mode toggle row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            ZedGlassIconBadge(
                                icon = Icons.Default.DarkMode,
                                tint = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Dark Mode",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Obsidian dark studio interface",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted
                                )
                            }
                        }
                        Switch(
                            checked = uiState.isDarkTheme,
                            onCheckedChange = { viewModel.toggleTheme(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onAccentPrimary,
                                checkedTrackColor = colors.accentPrimary,
                                uncheckedBorderColor = colors.border
                            )
                        )
                    }

                    HorizontalDivider(
                        color = colors.border.copy(alpha = 0.45f),
                        thickness = 0.75.dp,
                        modifier = Modifier.padding(start = 62.dp)
                    )

                    // Theme backdrop toggle + tap to adjust intensity
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = uiState.isBackdropEnabled) {
                                showBackdropIntensity = !showBackdropIntensity
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            ZedGlassIconBadge(
                                icon = Icons.Default.Wallpaper,
                                tint = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Theme Backdrop",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (uiState.isBackdropEnabled) "$intensityLabel · Tap to adjust" else "Off",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted
                                )
                            }
                        }
                        Switch(
                            checked = uiState.isBackdropEnabled,
                            onCheckedChange = {
                                viewModel.toggleBackdrop(it)
                                if (!it) showBackdropIntensity = false
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onAccentPrimary,
                                checkedTrackColor = colors.accentPrimary,
                                uncheckedBorderColor = colors.border
                            )
                        )
                    }

                    AnimatedVisibility(visible = uiState.isBackdropEnabled && showBackdropIntensity) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 62.dp, end = 16.dp, bottom = 14.dp)
                                .zedGlassSurface(
                                    shape = RoundedCornerShape(14.dp),
                                    fill = nestedGlassFill,
                                    isDark = colors.isDark,
                                    sheenStrength = 0.6f
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(0 to "Subtle", 1 to "Balanced", 2 to "Vivid").forEach { (level, label) ->
                                val selected = uiState.backdropIntensity == level
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (selected) {
                                                Modifier.zedGlassSurface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    fill = colors.accentPrimary.copy(alpha = 0.20f),
                                                    isDark = colors.isDark,
                                                    rimTint = colors.accentPrimary,
                                                    sheenStrength = 0.8f
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { viewModel.setBackdropIntensity(level) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) colors.accentPrimary else colors.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        color = colors.border.copy(alpha = 0.45f),
                        thickness = 0.75.dp,
                        modifier = Modifier.padding(start = 62.dp)
                    )

                    ZedGroupedListRow(
                        title = "Clear Offline Cache",
                        subtitle = "Refresh stored video and channel lookups",
                        icon = Icons.Default.Delete,
                        showChevron = false,
                        onClick = {
                            viewModel.clearRoomCache()
                            ZedToast.makeText(context, "Offline cache refreshed", ZedToast.LENGTH_SHORT).show()
                        }
                    )
                    ZedGroupedListRow(
                        title = "Credits & About ZEDCraft",
                        subtitle = "Timothy Khalil Tembo · Creator Studio",
                        icon = Icons.Default.Info,
                        onClick = { viewModel.openDetailScreen(DetailDestination.Credits) }
                    )
                    ZedGroupedListRow(
                        title = "Privacy Policy & Terms",
                        subtitle = "Data protection, local undo & YouTube terms",
                        icon = Icons.Default.Policy,
                        showDivider = false,
                        onClick = { viewModel.openDetailScreen(DetailDestination.PrivacyAndTerms) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsGlassCallout(
    message: String,
    accent: Color,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = ZedTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .zedGlassSurface(
                shape = shape,
                fill = accent.copy(alpha = if (colors.isDark) 0.12f else 0.08f),
                isDark = colors.isDark,
                rimTint = accent,
                sheenStrength = 0.6f
            )
            .clip(shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onAction != null) {
            Box(
                modifier = Modifier
                    .zedGlassSurface(
                        shape = RoundedCornerShape(50),
                        fill = accent.copy(alpha = 0.18f),
                        isDark = colors.isDark,
                        rimTint = accent,
                        sheenStrength = 0.7f
                    )
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 11.dp, vertical = 5.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = accent
                )
            }
        }
    }
}

// =========================================================================
// CREDITS SCREEN (Replaces Setup Screen)
// =========================================================================

@Composable
fun CreditsScreen(
    uiState: ZedCraftUiState,
    viewModel: ZedCraftViewModel
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("zedcraft_credits_screen"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // ZEDCraft Logo + Title + Subtitle
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    ZedCyanPrimary.copy(alpha = 0.25f),
                                    ZedPurpleAccent.copy(alpha = 0.25f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_zedcraft_logo),
                        contentDescription = "ZEDCraft Logo",
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(22.dp))
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "ZEDCraft",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = ZedTextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Slowly developed with passion by Timothy Khalil Tembo",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = ZedCyanPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Card: "About the creator"
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                border = BorderStroke(1.dp, ZedCyanPrimary.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "About the creator",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ZedTextPrimary
                    )

                    CreatorBulletRow(text = "\uD83C\uDDFF\uD83C\uDDF2 Based in Zambia")
                    CreatorBulletRow(text = "Logo designer and AI educator")
                    CreatorBulletRow(text = "Into YouTube growth and social media growth")
                    CreatorBulletRow(text = "Founder of AI Visual CRAFT")
                }
            }
        }

        // Line: "Built to help creators grow, for free."
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = ZedDarkSurfaceElevated,
                border = BorderStroke(1.dp, ZedCardBorder)
            ) {
                Text(
                    text = "Built to help creators grow, for free.",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ZedEmeraldSuccess,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 16.dp, horizontal = 18.dp)
                )
            }
        }

        // Check for Updates button
        item {
            val context = LocalContext.current
            OutlinedButton(
                onClick = { viewModel.checkForGitHubUpdates(isSilent = false) },
                enabled = !uiState.isCheckingUpdate && !uiState.isDownloadingUpdate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("credits_check_updates_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ZedCyanPrimary.copy(alpha = 0.45f))
            ) {
                if (uiState.isCheckingUpdate) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = ZedCyanPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Checking for updates...", color = ZedCyanPrimary)
                } else {
                    Icon(
                        imageVector = Icons.Default.SystemUpdateAlt,
                        contentDescription = null,
                        tint = ZedCyanPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Check for Updates",
                        color = ZedCyanPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Footer: "© 2026 ZEDCraft" and current app version number
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "© 2026 ZEDCraft",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ZedTextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ZedTextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun CreatorBulletRow(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(ZedCyanPrimary)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = ZedTextPrimary
        )
    }
}

// =========================================================================
// DETAIL SCREEN: VIDEO DEEP ANALYZER
// =========================================================================

@Composable
fun VideoDeepAnalyzerScreen(
    uiState: ZedCraftUiState,
    viewModel: ZedCraftViewModel
) {
    var manualUrl by remember { mutableStateOf("") }
    val audit = uiState.inspectedVideoAudit

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(start = ZedLayout.ScreenHorizontal, end = ZedLayout.ScreenHorizontal, top = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                border = BorderStroke(1.dp, ZedCardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = manualUrl,
                            onValueChange = { manualUrl = it },
                            placeholder = { Text("Paste another YouTube Video URL or ID", color = ZedTextMuted) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ZedCyanPrimary,
                                unfocusedBorderColor = ZedCardBorder
                            )
                        )
                        Button(
                            onClick = { viewModel.analyzeVideoDeeply(manualUrl) },
                            enabled = !uiState.isLoadingVideoAudit && manualUrl.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ZedCyanPrimary,
                                contentColor = ZedOnAccent
                            )
                        ) {
                            Text("Audit", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (uiState.isLoadingVideoAudit) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ZedCyanPrimary)
                }
            }
        }

        if (!uiState.videoAuditError.isNullOrBlank()) {
            item {
                Text(
                    text = uiState.videoAuditError,
                    color = ZedCoralError,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (audit != null) {
            val v = audit.video
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                    border = BorderStroke(1.dp, ZedCyanPrimary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        AsyncImage(
                            model = v.highResThumbnailUrl,
                            contentDescription = v.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = v.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${YouTubeApiClient.formatCompact(v.viewCount)} views • ${YouTubeApiClient.formatCompact(v.likeCount)} likes • ${YouTubeApiClient.formatCompact(v.commentCount)} comments • ${YouTubeApiClient.formatDuration(v.durationSeconds)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ZedCyanPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ZEDCraft Packaging & SEO Score",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${audit.overallSeoScore}/100",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (audit.overallSeoScore >= 75) ZedEmeraldSuccess else ZedAmberWarning
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { audit.overallSeoScore / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (audit.overallSeoScore >= 75) ZedEmeraldSuccess else ZedAmberWarning,
                            trackColor = ZedDarkBackground
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                viewModel.selectTargetVideoForOptimize(
                                    video = v,
                                    subTab = OptimizeSubTab.Title,
                                    navigateToOptimize = true,
                                    autoRunOptimizer = true
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("analyzer_optimize_this_video_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ZedCyanPrimary,
                                contentColor = ZedOnAccent
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Optimize & Apply Changes to This Video", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Smart Suggestions right under the SEO Audit Score
            if (uiState.isLoadingVideoSmartSuggestions) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                        border = BorderStroke(1.dp, ZedCyanPrimary.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = ZedCyanPrimary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Building Smart Suggestions from top-ranking YouTube results...",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ZedCyanPrimary
                                )
                            }
                            repeat(3) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ZedDarkSurfaceElevated)
                                )
                            }
                        }
                    }
                }
            }

            val smartSuggestions = uiState.inspectedVideoSmartSuggestions
            if (smartSuggestions != null) {
                item {
                    val context = LocalContext.current
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                        border = BorderStroke(1.dp, ZedCyanPrimary.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Smart Suggestions (Title, Description & Tags)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ZedTextPrimary
                                    )
                                    Text(
                                        text = smartSuggestions.dataSourceBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (smartSuggestions.isBackedByLiveYouTubeData) ZedEmeraldSuccess else ZedAmberWarning
                                    )
                                }
                                OutlinedButton(
                                    onClick = { viewModel.regenerateInspectedVideoSmartSuggestions() },
                                    enabled = !uiState.isLoadingVideoSmartSuggestions,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, ZedCyanPrimary),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Regenerate",
                                        tint = ZedCyanPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Regenerate", style = MaterialTheme.typography.labelSmall, color = ZedCyanPrimary)
                                }
                            }

                            if (smartSuggestions.searchPatternsSummary.isNotEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = ZedDarkSurfaceElevated,
                                    border = BorderStroke(1.dp, ZedCardBorder)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "Winning Patterns in Top Results:",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ZedCyanPrimary
                                        )
                                        smartSuggestions.searchPatternsSummary.take(3).forEach { p ->
                                            Text(
                                                text = "• $p",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ZedTextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Better Title Suggestions (${smartSuggestions.suggestedTitles.size} Options)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = ZedCyanPrimary
                            )

                            smartSuggestions.suggestedTitles.take(5).forEachIndexed { idx, item ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = ZedDarkSurfaceElevated,
                                    border = BorderStroke(1.dp, ZedCardBorder)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "#${idx + 1} • ${item.tagBadge}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ZedPurpleAccent
                                            )
                                            Text(
                                                text = "${item.score}/100 • ${item.characterCount} chars",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ZedEmeraldSuccess
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = ZedTextPrimary
                                        )
                                        Text(
                                            text = item.whyItWorks,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ZedTextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    clipboard.setPrimaryClip(ClipData.newPlainText("Title", item.title))
                                                    ZedToast.makeText(context, "Copied title!", ZedToast.LENGTH_SHORT).show()
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, ZedCardBorder),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text("Copy", style = MaterialTheme.typography.labelSmall, color = ZedCyanPrimary)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    viewModel.selectTargetVideoForOptimize(
                                                        video = v,
                                                        subTab = OptimizeSubTab.Title,
                                                        navigateToOptimize = true,
                                                        autoRunOptimizer = false
                                                    )
                                                    viewModel.useSuggestedTitle(item.title)
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, ZedCyanPrimary.copy(alpha = 0.6f)),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text("Use This Title", style = MaterialTheme.typography.labelSmall, color = ZedTextPrimary)
                                            }
                                        }
                                    }
                                }
                            }

                            if (smartSuggestions.hashtags.isNotEmpty() || smartSuggestions.smartTagSuggestions.isNotEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = ZedDarkSurfaceElevated,
                                    border = BorderStroke(1.dp, ZedCardBorder)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "Recommended Hashtags: ${smartSuggestions.hashtags.take(3).joinToString(" ")}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = ZedPurpleAccent
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Top Ranking Tags: ${
                                                smartSuggestions.smartTagSuggestions.take(8)
                                                    .joinToString(", ") { "${it.tag} (${it.commonalityLabel})" }
                                            }",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ZedTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Diagnostic Checks
            items(audit.checks) { check ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                    border = BorderStroke(1.dp, ZedCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        val iconColor = when (check.status) {
                            "PASS" -> ZedEmeraldSuccess
                            "WARN" -> ZedAmberWarning
                            else -> ZedCoralError
                        }
                        Icon(
                            imageVector = if (check.status == "PASS") Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = check.status,
                            tint = iconColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = check.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = check.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = ZedTextSecondary
                            )
                        }
                    }
                }
            }

            // AI Deep Coaching Button & Result
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                    border = BorderStroke(1.dp, ZedPurpleAccent.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ZD Video Repackaging Plan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = ZedPurpleAccent
                            )
                            Button(
                                onClick = { viewModel.generateAiCoachingForInspectedVideo() },
                                enabled = !uiState.isGeneratingVideoCoaching,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ZedPurpleAccent,
                                    contentColor = ZedOnAccentSecondary
                                )
                            ) {
                                if (uiState.isGeneratingVideoCoaching) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = ZedOnAccentSecondary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Analyzing...")
                                } else {
                                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Generate Fix Plan")
                                }
                            }
                        }

                        if (!uiState.videoAiCoachingSummary.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            ZdMarkdownMessage(
                                markdown = uiState.videoAiCoachingSummary,
                                isStreaming = false
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// DETAIL SCREEN: CHANNEL HEALTH & POLICY AUDIT
// =========================================================================

@Composable
fun ChannelHealthAuditScreen(
    uiState: ZedCraftUiState
) {
    val health = uiState.channelHealthReport
    val recentViews = uiState.activeChannelVideos.take(12).reversed().map { it.viewCount.toFloat() }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(start = ZedLayout.ScreenHorizontal, end = ZedLayout.ScreenHorizontal, top = 16.dp, bottom = 44.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (health == null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                    border = BorderStroke(1.dp, ZedCardBorder)
                ) {
                    Text(
                        text = "Connect a YouTube channel on the Home tab first to run a full Channel Health & Policy Audit.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZedTextSecondary,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            item {
                val heroShape = RoundedCornerShape(22.dp)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zedBorderBeam(shape = heroShape, width = 1.4.dp, durationMs = 5200, beamColor = ZedEmeraldSuccess),
                    shape = heroShape,
                    colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                    border = BorderStroke(1.dp, ZedEmeraldSuccess.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .zedSpotlight(ZedEmeraldSuccess, radiusFraction = 0.9f, alpha = if (ZedTheme.colors.isDark) 0.14f else 0.08f)
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                ZedEyebrow(text = "360° CHANNEL HEALTH AUDIT", color = ZedEmeraldSuccess)
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = health.channel.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ZedTextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Best Upload Schedule: ${health.bestUploadSchedule}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ZedCyanPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            AnimatedScoreRing(
                                score = health.overallHealthScore,
                                label = "Health",
                                size = 80.dp,
                                strokeWidth = 8.dp
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = health.dropDiagnosisSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ZedTextPrimary
                        )
                        if (recentViews.size >= 3) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = ZedDarkSurfaceElevated,
                                border = BorderStroke(1.dp, ZedCardBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    ZedEyebrow(text = "RECENT UPLOAD VELOCITY", color = ZedTextMuted)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    ZedSparklineChart(
                                        values = recentViews,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(64.dp),
                                        lineColor = ZedEmeraldSuccess,
                                        contentDescription = "Channel upload view velocity sparkline"
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        SubScoreBar("Upload Consistency", health.uploadConsistencyScore)
                        SubScoreBar("CTR & Packaging Readiness", health.ctrAndPackagingScore)
                        SubScoreBar("Retention & Chapter Structure", health.retentionAndDurationScore)
                        SubScoreBar("Audience Engagement Velocity", health.engagementLoyaltyScore)
                    }
                }
            }

            item {
                Column {
                    ZedEyebrow(text = "MONETIZATION & COMPLIANCE", color = ZedTextMuted)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "YouTube Policy & Monetization Safety Checks",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ZedTextPrimary
                    )
                }
            }

            items(health.policyChecks) { p ->
                val isSafe = p.status == "SAFE"
                val accent = if (isSafe) ZedEmeraldSuccess else ZedAmberWarning
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = p.status,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = p.area,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ZedTextPrimary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = p.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = p.guidance,
                            style = MaterialTheme.typography.bodySmall,
                            color = ZedTextSecondary
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// DETAIL SCREEN: REVENUE & SPONSOR DEAL CALCULATOR
// =========================================================================

@Composable
fun RevenueAndSponsorCalculatorScreen(
    uiState: ZedCraftUiState,
    viewModel: ZedCraftViewModel
) {
    val context = LocalContext.current
    val longFormMonthlyUsd = (uiState.calcMonthlyViews / 1000.0) * uiState.calcNicheRpmUsd
    val shortsMonthlyUsd = (uiState.calcShortsViews / 1000.0) * 0.09 // Realistic $0.09 RPM for Shorts
    val totalAdSenseMonthly = longFormMonthlyUsd + shortsMonthlyUsd
    val totalAdSenseYearly = totalAdSenseMonthly * 12.0

    // Sponsor Integration Pricing (60s integrated shoutout: ~$22–$35 CPM)
    val sponsorLowUsd = (uiState.calcAvgViewsPerVideo / 1000.0) * 20.0
    val sponsorHighUsd = (uiState.calcAvgViewsPerVideo / 1000.0) * 35.0
    val sponsorMidUsd = (sponsorLowUsd + sponsorHighUsd) / 2.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(start = ZedLayout.ScreenHorizontal, end = ZedLayout.ScreenHorizontal, top = 16.dp, bottom = 44.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            val heroShape = RoundedCornerShape(22.dp)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .zedBorderBeam(shape = heroShape, width = 1.4.dp, durationMs = 5200, beamColor = ZedEmeraldSuccess),
                shape = heroShape,
                colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                border = BorderStroke(1.dp, ZedEmeraldSuccess.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .zedSpotlight(ZedEmeraldSuccess, radiusFraction = 0.9f, alpha = if (ZedTheme.colors.isDark) 0.14f else 0.08f)
                        .padding(18.dp)
                ) {
                    ZedEyebrow(text = "ESTIMATED CREATOR EARNINGS", color = ZedEmeraldSuccess)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = String.format(Locale.US, "$%,.0f / month", totalAdSenseMonthly),
                        style = ZedNumericStyle.copy(fontSize = MaterialTheme.typography.headlineLarge.fontSize),
                        fontWeight = FontWeight.ExtraBold,
                        color = ZedEmeraldSuccess
                    )
                    Text(
                        text = String.format(Locale.US, "Projected Annual AdSense: $%,.0f / yr", totalAdSenseYearly),
                        style = MaterialTheme.typography.bodySmall,
                        color = ZedCyanPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = ZedDarkSurfaceElevated,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ZedCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            ZedEyebrow(text = "REVENUE MIX (ADSENSE + 1 SPONSOR / MO)", color = ZedTextMuted)
                            Spacer(modifier = Modifier.height(10.dp))
                            ZedDonutChart(
                                segments = listOf(
                                    ZedDonutSegment("Long-Form AdSense", longFormMonthlyUsd.toFloat().coerceAtLeast(1f), ZedCyanPrimary),
                                    ZedDonutSegment("Shorts AdSense", shortsMonthlyUsd.toFloat().coerceAtLeast(0.1f), ZedPurpleAccent),
                                    ZedDonutSegment("1 Brand Deal", sponsorMidUsd.toFloat().coerceAtLeast(1f), ZedAmberWarning)
                                ),
                                centerValue = String.format(Locale.US, "$%,.0f", totalAdSenseMonthly + sponsorMidUsd),
                                centerLabel = "Total/mo",
                                diameter = 122.dp,
                                thickness = 13.dp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = ZedDarkSurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ZedAmberWarning.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            ZedEyebrow(text = "60-SECOND BRAND INTEGRATION RATE CARD", color = ZedAmberWarning)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = String.format(Locale.US, "$%,.0f – $%,.0f per sponsored video", sponsorLowUsd, sponsorHighUsd),
                                style = ZedNumericStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
                                fontWeight = FontWeight.Bold,
                                color = ZedTextPrimary
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                border = BorderStroke(1.dp, ZedCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ZedEyebrow(text = "INTERACTIVE ASSUMPTIONS", color = ZedTextMuted)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Monthly Long-Form Views: ${YouTubeApiClient.formatCompact(uiState.calcMonthlyViews)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ZedTextPrimary
                    )
                    Slider(
                        value = uiState.calcMonthlyViews.toFloat(),
                        onValueChange = { viewModel.updateRevenueCalculator(monthlyViews = it.toLong()) },
                        valueRange = 5_000f..5_000_000f,
                        colors = SliderDefaults.colors(thumbColor = ZedCyanPrimary, activeTrackColor = ZedCyanPrimary)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = String.format(Locale.US, "Niche RPM (Revenue per 1,000 views): $%.2f", uiState.calcNicheRpmUsd),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ZedTextPrimary
                    )
                    Slider(
                        value = uiState.calcNicheRpmUsd.toFloat(),
                        onValueChange = { viewModel.updateRevenueCalculator(nicheRpmUsd = it.toDouble()) },
                        valueRange = 1.0f..35.0f,
                        colors = SliderDefaults.colors(thumbColor = ZedEmeraldSuccess, activeTrackColor = ZedEmeraldSuccess)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Monthly Shorts Views: ${YouTubeApiClient.formatCompact(uiState.calcShortsViews)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ZedTextPrimary
                    )
                    Slider(
                        value = uiState.calcShortsViews.toFloat(),
                        onValueChange = { viewModel.updateRevenueCalculator(shortsViews = it.toLong()) },
                        valueRange = 0f..10_000_000f,
                        colors = SliderDefaults.colors(thumbColor = ZedPurpleAccent, activeTrackColor = ZedPurpleAccent)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Avg Views Per Video (for Sponsor Rate): ${YouTubeApiClient.formatCompact(uiState.calcAvgViewsPerVideo)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ZedTextPrimary
                    )
                    Slider(
                        value = uiState.calcAvgViewsPerVideo.toFloat(),
                        onValueChange = { viewModel.updateRevenueCalculator(avgViewsPerVideo = it.toLong()) },
                        valueRange = 1_000f..1_000_000f,
                        colors = SliderDefaults.colors(thumbColor = ZedAmberWarning, activeTrackColor = ZedAmberWarning)
                    )
                }
            }
        }

        item {
            val pitchTemplate = """
                Subject: Partnership Idea: ${uiState.activeChannel?.title ?: "Our YouTube Channel"} x [Brand Name]
                
                Hi [Name],
                
                I run ${uiState.activeChannel?.title ?: "a YouTube channel"} (${uiState.activeChannel?.handle ?: "@creator"}), where our videos average ${YouTubeApiClient.formatCompact(uiState.calcAvgViewsPerVideo)} views per upload from viewers passionate about ${uiState.optimizeNicheInput}.
                
                We're planning an upcoming deep-dive video where [Brand Name] would be a natural fit for a 60-second hands-on integration. Our standard integration rate is ${String.format(Locale.US, "$%,.0f", (sponsorLowUsd + sponsorHighUsd) / 2)} including a pinned comment and top-of-description tracking link.
                
                Would you be open to a quick brief this week?
            """.trimIndent()

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                border = BorderStroke(1.dp, ZedCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            ZedEyebrow(text = "READY TO SEND", color = ZedCyanPrimary)
                            Text(
                                text = "Sponsor Cold-Pitch Template",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = ZedTextPrimary
                            )
                        }
                        IconButton(
                            onClick = {
                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cb?.setPrimaryClip(ClipData.newPlainText("Sponsor Pitch", pitchTemplate))
                                ZedToast.makeText(context, "Sponsor pitch copied!", ZedToast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy Pitch", tint = ZedCyanPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = pitchTemplate,
                        style = MaterialTheme.typography.bodySmall,
                        color = ZedTextSecondary
                    )
                }
            }
        }
    }
}

// =========================================================================
// DETAIL SCREEN: PRE-PUBLISH & YPP LAUNCH CHECKLIST
// =========================================================================

@Composable
fun LaunchChecklistScreen(
    items: List<ChecklistItemEntity>,
    viewModel: ZedCraftViewModel
) {
    val completed = items.count { it.isCompleted }
    val total = items.size.coerceAtLeast(1)
    val completionPct = ((completed * 100f) / total).toInt()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(start = ZedLayout.ScreenHorizontal, end = ZedLayout.ScreenHorizontal, top = 16.dp, bottom = 44.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            val cardShape = RoundedCornerShape(20.dp)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .zedBorderBeam(shape = cardShape, width = 1.3.dp, durationMs = 5200),
                shape = cardShape,
                colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                border = BorderStroke(1.dp, ZedGlassBorderStrong.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier
                        .zedSpotlight(ZedEmeraldSuccess, radiusFraction = 0.85f, alpha = if (ZedTheme.colors.isDark) 0.12f else 0.07f)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            ZedEyebrow(text = "PRE-PUBLISH & YPP READINESS", color = ZedEmeraldSuccess)
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ZedAnimatedCounter(
                                    value = completionPct,
                                    suffix = "%",
                                    color = ZedEmeraldSuccess,
                                    style = ZedNumericStyle.copy(fontSize = MaterialTheme.typography.headlineSmall.fontSize)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "($completed / ${items.size} complete)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ZedTextSecondary
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { viewModel.resetChecklistProgress() },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ZedCardBorder)
                        ) {
                            Text("Reset All", style = MaterialTheme.typography.labelSmall, color = ZedTextSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ZedSegmentedMeter(
                        fraction = completed.toFloat() / total.toFloat(),
                        modifier = Modifier.fillMaxWidth(),
                        segments = 20,
                        activeColor = ZedEmeraldSuccess,
                        height = 10.dp
                    )
                }
            }
        }

        items(items, key = { it.itemKey }) { item ->
            Card(
                onClick = { viewModel.toggleChecklistItem(item) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                border = BorderStroke(
                    1.dp,
                    if (item.isCompleted) ZedEmeraldSuccess.copy(alpha = 0.45f) else ZedCardBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Checkbox(
                        checked = item.isCompleted,
                        onCheckedChange = { viewModel.toggleChecklistItem(item) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = ZedEmeraldSuccess,
                            checkmarkColor = ZedOnAccent
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        ZedEyebrow(text = item.phase, color = ZedCyanPrimary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ZedTextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = ZedTextSecondary
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// DETAIL SCREEN: SAVED IDEAS VAULT
// =========================================================================

@Composable
fun SavedVaultScreen(
    savedIdeas: List<SavedIdeaEntity>,
    viewModel: ZedCraftViewModel
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(start = ZedLayout.ScreenHorizontal, end = ZedLayout.ScreenHorizontal, top = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (savedIdeas.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                    border = BorderStroke(1.dp, ZedCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Your Vault is Empty",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Bookmark optimized titles, descriptions, scripts, keywords, or ZD coaching notes to access them offline anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ZedTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(savedIdeas, key = { it.id }) { idea ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                    border = BorderStroke(1.dp, ZedCardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = idea.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ZedCyanPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, idea.title)
                                            putExtra(Intent.EXTRA_TEXT, "${idea.title}\n\n${idea.content}")
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Export Idea"))
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = ZedTextSecondary, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { viewModel.deleteSavedIdea(idea.id) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = ZedCoralError, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Text(
                            text = idea.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = idea.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = ZedTextSecondary
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// DETAIL SCREEN: PRIVACY POLICY & YOUTUBE TERMS
// =========================================================================

@Composable
fun PrivacyAndTermsScreen() {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(start = ZedLayout.ScreenHorizontal, end = ZedLayout.ScreenHorizontal, top = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ZedGlassSurface),
                border = BorderStroke(1.dp, ZedEmeraldSuccess.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "YouTube Terms & Data Protection",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ZedEmeraldSuccess
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = """
                            1. By using ZEDCraft, you agree to be bound by the YouTube Terms of Service (https://www.youtube.com/t/terms) and Google Privacy Policy (https://policies.google.com/privacy).
                            
                            2. User-Confirmed Changes Only: ZEDCraft never modifies your videos automatically. Live updates to your YouTube video title, description, tags, or thumbnail happen strictly when you tap "Apply to YouTube" and confirm the update dialog.
                            
                            3. Automatic Local Undo Backup: Before applying any title, description, or tag update, ZEDCraft saves your previous video snippet locally on your device so you can restore the previous version with a single tap.
                            
                            4. Account Revocation: You can disconnect your channel inside Profile at any time, or revoke ZEDCraft's access via Google Security Settings (https://security.google.com/settings/security/permissions).
                        """.trimIndent(),
                        style = MaterialTheme.typography.bodySmall,
                        color = ZedTextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/t/terms"))
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ZedCyanPrimary.copy(alpha = 0.5f))
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = ZedCyanPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("YouTube ToS", color = ZedCyanPrimary)
                        }
                        OutlinedButton(
                            onClick = {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://policies.google.com/privacy"))
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ZedCyanPrimary.copy(alpha = 0.5f))
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = ZedCyanPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Google Privacy", color = ZedCyanPrimary)
                        }
                    }
                }
            }
        }
    }
}

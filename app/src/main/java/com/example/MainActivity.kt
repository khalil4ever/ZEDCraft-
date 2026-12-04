package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.core.content.ContextCompat
import com.example.ui.components.AiInteractiveTutorialModal
import com.example.ui.components.CuteAiMascotMotionOrb
import com.example.ui.components.MilestoneCelebrationBanner
import com.example.ui.components.UiMomentsDownloadRing
import com.example.ui.components.UiMomentsSwipeToConfirm
import com.example.ui.components.WHATSAPP_LETS_YOUTUBE_URL
import com.example.ui.components.WhatsAppCommunityMotionBar
import com.example.ui.components.ZedToast
import com.example.ui.screens.WatchAndClipScreen
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.rounded.Close
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import com.example.ui.components.ZedButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.example.ui.components.ZedIconButton as IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import com.example.ui.components.ZedOutlinedButton as OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.example.ui.components.ZedTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import com.example.ui.screens.ChannelHealthAuditScreen
import com.example.ui.screens.CreditsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LaunchChecklistScreen
import com.example.ui.screens.OnboardingAndConnectScreen
import com.example.ui.screens.OptimizeScreen
import com.example.ui.screens.PrivacyAndTermsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ResearchScreen
import com.example.ui.screens.RevenueAndSponsorCalculatorScreen
import com.example.ui.screens.SavedVaultScreen
import com.example.ui.screens.VideoDeepAnalyzerScreen
import com.example.ui.screens.ZdAssistantScreen
import com.example.ui.screens.ZedCraftSplashLoadingScreen
import com.example.ui.theme.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.slideInVertically
import com.example.ui.components.zedSpecularEdge
import com.example.ui.components.zedBorderBeam
import com.example.ui.components.zedGlassSurface
import com.example.ui.components.ZedEaseOut
import com.example.ui.components.ZedCyberThemeBackdrop
import com.example.ui.components.ZedToastHost
import com.example.ui.theme.ZEDCraftTheme
import com.example.ui.theme.ZedAmberWarning
import com.example.ui.theme.ZedBrandKellyGreen
import com.example.ui.theme.ZedCardBorder
import com.example.ui.theme.ZedCoralError
import com.example.ui.theme.ZedCyanPrimary
import com.example.ui.theme.ZedDarkBackground
import com.example.ui.theme.ZedDarkSurfaceElevated
import com.example.ui.theme.ZedEmeraldSuccess
import com.example.ui.theme.ZedGlassSurface
import com.example.ui.theme.ZedPurpleAccent
import com.example.ui.theme.ZedTextMuted
import com.example.ui.theme.ZedTextPrimary
import com.example.ui.theme.ZedTextSecondary
import com.example.ui.theme.ZedTheme
import com.example.ui.viewmodel.DetailDestination
import com.example.ui.viewmodel.PrimaryTab
import com.example.ui.viewmodel.ZedCraftUiState
import com.example.ui.viewmodel.ZedCraftViewModel
import com.example.util.configureAppCheck
import java.io.File
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase App Check (Debug provider on debug builds + Logcat debug token; Play Integrity on release)
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#06080A")),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#06080A"))
        )
        setContent {
            val zedViewModel: ZedCraftViewModel = viewModel()
            val uiState by zedViewModel.uiState.collectAsState()

            ZEDCraftTheme(darkTheme = uiState.isDarkTheme) {
                AnimatedContent(
                    targetState = uiState.isAppReadyForContent,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.96f, animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing))) togetherWith
                            fadeOut(animationSpec = tween(durationMillis = 360))
                    },
                    label = "splash_to_app_transition"
                ) { isReady ->
                    if (!isReady) {
                        ZedCraftSplashLoadingScreen(splashStage = uiState.splashStage)
                    } else {
                        ZedCraftAppShell(
                            uiState = uiState,
                            viewModel = zedViewModel
                        )
                    }
                }
            }
        }
    }
}

/**
 * Guarantees top status bar / display cutout clearance with a minimum 28.dp fallback
 * so the top header never overlaps the system status bar icons (time, signal, battery).
 */
@Composable
private fun rememberSafeTopInset(): Dp {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val cutoutTop = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
    return maxOf(statusTop, cutoutTop, 28.dp)
}

/**
 * Guarantees bottom navigation gesture bar clearance.
 */
@Composable
private fun rememberSafeBottomInset(): Dp {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return maxOf(navBottom, 8.dp)
}

@Composable
fun ZedCraftAppShell(
    uiState: ZedCraftUiState,
    viewModel: ZedCraftViewModel
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val savedIdeas by viewModel.savedIdeas.collectAsState()
    val zdMessages by viewModel.zdChatHistory.collectAsState()
    val checklistItems by viewModel.checklistItems.collectAsState()

    val configuration = LocalConfiguration.current
    val isExpandedScreen = configuration.screenWidthDp >= 720
    val safeTopInset = rememberSafeTopInset()
    val safeBottomInset = rememberSafeBottomInset()
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    // Request Android 13+ notification permission so 500-view milestone alerts deliver natively
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Permission handled gracefully */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                runCatching {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    // Helper to trigger APK installation or request unknown app sources permission
    val triggerInstallApk: (File) -> Unit = { apkFile ->
        if (viewModel.gitHubUpdateClient.canRequestPackageInstalls(context)) {
            runCatching {
                val installIntent = viewModel.gitHubUpdateClient.buildInstallApkIntent(context, apkFile)
                context.startActivity(installIntent)
                viewModel.clearDownloadedApkState()
            }.onFailure { err ->
                ZedToast.makeText(
                    context,
                    "Could not open Android package installer: ${err.localizedMessage ?: "Unknown error"}",
                    ZedToast.LENGTH_LONG
                ).show()
            }
        } else {
            viewModel.setShowUnknownSourcesDialog(show = true, pendingInstall = true)
        }
    }

    // Automatically launch installer as soon as in-app APK download completes
    LaunchedEffect(uiState.downloadedApkFile) {
        val file = uiState.downloadedApkFile
        if (file != null && file.exists() && !uiState.showUnknownSourcesDialog) {
            triggerInstallApk(file)
        }
    }

    // When the app returns to the foreground:
    // 1. Silently check for a newer version in the background if online
    // 2. If returning from "Install unknown apps" settings, automatically continue installation
    DisposableEffect(lifecycleOwner, uiState.pendingInstallAfterPermission, uiState.downloadedApkFile) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppForegrounded(isInitialOpen = false)
                val apkFile = uiState.downloadedApkFile
                if (uiState.pendingInstallAfterPermission &&
                    apkFile != null &&
                    apkFile.exists() &&
                    viewModel.gitHubUpdateClient.canRequestPackageInstalls(context)
                ) {
                    viewModel.setShowUnknownSourcesDialog(show = false, pendingInstall = false)
                    triggerInstallApk(apkFile)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Unified Glowing Auto-Update Pop-Up Modal (Prompt -> In-Card Download -> Install / Permission)
    val releaseInfo = uiState.githubReleaseInfo
    val showModal = (uiState.showAutoUpdateDialog && releaseInfo != null && releaseInfo.isUpdateAvailable) ||
        uiState.isDownloadingUpdate ||
        !uiState.updateDownloadError.isNullOrBlank() ||
        uiState.showUnknownSourcesDialog

    if (showModal) {
        ZedCraftGlowingUpdateModal(
            uiState = uiState,
            viewModel = viewModel,
            onOpenUnknownSourcesSettings = {
                val settingsIntent = viewModel.gitHubUpdateClient.buildManageUnknownSourcesIntent(context)
                context.startActivity(settingsIntent)
            }
        )
    }

    BackHandler(
        enabled = uiState.showOnboardingSheet ||
            uiState.activeDetailScreen != null ||
            uiState.selectedTab != PrimaryTab.Home
    ) {
        if (uiState.showOnboardingSheet) {
            viewModel.setShowOnboardingSheet(false)
        } else {
            viewModel.navigateBackFromDetail()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Non-intrusive living Cyber Theme Backdrop (Reference Image 4 + Nexora crimson aura)
        ZedCyberThemeBackdrop(
            enabled = uiState.isBackdropEnabled,
            intensity = uiState.backdropIntensity
        )
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent
        ) {
            if (uiState.showOnboardingSheet) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Transparent)
                        .imePadding()
                        .padding(bottom = if (imeVisible) 0.dp else safeBottomInset)
                ) {
                FixedAppHeader(
                    title = "Connect YouTube Channel",
                    subtitle = "Sign in with Google or inspect a public channel",
                    activeChannelTitle = uiState.activeChannel?.title,
                    activeChannelThumb = uiState.activeChannel?.thumbnailUrl,
                    showBackButton = true,
                    safeTopInset = safeTopInset,
                    onBackClick = { viewModel.setShowOnboardingSheet(false) },
                    onSwitchChannelClick = { },
                    onOpenCreditsClick = {
                        viewModel.setShowOnboardingSheet(false)
                        viewModel.openDetailScreen(DetailDestination.Credits)
                    }
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    OnboardingAndConnectScreen(
                        isLoading = uiState.isLoadingChannel,
                        errorMessage = uiState.channelError,
                        onConnectOAuth = { token -> viewModel.connectWithOAuthToken(token) },
                        onOAuthError = { msg -> viewModel.setOAuthError(msg) },
                        onConnectPublicChannel = { q -> viewModel.connectChannelByInput(q) },
                        onDismissOnboarding = { viewModel.setShowOnboardingSheet(false) }
                    )
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxSize()) {
                if (isExpandedScreen) {
                    ZedCraftNavigationRail(
                        selectedTab = uiState.selectedTab,
                        safeTopInset = safeTopInset,
                        safeBottomInset = safeBottomInset,
                        onSelectTab = { viewModel.selectTab(it) }
                    )
                }

                // Fixed Full-Screen App Shell Column:
                // 1) Fixed Top Header below the status bar
                // 2) Scrollable Content Area in the middle
                // 3) Fixed Bottom Tab Bar above the navigation bar
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .imePadding()
                ) {
                    val headerTitle = uiState.activeDetailScreen?.title ?: when (uiState.selectedTab) {
                        PrimaryTab.Home -> "ZEDCraft"
                        PrimaryTab.Optimize -> "Optimize"
                        PrimaryTab.Research -> "Research"
                        PrimaryTab.Zd -> "ZD Coach"
                        PrimaryTab.Profile -> "Profile"
                    }

                    val headerSubtitle = when {
                        uiState.activeDetailScreen != null -> ""
                        else -> ""
                    }

                    FixedAppHeader(
                        title = headerTitle,
                        subtitle = headerSubtitle,
                        activeChannelTitle = uiState.activeChannel?.title,
                        activeChannelThumb = uiState.activeChannel?.thumbnailUrl,
                        showBackButton = uiState.activeDetailScreen != null,
                        safeTopInset = safeTopInset,
                        onBackClick = { viewModel.navigateBackFromDetail() },
                        onSwitchChannelClick = { viewModel.setShowOnboardingSheet(true) },
                        onOpenCreditsClick = { viewModel.openDetailScreen(DetailDestination.Credits) }
                    )

                    // Center Screen Content Area
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        AnimatedContent(
                            targetState = Pair(uiState.selectedTab, uiState.activeDetailScreen),
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(240, easing = ZedEaseOut)) +
                                    slideInVertically(animationSpec = tween(320, easing = ZedEaseOut)) { full -> full / 48 }) togetherWith
                                    fadeOut(animationSpec = tween(120))
                            },
                            label = "zedcraft_screen_transition"
                        ) { (tab, detail) ->
                            if (detail != null) {
                                when (detail) {
                                    DetailDestination.VideoAnalyzer -> VideoDeepAnalyzerScreen(
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                    DetailDestination.WatchAndClip -> WatchAndClipScreen(
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                    DetailDestination.ChannelHealthAudit -> ChannelHealthAuditScreen(
                                        uiState = uiState
                                    )
                                    DetailDestination.RevenueAndSponsorCalculator -> RevenueAndSponsorCalculatorScreen(
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                    DetailDestination.LaunchChecklist -> LaunchChecklistScreen(
                                        items = checklistItems,
                                        viewModel = viewModel
                                    )
                                    DetailDestination.SavedVault -> SavedVaultScreen(
                                        savedIdeas = savedIdeas,
                                        viewModel = viewModel
                                    )
                                    DetailDestination.Credits -> CreditsScreen(
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                    DetailDestination.PrivacyAndTerms -> PrivacyAndTermsScreen()
                                }
                            } else {
                                when (tab) {
                                    PrimaryTab.Home -> HomeScreen(
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                    PrimaryTab.Optimize -> OptimizeScreen(
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                    PrimaryTab.Research -> ResearchScreen(
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                    PrimaryTab.Zd -> ZdAssistantScreen(
                                        uiState = uiState,
                                        chatMessages = zdMessages,
                                        viewModel = viewModel
                                    )
                                    PrimaryTab.Profile -> ProfileScreen(
                                        uiState = uiState,
                                        savedIdeasCount = savedIdeas.size,
                                        checklistCompletedCount = checklistItems.count { item -> item.isCompleted },
                                        checklistTotalCount = checklistItems.size,
                                        viewModel = viewModel
                                    )
                                }
                            }
                        }
                    }

                    // Fixed Bottom Navigation Bar on Compact/Medium Screens (hidden when IME keyboard is visible)
                    if (!isExpandedScreen && !imeVisible) {
                        ZedCraftBottomNavigationBar(
                            selectedTab = uiState.selectedTab,
                            safeBottomInset = safeBottomInset,
                            onSelectTab = { viewModel.selectTab(it) }
                        )
                    }
                }
            }
        }
    }

    // Top-aligned animated WhatsApp Community Pop-Up Motion Bar ("Let's YouTube" on every fresh open)
    WhatsAppCommunityMotionBar(
        visible = uiState.showWhatsAppCommunityPrompt,
        onJoinNow = {
            viewModel.dismissWhatsAppCommunityPrompt()
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(WHATSAPP_LETS_YOUTUBE_URL)))
            }.onFailure {
                ZedToast.makeText(context, "Could not open WhatsApp invite link", ZedToast.LENGTH_SHORT).show()
            }
        },
        onJoinLater = { viewModel.dismissWhatsAppCommunityPrompt() },
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = safeTopInset + 10.dp)
    )

    // Top-aligned 500-view Milestone Celebration Banner (when no WhatsApp bar is open)
    MilestoneCelebrationBanner(
        alert = if (uiState.showWhatsAppCommunityPrompt) null else uiState.latestMilestoneAlert,
        onDismiss = { viewModel.dismissMilestoneBanner() },
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = safeTopInset + 10.dp)
    )

    // One-time Interactive AI Tutorial Modal (runs ONCE on first launch right AFTER WhatsApp pop-up)
    if (uiState.showAiTutorialPopup) {
        AiInteractiveTutorialModal(
            onFinishOrSkip = { viewModel.completeAiTutorial(openAiChat = false) },
            onTryAiChatNow = { viewModel.completeAiTutorial(openAiChat = true) }
        )
    }

    // Sonner-style floating toast stack (sits above the floating dock)
    ZedToastHost(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = safeBottomInset + if (isExpandedScreen || imeVisible) 20.dp else 92.dp)
    )
    }
}

@Composable
private fun FixedAppHeader(
    title: String,
    subtitle: String,
    activeChannelTitle: String?,
    activeChannelThumb: String?,
    showBackButton: Boolean,
    safeTopInset: Dp,
    onBackClick: () -> Unit,
    onSwitchChannelClick: () -> Unit,
    onOpenCreditsClick: () -> Unit
) {
    val colors = ZedTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = safeTopInset + 6.dp, bottom = 8.dp, start = 20.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(36.dp)
                        .zedGlassSurface(
                            shape = CircleShape,
                            fill = colors.card,
                            isDark = colors.isDark,
                            sheenStrength = 0.85f
                        )
                        .clip(CircleShape)
                        .testTag("header_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            } else if (title == "ZEDCraft") {
                Image(
                    painter = painterResource(id = R.drawable.ic_zedcraft_logo),
                    contentDescription = "ZEDCraft Logo",
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Frosted glass channel avatar / connect pill
            Box(
                modifier = Modifier
                    .zedGlassSurface(
                        shape = CircleShape,
                        fill = colors.card,
                        isDark = colors.isDark,
                        rimTint = if (activeChannelTitle != null) null else colors.accentPrimary,
                        sheenStrength = 0.9f
                    )
                    .clip(CircleShape)
                    .clickable { onSwitchChannelClick() }
                    .testTag("header_channel_switch_pill")
            ) {
                if (!activeChannelThumb.isNullOrBlank()) {
                    AsyncImage(
                        model = activeChannelThumb,
                        contentDescription = activeChannelTitle ?: "Switch Channel",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (activeChannelTitle != null) colors.success else colors.accentPrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = activeChannelTitle?.take(10) ?: "Connect",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            IconButton(
                onClick = onOpenCreditsClick,
                modifier = Modifier
                    .size(34.dp)
                    .zedGlassSurface(
                        shape = CircleShape,
                        fill = colors.card,
                        isDark = colors.isDark,
                        sheenStrength = 0.7f
                    )
                    .clip(CircleShape)
                    .testTag("header_credits_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "About",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun ZedCraftBottomNavigationBar(
    selectedTab: PrimaryTab,
    safeBottomInset: Dp,
    onSelectTab: (PrimaryTab) -> Unit
) {
    val colors = ZedTheme.colors
    // Split Spatial Navigation: 4 primary destinations in a polished frosted glass capsule + detached floating AI orb
    val navTabs = listOf(PrimaryTab.Home, PrimaryTab.Optimize, PrimaryTab.Research, PrimaryTab.Profile)
    val selectedNavIndex = navTabs.indexOf(selectedTab)
    val isZdSelected = selectedTab == PrimaryTab.Zd
    val pillShape = RoundedCornerShape(30.dp)
    val indicatorShape = RoundedCornerShape(24.dp)
    val indicatorFill = if (colors.isDark) Color.White.copy(alpha = 0.11f) else Color.Black.copy(alpha = 0.065f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = safeBottomInset + 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Polished frosted glass 4-destination capsule dock
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(58.dp)
                .shadow(
                    elevation = if (colors.isDark) 20.dp else 10.dp,
                    shape = pillShape,
                    ambientColor = Color.Black.copy(alpha = 0.36f),
                    spotColor = Color.Black.copy(alpha = 0.42f)
                )
                .zedGlassSurface(
                    shape = pillShape,
                    fill = colors.dock,
                    isDark = colors.isDark,
                    sheenStrength = 1.2f
                )
                .clip(pillShape)
                .padding(5.dp)
        ) {
            val itemWidth = maxWidth / navTabs.size
            if (selectedNavIndex >= 0) {
                val indicatorOffset by animateDpAsState(
                    targetValue = itemWidth * selectedNavIndex,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                    label = "dock_indicator_offset"
                )
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(itemWidth)
                        .fillMaxHeight()
                        .zedGlassSurface(
                            shape = indicatorShape,
                            fill = indicatorFill,
                            isDark = colors.isDark,
                            sheenStrength = 0.9f
                        )
                        .clip(indicatorShape)
                )
            }

            Row(modifier = Modifier.fillMaxSize()) {
                navTabs.forEach { tab ->
                    val isSelected = selectedTab == tab
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) colors.textPrimary else colors.textMuted,
                        animationSpec = tween(200, easing = ZedEaseOut),
                        label = "dock_tint_${tab.name}"
                    )
                    val dotSize by animateDpAsState(
                        targetValue = if (isSelected) 4.dp else 0.dp,
                        animationSpec = spring(dampingRatio = 0.7f, stiffness = 480f),
                        label = "dock_dot_${tab.name}"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(indicatorShape)
                            .selectable(
                                selected = isSelected,
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) }
                            )
                            .testTag("bottom_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.toIcon(),
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .size(dotSize)
                                .clip(CircleShape)
                                .background(colors.accentPrimary)
                        )
                    }
                }
            }
        }

        // Right: Cute Floating AI Mascot Orb (tapping opens AI Chat directly)
        CuteAiMascotMotionOrb(
            size = 54.dp,
            selected = isZdSelected,
            onClick = { onSelectTab(PrimaryTab.Zd) },
            modifier = Modifier.testTag("bottom_tab_zd")
        )
    }
}

@Composable
private fun ZedCraftNavigationRail(
    selectedTab: PrimaryTab,
    safeTopInset: Dp,
    safeBottomInset: Dp,
    onSelectTab: (PrimaryTab) -> Unit
) {
    val colors = ZedTheme.colors
    Row(modifier = Modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = colors.surface,
            contentColor = colors.textPrimary,
            windowInsets = WindowInsets(0, 0, 0, 0),
            modifier = Modifier
                .fillMaxHeight()
                .background(colors.surface)
                .padding(top = safeTopInset, bottom = safeBottomInset)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                NavigationRailItem(
                    selected = isSelected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        Icon(
                            imageVector = tab.toIcon(),
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = colors.accentPrimary,
                        selectedTextColor = colors.textPrimary,
                        indicatorColor = colors.accentPrimary.copy(alpha = 0.14f),
                        unselectedIconColor = colors.textMuted,
                        unselectedTextColor = colors.textMuted
                    ),
                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(colors.border)
        )
    }
}

private fun PrimaryTab.toIcon(): ImageVector = when (this) {
    PrimaryTab.Home -> Icons.Rounded.Home
    PrimaryTab.Optimize -> Icons.Rounded.AutoFixHigh
    PrimaryTab.Research -> Icons.Rounded.Explore
    PrimaryTab.Zd -> Icons.Rounded.AutoAwesome
    PrimaryTab.Profile -> Icons.Rounded.Person
}

@Composable
private fun ZedCraftGlowingUpdateModal(
    uiState: ZedCraftUiState,
    viewModel: ZedCraftViewModel,
    onOpenUnknownSourcesSettings: () -> Unit
) {
    val colors = ZedTheme.colors
    val scope = rememberCoroutineScope()
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    val animateDismiss: (() -> Unit) -> Unit = { onFinished ->
        scope.launch {
            isVisible = false
            delay(180L)
            onFinished()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "update_modal_glow")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "border_glow_alpha"
    )

    val releaseInfo = uiState.githubReleaseInfo
    val versionStr = releaseInfo?.cleanVersionNumber ?: BuildConfig.VERSION_NAME

    // Compact "What's new" preview (up to 3 crisp bullets)
    val whatsNewLines = remember(releaseInfo?.releaseNotes) {
        releaseInfo?.releaseNotes
            ?.lines()
            ?.map { line ->
                line.trim()
                    .removePrefix("###")
                    .removePrefix("##")
                    .removePrefix("#")
                    .removePrefix("- ")
                    .removePrefix("* ")
                    .replace("**", "")
                    .trim()
            }
            ?.filter { it.isNotBlank() && !it.startsWith("ZEDCraft v", ignoreCase = true) }
            ?.take(3)
            .orEmpty()
    }

    val modalMode = when {
        uiState.showUnknownSourcesDialog -> "PERMISSION"
        !uiState.updateDownloadError.isNullOrBlank() -> "ERROR"
        uiState.isDownloadingUpdate -> "DOWNLOADING"
        else -> "PROMPT"
    }

    Dialog(
        onDismissRequest = {
            if (!uiState.isDownloadingUpdate) {
                animateDismiss {
                    if (uiState.showUnknownSourcesDialog) {
                        viewModel.setShowUnknownSourcesDialog(show = false, pendingInstall = false)
                    } else if (!uiState.updateDownloadError.isNullOrBlank()) {
                        viewModel.dismissUpdateDownloadError()
                    } else {
                        viewModel.dismissAutoUpdateDialog()
                    }
                }
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !uiState.isDownloadingUpdate,
            dismissOnClickOutside = !uiState.isDownloadingUpdate,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(tween(200)) + scaleIn(
                    initialScale = 0.90f,
                    animationSpec = spring(dampingRatio = 0.74f, stiffness = 420f)
                ),
                exit = fadeOut(tween(170)) + scaleOut(
                    targetScale = 0.92f,
                    animationSpec = tween(170)
                ) + slideOutVertically(targetOffsetY = { it / 8 }, animationSpec = tween(170))
            ) {
                val cardShape = RoundedCornerShape(24.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 304.dp)
                        .shadow(
                            elevation = 24.dp,
                            shape = cardShape,
                            ambientColor = ZedCyanPrimary.copy(alpha = pulseAlpha * 0.45f),
                            spotColor = ZedCyanPrimary.copy(alpha = pulseAlpha * 0.55f)
                        )
                        .clip(cardShape)
                        .zedGlassSurface(
                            shape = cardShape,
                            fill = if (colors.isDark) Color(0xF2120E18) else Color(0xFAFFFFFF),
                            isDark = colors.isDark,
                            sheenStrength = 1.15f
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    ZedCyanPrimary.copy(alpha = pulseAlpha * 0.55f),
                                    colors.border.copy(alpha = 0.7f),
                                    ZedEmeraldSuccess.copy(alpha = pulseAlpha * 0.40f)
                                )
                            ),
                            shape = cardShape
                        )
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    AnimatedContent(
                        targetState = modalMode,
                        transitionSpec = {
                            (fadeIn(tween(200)) + scaleIn(initialScale = 0.96f, animationSpec = tween(200))) togetherWith
                                fadeOut(tween(150))
                        },
                        label = "update_modal_state_transition"
                    ) { mode ->
                        when (mode) {
                            "PROMPT" -> {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    // Compact header row: Mini Download Ring + Title + Version pill + Close button
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        UiMomentsDownloadRing(
                                            progress = 0f,
                                            isDownloading = false,
                                            size = 38.dp,
                                            strokeWidth = 3.dp,
                                            accentColor = ZedCyanPrimary
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Update Available",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = ZedTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Surface(
                                                color = ZedCyanPrimary.copy(alpha = 0.14f),
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(0.75.dp, ZedCyanPrimary.copy(alpha = 0.35f))
                                            ) {
                                                Text(
                                                    text = "v${BuildConfig.VERSION_NAME} → v$versionStr",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ZedCyanPrimary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (colors.isDark) Color.White.copy(alpha = 0.08f)
                                                    else Color.Black.copy(alpha = 0.06f)
                                                )
                                                .clickable {
                                                    animateDismiss { viewModel.dismissAutoUpdateDialog() }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Dismiss",
                                                tint = ZedTextSecondary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }

                                    if (whatsNewLines.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Surface(
                                            color = if (colors.isDark) Color(0x9908060C) else Color(0xFFF4EEF2),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(0.75.dp, colors.border.copy(alpha = 0.65f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(max = 72.dp)
                                                    .verticalScroll(rememberScrollState())
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                whatsNewLines.forEach { bullet ->
                                                    Row(verticalAlignment = Alignment.Top) {
                                                        Text(
                                                            text = "• ",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = ZedCyanPrimary,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = bullet,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = ZedTextSecondary,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Signature UI Moments interaction: Swipe to Confirm (with tap fallback)
                                    UiMomentsSwipeToConfirm(
                                        label = "Slide to update",
                                        confirmedLabel = "Updating...",
                                        onConfirmed = { viewModel.startInAppUpdateDownload() },
                                        modifier = Modifier.testTag("dialog_update_now_button")
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    TextButton(
                                        onClick = {
                                            animateDismiss {
                                                viewModel.dismissAutoUpdateDialog()
                                            }
                                        },
                                        modifier = Modifier
                                            .height(34.dp)
                                            .testTag("dialog_update_later_button"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "Not now",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = ZedTextMuted
                                        )
                                    }
                                }
                            }

                            "DOWNLOADING" -> {
                                val rawPct = uiState.downloadProgressPercent.coerceIn(0, 100)
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    // Signature UI Moments interaction: Download Ring
                                    UiMomentsDownloadRing(
                                        progress = rawPct / 100f,
                                        isDownloading = true,
                                        isCompleted = rawPct >= 100,
                                        size = 64.dp,
                                        strokeWidth = 4.5.dp,
                                        accentColor = ZedCyanPrimary
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = if (rawPct >= 100) "Opening Installer..." else "Downloading v$versionStr",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ZedTextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (uiState.totalMb > 0f) {
                                            String.format(Locale.US, "%.1f / %.1f MB", uiState.downloadedMb, uiState.totalMb)
                                        } else {
                                            String.format(Locale.US, "%.1f MB downloaded", uiState.downloadedMb)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ZedTextSecondary
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedButton(
                                        onClick = {
                                            animateDismiss {
                                                viewModel.cancelInAppUpdateDownload()
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(38.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, ZedCardBorder)
                                    ) {
                                        Text(
                                            text = "Cancel",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ZedTextSecondary
                                        )
                                    }
                                }
                            }

                            "ERROR" -> {
                                val errMsg = uiState.updateDownloadError.orEmpty()
                                val isConnectionLost = errMsg.contains("Connection lost", ignoreCase = true)

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(ZedCoralError.copy(alpha = 0.16f))
                                                .border(1.dp, ZedCoralError.copy(alpha = 0.55f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = "Update Error",
                                                tint = ZedCoralError,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isConnectionLost) "Connection Lost" else "Update Paused",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ZedTextPrimary
                                            )
                                            Text(
                                                text = errMsg,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ZedTextSecondary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                animateDismiss {
                                                    viewModel.cancelInAppUpdateDownload()
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, ZedCardBorder)
                                        ) {
                                            Text("Later", style = MaterialTheme.typography.labelMedium, color = ZedTextSecondary)
                                        }
                                        Button(
                                            onClick = { viewModel.startInAppUpdateDownload() },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ZedCyanPrimary,
                                                contentColor = ZedOnAccent
                                            )
                                        ) {
                                            Text("Retry", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            "PERMISSION" -> {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(ZedAmberWarning.copy(alpha = 0.16f))
                                                .border(1.dp, ZedAmberWarning.copy(alpha = 0.55f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Security,
                                                contentDescription = "Permission Required",
                                                tint = ZedAmberWarning,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Allow Install",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ZedTextPrimary
                                            )
                                            Text(
                                                text = "Enable 'Allow from this source' to finish installing.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ZedTextSecondary
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                animateDismiss {
                                                    viewModel.setShowUnknownSourcesDialog(show = false, pendingInstall = false)
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, ZedCardBorder)
                                        ) {
                                            Text("Later", style = MaterialTheme.typography.labelMedium, color = ZedTextSecondary)
                                        }
                                        Button(
                                            onClick = onOpenUnknownSourcesSettings,
                                            modifier = Modifier
                                                .weight(1.3f)
                                                .height(40.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ZedCyanPrimary,
                                                contentColor = ZedOnAccent
                                            )
                                        ) {
                                            Text("Settings", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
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
}


package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ZedCleanCard
import com.example.ui.components.ZedLayout
import com.example.ui.components.ZedPrimaryPill
import com.example.ui.theme.*
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlin.coroutines.resume
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Google Identity Services (`AuthorizationClient`) helper for YouTube OAuth 2.0 scopes:
 * - `https://www.googleapis.com/auth/youtube.force-ssl` (Read & write videos, titles, descriptions, tags, thumbnails)
 * - `https://www.googleapis.com/auth/yt-analytics.readonly` (YouTube Analytics reports)
 *
 * Also persists the token and connected channel metadata so ZEDCraft automatically reconnects
 * and silently refreshes expired OAuth access tokens without asking the user to sign in repeatedly.
 */
object YouTubeOAuthHelper {
    const val SCOPE_YOUTUBE_FORCE_SSL = "https://www.googleapis.com/auth/youtube.force-ssl"
    const val SCOPE_YT_ANALYTICS_READONLY = "https://www.googleapis.com/auth/yt-analytics.readonly"

    private const val PREFS_NAME = "zedcraft_youtube_oauth_store"
    private const val KEY_ACCESS_TOKEN = "oauth_access_token"
    private const val KEY_SAVED_AT_MS = "oauth_saved_at_ms"
    private const val KEY_CONNECTED_CHANNEL_ID = "connected_channel_id"
    private const val TAG = "YouTubeOAuthHelper"

    fun buildAuthorizationRequest(): AuthorizationRequest {
        return AuthorizationRequest.builder()
            .setRequestedScopes(
                listOf(
                    Scope(SCOPE_YOUTUBE_FORCE_SSL),
                    Scope(SCOPE_YT_ANALYTICS_READONLY)
                )
            )
            .build()
    }

    fun saveAccessToken(context: Context, token: String, channelId: String? = null) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString(KEY_ACCESS_TOKEN, token)
            putLong(KEY_SAVED_AT_MS, System.currentTimeMillis())
            if (!channelId.isNullOrBlank()) {
                putString(KEY_CONNECTED_CHANNEL_ID, channelId)
            }
            apply()
        }
    }

    fun getSavedAccessToken(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ACCESS_TOKEN, null)?.takeIf { it.isNotBlank() }
    }

    fun getSavedChannelId(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_CONNECTED_CHANNEL_ID, null)?.takeIf { it.isNotBlank() }
    }

    fun clearSavedAuth(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }

    /**
     * Silently refreshes the Google OAuth 2.0 access token when the user has already granted consent.
     * Returns the fresh token if available without launching any interactive UI.
     */
    suspend fun refreshAccessTokenSilently(context: Context): String? = suspendCancellableCoroutine { cont ->
        try {
            val client = Identity.getAuthorizationClient(context)
            client.authorize(buildAuthorizationRequest())
                .addOnSuccessListener { result ->
                    if (!result.hasResolution() && !result.accessToken.isNullOrBlank()) {
                        val token = result.accessToken!!
                        saveAccessToken(context, token)
                        if (cont.isActive) cont.resume(token)
                    } else {
                        if (cont.isActive) cont.resume(getSavedAccessToken(context))
                    }
                }
                .addOnFailureListener { err ->
                    Log.w(TAG, "Silent token refresh failed, using cached token if valid", err)
                    if (cont.isActive) cont.resume(getSavedAccessToken(context))
                }
        } catch (e: Exception) {
            Log.w(TAG, "Silent token refresh exception", e)
            if (cont.isActive) cont.resume(getSavedAccessToken(context))
        }
    }
}

@Composable
fun rememberYouTubeOAuthLauncher(
    onAuthorized: (accessToken: String) -> Unit,
    onError: (message: String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val intentSenderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { activityResult ->
        if (activityResult.resultCode == Activity.RESULT_OK && activityResult.data != null) {
            try {
                val authResult = Identity.getAuthorizationClient(context)
                    .getAuthorizationResultFromIntent(activityResult.data!!)
                val token = authResult.accessToken
                if (!token.isNullOrBlank()) {
                    YouTubeOAuthHelper.saveAccessToken(context, token)
                    onAuthorized(token)
                } else {
                    onError("Sign-in succeeded, but no access token was returned. Please try again.")
                }
            } catch (e: Exception) {
                Log.e("YouTubeOAuthLauncher", "OAuth resolution error", e)
                onError("Could not complete YouTube sign-in. Please try again.")
            }
        } else {
            onError("YouTube channel connection was canceled.")
        }
    }

    return remember(context) {
        {
            scope.launch {
                try {
                    val authRequest = YouTubeOAuthHelper.buildAuthorizationRequest()
                    val authClient = Identity.getAuthorizationClient(context)
                    authClient.authorize(authRequest)
                        .addOnSuccessListener { authResult ->
                            if (authResult.hasResolution()) {
                                val pendingIntent = authResult.pendingIntent
                                if (pendingIntent != null) {
                                    intentSenderLauncher.launch(
                                        IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                                    )
                                } else {
                                    onError("Unable to open Google sign-in prompt.")
                                }
                            } else {
                                val token = authResult.accessToken
                                if (!token.isNullOrBlank()) {
                                    YouTubeOAuthHelper.saveAccessToken(context, token)
                                    onAuthorized(token)
                                } else {
                                    onError("Could not retrieve access token. Please try again.")
                                }
                            }
                        }
                        .addOnFailureListener { err ->
                            Log.e("YouTubeOAuthLauncher", "Google Identity authorize failed", err)
                            onError("Could not connect to Google Sign-In. Please check your internet connection and try again.")
                        }
                } catch (e: Exception) {
                    Log.e("YouTubeOAuthLauncher", "Unexpected OAuth launch error", e)
                    onError("Could not start Google Sign-In. Please try again.")
                }
            }
        }
    }
}

@Composable
fun OnboardingAndConnectScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onConnectOAuth: (String) -> Unit,
    onOAuthError: (String) -> Unit,
    onConnectPublicChannel: (String) -> Unit,
    onDismissOnboarding: () -> Unit
) {
    val colors = ZedTheme.colors
    var channelQuery by remember { mutableStateOf("") }
    var inlineValidationError by remember { mutableStateOf<String?>(null) }
    var showPublicLookup by remember { mutableStateOf(false) }

    val launchOAuth = rememberYouTubeOAuthLauncher(
        onAuthorized = onConnectOAuth,
        onError = onOAuthError
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ZedLayout.ScreenHorizontal, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Protected Brand Asset: Original ZEDCraft Logo
        Image(
            painter = painterResource(id = R.drawable.ic_zedcraft_logo),
            contentDescription = "ZEDCraft Logo",
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(24.dp))
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Welcome to ZEDCraft",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Connect your YouTube channel to score videos, optimize metadata, and grow faster.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Single primary action on screen
        ZedPrimaryPill(
            text = "Connect YouTube Channel",
            icon = Icons.Default.PlayArrow,
            onClick = launchOAuth,
            enabled = !isLoading,
            isLoading = isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("oauth_connect_button")
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Progressive disclosure for secondary public channel lookup
        Text(
            text = if (showPublicLookup) "Hide public channel lookup" else "Or inspect a public @handle",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable { showPublicLookup = !showPublicLookup }
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )

        AnimatedVisibility(visible = showPublicLookup) {
            ZedCleanCard(modifier = Modifier.padding(top = 12.dp)) {
                OutlinedTextField(
                    value = channelQuery,
                    onValueChange = {
                        channelQuery = it
                        inlineValidationError = null
                    },
                    placeholder = {
                        Text(
                            text = "@handle, Channel ID, or video URL",
                            color = colors.textMuted
                        )
                    },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Channel Input",
                            tint = colors.textSecondary
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("channel_lookup_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accentPrimary,
                        unfocusedBorderColor = colors.border,
                        focusedContainerColor = colors.elevated,
                        unfocusedContainerColor = colors.elevated
                    )
                )

                if (inlineValidationError != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = inlineValidationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.warning
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                ZedPrimaryPill(
                    text = "Audit Public Channel",
                    icon = Icons.Default.Link,
                    enabled = !isLoading,
                    isLoading = isLoading,
                    onClick = {
                        val trimmed = channelQuery.trim()
                        if (trimmed.length < 2) {
                            inlineValidationError = "Enter a valid @handle, Channel ID, or YouTube URL."
                        } else {
                            onConnectPublicChannel(trimmed)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("connect_public_channel_button")
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Continue without connecting",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textMuted,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onDismissOnboarding)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("skip_onboarding_button")
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

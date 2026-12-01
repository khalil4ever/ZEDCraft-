package com.example.engine

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.local.YouTubeCacheDatabase
import com.example.data.local.ZedPreferences
import com.example.data.remote.YouTubeApiClient
import com.example.ui.screens.YouTubeOAuthHelper
import com.example.util.ViewMilestoneNotifier
import java.util.concurrent.TimeUnit

/**
 * AndroidX WorkManager Background Engine:
 * Periodically wakes in the background (even when ZEDCraft is closed) to check the user's
 * connected YouTube channel videos and fire real 500-view milestone notifications (500, 1K, 1.5K, 2K+).
 */
class ViewMilestoneBackgroundWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val prefs = ZedPreferences(applicationContext)
        if (!prefs.isMilestoneNotificationsEnabled()) return Result.success()

        return try {
            val db = YouTubeCacheDatabase.getInstance(applicationContext)
            val api = YouTubeApiClient(
                cacheDao = db.dao(),
                customKeyProvider = { prefs.getCustomYouTubeApiKey() }
            )

            val oauthToken = YouTubeOAuthHelper.getSavedAccessToken(applicationContext)
            val channel = if (!oauthToken.isNullOrBlank()) {
                api.fetchMyAuthorizedChannels(oauthToken).getOrNull()?.firstOrNull()
            } else {
                val savedChannelId = YouTubeOAuthHelper.getSavedChannelId(applicationContext)
                if (!savedChannelId.isNullOrBlank()) {
                    api.lookupChannel(savedChannelId, forceRefresh = true).getOrNull()
                } else {
                    return Result.success()
                }
            } ?: return Result.retry()

            val videos = api.fetchChannelRecentVideos(
                channel = channel,
                maxResults = 15,
                oauthAccessToken = oauthToken,
                forceRefresh = true
            ).getOrNull() ?: return Result.retry()

            val alerts = ViewMilestoneNotifier.checkAndNotifyMilestones(
                context = applicationContext,
                prefs = prefs,
                videos = videos
            )
            Log.i(TAG, "Background milestone scan complete: ${videos.size} videos checked, ${alerts.size} milestones fired.")
            Result.success()
        } catch (e: Exception) {
            Log.w(TAG, "Background milestone check deferred: ${e.message}")
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "ViewMilestoneWorker"
        private const val UNIQUE_WORK_NAME = "zedcraft_500_view_milestone_monitor"

        fun schedule(context: Context) {
            runCatching {
                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()

                val request = PeriodicWorkRequestBuilder<ViewMilestoneBackgroundWorker>(
                    15L, TimeUnit.MINUTES
                )
                    .setConstraints(constraints)
                    .build()

                WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                    UNIQUE_WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
            }
        }

        fun cancel(context: Context) {
            runCatching {
                WorkManager.getInstance(context.applicationContext)
                    .cancelUniqueWork(UNIQUE_WORK_NAME)
            }
        }
    }
}

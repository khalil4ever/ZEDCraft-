package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.ZedPreferences
import com.example.data.remote.YtVideoDetail
import java.util.Locale

data class ViewMilestoneAlert(
    val videoId: String,
    val videoTitle: String,
    val milestoneViews: Long,
    val currentViews: Long
)

/**
 * Monitors channel videos and fires celebratory Android system notifications every time
 * any video crosses a 500-view milestone (500, 1,000, 1,500, 2,000, 2,500, ...).
 */
object ViewMilestoneNotifier {
    const val CHANNEL_ID = "zedcraft_view_milestones"
    const val MILESTONE_STEP = 500L

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Video View Milestones",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts whenever your YouTube videos cross every 500-view milestone (500, 1K, 1.5K, 2K+)."
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun calculateMilestoneTier(viewCount: Long): Long {
        if (viewCount < MILESTONE_STEP) return 0L
        return (viewCount / MILESTONE_STEP) * MILESTONE_STEP
    }

    fun formatMilestoneLabel(milestone: Long): String {
        return when {
            milestone >= 1_000_000L -> String.format(Locale.US, "%.1fM", milestone / 1_000_000.0).replace(".0M", "M")
            milestone >= 1_000L -> {
                val k = milestone / 1000.0
                if (milestone % 1000L == 0L) "${milestone / 1000L}K" else String.format(Locale.US, "%.1fK", k)
            }
            else -> milestone.toString()
        }
    }

    /**
     * Checks synced videos against previously recorded milestones.
     * - First time a video is seen: baselines its current 500-view tier so opening the app doesn't spam
     *   old history (unless it's currently sitting on a >= 500 milestone on initial connect, in which case
     *   it records the baseline cleanly and waits for the next +500 jump).
     * - Whenever views cross any new 500-view tier (500, 1K, 1.5K, 2K...), fires a notification and returns
     *   the list of crossed milestones so the UI can also show a celebratory banner/toast.
     */
    fun checkAndNotifyMilestones(
        context: Context,
        prefs: ZedPreferences,
        videos: List<YtVideoDetail>
    ): List<ViewMilestoneAlert> {
        if (!prefs.isMilestoneNotificationsEnabled()) return emptyList()
        ensureChannel(context)

        val newlyCrossed = mutableListOf<ViewMilestoneAlert>()
        for (video in videos) {
            val currentTier = calculateMilestoneTier(video.viewCount)
            val previousTier = prefs.getNotifiedViewMilestone(video.videoId)
            if (previousTier < 0L) {
                // First time seeing this video — store baseline tier
                prefs.setNotifiedViewMilestone(video.videoId, currentTier)
            } else if (currentTier >= MILESTONE_STEP && currentTier > previousTier) {
                prefs.setNotifiedViewMilestone(video.videoId, currentTier)
                val alert = ViewMilestoneAlert(
                    videoId = video.videoId,
                    videoTitle = video.title,
                    milestoneViews = currentTier,
                    currentViews = video.viewCount
                )
                newlyCrossed += alert
                postSystemNotification(context, alert)
            }
        }
        return newlyCrossed
    }

    fun sendTestMilestoneNotification(context: Context, sampleVideoTitle: String = "Your Latest YouTube Video") {
        ensureChannel(context)
        postSystemNotification(
            context,
            ViewMilestoneAlert(
                videoId = "test_milestone_1k",
                videoTitle = sampleVideoTitle,
                milestoneViews = 1_000L,
                currentViews = 1_004L
            )
        )
    }

    fun postSystemNotification(context: Context, alert: ViewMilestoneAlert) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            alert.videoId.hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val label = formatMilestoneLabel(alert.milestoneViews)
        val title = "Milestone Hit: $label Views!"
        val body = "\"${alert.videoTitle}\" just crossed $label views (now at ${String.format(Locale.US, "%,d", alert.currentViews)}). Keep the momentum going!"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context)
                .notify((alert.videoId.hashCode() xor alert.milestoneViews.toInt()), notification)
        }
    }
}

package com.example.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * Lightweight persisted preferences for ZEDCraft:
 * - Private AI routing state
 * - Dark/Light theme & ambient floating backdrop settings
 * - One-time interactive AI tutorial completion flag
 * - 500-view video milestone notification tracking
 */
class ZedPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getCustomAiApiKey(): String = prefs.getString(KEY_CUSTOM_AI_API_KEY, "").orEmpty().trim()

    fun setCustomAiApiKey(key: String) {
        prefs.edit().putString(KEY_CUSTOM_AI_API_KEY, key.trim()).apply()
    }

    fun getSelectedAiModelId(): String =
        prefs.getString(KEY_SELECTED_AI_MODEL, MODEL_AUTO).orEmpty().ifBlank { MODEL_AUTO }

    fun setSelectedAiModelId(modelId: String) {
        prefs.edit().putString(KEY_SELECTED_AI_MODEL, modelId.ifBlank { MODEL_AUTO }).apply()
    }

    fun getCustomYouTubeApiKey(): String = prefs.getString(KEY_CUSTOM_YT_API_KEY, "").orEmpty().trim()

    fun setCustomYouTubeApiKey(key: String) {
        prefs.edit().putString(KEY_CUSTOM_YT_API_KEY, key.trim()).apply()
    }

    fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_DARK_THEME, true)

    fun setDarkTheme(isDark: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, isDark).apply()
    }

    fun isBackdropEnabled(): Boolean = prefs.getBoolean(KEY_BACKDROP_ENABLED, true)

    fun setBackdropEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BACKDROP_ENABLED, enabled).apply()
    }

    /** 0 = Subtle (non-intrusive default), 1 = Balanced, 2 = Vivid */
    fun getBackdropIntensity(): Int = prefs.getInt(KEY_BACKDROP_INTENSITY, 0).coerceIn(0, 2)

    fun setBackdropIntensity(level: Int) {
        prefs.edit().putInt(KEY_BACKDROP_INTENSITY, level.coerceIn(0, 2)).apply()
    }

    /** First-launch interactive AI tutorial should show once (right after the WhatsApp prompt). */
    fun hasSeenAiTutorial(): Boolean = prefs.getBoolean(KEY_HAS_SEEN_AI_TUTORIAL, false)

    fun setHasSeenAiTutorial(seen: Boolean) {
        prefs.edit().putBoolean(KEY_HAS_SEEN_AI_TUTORIAL, seen).apply()
    }

    /** Toggle for 500-view milestone notifications (500, 1K, 1.5K, 2K, ...). */
    fun isMilestoneNotificationsEnabled(): Boolean = prefs.getBoolean(KEY_MILESTONE_NOTIFS_ENABLED, true)

    fun setMilestoneNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MILESTONE_NOTIFS_ENABLED, enabled).apply()
    }

    /** Returns -1L if this video has never been tracked yet, or the highest notified 500-view milestone. */
    fun getNotifiedViewMilestone(videoId: String): Long =
        prefs.getLong(KEY_MILESTONE_PREFIX + videoId, -1L)

    fun setNotifiedViewMilestone(videoId: String, milestone: Long) {
        prefs.edit().putLong(KEY_MILESTONE_PREFIX + videoId, milestone).apply()
    }

    companion object {
        private const val PREFS_NAME = "zedcraft_studio_prefs"
        private const val KEY_CUSTOM_AI_API_KEY = "custom_ai_api_key"
        private const val KEY_SELECTED_AI_MODEL = "selected_ai_model"
        private const val KEY_CUSTOM_YT_API_KEY = "custom_yt_api_key"
        private const val KEY_DARK_THEME = "is_dark_theme"
        private const val KEY_BACKDROP_ENABLED = "backdrop_enabled"
        private const val KEY_BACKDROP_INTENSITY = "backdrop_intensity"
        private const val KEY_HAS_SEEN_AI_TUTORIAL = "has_seen_ai_tutorial_v1"
        private const val KEY_MILESTONE_NOTIFS_ENABLED = "milestone_notifs_enabled"
        private const val KEY_MILESTONE_PREFIX = "video_milestone_"
        const val MODEL_AUTO = "auto"
    }
}

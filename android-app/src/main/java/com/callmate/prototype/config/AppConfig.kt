package com.callmate.prototype.config

import android.content.Context
import com.callmate.prototype.model.AppSettings

class AppConfig(private val context: Context) {
    private val prefs = context.getSharedPreferences("callmate_settings", Context.MODE_PRIVATE)

    fun settings(): AppSettings = AppSettings(
        backendBaseUrl = prefs.getString(KEY_BACKEND_URL, DEFAULT_BACKEND_URL) ?: DEFAULT_BACKEND_URL,
        cloudAsrEnabled = prefs.getBoolean(KEY_CLOUD_ASR, true),
        aiAnalysisEnabled = prefs.getBoolean(KEY_AI_ANALYSIS, true),
        soundReminderEnabled = prefs.getBoolean(KEY_SOUND_REMINDER, true),
        strongReminderEnabled = prefs.getBoolean(KEY_STRONG_REMINDER, true),
        reminderCooldownMs = prefs.getLong(KEY_COOLDOWN_MS, 30_000L)
    )

    fun updateReminderSound(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_REMINDER, enabled).apply()
    }

    fun updateBackendBaseUrl(url: String) {
        val normalized = url.trim().trimEnd('/')
        if (normalized.isNotBlank()) {
            prefs.edit().putString(KEY_BACKEND_URL, normalized).apply()
        }
    }

    fun updateReminderCooldown(cooldownMs: Long) {
        prefs.edit().putLong(KEY_COOLDOWN_MS, cooldownMs.coerceAtLeast(5_000L)).apply()
    }

    companion object {
        const val DEFAULT_BACKEND_URL = "http://10.0.2.2:8080"
        private const val KEY_BACKEND_URL = "backend_url"
        private const val KEY_CLOUD_ASR = "cloud_asr_enabled"
        private const val KEY_AI_ANALYSIS = "ai_analysis_enabled"
        private const val KEY_SOUND_REMINDER = "sound_reminder_enabled"
        private const val KEY_STRONG_REMINDER = "strong_reminder_enabled"
        private const val KEY_COOLDOWN_MS = "reminder_cooldown_ms"
    }
}

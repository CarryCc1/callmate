package com.callmate.prototype.permissions

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

data class PermissionPreflightResult(
    val microphoneGranted: Boolean,
    val notificationsGranted: Boolean,
    val overlayGranted: Boolean,
    val foregroundServiceReady: Boolean
) {
    val ready: Boolean
        get() = microphoneGranted && notificationsGranted && overlayGranted && foregroundServiceReady

    val missingLabels: List<String>
        get() = buildList {
            if (!microphoneGranted) add("麦克风权限")
            if (!notificationsGranted) add("通知权限")
            if (!overlayGranted) add("悬浮窗权限")
            if (!foregroundServiceReady) add("前台服务能力")
        }
}

class PermissionPreflight(private val context: Context) {
    fun evaluate(): PermissionPreflightResult {
        val microphone = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        val notifications = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }

        val overlay = Settings.canDrawOverlays(context)
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        val foregroundReady = notificationManager != null

        return PermissionPreflightResult(
            microphoneGranted = microphone,
            notificationsGranted = notifications,
            overlayGranted = overlay,
            foregroundServiceReady = foregroundReady
        )
    }
}
